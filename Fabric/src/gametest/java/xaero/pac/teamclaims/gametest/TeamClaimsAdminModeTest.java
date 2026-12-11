package xaero.pac.teamclaims.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric wrappers for the ":Fabric:runBootTest" headless gametest server, delegating to the
 * loader-neutral {@link TeamClaimsAdminModeTestCases} (shared dir Common/src/gametest), where each test is
 * documented. Part of the "gametest" source set only, see {@link TeamClaimsSmokeTest}.
 */
public class TeamClaimsAdminModeTest implements FabricGameTest {

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void adminModeHasAccessEverywhere(GameTestHelper helper) {
        TeamClaimsAdminModeTestCases.adminModeHasAccessEverywhere(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void nonOpCannotUseAdminMode(GameTestHelper helper) {
        TeamClaimsAdminModeTestCases.nonOpCannotUseAdminMode(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void adminActsAsOfflinePlayer(GameTestHelper helper) {
        TeamClaimsAdminModeTestCases.adminActsAsOfflinePlayer(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void adminModeIgnoresTeamBudget(GameTestHelper helper) {
        TeamClaimsAdminModeTestCases.adminModeIgnoresTeamBudget(helper);
    }
}
