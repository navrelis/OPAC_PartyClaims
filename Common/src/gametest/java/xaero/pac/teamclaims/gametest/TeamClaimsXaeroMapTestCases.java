package xaero.pac.teamclaims.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import xaero.pac.client.claims.xaeromaps.XaeroMap;
import xaero.pac.client.claims.xaeromaps.XaeroMap.OpacitySupport;
import xaero.pac.client.claims.xaeromaps.XaeroMapClaimOpacity;
import xaero.pac.common.claims.player.PlayerChunkClaim;
import xaero.pac.common.claims.player.api.IPlayerChunkClaimAPI;
import xaero.pac.common.mixin.plugin.MixinPlugin;
import xaero.pac.common.platform.MixinServices;
import xaero.pac.common.platform.services.IPlatformMixinHelper;
import xaero.pac.teamclaims.gametest.xaeromaps.XaeroMapStandIn;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.function.ToIntBiFunction;

/**
 * Dev/test-only, loader-neutral test bodies for the claim opacity on Xaero's World Map and Minimap (1.6.0): the version
 * gate, the remembered opacity, the region hash, the status, and the real mixins applied to the stand-ins for the
 * maps' classes (see {@link XaeroMapStandIn}; Xaero's jars aren't needed). Same conventions as
 * {@link TeamClaimsLogicTestCases}.
 */
public final class TeamClaimsXaeroMapTestCases {

    private static final String MIXIN_CONFIG = "/openpartiesandclaims.xaeromaps.mixins.json";

    private TeamClaimsXaeroMapTestCases() {}

    // ==================== Tests ====================

    /** The mixins are only on for exactly one version of each map, never for its neighbours or without the map. */
    public static void mixinsAreOnlyOnForTheExactVersions(GameTestHelper helper) {
        assertGate(helper, "xaeroworldmap", "1.47.0", "1.46.0", "1.46.9", "1.47.0-beta.1", "1.47.1", "1.48.0", "2.47.0");
        assertGate(helper, "xaerominimap", "26.6.0", "26.5.9", "26.6.0-beta.1", "26.6.1", "26.7.0", "27.6.0", "1.47.0");
        helper.succeed();
    }

    /** The shipped config can't stop the game or a map, and only a client reads its mixins. */
    public static void mixinConfigIsOptionalAndClientOnly(GameTestHelper helper) {
        JsonObject config = readMixinConfig();
        helper.assertTrue(!config.get("required").getAsBoolean(), "expected the mixin config not to be required");
        helper.assertTrue(config.getAsJsonObject("injectors").get("defaultRequire").getAsInt() == 0,
                "expected no required injections (a failed one is an error, not a warning)");
        helper.assertTrue(!config.has("mixins") || config.getAsJsonArray("mixins").isEmpty(), "expected no mixins for both sides");
        helper.assertTrue(!config.has("server") || config.getAsJsonArray("server").isEmpty(), "expected no server mixins");
        helper.assertTrue(mixinClassNames().size() == XaeroMap.values().length, "expected one client mixin for each map, got " + mixinClassNames());
        helper.succeed();
    }

    /** The real mixins apply to the stand-ins, and the check after applying accepts them. */
    public static void mixinsApplyToTheStandIns(GameTestHelper helper) {
        for (XaeroMap map : XaeroMap.values()) {
            standIn(map);
            helper.assertTrue(map.isOpacityApplied(), "expected the mixin for " + map + " to be applied to its stand-in");
        }
        helper.succeed();
    }

    /** Fill, border and anchor get the opacity of the claim drawn right then, also with neighbours of another opacity. */
    public static void everyChunkIsDrawnWithItsOwnOpacity(GameTestHelper helper) {
        IPlayerChunkClaimAPI none = claim(), half = claim(), full = claim();
        withOpacities(Map.of(none, 0, half, 50, full, 100), () -> {
            for (XaeroMap map : XaeroMap.values()) {
                XaeroMapStandIn standIn = standIn(map);
                standIn.claims.put(new ChunkPos(0, 0), none);
                standIn.claims.put(new ChunkPos(1, 0), half);
                standIn.claims.put(new ChunkPos(2, 0), full);
                standIn.claims.put(new ChunkPos(0, 1), full);
                standIn.claims.put(new ChunkPos(1, 1), half);
                standIn.anchors.add(new ChunkPos(1, 0));
                standIn.anchors.add(new ChunkPos(2, 0));
                assertDrawn(helper, map, standIn, 0, 0, 0, 0, 4, -1);
                assertDrawn(helper, map, standIn, 1, 0, 23, 40, 3, 40);
                assertDrawn(helper, map, standIn, 2, 0, 46, 80, 4, 80);
                assertDrawn(helper, map, standIn, 1, 1, 23, 40, 3, -1);
                assertDrawn(helper, map, standIn, 0, 1, 46, 80, 4, -1);
                assertDrawn(helper, map, standIn, 0, 0, 0, 0, 4, -1);
            }
        });
        helper.succeed();
    }

    /** 100 % (also what a server without the option gives) leaves every setting of the maps as it is. */
    public static void fullOpacityKeepsEveryMapSetting(GameTestHelper helper) {
        IPlayerChunkClaimAPI full = claim();
        withOpacities(Map.of(full, 100), () -> {
            for (XaeroMap map : XaeroMap.values()) {
                XaeroMapStandIn standIn = standIn(map);
                standIn.claims.put(new ChunkPos(0, 0), full);
                standIn.anchors.add(new ChunkPos(0, 0));
                for (int setting = 0; setting <= 100; setting++) {
                    standIn.fillOpacity = setting;
                    standIn.borderOpacity = 100 - setting;
                    assertDrawn(helper, map, standIn, 0, 0, setting, 100 - setting, 4, 100 - setting);
                }
            }
        });
        helper.succeed();
    }

    /** No opacity is left over after an unclaimed chunk, a failing colour or a failing opacity. */
    public static void nothingIsLeftOverFromThePreviousChunk(GameTestHelper helper) {
        IPlayerChunkClaimAPI none = claim(), half = claim(), unknown = claim();
        withOpacities(Map.of(none, 0, half, 50), () -> {
            for (XaeroMap map : XaeroMap.values()) {
                XaeroMapStandIn standIn = standIn(map);
                standIn.claims.put(new ChunkPos(0, 0), none);
                standIn.claims.put(new ChunkPos(4, 0), half);
                standIn.claims.put(new ChunkPos(8, 0), unknown);
                assertDrawn(helper, map, standIn, 0, 0, 0, 0, 4, -1);
                helper.assertTrue(standIn.getChunkHighlitColor(Level.OVERWORLD, 2, 0) == null, "expected nothing for an unclaimed chunk");
                assertDrawn(helper, map, standIn, 4, 0, 23, 40, 4, -1);

                standIn.brokenClaim = none;
                assertFails(helper, () -> standIn.getChunkHighlitColor(Level.OVERWORLD, 0, 0));
                assertDrawn(helper, map, standIn, 4, 0, 23, 40, 4, -1);

                //the opacity of this claim can't be read
                assertFails(helper, () -> standIn.getChunkHighlitColor(Level.OVERWORLD, 8, 0));
                helper.assertTrue(XaeroMapClaimOpacity.scale(map, 80) == 80, "expected no opacity to be left over after a failure");
            }
        });
        helper.succeed();
    }

    /** Two threads that draw claims of different opacity at the same time don't affect each other. */
    public static void threadsDontShareTheRememberedOpacity(GameTestHelper helper) {
        IPlayerChunkClaimAPI none = claim(), half = claim();
        List<String> problems = new ArrayList<>();
        withOpacities(Map.of(none, 0, half, 50), () -> {
            CyclicBarrier bothRemembered = new CyclicBarrier(2);
            Thread first = drawingThread(XaeroMap.WORLD_MAP, none, 0, bothRemembered, problems);
            Thread second = drawingThread(XaeroMap.MINIMAP, half, 40, bothRemembered, problems);
            first.start();
            second.start();
            join(first);
            join(second);
            if (first.isAlive() || second.isAlive())
                synchronized (problems) {
                    problems.add("a drawing thread didn't finish");
                }
        });
        synchronized (problems) {
            helper.assertTrue(problems.isEmpty(), "expected each thread to use its own opacity: " + problems);
        }
        helper.succeed();
    }

    /** The World Map only redraws when its region hash changes, so every opacity but 100 % changes it. */
    public static void worldMapHashChangesWithTheOpacity(GameTestHelper helper) {
        IPlayerChunkClaimAPI first = claim(), second = claim();
        List<IPlayerChunkClaimAPI> chunks = Arrays.asList(null, first, second, null);
        xaero.map.mods.pac.highlight.ClaimsHighlighter standIn = new xaero.map.mods.pac.highlight.ClaimsHighlighter();
        long expectedWithoutOpacity = ((46 * 37L + 80) * 31 + 0xFF0390) * 31 + 0xFF0390;
        Map<Long, String> seen = new HashMap<>();
        for (int opacity = 0; opacity <= 100; opacity++) {
            long[] hashes = new long[2];
            withOpacities(Map.of(first, opacity, second, 100), () -> hashes[0] = standIn.hash(Level.OVERWORLD, chunks));
            withOpacities(Map.of(first, 100, second, opacity), () -> hashes[1] = standIn.hash(Level.OVERWORLD, chunks));
            if (opacity == 100) {
                helper.assertTrue(hashes[0] == expectedWithoutOpacity && hashes[1] == expectedWithoutOpacity,
                        "expected the hash at 100 % to stay as it is without the mixin");
                continue;
            }
            for (int i = 0; i < 2; i++) {
                helper.assertTrue(hashes[i] != expectedWithoutOpacity, "expected " + opacity + " % to change the hash");
                String other = seen.put(hashes[i], opacity + " % for claim " + i);
                helper.assertTrue(other == null, "expected different hashes for " + opacity + " % for claim " + i + " and " + other);
            }
        }
        //an unclaimed chunk has no opacity to read
        withOpacities(Map.of(), () -> helper.assertTrue(standIn.hash(Level.OVERWORLD, Arrays.asList(null, null)) == 46 * 37L + 80,
                "expected unclaimed chunks to leave the hash as it is"));
        helper.succeed();
    }

    /** With even one injection missing, the map is inactive and drawn exactly as without the mixin. */
    public static void partlyAppliedMixinChangesNothing(GameTestHelper helper) {
        IPlayerChunkClaimAPI none = claim();
        Map<XaeroMap, Map<String, Integer>> expectedCalls = Map.of(
                XaeroMap.WORLD_MAP, Map.of("getClaimsColor", 1, "getColors", 2, "getChunkHighlitColor", 1, "accountClaim", 1),
                XaeroMap.MINIMAP, Map.of("getClaimsColor", 1, "getColors", 2, "getChunkHighlitColor", 1));
        withOpacities(Map.of(none, 0), () -> {
            for (XaeroMap map : XaeroMap.values()) {
                XaeroMapStandIn standIn = standIn(map);
                standIn.claims.put(new ChunkPos(0, 0), none);
                standIn.anchors.add(new ChunkPos(0, 0));
                Map<String, Integer> complete = expectedCalls.get(map);
                try {
                    for (String method : complete.keySet()) {
                        Map<String, Integer> partial = new HashMap<>(complete);
                        partial.merge(method, -1, Integer::sum);
                        map.onMixinApplied(highlighterWithCalls(partial));
                        helper.assertTrue(!map.isOpacityApplied(), "expected " + map + " to be off with a missing call in " + method);
                        assertDrawn(helper, map, standIn, 0, 0, 46, 80, 4, 80);
                        if (standIn instanceof xaero.map.mods.pac.highlight.ClaimsHighlighter worldMap)
                            helper.assertTrue(worldMap.hash(Level.OVERWORLD, List.of(none)) == (46 * 37L + 80) * 31 + 0xFF0390,
                                    "expected the hash to stay as it is while the map is off");
                    }
                    map.onMixinApplied(new ClassNode());
                    helper.assertTrue(!map.isOpacityApplied(), "expected " + map + " to be off without any of the methods");
                } finally {
                    map.onMixinApplied(highlighterWithCalls(complete));
                }
                helper.assertTrue(map.isOpacityApplied(), "expected " + map + " to be on with all calls");
                assertDrawn(helper, map, standIn, 0, 0, 0, 0, 4, 0);
            }
        });
        helper.succeed();
    }

    /** The status for the picker: not needed without the map, else active or inactive. */
    public static void statusTellsWhetherAMapShowsTheOpacity(GameTestHelper helper) {
        for (XaeroMap map : XaeroMap.values()) {
            helper.assertTrue(map.getOpacitySupport() == OpacitySupport.NOT_NEEDED, "expected " + map + " not to be installed in this run");
            String modId = map == XaeroMap.WORLD_MAP ? "xaeroworldmap" : "xaerominimap";
            Map<String, Integer> complete = new HashMap<>(Map.of("getClaimsColor", 1, "getColors", 2, "getChunkHighlitColor", 1));
            if (map == XaeroMap.WORLD_MAP)
                complete.put("accountClaim", 1);
            standIn(map);
            helper.assertTrue(map.getOpacitySupport(new InstalledMods<>(MixinServices.PLATFORM, Map.of(modId, "1.0.0"))) == OpacitySupport.ACTIVE,
                    "expected " + map + " to be active with an applied mixin");
            try {
                map.onMixinApplied(new ClassNode());
                helper.assertTrue(map.getOpacitySupport(new InstalledMods<>(MixinServices.PLATFORM, Map.of(modId, "1.0.0"))) == OpacitySupport.INACTIVE,
                        "expected " + map + " to be inactive without an applied mixin");
                helper.assertTrue(map.getOpacitySupport(new InstalledMods<>(MixinServices.PLATFORM, Map.of())) == OpacitySupport.NOT_NEEDED,
                        "expected " + map + " not to be needed when it isn't installed");
            } finally {
                map.onMixinApplied(highlighterWithCalls(complete));
            }
        }
        helper.succeed();
    }

    // ==================== Helpers ====================

    private static void assertGate(GameTestHelper helper, String modId, String exactVersion, String... otherVersions) {
        List<String> mixins = mixinClassNames().stream().filter(name -> name.contains("." + modId + ".")).toList();
        helper.assertTrue(mixins.size() == 1, "expected one mixin for " + modId + ", got " + mixins);
        String mixin = mixins.get(0);
        helper.assertTrue(isMixinOn(mixin, Map.of(modId, exactVersion)), "expected the mixin to be on for " + modId + " " + exactVersion);
        for (String version : otherVersions)
            helper.assertTrue(!isMixinOn(mixin, Map.of(modId, version)), "expected the mixin to be off for " + modId + " " + version);
        helper.assertTrue(!isMixinOn(mixin, Map.of()), "expected the mixin to be off without " + modId);
        helper.assertTrue(!isMixinOn(mixin, Map.of("othermod", exactVersion)), "expected the mixin to be off with only another mod of that version");
    }

    private static boolean isMixinOn(String mixinClassName, Map<String, String> installedMods) {
        return new MixinPlugin().shouldApplyMixin(new InstalledMods<>(MixinServices.PLATFORM, installedMods), mixinClassName);
    }

    private static List<String> mixinClassNames() {
        JsonObject config = readMixinConfig();
        JsonArray client = config.getAsJsonArray("client");
        List<String> result = new ArrayList<>();
        for (JsonElement mixin : client)
            result.add(config.get("package").getAsString() + "." + mixin.getAsString());
        return result;
    }

    private static JsonObject readMixinConfig() {
        try (Reader reader = new InputStreamReader(XaeroMap.class.getResourceAsStream(MIXIN_CONFIG), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static XaeroMapStandIn standIn(XaeroMap map) {
        return map == XaeroMap.WORLD_MAP ? new xaero.map.mods.pac.highlight.ClaimsHighlighter()
                : new xaero.common.mods.pac.highlight.ClaimsHighlighter();
    }

    private static IPlayerChunkClaimAPI claim() {
        return new PlayerChunkClaim(UUID.randomUUID(), -1, false, 0);
    }

    /** Runs the action with these claim opacities instead of those of a client, which this server doesn't have. */
    private static void withOpacities(Map<IPlayerChunkClaimAPI, Integer> opacities, Runnable action) {
        ToIntBiFunction<IPlayerChunkClaimAPI, ResourceLocation> original = XaeroMapClaimOpacity.opacityGetter;
        XaeroMapClaimOpacity.opacityGetter = (claim, dimension) -> {
            if (!dimension.equals(Level.OVERWORLD.location()))
                throw new IllegalStateException("wrong dimension " + dimension);
            Integer opacity = opacities.get(claim);
            if (opacity == null)
                throw new IllegalStateException("no opacity for " + claim);
            return opacity;
        };
        try {
            action.run();
        } finally {
            XaeroMapClaimOpacity.opacityGetter = original;
        }
    }

    private static void assertDrawn(GameTestHelper helper, XaeroMap map, XaeroMapStandIn standIn, int chunkX, int chunkZ, int... expected) {
        int[] actual = standIn.getChunkHighlitColor(Level.OVERWORLD, chunkX, chunkZ);
        helper.assertTrue(Arrays.equals(actual, expected), "expected " + map + " to draw " + chunkX + " " + chunkZ + " with "
                + Arrays.toString(expected) + ", got " + Arrays.toString(actual));
    }

    private static void assertFails(GameTestHelper helper, Runnable action) {
        boolean failed = false;
        try {
            action.run();
        } catch (IllegalStateException e) {
            failed = true;
        }
        helper.assertTrue(failed, "expected the claim to fail");
    }

    private static Thread drawingThread(XaeroMap map, IPlayerChunkClaimAPI claim, int expected, CyclicBarrier bothRemembered, List<String> problems) {
        Thread thread = new Thread(() -> {
            try {
                for (int i = 0; i < 200; i++) {
                    XaeroMapClaimOpacity.remember(map, claim, Level.OVERWORLD.location());
                    bothRemembered.await(10, TimeUnit.SECONDS);
                    int actual = XaeroMapClaimOpacity.scale(map, 80);
                    if (actual != expected)
                        throw new IllegalStateException("expected " + expected + " for " + map + ", got " + actual);
                    bothRemembered.await(10, TimeUnit.SECONDS);
                }
            } catch (Exception e) {
                synchronized (problems) {
                    problems.add(e.toString());
                }
            }
        }, "Team Claims map test " + map);
        thread.setDaemon(true);
        return thread;
    }

    private static void join(Thread thread) {
        try {
            thread.join(30000);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    /** A class after applying a mixin, where each of these methods calls a handler of the mixin this many times. */
    private static ClassNode highlighterWithCalls(Map<String, Integer> calls) {
        ClassNode result = new ClassNode();
        result.name = "test/ClaimsHighlighter";
        calls.forEach((name, count) -> {
            MethodNode method = new MethodNode(Opcodes.ACC_PUBLIC, name, "()V", null, null);
            for (int i = 0; i < count; i++)
                method.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, result.name, "handler$zza000$openpartiesandclaims$opacTeamClaims$test", "()V", false));
            //calls that don't count: the map's own method, and the same name in another class
            method.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, result.name, "getClaimsColor", "()V", false));
            method.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "test/Other", "handler$zza000$opacTeamClaims$test", "()V", false));
            result.methods.add(method);
        });
        return result;
    }

    /** The loader's real version handling with other installed mods (mod id to version). */
    private record InstalledMods<M, V extends Comparable<V>>(IPlatformMixinHelper<M, V> platform, Map<String, String> versions)
            implements IPlatformMixinHelper<String, V> {

        @Override
        public String getLoadingModInfo(String modId) {
            return versions.get(modId);
        }

        @Override
        public V getModVersion(String version) {
            return platform.getVersionFromString(version);
        }

        @Override
        public V getVersionFromString(String version) {
            return platform.getVersionFromString(version);
        }
    }
}
