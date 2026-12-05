package xaero.pac.teamclaims.pvp;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import xaero.pac.OpenPartiesAndClaims;
import xaero.pac.common.packet.teamclaims.ClientboundPvpStatePacket;
import xaero.pac.common.packet.teamclaims.ClientboundPvpStatePacket.PlayerRef;
import xaero.pac.common.server.IServerData;
import xaero.pac.common.server.ServerData;
import xaero.pac.common.server.api.OpenPACServerAPI;
import xaero.pac.common.server.parties.party.api.IServerPartyAPI;
import xaero.pac.teamclaims.config.TeamClaimsServerConfig;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * The PvP switch and the party duels of one server (see {@link PvpRules} for who can hurt whom).
 * <ul>
 *     <li>The switch of every player is kept in {@link PvpSavedData}; players without one follow
 *     {@code pvpDefaultEnabled}.</li>
 *     <li>Combat: a player who dealt or took PvP damage cannot switch for {@code pvpToggleCombatCooldownSeconds}.</li>
 *     <li>Duels: one open challenge per challenger (to a member of the same party), expiring after
 *     {@code duelRequestTimeoutSeconds}; at most one running duel per player. Duels end on death, logout, leaving the
 *     party (or its disbanding), cancel and server stop, and are never saved.</li>
 * </ul>
 * The state of a player is sent to their client ({@link ClientboundPvpStatePacket}) on login and whenever it changes.
 * Created and driven by {@link xaero.pac.teamclaims.TeamClaimsCommon}; server-thread confined.
 */
public final class PvpManager {

    public static final String DATA_NAME = "opacteamclaims_pvp";
    static final String KEY = "gui.xaero_pac_team_claims_pvp_";

    /** An open duel challenge of {@code challenger} to {@code target}. */
    record Request(UUID challenger, String challengerName, UUID target, String targetName, long expiresTick) {}

    private final MinecraftServer server;
    private PvpSavedData data = new PvpSavedData();
    /** Server tick of the last PvP damage each player dealt or took. */
    private final Map<UUID, Long> lastCombatTick = new HashMap<>();
    /** The tick the client of each player in combat was last told the cooldown ends, to send it again only when it moved. */
    private final Map<UUID, Long> sentCooldownEnd = new HashMap<>();
    /** Open challenges by challenger. */
    private final Map<UUID, Request> requests = new HashMap<>();
    /** Running duels, in both directions. */
    private final Map<UUID, UUID> duels = new HashMap<>();
    private final Map<UUID, String> duelNames = new HashMap<>();

    public PvpManager(MinecraftServer server) {
        this.server = server;
    }

    public void onServerStarted() {
        ServerLevel overworld = server.overworld();
        if (overworld != null)
            data = overworld.getDataStorage().computeIfAbsent(
                    new SavedData.Factory<>(PvpSavedData::new, PvpSavedData::load, null), DATA_NAME);
    }

    // ==================== State ====================

    public boolean isPvpEnabled(UUID playerId) {
        Boolean saved = data.getPvp(playerId);
        return saved != null ? saved : TeamClaimsServerConfig.CONFIG.pvpDefaultEnabled.get();
    }

    public boolean isToggleAllowed() {
        return TeamClaimsServerConfig.CONFIG.pvpToggleAllowed.get();
    }

    public boolean isReminderDismissed(UUID playerId) {
        return data.isReminderDismissed(playerId);
    }

    @Nullable
    public UUID getDuelOpponent(UUID playerId) {
        return duels.get(playerId);
    }

    public boolean isInDuel(UUID a, UUID b) {
        return b.equals(duels.get(a));
    }

    /** The challenger's open challenge, null when there is none. */
    @Nullable
    Request getOutgoingRequest(UUID challenger) {
        return requests.get(challenger);
    }

    public boolean areInSameParty(UUID a, UUID b) {
        IServerPartyAPI party = OpenPACServerAPI.get(server).getPartyManager().getPartyByMember(a);
        return party != null && party.getMemberInfo(b) != null;
    }

    /** Whole seconds until the player may switch PvP again, 0 when they may now. */
    public int getCooldownSecondsLeft(UUID playerId) {
        long left = cooldownEndTick(playerId) - server.getTickCount();
        return left <= 0 ? 0 : (int) ((left + 19) / 20);
    }

    private long cooldownEndTick(UUID playerId) {
        Long last = lastCombatTick.get(playerId);
        return last == null ? Long.MIN_VALUE : last + TeamClaimsServerConfig.CONFIG.pvpToggleCombatCooldownSeconds.get() * 20L;
    }

    // ==================== Changes ====================

    /** Sets the switch of a player (no checks: the commands check cooldown and {@code pvpToggleAllowed}). */
    public void setPvp(UUID playerId, boolean enabled) {
        data.setPvp(playerId, enabled);
        sendState(playerId);
    }

    public void dismissReminder(UUID playerId) {
        data.dismissReminder(playerId);
    }

    /** PvP damage between the two players was let through: both are in combat from now on. */
    public void recordCombat(UUID attacker, UUID victim) {
        long now = server.getTickCount();
        for (UUID id : new UUID[]{attacker, victim}) {
            lastCombatTick.put(id, now);
            long end = cooldownEndTick(id);
            Long sent = sentCooldownEnd.get(id);
            if (sent == null || end - sent >= 20) {
                sentCooldownEnd.put(id, end);
                sendState(id);
            }
        }
    }

    /** Sets the last combat tick of a player, e.g. to let the cooldown run out at once. */
    public void setLastCombatTick(UUID playerId, long tick) {
        lastCombatTick.put(playerId, tick);
    }

    /**
     * Opens a challenge (the command has checked the rules). Returns false when the challenger already has one.
     */
    public boolean challenge(ServerPlayer challenger, ServerPlayer target) {
        if (requests.containsKey(challenger.getUUID())) return false;
        long expires = server.getTickCount() + TeamClaimsServerConfig.CONFIG.duelRequestTimeoutSeconds.get() * 20L;
        requests.put(challenger.getUUID(), new Request(challenger.getUUID(), challenger.getGameProfile().getName(),
                target.getUUID(), target.getGameProfile().getName(), expires));
        sendState(challenger.getUUID());
        sendState(target.getUUID());
        return true;
    }

    /** Removes the challenge of {@code challenger} to {@code target}, returning it, or null when there is none. */
    @Nullable
    Request takeRequest(UUID challenger, UUID target) {
        Request request = requests.get(challenger);
        if (request == null || !request.target().equals(target)) return null;
        requests.remove(challenger);
        sendState(challenger);
        sendState(target);
        return request;
    }

    /** Starts a duel between the two (the command has checked the rules) and drops both players' open challenges. */
    public void startDuel(ServerPlayer a, ServerPlayer b) {
        duels.put(a.getUUID(), b.getUUID());
        duels.put(b.getUUID(), a.getUUID());
        duelNames.put(a.getUUID(), a.getGameProfile().getName());
        duelNames.put(b.getUUID(), b.getGameProfile().getName());
        for (UUID id : new UUID[]{a.getUUID(), b.getUUID()}) {
            Request own = requests.remove(id);
            if (own != null) sendState(own.target());
        }
        message(a, "duel_started", ChatFormatting.GOLD, b.getGameProfile().getName());
        message(b, "duel_started", ChatFormatting.GOLD, a.getGameProfile().getName());
        sendState(a.getUUID());
        sendState(b.getUUID());
    }

    /** Why a duel ended; the message key is {@code ..._duel_end_<reason>}. */
    public enum EndReason {
        DEATH("death"), LOGOUT("logout"), PARTY("party"), CANCEL("cancel"), SERVER_STOP("server_stop");

        final String key;

        EndReason(String key) {
            this.key = key;
        }
    }

    /**
     * Ends the duel of the player, if any, telling both who is online.
     *
     * @param cause the player who died, logged out, left or cancelled (named in the message)
     */
    public void endDuel(UUID playerId, EndReason reason, UUID cause) {
        UUID other = duels.remove(playerId);
        if (other == null) return;
        duels.remove(other);
        String causeName = Objects.requireNonNullElse(duelNames.get(cause), "?");
        for (UUID id : new UUID[]{playerId, other}) {
            UUID opponent = id.equals(playerId) ? other : playerId;
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player != null)
                message(player, "duel_end_" + reason.key, ChatFormatting.GOLD,
                        Objects.requireNonNullElse(duelNames.get(opponent), "?"), causeName);
            sendState(id);
        }
        duelNames.remove(playerId);
        duelNames.remove(other);
    }

    // ==================== Lifecycle ====================

    public void tick() {
        long now = server.getTickCount();
        // Challenges: expired, or one side no longer in the party of the other
        for (Iterator<Request> it = requests.values().iterator(); it.hasNext(); ) {
            Request request = it.next();
            boolean expired = now >= request.expiresTick();
            if (!expired && areInSameParty(request.challenger(), request.target())) continue;
            it.remove();
            String key = expired ? "duel_request_expired" : "duel_request_dropped";
            ServerPlayer challenger = server.getPlayerList().getPlayer(request.challenger());
            ServerPlayer target = server.getPlayerList().getPlayer(request.target());
            if (challenger != null) message(challenger, key, ChatFormatting.YELLOW, request.targetName());
            if (target != null) message(target, key, ChatFormatting.YELLOW, request.challengerName());
            sendState(request.challenger());
            sendState(request.target());
        }
        // Duels: death, logout (normally handled at once by onPlayerLoggedOut), party
        for (UUID id : new ArrayList<>(duels.keySet())) {
            UUID other = duels.get(id);
            if (other == null) continue;//ended earlier in this loop
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null) endDuel(id, EndReason.LOGOUT, id);
            else if (player.isDeadOrDying()) endDuel(id, EndReason.DEATH, id);
            else if (!areInSameParty(id, other)) endDuel(id, EndReason.PARTY, id);
        }
        // Combat cooldowns that ran out
        for (Iterator<Map.Entry<UUID, Long>> it = sentCooldownEnd.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<UUID, Long> entry = it.next();
            if (now < cooldownEndTick(entry.getKey())) continue;
            it.remove();
            lastCombatTick.remove(entry.getKey());
            sendState(entry.getKey());
        }
    }

    public void onPlayerLogin(ServerPlayer player) {
        sendState(player.getUUID());
        if (!isToggleAllowed() || data.isReminderDismissed(player.getUUID())) return;
        boolean on = isPvpEnabled(player.getUUID());
        MutableComponent line = localize(player, on ? "reminder_on" : "reminder_off").withStyle(ChatFormatting.GRAY);
        line.append(" ").append(button(player, on ? "button_turn_off" : "button_turn_on", on ? "/pvp off" : "/pvp on",
                on ? ChatFormatting.RED : ChatFormatting.GREEN));
        line.append(" ").append(button(player, "button_dismiss", "/pvp dismiss", ChatFormatting.GRAY));
        player.sendSystemMessage(line);
    }

    public void onPlayerLoggedOut(ServerPlayer player) {
        UUID id = player.getUUID();
        endDuel(id, EndReason.LOGOUT, id);
        Request own = requests.remove(id);
        if (own != null) {
            ServerPlayer target = server.getPlayerList().getPlayer(own.target());
            if (target != null) message(target, "duel_request_dropped", ChatFormatting.YELLOW, own.challengerName());
            sendState(own.target());
        }
        for (Iterator<Request> it = requests.values().iterator(); it.hasNext(); ) {
            Request request = it.next();
            if (!request.target().equals(id)) continue;
            it.remove();
            ServerPlayer challenger = server.getPlayerList().getPlayer(request.challenger());
            if (challenger != null) message(challenger, "duel_request_dropped", ChatFormatting.YELLOW, request.targetName());
            sendState(request.challenger());
        }
        lastCombatTick.remove(id);
        sentCooldownEnd.remove(id);
    }

    public void onServerStopping() {
        for (UUID id : new ArrayList<>(duels.keySet()))
            endDuel(id, EndReason.SERVER_STOP, id);
        requests.clear();
    }

    // ==================== Client sync and messages ====================

    /** The state packet of the player as it is now. */
    public ClientboundPvpStatePacket stateOf(UUID playerId) {
        List<PlayerRef> incoming = new ArrayList<>();
        for (Request request : requests.values())
            if (request.target().equals(playerId)) incoming.add(new PlayerRef(request.challenger(), request.challengerName()));
        Request own = requests.get(playerId);
        UUID opponent = duels.get(playerId);
        return new ClientboundPvpStatePacket(isPvpEnabled(playerId), isToggleAllowed(), getCooldownSecondsLeft(playerId),
                incoming, own == null ? null : new PlayerRef(own.target(), own.targetName()),
                opponent == null ? null : new PlayerRef(opponent, Objects.requireNonNullElse(duelNames.get(opponent), "?")));
    }

    /** Sends the state to the player if they are online. */
    public void sendState(UUID playerId) {
        ServerPlayer player = server.getPlayerList().getPlayer(playerId);
        if (player != null)
            OpenPartiesAndClaims.INSTANCE.getPacketHandler().sendToPlayer(player, stateOf(playerId));
    }

    MutableComponent localize(@Nullable ServerPlayer player, String key, Object... args) {
        IServerData<?, ?> serverData = ServerData.from(server);
        return serverData == null ? Component.translatable(KEY + key, args)
                : serverData.getAdaptiveLocalizer().getFor(player, KEY + key, args);
    }

    void message(ServerPlayer player, String key, ChatFormatting color, Object... args) {
        player.sendSystemMessage(localize(player, key, args).withStyle(color));
    }

    /** A clickable {@code [text]} that runs {@code command}. */
    MutableComponent button(ServerPlayer player, String key, String command, ChatFormatting color) {
        return localize(player, key).withStyle(style -> style.withColor(color)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(command))));
    }

}
