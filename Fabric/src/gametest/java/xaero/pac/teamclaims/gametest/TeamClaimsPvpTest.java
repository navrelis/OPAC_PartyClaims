package xaero.pac.teamclaims.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric wrappers for the ":Fabric:runBootTest" headless gametest server, delegating to the
 * loader-neutral {@link TeamClaimsPvpTestCases} (shared dir Common/src/gametest), where each test is
 * documented. Part of the "gametest" source set only, see {@link TeamClaimsSmokeTest}.
 */
public class TeamClaimsPvpTest implements FabricGameTest {

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void pvpStatePacket(GameTestHelper helper) {
        TeamClaimsPvpTestCases.pvpStatePacket(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void pvpSwitchCombinations(GameTestHelper helper) {
        TeamClaimsPvpTestCases.pvpSwitchCombinations(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void partyMembersBlocked(GameTestHelper helper) {
        TeamClaimsPvpTestCases.partyMembersBlocked(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void duelOverridesSwitchAndParty(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelOverridesSwitchAndParty(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void duelChallengeRules(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelChallengeRules(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void duelEndsOnDeath(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelEndsOnDeath(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void duelEndsOnLeavingParty(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelEndsOnLeavingParty(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void duelEndsOnDisband(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelEndsOnDisband(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void duelEndsOnCancelAndLogout(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelEndsOnCancelAndLogout(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void duelRequestExpires(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelRequestExpires(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void combatCooldown(GameTestHelper helper) {
        TeamClaimsPvpTestCases.combatCooldown(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void toggleNotAllowed(GameTestHelper helper) {
        TeamClaimsPvpTestCases.toggleNotAllowed(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void attribution(GameTestHelper helper) {
        TeamClaimsPvpTestCases.attribution(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void potionEffects(GameTestHelper helper) {
        TeamClaimsPvpTestCases.potionEffects(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void persistenceAndReminder(GameTestHelper helper) {
        TeamClaimsPvpTestCases.persistenceAndReminder(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void duelEndsInDeathHook(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelEndsInDeathHook(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void claimProtectedHitStartsNoCooldown(GameTestHelper helper) {
        TeamClaimsPvpTestCases.claimProtectedHitStartsNoCooldown(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void realDamageFollowsSwitch(GameTestHelper helper) {
        TeamClaimsPvpTestCases.realDamageFollowsSwitch(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void duelOverridesClaimProtection(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelOverridesClaimProtection(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void duelOverridesScoreboardTeam(GameTestHelper helper) {
        TeamClaimsPvpTestCases.duelOverridesScoreboardTeam(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void serverPvpPropertyOverride(GameTestHelper helper) {
        TeamClaimsPvpTestCases.serverPvpPropertyOverride(helper);
    }
}
