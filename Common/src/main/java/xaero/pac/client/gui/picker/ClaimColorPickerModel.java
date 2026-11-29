/*
 * Open Parties and Claims - adds chunk claims and player parties to Minecraft
 * Copyright (C) 2026, Xaero <xaero1996@gmail.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of version 3 of the GNU Lesser General Public License
 * (LGPL-3.0-only) as published by the Free Software Foundation.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received copies of the GNU Lesser General Public License
 * and the GNU General Public License along with this program.
 * If not, see <https://www.gnu.org/licenses/>.
 */

package xaero.pac.client.gui.picker;

import xaero.pac.common.claims.util.ClaimColors;
import xaero.pac.common.claims.util.ClaimsConstants;
import xaero.pac.common.server.player.config.api.PlayerConfigType;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * [Team Claims] The values of the claim colour picker, without any GUI code.
 * <p>
 * The colour is a stored value (0xRRGGBB), the automatic colour (stored 0) or, in a sub-config, inherited from the main
 * config (stored null). The opacity is 0 - 100 or inherited (null). The RGB value is the colour; the HSL values are kept
 * next to it, so that grey, black and white keep the hue and saturation the player chose. Values that cannot be edited
 * never change.
 */
public final class ClaimColorPickerModel {

	public enum ColorMode { VALUE, AUTOMATIC, INHERITED }

	public enum HexResult { APPLIED, INVALID, NOT_EDITABLE }

	private final boolean colorEditable;
	private final boolean opacityEditable;
	private final boolean opacityShown;
	@Nullable
	private final Integer usedAutomaticColor;
	@Nullable
	private final Integer inheritedColor;
	private final int inheritedOpacity;

	private Integer startColor;
	private Integer startOpacity;

	private ColorMode colorMode;
	private int rgb;
	private float hue;
	private float saturation;
	private float lightness;
	private Integer opacity;

	/**
	 * @param startColor          the stored colour: null inherited, 0 automatic, else the colour (the top byte is ignored)
	 * @param usedAutomaticColor  the colour that is really used for the automatic colour, null if not known
	 * @param inheritedColor      the colour shown while the colour is inherited, null if not known
	 * @param startOpacity        the stored opacity, null inherited
	 * @param inheritedOpacity    the opacity shown while the opacity is inherited
	 * @param opacityShown        whether the opacity can be shown at all (the server supports it and the row exists)
	 */
	public ClaimColorPickerModel(@Nullable Integer startColor, @Nullable Integer usedAutomaticColor, @Nullable Integer inheritedColor,
								 @Nullable Integer startOpacity, int inheritedOpacity,
								 boolean colorEditable, boolean opacityEditable, boolean opacityShown) {
		this.usedAutomaticColor = usedAutomaticColor;
		this.inheritedColor = inheritedColor;
		this.inheritedOpacity = ClaimColors.effectiveOpacity(inheritedOpacity);
		this.colorEditable = colorEditable;
		this.opacityShown = opacityShown;
		this.opacityEditable = opacityShown && opacityEditable;
		this.startColor = startColor;
		this.startOpacity = startOpacity;
		colorMode = modeOf(startColor);
		rgb = shownRgb(colorMode, startColor);
		float[] hsl = ClaimColors.rgbToHsl(rgb);
		hue = hsl[0];
		saturation = hsl[1];
		lightness = hsl[2];
		opacity = startOpacity;
	}

	private static ColorMode modeOf(Integer color) {
		return color == null ? ColorMode.INHERITED : color == 0 ? ColorMode.AUTOMATIC : ColorMode.VALUE;
	}

	private int shownRgb(ColorMode mode, Integer color) {
		Integer shown = switch(mode) {
			case VALUE -> color;
			case AUTOMATIC -> usedAutomaticColor;
			case INHERITED -> inheritedColor;
		};
		return shown == null ? 0x808080 : shown & 0xFFFFFF;
	}

	// ---- reading ----

	public ColorMode getColorMode() {
		return colorMode;
	}

	/** The colour of the sliders and the hex field. */
	public int getRgb() {
		return rgb;
	}

	public int getRed() {
		return rgb >> 16 & 255;
	}

	public int getGreen() {
		return rgb >> 8 & 255;
	}

	public int getBlue() {
		return rgb & 255;
	}

	/** The hue slider's value, 0 - 360. */
	public int getHue() {
		return Math.round(hue);
	}

	/** The saturation slider's value, 0 - 100. */
	public int getSaturation() {
		return Math.round(saturation * 100);
	}

	/** The lightness slider's value, 0 - 100. */
	public int getLightness() {
		return Math.round(lightness * 100);
	}

	/** The opacity shown (0 - 100): the stored one, or the inherited one. */
	public int getOpacity() {
		return opacity == null ? inheritedOpacity : ClaimColors.effectiveOpacity(opacity);
	}

	public boolean isOpacityInherited() {
		return opacity == null;
	}

	public boolean isColorEditable() {
		return colorEditable;
	}

	public boolean isOpacityEditable() {
		return opacityEditable;
	}

	public boolean isOpacityShown() {
		return opacityShown;
	}

	/** The text of the hex field: RRGGBB, or AARRGGBB below 100 % opacity. */
	public String getHex() {
		return ClaimColors.toPickerHex(rgb, opacityShown ? getOpacity() : ClaimColors.FULL_OPACITY);
	}

	/** The new colour of the preview, null when it is the automatic colour and that is not known. */
	@Nullable
	public Integer getNewPreviewRgb() {
		return colorMode == ColorMode.AUTOMATIC && usedAutomaticColor == null ? null : rgb;
	}

	/** The old colour of the preview, null when it is the automatic colour and that is not known. */
	@Nullable
	public Integer getOldPreviewRgb() {
		ColorMode mode = modeOf(startColor);
		if(mode == ColorMode.AUTOMATIC && usedAutomaticColor == null || mode == ColorMode.INHERITED && inheritedColor == null)
			return null;
		return shownRgb(mode, startColor);
	}

	public int getOldPreviewOpacity() {
		return opacityShown ? (startOpacity == null ? inheritedOpacity : ClaimColors.effectiveOpacity(startOpacity)) : ClaimColors.FULL_OPACITY;
	}

	public int getNewPreviewOpacity() {
		return opacityShown ? getOpacity() : ClaimColors.FULL_OPACITY;
	}

	// ---- changing ----

	public void setRed(int value) {
		setRgb(clampByte(value) << 16 | rgb & 0x00FFFF);
	}

	public void setGreen(int value) {
		setRgb(clampByte(value) << 8 | rgb & 0xFF00FF);
	}

	public void setBlue(int value) {
		setRgb(clampByte(value) | rgb & 0xFFFF00);
	}

	/** A new RGB colour; the HSL values follow it, except the hue and saturation of grey, black and white. */
	public void setRgb(int value) {
		value &= 0xFFFFFF;
		if(!colorEditable || value == rgb && colorMode == ColorMode.VALUE)
			return;
		rgb = value;
		colorMode = ColorMode.VALUE;
		float[] hsl = ClaimColors.rgbToHsl(rgb);
		if(hsl[1] != 0) {//grey, black and white have no hue or saturation of their own
			hue = hsl[0];
			saturation = hsl[1];
		}
		lightness = hsl[2];
	}

	public void setHue(int value) {
		setHsl(Math.max(0, Math.min(360, value)), saturation, lightness);
	}

	public void setSaturation(int value) {
		setHsl(hue, Math.max(0, Math.min(100, value)) / 100f, lightness);
	}

	public void setLightness(int value) {
		setHsl(hue, saturation, Math.max(0, Math.min(100, value)) / 100f);
	}

	private void setHsl(float h, float s, float l) {
		if(!colorEditable)
			return;
		hue = h;
		saturation = s;
		lightness = l;
		rgb = ClaimColors.hslToRgb(h, s, l);
		colorMode = ColorMode.VALUE;
	}

	public void setOpacity(int value) {
		if(!opacityEditable)
			return;
		opacity = Math.max(0, Math.min(ClaimColors.FULL_OPACITY, value));
	}

	/**
	 * The colour that the automatic colour (stored 0) of a config really is, as far as the client can know it. Global
	 * configs use a constant. The default player config has none of its own: each player who uses it gets their own.
	 * Player and party claims configs: the colour of the claim info, which the client only knows while the main colour
	 * is automatic (a sub-config's automatic colour is the main config's one).
	 *
	 * @param mainColor       the main config's stored colour
	 * @param claimInfoColor  the claims colour of the claim info of the config's player or party owner, null if the client
	 *                        has none; only read while the main colour is 0
	 * @return null if not known
	 */
	@Nullable
	public static Integer usedAutomaticColor(PlayerConfigType type, @Nullable Integer mainColor, Supplier<Integer> claimInfoColor) {
		if(type == PlayerConfigType.DEFAULT_PLAYER)
			return null;
		if(type.isGlobal())
			return ClaimsConstants.GLOBAL_CLAIM_DEFAULT_COLOR;
		if(mainColor == null || mainColor != 0)
			return null;
		Integer used = claimInfoColor.get();
		if(used == null || (used & 0xFFFFFF) == 0)
			return null;
		return used & 0xFFFFFF;
	}

	/**
	 * The note for installed maps of Xaero that draw every claim at 100 % (their claim opacity mixin is not active).
	 *
	 * @return the translation key, null for no note (no such map, or the opacity is not shown at all)
	 */
	@Nullable
	public static String mapNoteKey(boolean opacityShown, boolean worldMapInactive, boolean minimapInactive) {
		if(!opacityShown || !worldMapInactive && !minimapInactive)
			return null;
		return "gui.xaero_pac_color_picker_map_note_" + (!minimapInactive ? "world_map" : !worldMapInactive ? "minimap" : "both");
	}

	/** Selects the automatic colour; the sliders show the colour that is really used, if it is known. */
	public void setAutomatic() {
		if(!colorEditable)
			return;
		colorMode = ColorMode.AUTOMATIC;
		if(usedAutomaticColor != null) {
			setRgb(usedAutomaticColor);
			colorMode = ColorMode.AUTOMATIC;
		}
	}

	/**
	 * Applies the text of the hex field (see {@link ClaimColors#parsePickerHex}). Invalid text changes nothing. An
	 * 8-digit text is only valid where the opacity is shown, and it may only change values that can be edited: an
	 * 8-digit text without opacity support is invalid, so that its alpha is never silently dropped.
	 */
	public HexResult applyHex(String text) {
		int[] parsed = ClaimColors.parsePickerHex(text);
		if(parsed == null)
			return HexResult.INVALID;
		boolean hasOpacity = parsed[1] >= 0;
		if(hasOpacity && !opacityShown)
			return HexResult.INVALID;
		boolean rgbChange = parsed[0] != rgb;
		boolean opacityChange = hasOpacity && parsed[1] != getOpacity();
		if(rgbChange && !colorEditable || opacityChange && !opacityEditable)
			return HexResult.NOT_EDITABLE;
		if(rgbChange)
			setRgb(parsed[0]);
		if(opacityChange)
			setOpacity(parsed[1]);
		return HexResult.APPLIED;
	}

	private static int clampByte(int value) {
		return Math.max(0, Math.min(255, value));
	}

	// ---- what Done writes ----

	/** The colour value to store: the picked colour (black as 010101), 0 for automatic, null for inherited. */
	@Nullable
	public Integer getColorToStore() {
		return switch(colorMode) {
			case VALUE -> ClaimColors.colorToStore(rgb);
			case AUTOMATIC -> 0;
			case INHERITED -> null;
		};
	}

	/** The opacity to store, null for inherited. */
	@Nullable
	public Integer getOpacityToStore() {
		return opacity;
	}

	/**
	 * Whether Done writes the colour: only if it can be edited and differs from the stored value. A stored value
	 * with a top byte (an old 8-digit value) that the player did not change is not written.
	 */
	public boolean isColorChanged() {
		if(!colorEditable)
			return false;
		if(colorMode != modeOf(startColor))
			return true;
		return colorMode == ColorMode.VALUE && rgb != (startColor & 0xFFFFFF) && ClaimColors.colorToStore(rgb) != startColor;
	}

	/** Whether Done writes the opacity: only where it is shown and can be edited, and differs from the stored value. */
	public boolean isOpacityChanged() {
		return opacityEditable && !Objects.equals(opacity, startOpacity);
	}

	@Nullable
	public Integer getStartColor() {
		return startColor;
	}

	@Nullable
	public Integer getStartOpacity() {
		return startOpacity;
	}

	/** After a save, the values the server now has become the old values; the picked values stay. */
	public void rebase(@Nullable Integer storedColor, @Nullable Integer storedOpacity) {
		startColor = storedColor;
		startOpacity = storedOpacity;
	}

}
