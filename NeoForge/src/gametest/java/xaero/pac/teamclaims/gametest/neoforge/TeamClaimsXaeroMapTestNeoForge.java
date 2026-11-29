package xaero.pac.teamclaims.gametest.neoforge;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import xaero.pac.teamclaims.gametest.TeamClaimsXaeroMapTestCases;

/**
 * NeoForge wrappers for the ":NeoForge:runTeamClaimsGameTest" headless gametest server, delegating to the
 * loader-neutral {@link TeamClaimsXaeroMapTestCases} (shared dir Common/src/gametest), where each test is
 * documented. Same registration as {@link TeamClaimsLogicTestNeoForge}.
 */
@GameTestHolder(TeamClaimsGameTestMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TeamClaimsXaeroMapTestNeoForge {

    private TeamClaimsXaeroMapTestNeoForge() {}

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void mixinsAreOnlyOnForTheExactVersions(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.mixinsAreOnlyOnForTheExactVersions(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void mixinConfigIsOptionalAndClientOnly(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.mixinConfigIsOptionalAndClientOnly(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void mixinsApplyToTheStandIns(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.mixinsApplyToTheStandIns(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void everyChunkIsDrawnWithItsOwnOpacity(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.everyChunkIsDrawnWithItsOwnOpacity(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void fullOpacityKeepsEveryMapSetting(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.fullOpacityKeepsEveryMapSetting(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void nothingIsLeftOverFromThePreviousChunk(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.nothingIsLeftOverFromThePreviousChunk(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void threadsDontShareTheRememberedOpacity(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.threadsDontShareTheRememberedOpacity(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void worldMapHashChangesWithTheOpacity(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.worldMapHashChangesWithTheOpacity(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void partlyAppliedMixinChangesNothing(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.partlyAppliedMixinChangesNothing(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void statusTellsWhetherAMapShowsTheOpacity(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.statusTellsWhetherAMapShowsTheOpacity(helper);
    }
}
