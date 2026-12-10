package xaero.pac.teamclaims.gametest.neoforge;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import xaero.pac.teamclaims.gametest.TeamClaimsAdminModeTestCases;

/**
 * NeoForge wrappers for the ":NeoForge:runTeamClaimsGameTest" headless gametest server, delegating to the
 * loader-neutral {@link TeamClaimsAdminModeTestCases} (shared dir Common/src/gametest), where each test is
 * documented. Same registration as {@link TeamClaimsLogicTestNeoForge}.
 */
@GameTestHolder(TeamClaimsGameTestMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TeamClaimsAdminModeTestNeoForge {

    private TeamClaimsAdminModeTestNeoForge() {}

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void adminModeHasAccessEverywhere(GameTestHelper helper) {
        TeamClaimsAdminModeTestCases.adminModeHasAccessEverywhere(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void nonOpCannotUseAdminMode(GameTestHelper helper) {
        TeamClaimsAdminModeTestCases.nonOpCannotUseAdminMode(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void adminActsAsOfflinePlayer(GameTestHelper helper) {
        TeamClaimsAdminModeTestCases.adminActsAsOfflinePlayer(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void adminModeIgnoresTeamBudget(GameTestHelper helper) {
        TeamClaimsAdminModeTestCases.adminModeIgnoresTeamBudget(helper);
    }
}
