package xaero.pac.teamclaims.gametest.neoforge;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import xaero.pac.teamclaims.gametest.TeamClaimsColorPickerTestCases;

@GameTestHolder(TeamClaimsGameTestMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TeamClaimsColorPickerTestNeoForge {

    private TeamClaimsColorPickerTestNeoForge() {}

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void slidersStayInStepWithoutDrift(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.slidersStayInStepWithoutDrift(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void greyBlackAndWhiteKeepHueAndSaturation(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.greyBlackAndWhiteKeepHueAndSaturation(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void untouchedPickerWritesNothing(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.untouchedPickerWritesNothing(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void doneWritesOnlyWhatChanged(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.doneWritesOnlyWhatChanged(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void hexFieldOfThePicker(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.hexFieldOfThePicker(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void serverAnswersAfterDone(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.serverAnswersAfterDone(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void changedConfigIsNotWritten(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.changedConfigIsNotWritten(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void layoutFitsSmallAndLargeScreens(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.layoutFitsSmallAndLargeScreens(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void doneThroughTheClientStorage(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.doneThroughTheClientStorage(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void configChangedMeanwhileThroughTheClientStorage(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.configChangedMeanwhileThroughTheClientStorage(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void configGoneWhileWaiting(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.configGoneWhileWaiting(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void automaticColorByConfigType(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.automaticColorByConfigType(helper);
    }

    @GameTest(template = TeamClaimsGameTestMod.EMPTY_STRUCTURE)
    public static void mapNoteForInactiveMaps(GameTestHelper helper) {
        TeamClaimsColorPickerTestCases.mapNoteForInactiveMaps(helper);
    }

}
