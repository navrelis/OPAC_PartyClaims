package xaero.pac.teamclaims.gametest.neoforge;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import xaero.pac.teamclaims.gametest.TeamClaimsColorTestCases;

/**
 * NeoForge wrappers for the ":NeoForge:runTeamClaimsGameTest" headless gametest server, delegating to the
 * loader-neutral {@link TeamClaimsColorTestCases} (shared dir Common/src/gametest), where each test is
 * documented. Same registration as {@link TeamClaimsLogicTestNeoForge}.
 */
@GameTestHolder(TeamClaimsGameTestMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TeamClaimsColorTestNeoForge {

    private TeamClaimsColorTestNeoForge() {}

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void rgbAndHslConvertBothWays(GameTestHelper helper) {
        TeamClaimsColorTestCases.rgbAndHslConvertBothWays(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void pickerHexWithAndWithoutAlpha(GameTestHelper helper) {
        TeamClaimsColorTestCases.pickerHexWithAndWithoutAlpha(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void pickedBlackIsNotTheAutomaticColour(GameTestHelper helper) {
        TeamClaimsColorTestCases.pickedBlackIsNotTheAutomaticColour(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void opacityOptionAndOldColourValues(GameTestHelper helper) {
        TeamClaimsColorTestCases.opacityOptionAndOldColourValues(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void subClaimPropertiesPacketCompatibility(GameTestHelper helper) {
        TeamClaimsColorTestCases.subClaimPropertiesPacketCompatibility(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void configurableOptionsPacketCarriesOpacitySupport(GameTestHelper helper) {
        TeamClaimsColorTestCases.configurableOptionsPacketCarriesOpacitySupport(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void opacityFollowsTheColourPermission(GameTestHelper helper) {
        TeamClaimsColorTestCases.opacityFollowsTheColourPermission(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void serverSendsOpacityNextToTheColour(GameTestHelper helper) {
        TeamClaimsColorTestCases.serverSendsOpacityNextToTheColour(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void teamOpacityIsSharedAndPersisted(GameTestHelper helper) {
        TeamClaimsColorTestCases.teamOpacityIsSharedAndPersisted(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void oldAndNewClientsAndServersOnTheWire(GameTestHelper helper) {
        TeamClaimsColorTestCases.oldAndNewClientsAndServersOnTheWire(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void eightDigitColourFromAnOldClient(GameTestHelper helper) {
        TeamClaimsColorTestCases.eightDigitColourFromAnOldClient(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void savedColoursAreDrawnAsBefore(GameTestHelper helper) {
        TeamClaimsColorTestCases.savedColoursAreDrawnAsBefore(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void existingServerConfigGetsOpacityOnce(GameTestHelper helper) {
        TeamClaimsColorTestCases.existingServerConfigGetsOpacityOnce(helper);
    }

}
