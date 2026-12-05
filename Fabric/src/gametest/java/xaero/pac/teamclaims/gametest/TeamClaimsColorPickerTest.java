package xaero.pac.teamclaims.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class TeamClaimsColorPickerTest implements FabricGameTest {

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void slidersStayInStepWithoutDrift(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.slidersStayInStepWithoutDrift(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void greyBlackAndWhiteKeepHueAndSaturation(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.greyBlackAndWhiteKeepHueAndSaturation(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void untouchedPickerWritesNothing(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.untouchedPickerWritesNothing(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void doneWritesOnlyWhatChanged(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.doneWritesOnlyWhatChanged(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void hexFieldOfThePicker(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.hexFieldOfThePicker(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void serverAnswersAfterDone(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.serverAnswersAfterDone(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void changedConfigIsNotWritten(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.changedConfigIsNotWritten(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void layoutFitsSmallAndLargeScreens(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.layoutFitsSmallAndLargeScreens(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void doneThroughTheClientStorage(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.doneThroughTheClientStorage(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void configChangedMeanwhileThroughTheClientStorage(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.configChangedMeanwhileThroughTheClientStorage(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void configGoneWhileWaiting(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.configGoneWhileWaiting(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void automaticColorByConfigType(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.automaticColorByConfigType(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void mapNoteForInactiveMaps(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.mapNoteForInactiveMaps(helper);
    }

}
