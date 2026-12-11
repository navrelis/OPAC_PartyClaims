package xaero.pac.teamclaims.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.neoforge.common.ModConfigSpec;
import xaero.pac.OpenPartiesAndClaims;
import xaero.pac.common.event.CommonEvents;
import xaero.pac.common.packet.PacketHandlerFull;
import xaero.pac.common.packet.type.PacketType;
import xaero.pac.common.packet.teamclaims.ClientboundPvpStatePacket;
import xaero.pac.common.packet.teamclaims.ClientboundPvpStatePacket.PlayerRef;
import xaero.pac.common.parties.party.member.PartyMemberRank;
import xaero.pac.common.server.parties.party.api.IServerPartyAPI;
import xaero.pac.teamclaims.TeamClaimsCommon;
import xaero.pac.teamclaims.config.TeamClaimsServerConfig;
import xaero.pac.teamclaims.pvp.PvpManager;
import xaero.pac.teamclaims.pvp.PvpRules;
import xaero.pac.teamclaims.pvp.PvpSavedData;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static xaero.pac.teamclaims.gametest.TeamClaimsHardeningTestCases.localized;
import static xaero.pac.teamclaims.gametest.TeamClaimsLogicTestCases.disbandPartyQuiet;
import static xaero.pac.teamclaims.gametest.TeamClaimsLogicTestCases.partyManager;

/**
 * Dev/test-only, loader-neutral test bodies of the PvP switch and the party duels ({@code xaero.pac.teamclaims.pvp}).
 * Players are named mock players that join through the normal login path; their packets are recorded instead of
 * sent. Multi-tick tests (death, party, expiry, cooldown) wait with {@link GameTestHelper#runAfterDelay}. Every option
 * a test changes is restored, and every player and party removed, on every path.
 */
public final class TeamClaimsPvpTestCases {

    private static final String KEY = "gui.xaero_pac_team_claims_pvp_";

    private TeamClaimsPvpTestCases() {}

    // ==================== Setup ====================

    /** Records what would be sent to the client; its connection has a channel, which NeoForge looks at to send payloads. */
    static final class Recorder extends ServerGamePacketListenerImpl {
        final List<net.minecraft.network.protocol.Packet<?>> sent = new ArrayList<>();

        Recorder(MinecraftServer server, ServerPlayer player) {
            super(server, channelConnection(), player, CommonListenerCookie.createInitial(player.getGameProfile(), false));
        }

        private static Connection channelConnection() {
            Connection connection = new Connection(PacketFlow.SERVERBOUND);
            new EmbeddedChannel(connection);
            return connection;
        }

        @Override
        public void send(net.minecraft.network.protocol.Packet<?> packet) {
            sent.add(packet);
        }

        @Override
        public void send(net.minecraft.network.protocol.Packet<?> packet, @javax.annotation.Nullable net.minecraft.network.PacketSendListener listener) {
            sent.add(packet);
        }
    }

    /** A named mock player whose packets are recorded. */
    static final class TestPlayer {
        final ServerPlayer player;
        final ServerGamePacketListenerImpl originalListener;
        final Recorder recorder;

        TestPlayer(GameTestHelper helper, String name) {
            MinecraftServer server = helper.getLevel().getServer();
            CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), name), false);
            player = new ServerPlayer(server, helper.getLevel(), cookie.gameProfile(), cookie.clientInformation()) {
                @Override
                public boolean isSpectator() { return false; }

                @Override
                public boolean isCreative() { return false; }
            };
            Connection connection = new Connection(PacketFlow.SERVERBOUND);
            new EmbeddedChannel(connection);
            server.getPlayerList().placeNewPlayer(connection, player, cookie);
            originalListener = player.connection;
            recorder = new Recorder(server, player);//installs itself as player.connection
        }

        UUID id() { return player.getUUID(); }
        String name() { return player.getGameProfile().getName(); }

        void run(String command) {
            player.server.getCommands().performPrefixedCommand(player.createCommandSourceStack(), command);
        }

        List<String> chat() {
            return recorder.sent.stream().filter(p -> p instanceof ClientboundSystemChatPacket c && !c.overlay())
                    .map(p -> ((ClientboundSystemChatPacket) p).content()).map(Component::getString).toList();
        }

        /** Whether a chat line contained the (server translated) text of the key; clears the recorded packets. */
        boolean received(String key, Object... args) {
            String expected = localized(player.server, KEY + key, args);
            boolean found = chat().stream().anyMatch(line -> line.contains(expected));
            recorder.sent.clear();
            return found;
        }

        void close() {
            try {
                player.connection = originalListener;
                player.server.getPlayerList().remove(player);
            } catch (Exception ignored) {
            }
        }
    }

    /** Two or three players, optionally in one party, and the options to restore. */
    static final class Setup {
        final GameTestHelper helper;
        final MinecraftServer server;
        final PvpManager pvp;
        final List<TestPlayer> players = new ArrayList<>();
        IServerPartyAPI party;
        private final List<Runnable> restore = new ArrayList<>();

        Setup(GameTestHelper helper, boolean party, String... names) {
            this.helper = helper;
            this.server = helper.getLevel().getServer();
            this.pvp = TeamClaimsCommon.getPvpManager();
            try {
                for (String name : names) players.add(new TestPlayer(helper, name));
                if (party) {
                    this.party = partyManager(server).createPartyForOwner(p(0).player.getGameProfile());
                    for (int i = 1; i < 2 && i < players.size(); i++)
                        this.party.addMember(p(i).id(), PartyMemberRank.MEMBER, p(i).name());
                }
            } catch (RuntimeException e) {
                close();
                throw e;
            }
        }

        TestPlayer p(int i) { return players.get(i); }

        <T> void set(ModConfigSpec.ConfigValue<T> option, T value) {
            T old = option.get();
            restore.add(() -> option.set(old));
            option.set(value);
        }

        void close() {
            for (int i = restore.size() - 1; i >= 0; i--) {
                try {
                    restore.get(i).run();
                } catch (Exception ignored) {
                }
            }
            for (TestPlayer player : players) {
                try {
                    if (pvp != null) pvp.onPlayerLoggedOut(player.player);
                } catch (Exception ignored) {
                }
                player.close();
            }
            if (party != null) disbandPartyQuiet(server, party.getId());
        }

        /** Runs the first part now and {@code later} after {@code ticks}, closing the setup on every path. */
        void thenAfter(int ticks, Runnable now, Runnable later) {
            boolean scheduled = false;
            try {
                now.run();
                helper.runAfterDelay(ticks, () -> {
                    try {
                        later.run();
                        helper.succeed();
                    } finally {
                        close();
                    }
                });
                scheduled = true;
            } finally {
                if (!scheduled) close();
            }
        }

        /** Runs a single-tick test body and closes the setup. */
        void now(Runnable body) {
            try {
                body.run();
                helper.succeed();
            } finally {
                close();
            }
        }
    }

    private static DamageSource melee(ServerPlayer attacker) {
        return attacker.damageSources().playerAttack(attacker);
    }

    private static boolean blocked(ServerPlayer attacker, ServerPlayer victim) {
        return OpenPartiesAndClaims.INSTANCE.getCommonEvents().onLivingHurt(melee(attacker), victim);
    }

    // ==================== Packet ====================

    /** Packet 114 is registered with its codec and only a client handler; it survives the codec and bad input is dropped. */
    public static void pvpStatePacket(GameTestHelper helper) {
        PacketHandlerFull handler = (PacketHandlerFull) OpenPartiesAndClaims.INSTANCE.getPacketHandler();
        PacketType<?> type = handler.getByIndex(114);
        helper.assertTrue(type != null && type.getType() == ClientboundPvpStatePacket.class, "expected packet 114 to be the PvP state");
        helper.assertTrue(type.getEncoder() instanceof ClientboundPvpStatePacket.Codec && type.getDecoder() instanceof ClientboundPvpStatePacket.Codec
                && type.getClientHandler() instanceof ClientboundPvpStatePacket.ClientHandler && type.getServerHandler() == null,
                "expected the PvP codec and only a client handler");

        ClientboundPvpStatePacket.Codec codec = new ClientboundPvpStatePacket.Codec();
        PlayerRef a = new PlayerRef(UUID.randomUUID(), "Alice");
        PlayerRef longName = new PlayerRef(UUID.randomUUID(), "x".repeat(ClientboundPvpStatePacket.MAX_NAME_LENGTH));
        for (ClientboundPvpStatePacket packet : List.of(
                new ClientboundPvpStatePacket(true, true, 0, List.of(), null, null),
                new ClientboundPvpStatePacket(false, false, 10, List.of(a, longName), a, longName))) {
            byte[] bytes = encode(codec, packet);
            helper.assertTrue(packet.equals(codec.apply(wrap(bytes))), "expected " + packet + " to survive the codec");
            helper.assertTrue(codec.apply(wrap(Arrays.copyOf(bytes, bytes.length + 1))) == null, "expected a trailing byte to be rejected");
            helper.assertTrue(codec.apply(wrap(Arrays.copyOf(bytes, bytes.length - 1))) == null, "expected a cut packet to be rejected");
        }
        helper.assertTrue(codec.apply(wrap(new byte[0])) == null, "expected an empty packet to be rejected");
        FriendlyByteBuf tooMany = new FriendlyByteBuf(Unpooled.buffer());
        tooMany.writeBoolean(true);
        tooMany.writeBoolean(true);
        tooMany.writeVarInt(0);
        tooMany.writeVarInt(ClientboundPvpStatePacket.MAX_INCOMING + 1);
        helper.assertTrue(codec.apply(tooMany) == null, "expected too many incoming requests to be rejected");
        FriendlyByteBuf badCooldown = new FriendlyByteBuf(Unpooled.buffer());
        badCooldown.writeBoolean(true);
        badCooldown.writeBoolean(true);
        badCooldown.writeVarInt(ClientboundPvpStatePacket.MAX_COOLDOWN_SECONDS + 1);
        badCooldown.writeVarInt(0);
        badCooldown.writeBoolean(false);
        badCooldown.writeBoolean(false);
        helper.assertTrue(codec.apply(badCooldown) == null, "expected a cooldown out of range to be rejected");
        helper.succeed();
    }

    private static byte[] encode(ClientboundPvpStatePacket.Codec codec, ClientboundPvpStatePacket packet) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        codec.accept(packet, buffer);
        byte[] bytes = new byte[buffer.readableBytes()];
        buffer.readBytes(bytes);
        return bytes;
    }

    private static FriendlyByteBuf wrap(byte[] bytes) {
        return new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
    }

    // ==================== Switch ====================

    /** Damage between two players goes through only when both have PvP on; the default follows {@code pvpDefaultEnabled}. */
    public static void pvpSwitchCombinations(GameTestHelper helper) {
        Setup s = new Setup(helper, false, "PvpSwA", "PvpSwB");
        s.now(() -> {
            ServerPlayer a = s.p(0).player, b = s.p(1).player;
            s.set(TeamClaimsServerConfig.CONFIG.pvpToggleCombatCooldownSeconds, 0);
            s.set(TeamClaimsServerConfig.CONFIG.pvpDefaultEnabled, true);
            helper.assertTrue(s.pvp.isPvpEnabled(a.getUUID()) && !blocked(a, b) && !blocked(b, a), "expected default on to allow PvP");
            s.set(TeamClaimsServerConfig.CONFIG.pvpDefaultEnabled, false);
            helper.assertTrue(!s.pvp.isPvpEnabled(a.getUUID()) && blocked(a, b) && blocked(b, a), "expected default off to block PvP");
            boolean[][] combos = {{true, true}, {true, false}, {false, true}, {false, false}};
            for (boolean[] combo : combos) {
                s.pvp.setPvp(a.getUUID(), combo[0]);
                s.pvp.setPvp(b.getUUID(), combo[1]);
                boolean expectBlocked = !(combo[0] && combo[1]);
                helper.assertTrue(blocked(a, b) == expectBlocked && blocked(b, a) == expectBlocked,
                        "expected A=" + combo[0] + " B=" + combo[1] + " to be " + (expectBlocked ? "blocked" : "allowed"));
            }
            s.pvp.setPvp(a.getUUID(), false);
            helper.assertTrue(!PvpRules.onLivingHurt(melee(a), a), "expected self-damage never to be blocked");
            b.invulnerableTime = 0;
            float health = b.getHealth();
            helper.assertTrue(!b.hurt(melee(a), 2f) && b.getHealth() == health, "expected the real hurt call to be refused");

            s.p(0).recorder.sent.clear();
            s.p(0).run("pvp on");
            helper.assertTrue(s.pvp.isPvpEnabled(a.getUUID()) && s.p(0).received("now_on"), "expected /pvp on to switch it on");
            s.p(0).run("pvp off");
            helper.assertTrue(!s.pvp.isPvpEnabled(a.getUUID()) && s.p(0).received("now_off"), "expected /pvp off to switch it off");
            s.p(0).run("pvp");
            helper.assertTrue(s.p(0).received("status_off"), "expected /pvp to report the state");
            helper.assertTrue(!s.pvp.stateOf(a.getUUID()).isPvpEnabled(), "expected the state packet to say off");
        });
    }

    /** Party members can't hurt each other unless {@code partyMemberDamage} is true; non-members are not affected. */
    public static void partyMembersBlocked(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpPtA", "PvpPtB", "PvpPtC");
        s.now(() -> {
            ServerPlayer a = s.p(0).player, b = s.p(1).player, c = s.p(2).player;
            for (TestPlayer p : s.players) s.pvp.setPvp(p.id(), true);
            s.set(TeamClaimsServerConfig.CONFIG.partyMemberDamage, false);
            helper.assertTrue(blocked(a, b) && blocked(b, a), "expected party members not to hurt each other");
            helper.assertTrue(!blocked(a, c) && !blocked(c, b), "expected a non-member to be hurt and hurt normally");
            s.set(TeamClaimsServerConfig.CONFIG.partyMemberDamage, true);
            helper.assertTrue(!blocked(a, b), "expected partyMemberDamage=true to let party members fight");
            s.pvp.setPvp(b.getUUID(), false);
            helper.assertTrue(blocked(a, b), "expected the switch to still apply to party members");
        });
    }

    // ==================== Duels ====================

    /** A duel (via the commands) overrides the switch and the party block for that pair only. */
    public static void duelOverridesSwitchAndParty(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpDuA", "PvpDuB", "PvpDuC");
        s.now(() -> {
            TestPlayer a = s.p(0), b = s.p(1), c = s.p(2);
            s.pvp.setPvp(a.id(), false);
            s.pvp.setPvp(b.id(), false);
            s.pvp.setPvp(c.id(), true);
            helper.assertTrue(blocked(a.player, b.player), "expected the pair to be blocked before the duel");
            a.run("pvp duel " + b.name());
            helper.assertTrue(a.received("duel_request_sent", b.name(), TeamClaimsServerConfig.CONFIG.duelRequestTimeoutSeconds.get()),
                    "expected the challenger to be told");
            helper.assertTrue(b.received("duel_request_received", a.name()), "expected the target to get the challenge");
            ClientboundPvpStatePacket bState = s.pvp.stateOf(b.id());
            helper.assertTrue(bState.getIncomingRequests().equals(List.of(new PlayerRef(a.id(), a.name()))), "expected B's state to list A's challenge");
            helper.assertTrue(new PlayerRef(b.id(), b.name()).equals(s.pvp.stateOf(a.id()).getOutgoingRequest()), "expected A's state to show the challenge");
            b.run("pvp duel accept " + a.name());
            helper.assertTrue(a.received("duel_started", b.name()) && b.received("duel_started", a.name()), "expected both to be told the duel started");
            helper.assertTrue(s.pvp.isInDuel(a.id(), b.id()) && s.pvp.stateOf(a.id()).getOutgoingRequest() == null
                    && new PlayerRef(a.id(), a.name()).equals(s.pvp.stateOf(b.id()).getDuelOpponent()), "expected a running duel in the state");
            helper.assertTrue(!blocked(a.player, b.player) && !blocked(b.player, a.player), "expected the duel to override switch and party");
            helper.assertTrue(blocked(a.player, c.player) && blocked(c.player, b.player), "expected the duel not to apply to others");
        });
    }

    /** The challenge rules: not yourself, only party members, one open challenge, decline and withdraw. */
    public static void duelChallengeRules(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpRuA", "PvpRuB", "PvpRuC");
        s.now(() -> {
            TestPlayer a = s.p(0), b = s.p(1), c = s.p(2);
            a.run("pvp duel " + a.name());
            helper.assertTrue(a.received("duel_self"), "expected a challenge of oneself to be refused");
            a.run("pvp duel " + c.name());
            helper.assertTrue(a.received("duel_not_in_party", c.name()) && s.pvp.getOutgoingRequest(a.id()) == null,
                    "expected a challenge of a non-member to be refused");
            a.run("pvp duel " + b.name());
            a.run("pvp duel " + b.name());
            helper.assertTrue(a.received("duel_already_requested", b.name()), "expected a second challenge to be refused");
            b.run("pvp duel decline " + a.name());
            helper.assertTrue(b.received("duel_declined_self", a.name()) && a.received("duel_declined_other", b.name())
                    && s.pvp.getOutgoingRequest(a.id()) == null, "expected the decline to drop the challenge");
            b.run("pvp duel accept " + a.name());
            helper.assertTrue(b.received("duel_no_request", a.name()) && s.pvp.getDuelOpponent(b.id()) == null,
                    "expected accepting a declined challenge to be refused");
            a.run("pvp duel " + b.name());
            a.run("pvp duel cancel");
            helper.assertTrue(a.received("duel_request_cancelled_self", b.name()) && b.received("duel_request_cancelled_other", a.name())
                    && s.pvp.getOutgoingRequest(a.id()) == null, "expected cancel to withdraw the challenge");
            a.run("pvp duel cancel");
            helper.assertTrue(a.received("duel_nothing_to_cancel"), "expected cancel without anything to be refused");
        });
    }

    private static void startDuel(Setup s, TestPlayer a, TestPlayer b) {
        a.run("pvp duel " + b.name());
        b.run("pvp duel accept " + a.name());
        s.helper.assertTrue(s.pvp.isInDuel(a.id(), b.id()), "expected the duel to run");
        a.recorder.sent.clear();
        b.recorder.sent.clear();
    }

    /** A duel ends when a duelist dies, and both are told who died. */
    public static void duelEndsOnDeath(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpDeA", "PvpDeB");
        TestPlayer a = s.p(0), b = s.p(1);
        s.thenAfter(2, () -> {
            startDuel(s, a, b);
            b.player.setHealth(0f);
        }, () -> {
            helper.assertTrue(s.pvp.getDuelOpponent(a.id()) == null && s.pvp.getDuelOpponent(b.id()) == null, "expected the duel to end");
            helper.assertTrue(a.received("duel_end_death", b.name(), b.name()), "expected A to be told B died");
        });
    }

    /** A duel ends when a duelist leaves the party. */
    public static void duelEndsOnLeavingParty(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpLvA", "PvpLvB");
        TestPlayer a = s.p(0), b = s.p(1);
        s.thenAfter(2, () -> {
            startDuel(s, a, b);
            s.party.removeMember(b.id());
        }, () -> {
            helper.assertTrue(s.pvp.getDuelOpponent(a.id()) == null, "expected the duel to end");
            helper.assertTrue(a.received("duel_end_party", b.name(), b.name()),
                    "expected A to be told");
            helper.assertTrue(blocked(a.player, b.player) == !(s.pvp.isPvpEnabled(a.id()) && s.pvp.isPvpEnabled(b.id())),
                    "expected the switch alone to decide again");
        });
    }

    /** A duel ends when the party is disbanded. */
    public static void duelEndsOnDisband(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpDiA", "PvpDiB");
        TestPlayer a = s.p(0), b = s.p(1);
        s.thenAfter(2, () -> {
            startDuel(s, a, b);
            partyManager(s.server).removePartyById(s.party.getId());
        }, () -> helper.assertTrue(s.pvp.getDuelOpponent(a.id()) == null && s.pvp.getDuelOpponent(b.id()) == null,
                "expected the duel to end with the party"));
    }

    /** A duel ends on cancel and on logout, with a message for the other duelist. */
    public static void duelEndsOnCancelAndLogout(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpCaA", "PvpCaB");
        s.now(() -> {
            TestPlayer a = s.p(0), b = s.p(1);
            startDuel(s, a, b);
            b.run("pvp duel cancel");
            helper.assertTrue(s.pvp.getDuelOpponent(a.id()) == null && a.received("duel_end_cancel", b.name(), b.name())
                    && b.received("duel_end_cancel", a.name(), b.name()), "expected cancel to end the duel for both");
            startDuel(s, a, b);
            TeamClaimsCommon.onPlayerLoggedOut(b.player);
            helper.assertTrue(s.pvp.getDuelOpponent(a.id()) == null && a.received("duel_end_logout", b.name(), b.name()),
                    "expected logout to end the duel");
            a.run("pvp duel " + b.name());
            TeamClaimsCommon.onPlayerLoggedOut(b.player);
            helper.assertTrue(s.pvp.getOutgoingRequest(a.id()) == null && a.received("duel_request_dropped", b.name()),
                    "expected logout of the target to drop the challenge");
        });
    }

    /** An unanswered challenge expires after {@code duelRequestTimeoutSeconds}. */
    public static void duelRequestExpires(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpExA", "PvpExB");
        TestPlayer a = s.p(0), b = s.p(1);
        s.thenAfter(25, () -> {
            s.set(TeamClaimsServerConfig.CONFIG.duelRequestTimeoutSeconds, 1);
            a.run("pvp duel " + b.name());
            helper.assertTrue(s.pvp.getOutgoingRequest(a.id()) != null, "expected the challenge to be open");
            a.recorder.sent.clear();
            b.recorder.sent.clear();
        }, () -> {
            helper.assertTrue(s.pvp.getOutgoingRequest(a.id()) == null && s.pvp.stateOf(b.id()).getIncomingRequests().isEmpty(),
                    "expected the challenge to expire");
            helper.assertTrue(a.received("duel_request_expired", b.name()) && b.received("duel_request_expired", a.name()),
                    "expected both to be told");
            b.run("pvp duel accept " + a.name());
            helper.assertTrue(s.pvp.getDuelOpponent(b.id()) == null, "expected an expired challenge not to be accepted");
        });
    }

    // ==================== Cooldown and server options ====================

    /** After PvP damage both players can't switch until the cooldown ran out; switching to the same state is fine. */
    public static void combatCooldown(GameTestHelper helper) {
        Setup s = new Setup(helper, false, "PvpCdA", "PvpCdB");
        TestPlayer a = s.p(0), b = s.p(1);
        s.thenAfter(25, () -> {
            s.set(TeamClaimsServerConfig.CONFIG.pvpToggleCombatCooldownSeconds, 1);
            s.pvp.setPvp(a.id(), true);
            s.pvp.setPvp(b.id(), true);
            helper.assertTrue(!blocked(a.player, b.player), "expected the hit to go through");
            helper.assertTrue(s.pvp.getCooldownSecondsLeft(a.id()) == 1 && s.pvp.getCooldownSecondsLeft(b.id()) == 1
                    && s.pvp.stateOf(b.id()).getCooldownSecondsLeft() == 1, "expected both in combat");
            a.recorder.sent.clear();
            a.run("pvp off");
            helper.assertTrue(s.pvp.isPvpEnabled(a.id()) && a.received("cooldown", 1), "expected the switch to be refused in combat");
            b.run("pvp on");
            helper.assertTrue(b.received("now_on"), "expected switching to the current state to be fine");
        }, () -> {
            helper.assertTrue(s.pvp.getCooldownSecondsLeft(a.id()) == 0, "expected the cooldown to be over, got " + s.pvp.getCooldownSecondsLeft(a.id()) + " s with the option at "
                    + TeamClaimsServerConfig.CONFIG.pvpToggleCombatCooldownSeconds.get());
            a.run("pvp off");
            helper.assertTrue(!s.pvp.isPvpEnabled(a.id()) && a.received("now_off"), "expected the switch to work after the cooldown");
        });
    }

    /** With {@code pvpToggleAllowed} off players can't switch and see no reminder; admins still can set it. */
    public static void toggleNotAllowed(GameTestHelper helper) {
        Setup s = new Setup(helper, false, "PvpTaA");
        s.now(() -> {
            TestPlayer a = s.p(0);
            s.pvp.setPvp(a.id(), true);
            s.set(TeamClaimsServerConfig.CONFIG.pvpToggleAllowed, false);
            a.recorder.sent.clear();
            a.run("pvp off");
            helper.assertTrue(s.pvp.isPvpEnabled(a.id()) && a.received("toggle_not_allowed"), "expected the switch to be refused");
            helper.assertTrue(!s.pvp.stateOf(a.id()).isToggleAllowed(), "expected the state to say toggling is not allowed");
            s.pvp.onPlayerLogin(a.player);
            helper.assertTrue(!a.received("reminder_on"), "expected no reminder");
            a.run("pvp set " + a.name() + " off");
            helper.assertTrue(s.pvp.isPvpEnabled(a.id()), "expected a non-op not to use /pvp set");
            s.server.getCommands().performPrefixedCommand(s.server.createCommandSourceStack(), "pvp set " + a.name() + " off");
            helper.assertTrue(!s.pvp.isPvpEnabled(a.id()) && a.received("set_by_admin_off"), "expected the admin to set it");
        });
    }

    // ==================== Attribution and potions ====================

    /** Projectiles, pets and clouds count for their owner; TNT and lightning are not attributed. */
    public static void attribution(GameTestHelper helper) {
        Setup s = new Setup(helper, false, "PvpAtA", "PvpAtB");
        s.now(() -> {
            ServerPlayer a = s.p(0).player, b = s.p(1).player;
            ServerLevel level = helper.getLevel();
            s.pvp.setPvp(a.getUUID(), true);
            s.pvp.setPvp(b.getUUID(), false);
            Arrow arrow = new Arrow(level, a, new ItemStack(Items.ARROW), null);
            helper.assertTrue(PvpRules.onLivingHurt(a.damageSources().arrow(arrow, a), b), "expected an arrow of A to be blocked");
            helper.assertTrue(PvpRules.onLivingHurt(a.damageSources().arrow(arrow, null), b), "expected the arrow's owner to be found");
            ThrownPotion potion = new ThrownPotion(level, a);
            helper.assertTrue(PvpRules.onLivingHurt(a.damageSources().indirectMagic(potion, a), b), "expected a harming potion of A to be blocked");
            Wolf wolf = EntityType.WOLF.create(level);
            wolf.tame(a);
            helper.assertTrue(PvpRules.onLivingHurt(a.damageSources().mobAttack(wolf), b), "expected A's wolf to be blocked");
            Wolf wild = EntityType.WOLF.create(level);
            helper.assertTrue(!PvpRules.onLivingHurt(a.damageSources().mobAttack(wild), b), "expected a wild wolf not to be blocked");
            helper.assertTrue(!PvpRules.onLivingHurt(b.damageSources().playerAttack(b), wolf), "expected pets not to be protected");
            AreaEffectCloud cloud = new AreaEffectCloud(level, 0, 0, 0);
            cloud.setOwner(a);
            helper.assertTrue(PvpRules.resolvePlayer(cloud) == a, "expected a cloud to count for its owner");
            PrimedTnt tnt = new PrimedTnt(level, 0, 0, 0, a);
            helper.assertTrue(!PvpRules.onLivingHurt(a.damageSources().explosion(tnt, a), b), "expected TNT not to be attributed");
            helper.assertTrue(!PvpRules.onLivingHurt(a.damageSources().lightningBolt(), b), "expected lightning not to be attributed");
        });
    }

    /** Harmful potion effects of a blocked player (thrown, cloud) are not applied; beneficial ones are. */
    public static void potionEffects(GameTestHelper helper) {
        Setup s = new Setup(helper, false, "PvpPoA", "PvpPoB");
        s.now(() -> {
            ServerPlayer a = s.p(0).player, b = s.p(1).player;
            ServerLevel level = helper.getLevel();
            s.pvp.setPvp(a.getUUID(), true);
            s.pvp.setPvp(b.getUUID(), false);
            ThrownPotion potion = new ThrownPotion(level, a);
            AreaEffectCloud cloud = new AreaEffectCloud(level, 0, 0, 0);
            cloud.setOwner(a);
            helper.assertTrue(!b.addEffect(new MobEffectInstance(MobEffects.POISON, 100), potion) && !b.hasEffect(MobEffects.POISON),
                    "expected a splash potion's poison not to be applied");
            helper.assertTrue(!b.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100), cloud) && !b.hasEffect(MobEffects.WEAKNESS),
                    "expected a lingering cloud's weakness not to be applied");
            helper.assertTrue(b.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100), potion) && b.hasEffect(MobEffects.REGENERATION),
                    "expected a beneficial effect to be applied");
            s.pvp.setPvp(b.getUUID(), true);
            helper.assertTrue(b.addEffect(new MobEffectInstance(MobEffects.POISON, 100), potion) && b.hasEffect(MobEffects.POISON),
                    "expected the poison to be applied with both on");
            b.removeAllEffects();
        });
    }

    // ==================== Persistence and reminder ====================

    /** The switch and the dismissal are saved in the world data and survive a save and load; the reminder honours them. */
    public static void persistenceAndReminder(GameTestHelper helper) {
        Setup s = new Setup(helper, false, "PvpPeA");
        s.now(() -> {
            TestPlayer a = s.p(0);
            s.set(TeamClaimsServerConfig.CONFIG.pvpToggleAllowed, true);
            s.pvp.setPvp(a.id(), true);
            a.recorder.sent.clear();
            s.pvp.onPlayerLogin(a.player);
            List<String> chat = a.chat();
            helper.assertTrue(a.received("reminder_on"), "expected the join reminder");
            helper.assertTrue(chat.stream().anyMatch(l -> l.contains(localized(s.server, KEY + "button_turn_off"))
                    && l.contains(localized(s.server, KEY + "button_dismiss"))), "expected the buttons, got " + chat);
            a.run("pvp off");
            a.run("pvp dismiss");
            helper.assertTrue(a.received("dismissed") && s.pvp.isReminderDismissed(a.id()), "expected the dismissal");
            s.pvp.onPlayerLogin(a.player);
            helper.assertTrue(!a.received("reminder_off"), "expected no reminder after the dismissal");

            PvpSavedData stored = s.server.overworld().getDataStorage().get(
                    new SavedData.Factory<>(PvpSavedData::new, PvpSavedData::load, null), PvpManager.DATA_NAME);
            helper.assertTrue(stored != null && stored.isDirty() && Boolean.FALSE.equals(stored.getPvp(a.id())),
                    "expected the switch in the world's data, waiting to be saved, got " + (stored == null ? "no data" : stored.isDirty() + "/" + stored.getPvp(a.id())));
            CompoundTag tag = stored.save(new CompoundTag(), s.server.registryAccess());
            PvpSavedData loaded = PvpSavedData.load(tag, s.server.registryAccess());
            helper.assertTrue(Boolean.FALSE.equals(loaded.getPvp(a.id())) && loaded.isReminderDismissed(a.id())
                    && loaded.getPvp(UUID.randomUUID()) == null, "expected the switch and the dismissal to survive save and load");
        });
    }

    /**
     * A duelist's death ends the duel in {@code ServerPlayer.die} itself, not only at the next tick, so an immediate
     * respawn (gamerule {@code doImmediateRespawn}, a new player object before the tick) cannot miss it.
     */
    public static void duelEndsInDeathHook(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpDhA", "PvpDhB");
        s.now(() -> {
            TestPlayer a = s.p(0), b = s.p(1);
            startDuel(s, a, b);
            b.player.die(b.player.damageSources().generic());
            helper.assertTrue(s.pvp.getDuelOpponent(a.id()) == null && s.pvp.getDuelOpponent(b.id()) == null,
                    "expected the death to end the duel right away");
            helper.assertTrue(a.received("duel_end_death", b.name(), b.name()), "expected A to be told B died");
        });
    }

    /** A hit that OPAC's claim protection cancels (players protected from players in the claim) starts no cooldown. */
    public static void claimProtectedHitStartsNoCooldown(GameTestHelper helper) {
        Setup s = new Setup(helper, false, "PvpClA", "PvpClB");
        int x = 31000;
        var defaultConfig = TeamClaimsLogicTestCases.configManager(s.server).getDefaultConfig();
        var option = xaero.pac.common.server.player.config.api.v2.PlayerConfigOptions.CLAIM_EXCEPTION_PLAYERS_BY_PLAYERS;
        Boolean oldException = defaultConfig.getFromEffectiveConfig(option);
        s.now(() -> {
            try {
                TestPlayer a = s.p(0), b = s.p(1);
                s.pvp.setPvp(a.id(), true);
                s.pvp.setPvp(b.id(), true);
                TeamClaimsLogicTestCases.claimsAPI(s.server).claim(TeamClaimsLogicTestCases.OVERWORLD, b.id(), 0, x, 0, false);
                b.player.setPos(x * 16 + 8, 64, 8);
                helper.assertTrue(defaultConfig.tryToSet(option, false) == xaero.pac.common.server.player.config.api.v2.IPlayerConfigAPI.SetResult.SUCCESS,
                        "expected the default player config to take the option");
                helper.assertTrue(blocked(a.player, b.player), "expected the claim to protect B from A");
                helper.assertTrue(s.pvp.getCooldownSecondsLeft(a.id()) == 0 && s.pvp.getCooldownSecondsLeft(b.id()) == 0,
                        "expected no combat cooldown from a cancelled hit");
                b.player.setPos(0.5, 64, 0.5);
                helper.assertTrue(!blocked(a.player, b.player) && s.pvp.getCooldownSecondsLeft(a.id()) > 0,
                        "expected an unprotected hit to start the cooldown");
            } finally {
                defaultConfig.tryToSet(option, oldException);
                TeamClaimsLogicTestCases.unclaimQuiet(s.server, x, 0);
            }
        });
    }

    // ==================== Real damage paths ====================

    /**
     * Whether a real hurt call with the source takes health off the victim (vanilla checks, mixins and events included).
     * The join protection ({@code ServerPlayer.spawnInvulnerableTime}) is cleared first: it counts down only while the
     * connection ticks the player, which a mock player's doesn't (dev runs use Mojang names, so reflection finds it). The
     * test server's default game mode makes players invulnerable, so that is cleared too.
     */
    private static boolean hurts(DamageSource source, ServerPlayer victim) {
        victim.getAbilities().invulnerable = false;
        try {
            java.lang.reflect.Field spawnProtection = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
            spawnProtection.setAccessible(true);
            spawnProtection.setInt(victim, 0);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        victim.invulnerableTime = 0;
        victim.setHealth(victim.getMaxHealth());
        float health = victim.getHealth();
        victim.hurt(source, 2f);
        boolean hurt = victim.getHealth() < health;
        victim.setHealth(victim.getMaxHealth());
        return hurt;
    }

    private static DamageSource arrow(ServerPlayer attacker) {
        Arrow arrow = new Arrow(EntityType.ARROW, attacker.serverLevel());
        arrow.setOwner(attacker);
        return attacker.damageSources().arrow(arrow, attacker);
    }

    /** Whether OPAC's attack check (the loaders' attack events, before any damage) cancels the attacker's melee attack. */
    private static boolean attackCancelled(ServerPlayer attacker, ServerPlayer target) {
        try {
            Method method = CommonEvents.class.getDeclaredMethod("onEntityAttack", Player.class, Entity.class);
            method.setAccessible(true);
            return (Boolean) method.invoke(OpenPartiesAndClaims.INSTANCE.getCommonEvents(), attacker, target);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /** With the server's own PvP setting on, the switch decides real melee and arrow damage both ways. */
    public static void realDamageFollowsSwitch(GameTestHelper helper) {
        Setup s = new Setup(helper, false, "PvpReA", "PvpReB");
        boolean serverPvp = s.server.isPvpAllowed();
        s.now(() -> {
            try {
                s.server.setPvpAllowed(true);
                ServerPlayer a = s.p(0).player, b = s.p(1).player;
                s.pvp.setPvp(a.getUUID(), true);
                s.pvp.setPvp(b.getUUID(), true);
                helper.assertTrue(hurts(melee(a), b) && hurts(melee(b), a), "expected melee damage with PvP on for both");
                helper.assertTrue(hurts(arrow(a), b) && hurts(arrow(b), a), "expected arrow damage with PvP on for both");
                s.pvp.setPvp(b.getUUID(), false);
                helper.assertTrue(!hurts(melee(a), b) && !hurts(melee(b), a), "expected no melee damage with B's PvP off");
                helper.assertTrue(!hurts(arrow(a), b) && !hurts(arrow(b), a), "expected no arrow damage with B's PvP off");
            } finally {
                s.server.setPvpAllowed(serverPvp);
            }
        });
    }

    /**
     * A duel overrides OPAC's claim protection of players from players for the two duelists (attack check and damage);
     * for everyone else the claim keeps protecting.
     */
    public static void duelOverridesClaimProtection(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpDcA", "PvpDcB", "PvpDcC");
        int x = 31010;
        boolean serverPvp = s.server.isPvpAllowed();
        var defaultConfig = TeamClaimsLogicTestCases.configManager(s.server).getDefaultConfig();
        var option = xaero.pac.common.server.player.config.api.v2.PlayerConfigOptions.CLAIM_EXCEPTION_PLAYERS_BY_PLAYERS;
        Boolean oldException = defaultConfig.getFromEffectiveConfig(option);
        s.now(() -> {
            try {
                s.server.setPvpAllowed(true);
                TestPlayer a = s.p(0), b = s.p(1), c = s.p(2);
                for (TestPlayer p : s.players) s.pvp.setPvp(p.id(), true);
                TeamClaimsLogicTestCases.claimsAPI(s.server).claim(TeamClaimsLogicTestCases.OVERWORLD, b.id(), 0, x, 0, false);
                helper.assertTrue(defaultConfig.tryToSet(option, false) == xaero.pac.common.server.player.config.api.v2.IPlayerConfigAPI.SetResult.SUCCESS,
                        "expected the default player config to take the option");
                for (TestPlayer p : s.players) p.player.setPos(x * 16 + 8, 64, 8);
                helper.assertTrue(attackCancelled(c.player, b.player) && !hurts(melee(c.player), b.player),
                        "expected the claim to protect B from C outside a duel");
                startDuel(s, a, b);
                helper.assertTrue(!attackCancelled(a.player, b.player) && !attackCancelled(b.player, a.player),
                        "expected the duel to pass the claim's attack check");
                helper.assertTrue(hurts(melee(a.player), b.player) && hurts(melee(b.player), a.player)
                        && hurts(arrow(a.player), b.player), "expected the duel to override the claim's player protection");
                helper.assertTrue(attackCancelled(c.player, b.player) && !hurts(melee(c.player), b.player),
                        "expected the claim to still protect B from C");
            } finally {
                s.server.setPvpAllowed(serverPvp);
                defaultConfig.tryToSet(option, oldException);
                TeamClaimsLogicTestCases.unclaimQuiet(s.server, x, 0);
            }
        });
    }

    /**
     * A duel overrides a vanilla scoreboard team without friendly fire ({@code Player.canHarmPlayer}) for the two
     * duelists; other team members still can't hurt each other.
     */
    public static void duelOverridesScoreboardTeam(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpDtA", "PvpDtB", "PvpDtC");
        boolean serverPvp = s.server.isPvpAllowed();
        Scoreboard scoreboard = s.server.getScoreboard();
        PlayerTeam team = scoreboard.addPlayerTeam("pvpfix_test");
        s.now(() -> {
            try {
                s.server.setPvpAllowed(true);
                team.setAllowFriendlyFire(false);
                for (TestPlayer p : s.players) {
                    scoreboard.addPlayerToTeam(p.player.getScoreboardName(), team);
                    s.pvp.setPvp(p.id(), true);
                }
                TestPlayer a = s.p(0), b = s.p(1), c = s.p(2);
                helper.assertTrue(!hurts(melee(a.player), c.player) && !hurts(arrow(a.player), c.player),
                        "expected the team without friendly fire to block damage outside a duel");
                startDuel(s, a, b);
                helper.assertTrue(hurts(melee(a.player), b.player) && hurts(melee(b.player), a.player),
                        "expected the duel to override the team's friendly fire for melee");
                helper.assertTrue(hurts(arrow(a.player), b.player) && hurts(arrow(b.player), a.player),
                        "expected the duel to override the team's friendly fire for arrows");
                helper.assertTrue(!hurts(melee(a.player), c.player) && !hurts(melee(c.player), b.player),
                        "expected the team to still block damage between the others");
            } finally {
                s.server.setPvpAllowed(serverPvp);
                scoreboard.removePlayerTeam(team);
            }
        });
    }

    /**
     * With pvp=false in server.properties, {@code pvpOverridesServerProperty} on lets the switch, the party rule and
     * duels decide alone; off, nobody can hurt anybody, duelists included.
     */
    public static void serverPvpPropertyOverride(GameTestHelper helper) {
        Setup s = new Setup(helper, true, "PvpSpA", "PvpSpB", "PvpSpC");
        boolean serverPvp = s.server.isPvpAllowed();
        s.now(() -> {
            try {
                s.server.setPvpAllowed(false);
                ServerPlayer a = s.p(0).player, b = s.p(1).player, c = s.p(2).player;
                for (TestPlayer p : s.players) s.pvp.setPvp(p.id(), true);
                s.set(TeamClaimsServerConfig.CONFIG.partyMemberDamage, false);
                s.set(TeamClaimsServerConfig.CONFIG.pvpOverridesServerProperty, true);
                helper.assertTrue(hurts(melee(a), c) && hurts(melee(c), a) && hurts(arrow(a), c),
                        "expected players with PvP on to hurt each other despite pvp=false");
                helper.assertTrue(!hurts(melee(a), b), "expected party members to stay protected");
                s.pvp.setPvp(c.getUUID(), false);
                helper.assertTrue(!hurts(melee(a), c) && !hurts(melee(c), a) && !hurts(arrow(a), c),
                        "expected a player with PvP off to stay protected");
                startDuel(s, s.p(0), s.p(1));
                helper.assertTrue(hurts(melee(a), b) && hurts(melee(b), a) && hurts(arrow(b), a),
                        "expected the duel to work despite pvp=false");
                s.pvp.setPvp(c.getUUID(), true);
                s.set(TeamClaimsServerConfig.CONFIG.pvpOverridesServerProperty, false);
                helper.assertTrue(!hurts(melee(a), c) && !hurts(melee(c), a) && !hurts(arrow(a), c),
                        "expected pvp=false to block everybody with the option off");
                helper.assertTrue(!hurts(melee(a), b) && !hurts(melee(b), a) && !hurts(arrow(b), a),
                        "expected pvp=false to block the duel with the option off");
            } finally {
                s.server.setPvpAllowed(serverPvp);
            }
        });
    }
}
