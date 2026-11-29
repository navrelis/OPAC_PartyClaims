package xaero.pac.teamclaims.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric wrappers for the ":Fabric:runBootTest" headless gametest server, delegating to the
 * loader-neutral {@link TeamClaimsXaeroMapTestCases} (shared dir Common/src/gametest), where each test is
 * documented. Part of the "gametest" source set only, see {@link TeamClaimsSmokeTest}.
 */
public class TeamClaimsXaeroMapTest implements FabricGameTest {

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void mixinsAreOnlyOnForTheExactVersions(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.mixinsAreOnlyOnForTheExactVersions(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void mixinConfigIsOptionalAndClientOnly(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.mixinConfigIsOptionalAndClientOnly(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void mixinsApplyToTheStandIns(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.mixinsApplyToTheStandIns(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void everyChunkIsDrawnWithItsOwnOpacity(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.everyChunkIsDrawnWithItsOwnOpacity(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void fullOpacityKeepsEveryMapSetting(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.fullOpacityKeepsEveryMapSetting(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void nothingIsLeftOverFromThePreviousChunk(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.nothingIsLeftOverFromThePreviousChunk(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void threadsDontShareTheRememberedOpacity(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.threadsDontShareTheRememberedOpacity(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void worldMapHashChangesWithTheOpacity(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.worldMapHashChangesWithTheOpacity(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void partlyAppliedMixinChangesNothing(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.partlyAppliedMixinChangesNothing(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void statusTellsWhetherAMapShowsTheOpacity(GameTestHelper helper) {
        TeamClaimsXaeroMapTestCases.statusTellsWhetherAMapShowsTheOpacity(helper);
    }
}
