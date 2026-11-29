package xaero.pac.teamclaims.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import xaero.pac.client.gui.picker.ClaimColorPickerLayout;
import xaero.pac.client.gui.picker.ClaimColorPickerModel;
import xaero.pac.client.gui.picker.ClaimColorPickerModel.ColorMode;
import xaero.pac.client.gui.picker.ClaimColorPickerModel.HexResult;
import xaero.pac.client.gui.picker.ClaimColorPickerSave;
import xaero.pac.client.gui.picker.ClaimColorPickerSave.Option;
import xaero.pac.client.gui.picker.ClaimColorPickerSave.Status;
import xaero.pac.client.gui.picker.ClaimColorPickerSave.Write;
import xaero.pac.common.claims.util.ClaimColors;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Dev/test-only, loader-neutral test bodies for the claim colour picker's logic (1.6.0): the sliders staying in step,
 * the hex field, what Done writes, and how the answers of the server are read. The picker's logic has no GUI code, so
 * it runs on the game test server. Same conventions as {@link TeamClaimsLogicTestCases}.
 */
public final class TeamClaimsColorPickerTestCases {

    private TeamClaimsColorPickerTestCases() {}

    // ==================== Tests ====================

    /** Moving one slider updates the others and the hex text, and setting the sliders to what they show never drifts. */
    public static void slidersStayInStepWithoutDrift(GameTestHelper helper) {
        ClaimColorPickerModel model = editable(0xFF0390, 100);
        float[] start = ClaimColors.rgbToHsl(0xFF0390);
        model.setHue(200);
        helper.assertTrue(model.getHue() == 200 && model.getRgb() == ClaimColors.hslToRgb(200, start[1], start[2]),
                "expected the hue slider to set the colour and keep saturation and lightness, got " + hex(model.getRgb()));
        helper.assertTrue(model.getHex().equals(String.format("%06X", model.getRgb())), "expected the hex text to follow the sliders, got " + model.getHex());
        helper.assertTrue(model.getRed() == (model.getRgb() >> 16 & 255) && model.getBlue() == (model.getRgb() & 255), "expected the RGB sliders to follow");
        model.setRed(10);
        float[] hsl = ClaimColors.rgbToHsl(model.getRgb());
        helper.assertTrue(model.getHue() == Math.round(hsl[0]) && model.getSaturation() == Math.round(hsl[1] * 100)
                && model.getLightness() == Math.round(hsl[2] * 100), "expected the HSL sliders to follow the red slider");
        for (int rgb = 0x000001; rgb <= 0xFFFFFF; rgb += 0x0A1D2F) {
            ClaimColorPickerModel m = editable(rgb, 100);
            m.setRed(m.getRed());
            m.setGreen(m.getGreen());
            m.setBlue(m.getBlue());
            helper.assertTrue(m.getRgb() == rgb, "expected setting the RGB sliders to their own values to keep " + hex(rgb));
            m.setHue(m.getHue());
            m.setSaturation(m.getSaturation());
            m.setLightness(m.getLightness());
            int settled = m.getRgb();
            int h = m.getHue(), s = m.getSaturation(), l = m.getLightness();
            for (int round = 0; round < 20; round++) {
                m.setHue(m.getHue());
                m.setSaturation(m.getSaturation());
                m.setLightness(m.getLightness());
                m.setRed(m.getRed());
            }
            helper.assertTrue(m.getRgb() == settled && m.getHue() == h && m.getSaturation() == s && m.getLightness() == l,
                    "expected no drift from " + hex(rgb) + ": " + hex(settled) + " became " + hex(m.getRgb()));
        }
        helper.succeed();
    }

    /** Grey, black and white keep the hue and saturation the player chose, also when only the lightness changes. */
    public static void greyBlackAndWhiteKeepHueAndSaturation(GameTestHelper helper) {
        ClaimColorPickerModel model = editable(0x123456, 100);
        model.setHue(200);
        model.setSaturation(60);
        model.setLightness(50);
        int picked = model.getRgb();
        model.setLightness(0);
        helper.assertTrue(model.getRgb() == 0, "expected lightness 0 to be black");
        helper.assertTrue(model.getHue() == 200 && model.getSaturation() == 60, "expected black to keep hue 200 and saturation 60");
        model.setLightness(100);
        helper.assertTrue(model.getRgb() == 0xFFFFFF && model.getHue() == 200 && model.getSaturation() == 60, "expected white to keep them too");
        model.setLightness(50);
        helper.assertTrue(model.getRgb() == picked, "expected the colour to come back, got " + hex(model.getRgb()));
        model.setSaturation(0);
        helper.assertTrue(model.getHue() == 200, "expected grey to keep the hue");
        model.setSaturation(60);
        helper.assertTrue(model.getRgb() == picked, "expected the colour to come back after grey");
        model.setRgb(0x808080);
        helper.assertTrue(model.getHue() == 200 && model.getSaturation() == 60 && model.getLightness() == 50,
                "expected a grey typed as RGB to keep hue and saturation and set the lightness");
        model.setRgb(0x000000);
        helper.assertTrue(model.getHue() == 200 && model.getSaturation() == 60 && model.getLightness() == 0, "expected black as RGB to keep them");
        helper.succeed();
    }

    /** Opening and closing the picker without a change, or setting the sliders to the same values, writes nothing. */
    public static void untouchedPickerWritesNothing(GameTestHelper helper) {
        Integer[] colours = {null, 0, 0x123456, 0xFF123456, 0x80FF0390, 0x010101, 0xFFFFFF};
        Integer[] opacities = {null, 0, 40, 100};
        for (Integer colour : colours) {
            for (Integer opacity : opacities) {
                ClaimColorPickerModel model = new ClaimColorPickerModel(colour, 0x3366CC, 0x112233, opacity, 70, true, true, true);
                helper.assertTrue(ClaimColorPickerSave.writes(model).isEmpty(), "expected no write for " + colour + "/" + opacity);
                if (colour != null && colour != 0) {
                    model.setRed(model.getRed());
                    model.setGreen(model.getGreen());
                    model.setBlue(model.getBlue());
                    model.applyHex(model.getHex());
                    helper.assertTrue(ClaimColorPickerSave.writes(model).isEmpty(), "expected no write after setting the same values for " + hex(colour));
                }
            }
        }
        ClaimColorPickerModel inherited = new ClaimColorPickerModel(null, 0x3366CC, 0x112233, null, 70, true, true, true);
        helper.assertTrue(inherited.getColorMode() == ColorMode.INHERITED && inherited.getRgb() == 0x112233 && inherited.getOpacity() == 70,
                "expected an inherited colour and opacity to show the main config's values");
        helper.assertTrue(inherited.getColorToStore() == null && inherited.getOpacityToStore() == null, "expected inherited to stay null");
        helper.succeed();
    }

    /** Done writes only the colour, only the opacity, both or neither; automatic is 0, black is 010101. */
    public static void doneWritesOnlyWhatChanged(GameTestHelper helper) {
        ClaimColorPickerModel colourOnly = editable(0x123456, 40);
        colourOnly.setBlue(0x99);
        assertWrites(helper, colourOnly, "colour only", new Write(Option.COLOR, 0x123499, 0x123456));
        ClaimColorPickerModel opacityOnly = editable(0x123456, 40);
        opacityOnly.setOpacity(55);
        assertWrites(helper, opacityOnly, "opacity only", new Write(Option.OPACITY, 55, 40));
        ClaimColorPickerModel both = editable(0x123456, 40);
        both.setRgb(0x000000);
        both.setOpacity(0);
        assertWrites(helper, both, "both, picked black", new Write(Option.COLOR, ClaimColors.BLACK_NOT_AUTOMATIC, 0x123456), new Write(Option.OPACITY, 0, 40));
        ClaimColorPickerModel back = editable(0x123456, 40);
        back.setBlue(0x99);
        back.setBlue(0x56);
        back.setOpacity(80);
        back.setOpacity(40);
        assertWrites(helper, back, "changed and changed back");
        ClaimColorPickerModel automatic = editable(0x123456, 40);
        automatic.setAutomatic();
        assertWrites(helper, automatic, "automatic", new Write(Option.COLOR, 0, 0x123456));
        helper.assertTrue(automatic.getRgb() == 0x3366CC, "expected the automatic colour to show the colour that is really used");
        ClaimColorPickerModel fromAutomatic = new ClaimColorPickerModel(0, 0x3366CC, null, 100, 100, true, true, true);
        fromAutomatic.setGreen(0x67);
        assertWrites(helper, fromAutomatic, "from automatic", new Write(Option.COLOR, 0x3367CC, 0));
        ClaimColorPickerModel inheritedSub = new ClaimColorPickerModel(null, 0x3366CC, 0x112233, null, 70, true, true, true);
        inheritedSub.setOpacity(30);
        assertWrites(helper, inheritedSub, "inherited colour untouched", new Write(Option.OPACITY, 30, null));
        ClaimColorPickerModel subAutomatic = new ClaimColorPickerModel(null, 0x3366CC, 0x112233, null, 70, true, true, true);
        subAutomatic.setAutomatic();
        assertWrites(helper, subAutomatic, "inherited to automatic", new Write(Option.COLOR, 0, null));
        ClaimColorPickerModel readOnlyColour = new ClaimColorPickerModel(0x123456, null, null, 40, 100, false, true, true);
        readOnlyColour.setRgb(0xFF0000);
        readOnlyColour.setHue(100);
        readOnlyColour.setAutomatic();
        readOnlyColour.setOpacity(60);
        assertWrites(helper, readOnlyColour, "read-only colour", new Write(Option.OPACITY, 60, 40));
        helper.assertTrue(readOnlyColour.getRgb() == 0x123456, "expected a read-only colour not to change");
        ClaimColorPickerModel readOnlyOpacity = new ClaimColorPickerModel(0x123456, null, null, 40, 100, true, false, true);
        readOnlyOpacity.setOpacity(60);
        readOnlyOpacity.setRed(0);
        assertWrites(helper, readOnlyOpacity, "read-only opacity", new Write(Option.COLOR, 0x003456, 0x123456));
        ClaimColorPickerModel noOpacity = new ClaimColorPickerModel(0x123456, null, null, null, 100, true, true, false);
        noOpacity.setOpacity(10);
        helper.assertTrue(!noOpacity.isOpacityEditable() && noOpacity.getOpacity() == 100, "expected no opacity without server support");
        assertWrites(helper, noOpacity, "no opacity support");
        helper.succeed();
    }

    /** The hex field: RRGGBB keeps the opacity, AARRGGBB sets it, invalid or not allowed text changes nothing. */
    public static void hexFieldOfThePicker(GameTestHelper helper) {
        ClaimColorPickerModel model = editable(0x123456, 40);
        helper.assertTrue(model.getHex().equals(ClaimColors.toPickerHex(0x123456, 40)), "expected AARRGGBB below 100 %");
        helper.assertTrue(model.applyHex("FF0390") == HexResult.APPLIED && model.getRgb() == 0xFF0390 && model.getOpacity() == 40, "expected RRGGBB to keep the opacity");
        helper.assertTrue(model.applyHex("80FF0390") == HexResult.APPLIED && model.getOpacity() == 50, "expected AARRGGBB to set 50 %");
        for (String invalid : new String[]{"", "12345G", "1234567", "#FF0390"}) {
            helper.assertTrue(model.applyHex(invalid) == HexResult.INVALID, "expected '" + invalid + "' to be invalid");
            helper.assertTrue(model.getRgb() == 0xFF0390 && model.getOpacity() == 50, "expected invalid text to change nothing");
        }
        ClaimColorPickerModel noOpacity = new ClaimColorPickerModel(0x123456, null, null, null, 100, true, true, false);
        helper.assertTrue(noOpacity.applyHex("80FF0390") == HexResult.INVALID, "expected 8 digits to be invalid without opacity support");
        helper.assertTrue(noOpacity.getRgb() == 0x123456 && ClaimColorPickerSave.writes(noOpacity).isEmpty(), "expected the invalid 8 digits to change nothing");
        helper.assertTrue(noOpacity.getHex().equals("123456"), "expected RRGGBB without opacity support");
        ClaimColorPickerModel readOnlyOpacity = new ClaimColorPickerModel(0x123456, null, null, 40, 100, true, false, true);
        helper.assertTrue(readOnlyOpacity.applyHex(ClaimColors.toPickerHex(0xABCDEF, 40)) == HexResult.APPLIED, "expected the same alpha to be fine");
        helper.assertTrue(readOnlyOpacity.applyHex(ClaimColors.toPickerHex(0xABCDEF, 90)) == HexResult.NOT_EDITABLE && readOnlyOpacity.getOpacity() == 40,
                "expected another alpha not to change a read-only opacity");
        ClaimColorPickerModel readOnlyColour = new ClaimColorPickerModel(0x123456, null, null, 40, 100, false, true, true);
        helper.assertTrue(readOnlyColour.applyHex("80ABCDEF") == HexResult.NOT_EDITABLE && readOnlyColour.getOpacity() == 40,
                "expected a new colour not to be applied to a read-only colour, and nothing else either");
        helper.assertTrue(readOnlyColour.applyHex("80123456") == HexResult.APPLIED && readOnlyColour.getOpacity() == 50, "expected only the opacity to change");
        helper.succeed();
    }

    /** The answers of the server: saved, refused, no answer (timeout), another player's config, a mix of them. */
    public static void serverAnswersAfterDone(GameTestHelper helper) {
        FakeReplies replies = new FakeReplies();
        Write colour = new Write(Option.COLOR, 0x123499, 0x123456);
        Write opacity = new Write(Option.OPACITY, 55, 40);

        ClaimColorPickerSave saved = new ClaimColorPickerSave(true);
        saved.sent(colour, true, replies.count(Option.COLOR));
        saved.sent(opacity, true, replies.count(Option.OPACITY));
        saved.tick(replies);
        helper.assertTrue(!saved.isDone(), "expected to wait for the server");
        replies.answer(Option.COLOR, 0x123499);
        replies.answer(Option.OPACITY, 55);
        saved.tick(replies);
        helper.assertTrue(saved.isDone() && saved.isAllSaved() && saved.toRevert().isEmpty(), "expected both to be saved");

        ClaimColorPickerSave mixed = new ClaimColorPickerSave(true);
        mixed.sent(colour, true, replies.count(Option.COLOR));
        mixed.sent(opacity, true, replies.count(Option.OPACITY));
        replies.answer(Option.COLOR, 0x123499);
        replies.answer(Option.OPACITY, 40);
        mixed.tick(replies);
        helper.assertTrue(mixed.isDone() && !mixed.isAllSaved(), "expected a refusal not to count as saved");
        helper.assertTrue(mixed.statusOf(Option.COLOR) == Status.SAVED && mixed.statusOf(Option.OPACITY) == Status.REFUSED, "expected the colour saved and the opacity refused");
        List<ClaimColorPickerSave.Line> lines = mixed.lines();
        helper.assertTrue(lines.size() == 2 && lines.get(0).key().endsWith("_refused") && lines.get(0).options().equals(List.of(Option.OPACITY))
                && lines.get(1).key().endsWith("_saved") && lines.get(1).options().equals(List.of(Option.COLOR)), "expected 'refused: opacity' and 'saved: colour', got " + lines);

        ClaimColorPickerSave colourRefused = new ClaimColorPickerSave(true);
        colourRefused.sent(colour, true, replies.count(Option.COLOR));
        replies.answer(Option.COLOR, 0x123456);
        colourRefused.tick(replies);
        helper.assertTrue(colourRefused.statusOf(Option.COLOR) == Status.REFUSED && colourRefused.lines().size() == 1, "expected the colour to be refused");

        ClaimColorPickerSave notSent = new ClaimColorPickerSave(true);
        notSent.sent(opacity, false, replies.count(Option.OPACITY));
        helper.assertTrue(notSent.isDone() && notSent.statusOf(Option.OPACITY) == Status.REFUSED, "expected a value the row did not send to be refused");

        ClaimColorPickerSave silent = new ClaimColorPickerSave(true);
        silent.sent(colour, true, replies.count(Option.COLOR));
        silent.sent(opacity, true, replies.count(Option.OPACITY));
        replies.answer(Option.OPACITY, 55);
        for (int tick = 1; tick < ClaimColorPickerSave.TIMEOUT_TICKS; tick++)
            silent.tick(replies);
        helper.assertTrue(!silent.isDone() && silent.statusOf(Option.OPACITY) == Status.SAVED, "expected to still wait for the colour");
        silent.tick(replies);
        helper.assertTrue(silent.isDone() && silent.statusOf(Option.COLOR) == Status.NO_REPLY && !silent.isAllSaved(), "expected a timeout for the colour");
        helper.assertTrue(silent.toRevert().equals(List.of(colour)), "expected the colour without an answer to be put back");
        helper.assertTrue(silent.lines().get(0).key().endsWith("_no_reply") && silent.lines().get(1).key().endsWith("_saved"), "expected 'no reply: colour', then 'saved: opacity'");

        ClaimColorPickerSave otherPlayer = new ClaimColorPickerSave(false);
        otherPlayer.sent(colour, true, replies.count(Option.COLOR));
        helper.assertTrue(otherPlayer.isDone() && otherPlayer.statusOf(Option.COLOR) == Status.UNCONFIRMED && !otherPlayer.isAllSaved()
                && otherPlayer.toRevert().isEmpty(), "expected another player's config to be reported as sent but not confirmed");
        helper.succeed();
    }

    /** Nothing is written when the config was deleted, replaced or changed on the server while the picker was open. */
    public static void changedConfigIsNotWritten(GameTestHelper helper) {
        ClaimColorPickerModel model = editable(0x123456, 40);
        model.setRed(0);
        helper.assertTrue(ClaimColorPickerSave.isTargetUnchanged(true, 0x123456, 40, model), "expected the unchanged config to be written");
        helper.assertTrue(!ClaimColorPickerSave.isTargetUnchanged(false, 0x123456, 40, model), "expected no write to a deleted or replaced config");
        helper.assertTrue(!ClaimColorPickerSave.isTargetUnchanged(true, 0x654321, 40, model), "expected no write when the colour changed meanwhile");
        helper.assertTrue(!ClaimColorPickerSave.isTargetUnchanged(true, 0x123456, 41, model), "expected no write when the opacity changed meanwhile");
        ClaimColorPickerModel noOpacity = new ClaimColorPickerModel(0x123456, null, null, null, 100, true, true, false);
        helper.assertTrue(ClaimColorPickerSave.isTargetUnchanged(true, 0x123456, null, noOpacity), "expected a hidden opacity not to matter");
        model.rebase(0x003456, 40);
        helper.assertTrue(ClaimColorPickerSave.writes(model).isEmpty(), "expected nothing left to write after the server saved it");
        helper.succeed();
    }

    /**
     * The layout fits without overlaps at GUI scale 4 in an 854 x 480 window (213 x 120), at 1920 x 1080 with scale 4
     * (480 x 270) and at larger sizes, with and without the opacity slider.
     */
    public static void layoutFitsSmallAndLargeScreens(GameTestHelper helper) {
        int[][] sizes = {{213, 120}, {480, 270}, {427, 240}, {320, 180}, {640, 360}, {960, 540}};
        for (int[] size : sizes) {
            for (boolean opacity : new boolean[]{true, false}) {
                ClaimColorPickerLayout layout = ClaimColorPickerLayout.compute(size[0], size[1], opacity);
                List<ClaimColorPickerLayout.Box> boxes = layout.boxes();
                String where = size[0] + "x" + size[1] + (opacity ? " with" : " without") + " opacity";
                helper.assertTrue((layout.opacity != null) == opacity, "expected the opacity slider only with opacity support at " + where);
                for (int i = 0; i < boxes.size(); i++) {
                    helper.assertTrue(boxes.get(i).isInside(size[0], size[1]), "expected box " + i + " " + boxes.get(i) + " inside the screen at " + where);
                    helper.assertTrue(boxes.get(i).w() > 0 && boxes.get(i).h() >= ClaimColorPickerLayout.LINE_HEIGHT, "expected box " + i + " to have room at " + where);
                    for (int j = i + 1; j < boxes.size(); j++)
                        helper.assertTrue(!boxes.get(i).overlaps(boxes.get(j)), "expected boxes " + i + " and " + j + " not to overlap at " + where);
                }
                helper.assertTrue(layout.hex.w() >= 54 && layout.oldPreview.w() >= 20, "expected room for 8 hex digits and the preview at " + where);
            }
        }
        helper.assertTrue(ClaimColorPickerLayout.compute(213, 120, true).compact, "expected the compact layout at 213x120");
        helper.assertTrue(!ClaimColorPickerLayout.compute(480, 270, true).compact, "expected the normal layout at 480x270");
        helper.succeed();
    }

    // ==================== Helpers ====================

    private static ClaimColorPickerModel editable(int colour, int opacity) {
        return new ClaimColorPickerModel(colour, 0x3366CC, null, opacity, 100, true, true, true);
    }

    private static void assertWrites(GameTestHelper helper, ClaimColorPickerModel model, String what, Write... expected) {
        List<Write> writes = ClaimColorPickerSave.writes(model);
        helper.assertTrue(writes.equals(List.of(expected)), "expected the writes " + List.of(expected) + " for " + what + ", got " + writes);
    }

    private static String hex(int value) {
        return String.format("%08X", value);
    }

    private static final class FakeReplies implements ClaimColorPickerSave.Replies {
        private final Map<Option, Integer> counts = new EnumMap<>(Option.class);
        private final Map<Option, Integer> values = new EnumMap<>(Option.class);

        private void answer(Option option, Integer value) {
            counts.merge(option, 1, Integer::sum);
            values.put(option, value);
        }

        @Override
        public int count(Option option) {
            return counts.getOrDefault(option, 0);
        }

        @Override
        public Integer value(Option option) {
            return values.get(option);
        }
    }

}
