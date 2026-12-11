package xaero.pac.teamclaims.gametest.neoforge;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import xaero.pac.teamclaims.gametest.TeamClaimsPvpTestCases;

/**
 * NeoForge wrappers for the ":NeoForge:runTeamClaimsGameTest" headless gametest server, delegating to the
 * loader-neutral {@link TeamClaimsPvpTestCases} (shared dir Common/src/gametest), where each test is
 * documented. Same registration as {@link TeamClaimsLogicTestNeoForge}.
 */
@GameTestHolder(TeamClaimsGameTestMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TeamClaimsPvpTestNeoForge {

    private TeamClaimsPvpTestNeoForge() {}

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void pvpStatePacket(GameTestHelper helper) {
        TeamClaimsPvpTestCases.pvpStatePacket(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void pvpSwitchCombinations(GameTestHelper helper) {
        TeamClaimsPvpTestCases.pvpSwitchCombinations(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void partyMembersBlocked(GameTestHelper helper) {
        TeamClaimsPvpTestCases.partyMembersBlocked(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void duelOverridesSwitchAndParty(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelOverridesSwitchAndParty(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void duelChallengeRules(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelChallengeRules(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void duelEndsOnDeath(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelEndsOnDeath(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void duelEndsOnLeavingParty(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelEndsOnLeavingParty(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void duelEndsOnDisband(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelEndsOnDisband(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void duelEndsOnCancelAndLogout(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelEndsOnCancelAndLogout(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void duelRequestExpires(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelRequestExpires(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void combatCooldown(GameTestHelper helper) {
        TeamClaimsPvpTestCases.combatCooldown(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void toggleNotAllowed(GameTestHelper helper) {
        TeamClaimsPvpTestCases.toggleNotAllowed(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void attribution(GameTestHelper helper) {
        TeamClaimsPvpTestCases.attribution(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void potionEffects(GameTestHelper helper) {
        TeamClaimsPvpTestCases.potionEffects(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void persistenceAndReminder(GameTestHelper helper) {
        TeamClaimsPvpTestCases.persistenceAndReminder(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void duelEndsInDeathHook(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelEndsInDeathHook(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void claimProtectedHitStartsNoCooldown(GameTestHelper helper) {
        TeamClaimsPvpTestCases.claimProtectedHitStartsNoCooldown(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void realDamageFollowsSwitch(GameTestHelper helper) {
        TeamClaimsPvpTestCases.realDamageFollowsSwitch(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void duelOverridesClaimProtection(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelOverridesClaimProtection(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void duelOverridesScoreboardTeam(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelOverridesScoreboardTeam(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void serverPvpPropertyOverride(GameTestHelper helper) {
        TeamClaimsPvpTestCases.serverPvpPropertyOverride(helper);
    }
}
