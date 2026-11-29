package xaero.pac.teamclaims.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.gametest.framework.GameTestHelper;
import xaero.pac.client.gui.hub.map.ClaimOverlay;
import xaero.pac.common.claims.util.ClaimColors;
import xaero.pac.common.packet.claims.ClientboundSubClaimPropertiesPacket;
import xaero.pac.common.packet.claims.ClientboundSubClaimPropertiesPacket.SubClaimProperties;
import xaero.pac.common.packet.config.ClientboundPlayerConfigConfigurableOptionsPacket;
import xaero.pac.common.packet.config.ClientboundPlayerConfigOptionValuePacket;
import xaero.pac.common.packet.config.PlayerConfigOptionValuePacket;
import xaero.pac.common.packet.config.ServerboundPlayerConfigOptionValuePacket;
import xaero.pac.common.server.ServerData;
import xaero.pac.common.server.claims.sync.ClaimsManagerSynchronizer;
import xaero.pac.common.server.config.ServerConfig;
import xaero.pac.common.server.config.ServerConfigUpdater;
import xaero.pac.common.server.info.ServerInfo;
import xaero.pac.common.server.lazypacket.LazyPacket;
import xaero.pac.common.server.parties.party.api.IServerPartyAPI;
import xaero.pac.common.server.player.config.IPlayerConfig;
import xaero.pac.common.server.player.config.PlayerConfigOptionSpec;
import xaero.pac.common.server.player.config.api.v2.IPlayerConfigAPI;
import xaero.pac.common.server.player.config.api.v2.IPlayerConfigAPI.SetResult;
import xaero.pac.common.server.player.config.api.v2.PlayerConfigOptions;
import xaero.pac.common.server.player.config.io.serialization.updater.add.ClaimsOpacityConfigurableAdder;
import xaero.pac.teamclaims.TeamClaimsCommon;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static xaero.pac.teamclaims.gametest.TeamClaimsLogicTestCases.*;

/**
 * Dev/test-only, loader-neutral test bodies for the claim colour picker and the claims opacity option (1.6.0):
 * colour conversion, the picker's hex text, old values, the automatic colour, invalid input and the compatibility of
 * the packets with old clients and old servers. Same conventions as {@link TeamClaimsLogicTestCases}; every test is
 * registered with the loader's empty structure template and the default timeout.
 */
public final class TeamClaimsColorTestCases {

    private TeamClaimsColorTestCases() {}

    // ==================== Tests ====================

    /** RGB and HSL convert both ways, and every 8-bit colour of a sample comes back unchanged. */
    public static void rgbAndHslConvertBothWays(GameTestHelper helper) {
        assertHsl(helper, 0xFF0000, 0, 1, 0.5f);
        assertHsl(helper, 0x00FF00, 120, 1, 0.5f);
        assertHsl(helper, 0x0000FF, 240, 1, 0.5f);
        assertHsl(helper, 0xFFFFFF, 0, 0, 1);
        assertHsl(helper, 0x000000, 0, 0, 0);
        assertHsl(helper, 0x808080, 0, 0, 128 / 255f);
        helper.assertTrue(ClaimColors.hslToRgb(300, 1, 0.5f) == 0xFF00FF, "expected HSL 300/1/0.5 to be FF00FF");
        helper.assertTrue(ClaimColors.hslToRgb(360, 1, 0.5f) == 0xFF0000, "expected hue 360 to wrap to red");
        for (int rgb = 0; rgb <= 0xFFFFFF; rgb += 0x010307) {
            float[] hsl = ClaimColors.rgbToHsl(rgb);
            int back = ClaimColors.hslToRgb(hsl[0], hsl[1], hsl[2]);
            helper.assertTrue(back == rgb, "expected " + hex(rgb) + " to come back from HSL unchanged, got " + hex(back));
        }
        helper.succeed();
    }

    /** The picker's hex field: RRGGBB keeps the opacity, AARRGGBB sets it, everything else is invalid. */
    public static void pickerHexWithAndWithoutAlpha(GameTestHelper helper) {
        int[] rgbOnly = ClaimColors.parsePickerHex("FF0390");
        helper.assertTrue(rgbOnly != null && rgbOnly[0] == 0xFF0390 && rgbOnly[1] == -1, "expected FF0390 to be RGB without opacity");
        int[] shortHex = ClaimColors.parsePickerHex("f");
        helper.assertTrue(shortHex != null && shortHex[0] == 0x00000F && shortHex[1] == -1, "expected F to be 00000F, like the config field reads it");
        int[] half = ClaimColors.parsePickerHex("80FF0390");
        helper.assertTrue(half != null && half[0] == 0xFF0390 && half[1] == 50, "expected 80FF0390 to be FF0390 at 50 %");
        int[] none = ClaimColors.parsePickerHex("00FF0390");
        helper.assertTrue(none != null && none[0] == 0xFF0390 && none[1] == 0, "expected 00FF0390 to be FF0390 at 0 %");
        int[] full = ClaimColors.parsePickerHex("FFFF0390");
        helper.assertTrue(full != null && full[0] == 0xFF0390 && full[1] == 100, "expected FFFF0390 to be FF0390 at 100 %");
        for (String invalid : new String[]{"", "12345G", "1234567", "123456789", "#FF0390", " FF0390", null})
            helper.assertTrue(ClaimColors.parsePickerHex(invalid) == null, "expected '" + invalid + "' to be invalid");
        helper.assertTrue(ClaimColors.toPickerHex(0xFF0390, 100).equals("FF0390"), "expected 100 % to print as RRGGBB");
        helper.assertTrue(ClaimColors.toPickerHex(0xFF0390, 50).equals("80FF0390"), "expected 50 % to print as 80FF0390, got " + ClaimColors.toPickerHex(0xFF0390, 50));
        helper.assertTrue(ClaimColors.toPickerHex(0x0390, 0).equals("00000390"), "expected 0 % to print as 00000390");
        for (int opacity = 0; opacity <= 100; opacity++) {
            int[] parsed = ClaimColors.parsePickerHex(ClaimColors.toPickerHex(0x123456, opacity));
            int expected = opacity == 100 ? -1 : opacity;
            helper.assertTrue(parsed != null && parsed[0] == 0x123456 && parsed[1] == expected,
                    "expected " + opacity + " % to survive the hex text");
        }
        helper.succeed();
    }

    /** Opaque black would be 0, the automatic colour, so the picker stores 010101; other colours are stored as they are. */
    public static void pickedBlackIsNotTheAutomaticColour(GameTestHelper helper) {
        helper.assertTrue(ClaimColors.colorToStore(0x000000) == 0x010101, "expected black to be stored as 010101");
        helper.assertTrue(ClaimColors.colorToStore(0xFF0390) == 0xFF0390, "expected FF0390 to be stored as it is");
        helper.assertTrue(ClaimColors.colorToStore(0xFF000000) == 0x010101, "expected the top byte to be dropped");
        helper.assertTrue(PlayerConfigOptions.CLAIMS_COLOR.getDefaultValue() == 0, "expected 0 to stay the automatic colour");
        helper.succeed();
    }

    /**
     * The opacity option: 100 % by default, 0 - 100 valid, missing values are 100 %, and the claims colour option
     * still reads 8-digit hex values as they are (FFRRGGBB and 80RRGGBB are colours, not opacity).
     */
    public static void opacityOptionAndOldColourValues(GameTestHelper helper) {
        helper.assertTrue(PlayerConfigOptions.CLAIMS_OPACITY.getId().equals("playerConfig.claims.opacity"), "expected the id playerConfig.claims.opacity");
        helper.assertTrue(PlayerConfigOptions.CLAIMS_OPACITY.getDefaultValue() == 100, "expected the default opacity to be 100");
        helper.assertTrue(ClaimColors.effectiveOpacity(null) == 100, "expected a missing opacity to be 100 %");
        helper.assertTrue(ClaimColors.effectiveOpacity(250) == 100 && ClaimColors.effectiveOpacity(-3) == 0, "expected received opacity to be clamped");
        var parser = spec(PlayerConfigOptions.CLAIMS_COLOR).getValueType().getStringParser();
        helper.assertTrue(parser.apply("FFFF0000") == 0xFFFF0000, "expected FFFF0000 to stay the colour int FFFF0000");
        helper.assertTrue(parser.apply("80FF0000") == 0x80FF0000, "expected 80FF0000 to stay the colour int 80FF0000");
        helper.assertTrue(ClaimColors.scaleOpacity(80, 100) == 80 && ClaimColors.scaleOpacity(80, 50) == 40
                && ClaimColors.scaleOpacity(80, 0) == 0 && ClaimColors.scaleOpacity(37, 100) == 37, "expected the map opacity times the claim opacity");
        helper.succeed();
    }

    /**
     * New server to new client: the colour int goes out unchanged and the opacity goes in the extra key "o".
     * New server to old client: the entry an old client reads ("p", "i", "n", "c") is the same as before.
     * Old server to new client: an entry without "o" is 100 %.
     */
    public static void subClaimPropertiesPacketCompatibility(GameTestHelper helper) {
        java.util.UUID id = java.util.UUID.randomUUID();
        for (int color : new int[]{0xFF0390, 0xFFFF0000, 0x80FF0000, 0}) {
            CompoundTag withOpacity = ClientboundSubClaimPropertiesPacket.writeEntry(new SubClaimProperties(id, 3, "Base", color, 40));
            CompoundTag oldFormat = ClientboundSubClaimPropertiesPacket.writeEntry(new SubClaimProperties(id, 3, "Base", color, null));
            helper.assertTrue(withOpacity.getInt("c") == color, "expected the colour int " + hex(color) + " to be sent unchanged");
            helper.assertTrue(withOpacity.getInt("o") == 40, "expected the opacity in the key o");
            CompoundTag withoutO = withOpacity.copy();
            withoutO.remove("o");
            helper.assertTrue(withoutO.equals(oldFormat), "expected the entry without o to be the 1.5.0 entry, got " + withOpacity);
            SubClaimProperties decoded = ClientboundSubClaimPropertiesPacket.readEntry(withOpacity);
            helper.assertTrue(decoded.getClaimsColor() == color && decoded.getClaimsOpacity() == 40, "expected colour and opacity to round-trip");
            SubClaimProperties fromOldServer = ClientboundSubClaimPropertiesPacket.readEntry(oldFormat);
            helper.assertTrue(fromOldServer.getClaimsColor() == color && fromOldServer.getClaimsOpacity() == null
                    && ClaimColors.effectiveOpacity(fromOldServer.getClaimsOpacity()) == 100, "expected an old server's entry to be 100 %");
        }
        CompoundTag bad = ClientboundSubClaimPropertiesPacket.writeEntry(new SubClaimProperties(id, 0, null, 0x123456, 100));
        bad.putInt("o", 9999);
        helper.assertTrue(ClientboundSubClaimPropertiesPacket.readEntry(bad).getClaimsOpacity() == 100, "expected an out-of-range opacity to be clamped");
        helper.succeed();
    }

    /**
     * The configurable-options packet tells a new client that the server has the opacity option ("co"); a 1.5.0
     * server's packet has no such key, so the new client hides the slider. The lists an old client reads are unchanged.
     */
    public static void configurableOptionsPacketCarriesOpacitySupport(GameTestHelper helper) {
        ClientboundPlayerConfigConfigurableOptionsPacket.Codec codec = new ClientboundPlayerConfigConfigurableOptionsPacket.Codec();
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        codec.accept(new ClientboundPlayerConfigConfigurableOptionsPacket(List.of("claims.color", "claims.opacity"), List.of("claims.bonusChunkClaims"), true), buf);
        ClientboundPlayerConfigConfigurableOptionsPacket decoded = codec.apply(buf);
        helper.assertTrue(decoded != null && decoded.supportsClaimsOpacity(), "expected the new server's packet to say it has the opacity option");
        FriendlyByteBuf oldBuf = new FriendlyByteBuf(Unpooled.buffer());
        codec.accept(new ClientboundPlayerConfigConfigurableOptionsPacket(List.of("claims.color"), List.of(), false), oldBuf);
        CompoundTag oldTag = (CompoundTag) new FriendlyByteBuf(oldBuf.copy()).readNbt(net.minecraft.nbt.NbtAccounter.unlimitedHeap());
        helper.assertTrue(oldTag != null && oldTag.getAllKeys().equals(Set.of("p", "o")), "expected a packet without opacity to be the 1.5.0 packet, got " + oldTag);
        ClientboundPlayerConfigConfigurableOptionsPacket fromOldServer = codec.apply(oldBuf);
        helper.assertTrue(fromOldServer != null && !fromOldServer.supportsClaimsOpacity(), "expected an old server's packet to mean no opacity option");
        helper.succeed();
    }

    /** An existing server config: the opacity becomes configurable exactly where the colour is, without duplicates. */
    public static void opacityFollowsTheColourPermission(GameTestHelper helper) {
        ClaimsOpacityConfigurableAdder adder = new ClaimsOpacityConfigurableAdder();
        List<String> players = new ArrayList<>(List.of("claims.name", "claims.color"));
        helper.assertTrue(adder.transformConfigurableList(players) && players.contains("claims.opacity"), "expected claims.opacity next to claims.color");
        helper.assertTrue(!adder.transformConfigurableList(players) && players.stream().filter("claims.opacity"::equals).count() == 1, "expected no duplicate");
        List<String> fullIds = new ArrayList<>(List.of("playerConfig.claims.color"));
        helper.assertTrue(adder.transformOpConfigurableList(fullIds) && fullIds.contains("claims.opacity"), "expected the full colour id to count too");
        List<String> without = new ArrayList<>(List.of("claims.name"));
        helper.assertTrue(!adder.transformConfigurableList(without) && without.equals(List.of("claims.name")), "expected no opacity where the colour is not configurable");
        helper.succeed();
    }

    /**
     * Server side, all on a 1.6.0 server: a saved FFRRGGBB and 80RRGGBB colour (also what an old client enters) keep
     * their int and draw at 100 % until an opacity is set; the opacity is sent next to the colour; a sub-config
     * without its own opacity sends none (it uses the main one).
     */
    public static void serverSendsOpacityNextToTheColour(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        GameProfile player = profile("Color_Player");
        IPlayerConfig config = ServerData.from(server).getPlayerConfigManager().getLoadedConfig(player.getId());
        ClaimsManagerSynchronizer sync = (ClaimsManagerSynchronizer) ServerData.from(server).getServerClaimsManager().getClaimsManagerSynchronizer();
        for (int saved : new int[]{0xFFFF0000, 0x80FF0000}) {
            helper.assertTrue(config.tryToSet(PlayerConfigOptions.CLAIMS_COLOR, saved) == SetResult.SUCCESS, "expected the colour " + hex(saved) + " to be accepted");
            SubClaimProperties props = sync.getSubClaimPropertiesForSync(config, false);
            helper.assertTrue(props.getClaimsColor() == saved, "expected the colour int " + hex(saved) + " to be sent unchanged, got " + hex(props.getClaimsColor()));
            helper.assertTrue(ClaimColors.effectiveOpacity(props.getClaimsOpacity()) == 100, "expected " + hex(saved) + " to draw at 100 %");
        }
        helper.assertTrue(config.tryToSet(PlayerConfigOptions.CLAIMS_OPACITY, 40) == SetResult.SUCCESS, "expected the opacity 40 to be accepted");
        helper.assertTrue(config.tryToSet(PlayerConfigOptions.CLAIMS_OPACITY, 101) != SetResult.SUCCESS, "expected the opacity 101 to be refused");
        helper.assertTrue(config.tryToSet(PlayerConfigOptions.CLAIMS_OPACITY, -1) != SetResult.SUCCESS, "expected the opacity -1 to be refused");
        SubClaimProperties props = sync.getSubClaimPropertiesForSync(config, false);
        helper.assertTrue(props.getClaimsOpacity() == 40 && props.getClaimsColor() == 0x80FF0000, "expected 40 % next to the unchanged colour");
        config.tryToSet(PlayerConfigOptions.CLAIMS_COLOR, 0);
        props = sync.getSubClaimPropertiesForSync(config, false);
        helper.assertTrue(props.getClaimsOpacity() == 40, "expected the opacity to apply to the automatic colour too");
        IPlayerConfig sub = config.createSubConfig("colortest");
        helper.assertTrue(sub != null, "expected a sub-config");
        SubClaimProperties subProps = sync.getSubClaimPropertiesForSync(sub, false);
        helper.assertTrue(subProps.getClaimsOpacity() == null, "expected a sub-config without its own opacity to send none");
        helper.assertTrue(sub.tryToSet(PlayerConfigOptions.CLAIMS_OPACITY, 0) == SetResult.SUCCESS, "expected the sub-config opacity 0 to be accepted");
        helper.assertTrue(sync.getSubClaimPropertiesForSync(sub, false).getClaimsOpacity() == 0, "expected the sub-config's own opacity");
        config.removeSubConfig("colortest");
        config.tryToSet(PlayerConfigOptions.CLAIMS_OPACITY, 100);
        helper.succeed();
    }

    /** The opacity of a team sub-config is shared with every member and kept in the team file, like the colour. */
    public static void teamOpacityIsSharedAndPersisted(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        GameProfile ownerProfile = profile("Color_Owner");
        GameProfile memberProfile = profile("Color_Member");
        IServerPartyAPI party = null;
        try {
            party = createPartyWithTeam(server, ownerProfile, List.of(memberProfile));
            var teamConfig = TeamClaimsCommon.getTeamConfigManager().getTeamConfig(party.getId());
            String subId = teamConfig.getSubConfigId();
            IPlayerConfigAPI ownerSub = configManager(server).getLoadedConfig(ownerProfile.getId()).getSubConfig(subId);
            IPlayerConfigAPI memberSub = configManager(server).getLoadedConfig(memberProfile.getId()).getSubConfig(subId);
            helper.assertTrue(memberSub.tryToSet(PlayerConfigOptions.CLAIMS_OPACITY, 30) == SetResult.ILLEGAL_OPTION,
                    "expected a regular member not to change the team opacity");
            helper.assertTrue(ownerSub.tryToSet(PlayerConfigOptions.CLAIMS_OPACITY, 30) == SetResult.SUCCESS, "expected the owner to set the team opacity");
            helper.assertTrue(Integer.valueOf(30).equals(memberSub.getRaw(PlayerConfigOptions.CLAIMS_OPACITY)), "expected the member's team sub-config to get 30");
            helper.assertTrue(Integer.valueOf(30).equals(teamConfig.getOptions().get(PlayerConfigOptions.CLAIMS_OPACITY.getId())), "expected the team file to keep 30");
            helper.succeed();
        } finally {
            if (party != null)
                disbandPartyQuiet(server, party.getId());
        }
    }

    /**
     * All four combinations of an old (1.5.0) and a new (1.6.0) client and server, on the encoded bytes of the two
     * packets that changed. The 1.5.0 side is the 1.5.0 encoder and decoder (copied below from 9e76e6a2).
     */
    public static void oldAndNewClientsAndServersOnTheWire(GameTestHelper helper) {
        java.util.UUID id = java.util.UUID.randomUUID();
        List<Raw> raw = new ArrayList<>();
        Integer[] colors = {0xFF0390, 0xFFFF0000, 0x80FF0000, 0, null};
        for (int i = 0; i < colors.length; i++)
            raw.add(new Raw(id, i - 1, i == 4 ? null : "Base" + i, colors[i], i == 1 ? null : 40));
        List<SubClaimProperties> withOpacity = raw.stream().map(r -> new SubClaimProperties(r.p(), r.i(), r.n(), r.c(), r.o())).toList();
        List<SubClaimProperties> withoutOpacity = raw.stream().map(r -> new SubClaimProperties(r.p(), r.i(), r.n(), r.c(), null)).toList();
        // a decoder reads a missing name as "", in 1.5.0 as well
        List<SubClaimProperties> receivedWithOpacity = raw.stream().map(r -> new SubClaimProperties(r.p(), r.i(), r.n() == null ? "" : r.n(), r.c(), r.o())).toList();
        List<SubClaimProperties> receivedWithoutOpacity = raw.stream().map(r -> new SubClaimProperties(r.p(), r.i(), r.n() == null ? "" : r.n(), r.c(), null)).toList();
        byte[] newServer = encodeNew(withOpacity);
        byte[] newServerNoOpacity = encodeNew(withoutOpacity);
        byte[] oldServer = encode150(raw);
        List<String> expected150 = raw.stream().map(r -> r.p() + "/" + r.i() + "/" + (r.n() == null ? "" : r.n()) + "/" + r.c()).toList();
        // old server -> old client: the baseline
        helper.assertTrue(expected150.equals(decode150(oldServer)), "expected the 1.5.0 round trip to keep every entry");
        // new server -> old client: the 1.5.0 decoder reads every colour and name unchanged and ignores "o"
        helper.assertTrue(expected150.equals(decode150(newServer)), "expected an old client to read the new packet's colours unchanged, got " + decode150(newServer));
        helper.assertTrue(java.util.Arrays.equals(newServerNoOpacity, oldServer), "expected the new packet without opacity to be byte for byte the 1.5.0 packet");
        // old server -> new client: no opacity, which is 100 %
        List<SubClaimProperties> fromOld = decodeNew(oldServer);
        helper.assertTrue(fromOld != null && fromOld.size() == colors.length, "expected a new client to decode the 1.5.0 packet");
        for (int i = 0; i < colors.length; i++) {
            helper.assertTrue(fromOld.get(i).toString().equals(receivedWithoutOpacity.get(i).toString()), "expected " + receivedWithoutOpacity.get(i) + ", got " + fromOld.get(i));
            helper.assertTrue(ClaimColors.effectiveOpacity(fromOld.get(i).getClaimsOpacity()) == 100, "expected an old server's entry to draw at 100 %");
        }
        // new server -> new client: colour and opacity both arrive
        List<SubClaimProperties> fromNew = decodeNew(newServer);
        for (int i = 0; i < colors.length; i++)
            helper.assertTrue(fromNew.get(i).toString().equals(receivedWithOpacity.get(i).toString()), "expected " + receivedWithOpacity.get(i) + ", got " + fromNew.get(i));

        // the configurable options packet, which tells the client whether the server has the opacity option
        ClientboundPlayerConfigConfigurableOptionsPacket.Codec codec = new ClientboundPlayerConfigConfigurableOptionsPacket.Codec();
        List<String> players = List.of("claims.color", "claims.opacity");
        List<String> ops = List.of("claims.bonusChunkClaims");
        FriendlyByteBuf newBuf = new FriendlyByteBuf(Unpooled.buffer());
        codec.accept(new ClientboundPlayerConfigConfigurableOptionsPacket(players, ops, true), newBuf);
        FriendlyByteBuf oldBuf = new FriendlyByteBuf(Unpooled.buffer());
        encodeConfigurable150(List.of("claims.color"), ops, oldBuf);
        helper.assertTrue(decodeConfigurable150(new FriendlyByteBuf(oldBuf.copy())).equals(List.of(List.of("claims.color"), ops)), "expected the 1.5.0 round trip to keep both lists");
        helper.assertTrue(decodeConfigurable150(new FriendlyByteBuf(newBuf.copy())).equals(List.of(players, ops)), "expected an old client to read the new server's lists unchanged");
        ClientboundPlayerConfigConfigurableOptionsPacket oldToNew = codec.apply(new FriendlyByteBuf(oldBuf.copy()));
        helper.assertTrue(oldToNew != null && !oldToNew.supportsClaimsOpacity(), "expected a new client to see no opacity option on an old server");
        ClientboundPlayerConfigConfigurableOptionsPacket newToNew = codec.apply(new FriendlyByteBuf(newBuf.copy()));
        helper.assertTrue(newToNew != null && newToNew.supportsClaimsOpacity(), "expected a new client to see the opacity option on a new server");

        // the option values a new server sends: the 1.5.0 client handler looks each id up and skips unknown ones
        ClientboundPlayerConfigOptionValuePacket.Codec valueCodec = new ClientboundPlayerConfigOptionValuePacket.Codec();
        FriendlyByteBuf valueBuf = new FriendlyByteBuf(Unpooled.buffer());
        valueCodec.accept(new ClientboundPlayerConfigOptionValuePacket(xaero.pac.common.server.player.config.api.PlayerConfigType.PLAYER, null, id, List.of(
                PlayerConfigOptionValuePacket.Entry.of(spec(PlayerConfigOptions.CLAIMS_COLOR), 0x80FF0000),
                PlayerConfigOptionValuePacket.Entry.of(spec(PlayerConfigOptions.CLAIMS_OPACITY), 40))), valueBuf);
        ClientboundPlayerConfigOptionValuePacket values = valueCodec.apply(valueBuf);
        helper.assertTrue(values != null && values.getSize() == 2, "expected both option values to decode");
        List<String> knownTo150 = new ArrayList<>();
        values.entryStream().forEach(entry -> {
            if (PlayerConfigOptions.OPTIONS.containsKey(entry.getId()) && !entry.getId().equals(PlayerConfigOptions.CLAIMS_OPACITY.getId())) {
                knownTo150.add(entry.getId());
                helper.assertTrue(spec(PlayerConfigOptions.CLAIMS_COLOR).getValueType().getSyncDecoder().apply(entry.getValueTag()) == 0x80FF0000,
                        "expected the colour value to arrive unchanged");
            }
        });
        helper.assertTrue(knownTo150.equals(List.of(PlayerConfigOptions.CLAIMS_COLOR.getId())), "expected an old client to apply only the colour, got " + knownTo150);
        helper.succeed();
    }

    /**
     * An old client enters an 8-digit colour in its text field: the colour int is stored as it is, through the real
     * option value packet, and the opacity stays what it was (100 % when never set).
     */
    public static void eightDigitColourFromAnOldClient(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        GameProfile player = profile("Color_OldClient");
        IPlayerConfig config = ServerData.from(server).getPlayerConfigManager().getLoadedConfig(player.getId());
        ClaimsManagerSynchronizer sync = (ClaimsManagerSynchronizer) ServerData.from(server).getServerClaimsManager().getClaimsManagerSynchronizer();
        ServerboundPlayerConfigOptionValuePacket.Codec codec = new ServerboundPlayerConfigOptionValuePacket.Codec();
        int[] opacityBefore = {100, 70};
        String[] typed = {"FFFF0000", "80FF0000"};
        for (int i = 0; i < typed.length; i++) {
            if (i > 0)
                helper.assertTrue(config.tryToSet(PlayerConfigOptions.CLAIMS_OPACITY, opacityBefore[i]) == SetResult.SUCCESS, "expected the opacity to be set");
            Integer parsed = spec(PlayerConfigOptions.CLAIMS_COLOR).getValueType().getStringParser().apply(typed[i]);
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            codec.accept(new ServerboundPlayerConfigOptionValuePacket(xaero.pac.common.server.player.config.api.PlayerConfigType.PLAYER, null, null,
                    List.of(PlayerConfigOptionValuePacket.Entry.of(spec(PlayerConfigOptions.CLAIMS_COLOR), parsed))), buf);
            ServerboundPlayerConfigOptionValuePacket received = codec.apply(buf);
            helper.assertTrue(received != null, "expected the option value packet to decode");
            PlayerConfigOptionValuePacket.Entry entry = received.entryStream().findFirst().orElseThrow();
            Integer value = spec(PlayerConfigOptions.CLAIMS_COLOR).getValueType().getSyncDecoder().apply(entry.getValueTag());
            helper.assertTrue(config.tryToSet(PlayerConfigOptions.CLAIMS_COLOR, value) == SetResult.SUCCESS, "expected " + typed[i] + " to be accepted");
            int expectedColor = (int) Long.parseLong(typed[i], 16);
            helper.assertTrue(Integer.valueOf(expectedColor).equals(config.getRaw(PlayerConfigOptions.CLAIMS_COLOR)), "expected " + typed[i] + " to be stored as it is");
            SubClaimProperties props = sync.getSubClaimPropertiesForSync(config, false);
            helper.assertTrue(props.getClaimsColor() == expectedColor && props.getClaimsOpacity() == opacityBefore[i],
                    "expected " + typed[i] + " to leave the opacity at " + opacityBefore[i] + ", got " + props);
        }
        config.tryToSet(PlayerConfigOptions.CLAIMS_COLOR, 0);
        config.tryToSet(PlayerConfigOptions.CLAIMS_OPACITY, 100);
        helper.succeed();
    }

    /**
     * Saved FFRRGGBB and 80RRGGBB colours are drawn as in 1.5.0 when the opacity is 100 % or missing: the hub map
     * uses the RGB part, the fill and border alpha are unchanged, and a map's own opacity is not scaled.
     */
    public static void savedColoursAreDrawnAsBefore(GameTestHelper helper) {
        for (int saved : new int[]{0xFFFF0390, 0x80FF0390, 0xFF0390}) {
            int rgb = saved & 0xFFFFFF;
            helper.assertTrue(rgb == 0xFF0390, "expected the hub map to use FF0390 for " + hex(saved));
            for (Integer opacity : new Integer[]{null, 100}) {
                int effective = ClaimColors.effectiveOpacity(opacity);
                for (int alpha : new int[]{ClaimOverlay.CLAIM_ALPHA, 255})
                    helper.assertTrue(ClaimOverlay.withOpacity(alpha << 24, effective) >>> 24 == alpha, "expected the fill alpha " + alpha + " to stay");
                int border = ClaimOverlay.borderColor(rgb);
                helper.assertTrue(ClaimOverlay.withOpacity(border, effective) == border, "expected the border of " + hex(saved) + " to stay " + hex(border));
                for (int mapOpacity = 0; mapOpacity <= 100; mapOpacity++)
                    helper.assertTrue(ClaimColors.scaleOpacity(mapOpacity, effective) == mapOpacity, "expected a map opacity of " + mapOpacity + " to stay");
            }
        }
        helper.assertTrue(ClaimOverlay.withOpacity(ClaimOverlay.borderColor(0xFF0390), 0) >>> 24 == 0, "expected 0 % to hide the border");
        helper.assertTrue(ClaimOverlay.withOpacity(ClaimOverlay.CLAIM_ALPHA << 24, 0) >>> 24 == 0, "expected 0 % to hide the fill");
        helper.succeed();
    }

    /**
     * An existing 1.5.0 server config (player config target version 16) gets claims.opacity exactly once in each list
     * that has claims.color, and a second load changes nothing. Runs the real updater on the live config, then
     * restores both lists.
     */
    public static void existingServerConfigGetsOpacityOnce(GameTestHelper helper) {
        List<String> savedPlayers = new ArrayList<>(ServerConfig.CONFIG.playerConfigurablePlayerConfigOptions.get());
        List<String> savedOps = new ArrayList<>(ServerConfig.CONFIG.opConfigurablePlayerConfigOptions.get());
        try {
            ServerConfigUpdater updater = new ServerConfigUpdater();
            helper.assertTrue(updater.getTargetPlayerConfigVersion() == 17, "expected 17 player config transformers, got " + updater.getTargetPlayerConfigVersion());
            ServerConfig.CONFIG.playerConfigurablePlayerConfigOptions.set(new ArrayList<>(List.of("claims.name", "claims.color", "parties.name")));
            ServerConfig.CONFIG.opConfigurablePlayerConfigOptions.set(new ArrayList<>(List.of("claims.bonusChunkClaims")));
            ServerInfo info = new ServerInfo(0, ServerInfo.CURRENT_VERSION, 16);
            updater.update(info);
            helper.assertTrue(ServerConfig.CONFIG.playerConfigurablePlayerConfigOptions.get().equals(List.of("claims.name", "claims.color", "parties.name", "claims.opacity")),
                    "expected claims.opacity once in the player list, got " + ServerConfig.CONFIG.playerConfigurablePlayerConfigOptions.get());
            helper.assertTrue(ServerConfig.CONFIG.opConfigurablePlayerConfigOptions.get().equals(List.of("claims.bonusChunkClaims")), "expected the op list without claims.color to stay");
            helper.assertTrue(info.getTargetPlayerConfigVersion() == 17, "expected the target version 17 after the update");
            List<String> afterFirst = new ArrayList<>(ServerConfig.CONFIG.playerConfigurablePlayerConfigOptions.get());
            updater.update(info);
            updater.update(new ServerInfo(0, ServerInfo.CURRENT_VERSION, 16));//even a repeated transformer adds no second entry
            helper.assertTrue(ServerConfig.CONFIG.playerConfigurablePlayerConfigOptions.get().equals(afterFirst), "expected a second load to change nothing");

            ServerConfig.CONFIG.playerConfigurablePlayerConfigOptions.set(new ArrayList<>(List.of("claims.name")));
            ServerConfig.CONFIG.opConfigurablePlayerConfigOptions.set(new ArrayList<>(List.of("playerConfig.claims.color")));
            updater.update(new ServerInfo(0, ServerInfo.CURRENT_VERSION, 16));
            helper.assertTrue(ServerConfig.CONFIG.playerConfigurablePlayerConfigOptions.get().equals(List.of("claims.name")), "expected the player list without claims.color to stay");
            helper.assertTrue(ServerConfig.CONFIG.opConfigurablePlayerConfigOptions.get().equals(List.of("playerConfig.claims.color", "claims.opacity")),
                    "expected claims.opacity once in the op list, got " + ServerConfig.CONFIG.opConfigurablePlayerConfigOptions.get());
            helper.succeed();
        } finally {
            ServerConfig.CONFIG.playerConfigurablePlayerConfigOptions.set(savedPlayers);
            ServerConfig.CONFIG.opConfigurablePlayerConfigOptions.set(savedOps);
        }
    }

    // ==================== Helpers ====================

    @SuppressWarnings("unchecked")
    private static <T> PlayerConfigOptionSpec<T> spec(xaero.pac.common.server.player.config.api.v2.IPlayerConfigOptionSpecAPI<T> option) {
        return (PlayerConfigOptionSpec<T>) option;
    }

    private static byte[] encodeNew(List<SubClaimProperties> entries) {
        ClientboundSubClaimPropertiesPacket packet = new ClientboundSubClaimPropertiesPacket(entries);
        packet.prepare();
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        new LazyPacket.Encoder<ClientboundSubClaimPropertiesPacket>().accept(packet, buf);
        return ByteBufUtil.getBytes(buf);
    }

    @SuppressWarnings("unchecked")
    private static List<SubClaimProperties> decodeNew(byte[] bytes) {
        ClientboundSubClaimPropertiesPacket packet = new ClientboundSubClaimPropertiesPacket.Decoder().apply(new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes)));
        if (packet == null)
            return null;
        try {
            Field field = ClientboundSubClaimPropertiesPacket.class.getDeclaredField("properties");
            field.setAccessible(true);
            return (List<SubClaimProperties>) field.get(packet);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** One sub-claim properties entry as plain data, so the 1.5.0 encoder below does not use the new code. */
    private record Raw(java.util.UUID p, int i, String n, Integer c, Integer o) {}

    /** The 1.5.0 encoder of ClientboundSubClaimPropertiesPacket (writeOnPrepare at 9e76e6a2). */
    private static byte[] encode150(List<Raw> entries) {
        CompoundTag nbt = new CompoundTag();
        ListTag propertiesListTag = new ListTag();
        for (Raw propertiesEntry : entries) {
            CompoundTag propertiesEntryNbt = new CompoundTag();
            propertiesEntryNbt.putUUID("p", propertiesEntry.p());
            propertiesEntryNbt.putInt("i", propertiesEntry.i());
            if (propertiesEntry.n() != null)
                propertiesEntryNbt.putString("n", propertiesEntry.n());
            if (propertiesEntry.c() != null)
                propertiesEntryNbt.putInt("c", propertiesEntry.c());
            propertiesListTag.add(propertiesEntryNbt);
        }
        nbt.put("l", propertiesListTag);
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeNbt(nbt);
        return ByteBufUtil.getBytes(buf);
    }

    /** The 1.5.0 decoder of ClientboundSubClaimPropertiesPacket (Decoder at 9e76e6a2), each entry as "player/index/name/colour". */
    private static List<String> decode150(byte[] bytes) {
        FriendlyByteBuf input = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        if (input.readableBytes() > 32768)
            return null;
        CompoundTag nbt = (CompoundTag) input.readNbt(NbtAccounter.unlimitedHeap());
        if (nbt == null)
            return null;
        ListTag propertiesListTag = nbt.getList("l", 10);
        List<String> result = new ArrayList<>();
        for (int i = 0; i < propertiesListTag.size(); i++) {
            CompoundTag propertiesEntryNbt = propertiesListTag.getCompound(i);
            String claimsName = propertiesEntryNbt.getString("n");
            if (claimsName.length() > 128)
                return null;
            java.util.UUID playerId = propertiesEntryNbt.getUUID("p");
            int subConfigIndex = propertiesEntryNbt.getInt("i");
            Integer claimsColor = propertiesEntryNbt.contains("c", Tag.TAG_INT) ? propertiesEntryNbt.getInt("c") : null;
            result.add(playerId + "/" + subConfigIndex + "/" + claimsName + "/" + claimsColor);
        }
        return result;
    }

    /** The 1.5.0 encoder of ClientboundPlayerConfigConfigurableOptionsPacket (Codec.accept at 9e76e6a2). */
    private static void encodeConfigurable150(List<String> players, List<String> ops, FriendlyByteBuf u) {
        CompoundTag tag = new CompoundTag();
        ListTag playerConfigurableListTag = new ListTag();
        for (String option : players)
            playerConfigurableListTag.add(StringTag.valueOf(option));
        tag.put("p", playerConfigurableListTag);
        ListTag opConfigurableListTag = new ListTag();
        for (String option : ops)
            opConfigurableListTag.add(StringTag.valueOf(option));
        tag.put("o", opConfigurableListTag);
        u.writeNbt(tag);
    }

    /** The 1.5.0 decoder of ClientboundPlayerConfigConfigurableOptionsPacket (Codec.apply at 9e76e6a2): both lists. */
    private static List<List<String>> decodeConfigurable150(FriendlyByteBuf input) {
        CompoundTag tag = (CompoundTag) input.readNbt(NbtAccounter.unlimitedHeap());
        List<List<String>> result = new ArrayList<>();
        for (String key : new String[]{"p", "o"}) {
            List<String> options = new ArrayList<>();
            for (Tag t : tag.getList(key, Tag.TAG_STRING)) {
                if (!(t instanceof StringTag optionTag))
                    return null;
                options.add(optionTag.getAsString());
            }
            result.add(options);
        }
        return result;
    }

    private static void assertHsl(GameTestHelper helper, int rgb, float h, float s, float l) {
        float[] hsl = ClaimColors.rgbToHsl(rgb);
        helper.assertTrue(Math.abs(hsl[0] - h) < 0.01f && Math.abs(hsl[1] - s) < 0.001f && Math.abs(hsl[2] - l) < 0.001f,
                "expected " + hex(rgb) + " to be HSL " + h + "/" + s + "/" + l + ", got " + hsl[0] + "/" + hsl[1] + "/" + hsl[2]);
        helper.assertTrue(ClaimColors.hslToRgb(h, s, l) == rgb, "expected HSL " + h + "/" + s + "/" + l + " to be " + hex(rgb));
    }

    private static String hex(int value) {
        return Integer.toHexString(value).toUpperCase();
    }

}
