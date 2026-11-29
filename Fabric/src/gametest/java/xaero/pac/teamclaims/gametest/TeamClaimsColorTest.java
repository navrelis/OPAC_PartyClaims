package xaero.pac.teamclaims.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric wrappers for the ":Fabric:runBootTest" headless gametest server, delegating to the
 * loader-neutral {@link TeamClaimsColorTestCases} (shared dir Common/src/gametest), where each test is
 * documented. Part of the "gametest" source set only, see {@link TeamClaimsSmokeTest}.
 */
public class TeamClaimsColorTest implements FabricGameTest {

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void rgbAndHslConvertBothWays(GameTestHelper helper) {
        TeamClaimsColorTestCases.rgbAndHslConvertBothWays(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void pickerHexWithAndWithoutAlpha(GameTestHelper helper) {
        TeamClaimsColorTestCases.pickerHexWithAndWithoutAlpha(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void pickedBlackIsNotTheAutomaticColour(GameTestHelper helper) {
        TeamClaimsColorTestCases.pickedBlackIsNotTheAutomaticColour(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void opacityOptionAndOldColourValues(GameTestHelper helper) {
        TeamClaimsColorTestCases.opacityOptionAndOldColourValues(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void subClaimPropertiesPacketCompatibility(GameTestHelper helper) {
        TeamClaimsColorTestCases.subClaimPropertiesPacketCompatibility(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void configurableOptionsPacketCarriesOpacitySupport(GameTestHelper helper) {
        TeamClaimsColorTestCases.configurableOptionsPacketCarriesOpacitySupport(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void opacityFollowsTheColourPermission(GameTestHelper helper) {
        TeamClaimsColorTestCases.opacityFollowsTheColourPermission(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void serverSendsOpacityNextToTheColour(GameTestHelper helper) {
        TeamClaimsColorTestCases.serverSendsOpacityNextToTheColour(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void teamOpacityIsSharedAndPersisted(GameTestHelper helper) {
        TeamClaimsColorTestCases.teamOpacityIsSharedAndPersisted(helper);
    }

}
