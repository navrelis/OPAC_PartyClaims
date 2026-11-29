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

package xaero.pac.common.claims.util;

import javax.annotation.Nullable;

/**
 * [Team Claims] Claim colour and claim opacity helpers shared by the colour picker, the maps and the sync.
 * <p>
 * The claims colour option keeps its old meaning: an RGB int, 0 = automatic colour, the top byte never affects
 * transparency. The opacity is a separate option, 0 to 100 %, where a missing value means 100 %.
 */
public final class ClaimColors {

	public static final int FULL_OPACITY = 100;
	/** The colour stored for opaque black, which would otherwise be 0, the automatic colour. */
	public static final int BLACK_NOT_AUTOMATIC = 0x010101;

	private ClaimColors() {}

	/** The colour value the picker writes for a picked RGB colour: the RGB part, with black as 010101. */
	public static int colorToStore(int rgb) {
		rgb &= 0xFFFFFF;
		return rgb == 0 ? BLACK_NOT_AUTOMATIC : rgb;
	}

	/** A stored or received opacity, null (not set or not sent) as 100 %, clamped to 0 - 100. */
	public static int effectiveOpacity(@Nullable Integer opacity) {
		if(opacity == null)
			return FULL_OPACITY;
		return Math.max(0, Math.min(FULL_OPACITY, opacity));
	}

	/** The alpha byte (0 - 255) of an opacity in percent. */
	public static int opacityToAlpha(int opacity) {
		return Math.round(effectiveOpacity(opacity) * 255 / 100f);
	}

	/** The opacity in percent of an alpha byte (0 - 255). */
	public static int alphaToOpacity(int alpha) {
		return Math.round((alpha & 255) * 100 / 255f);
	}

	/** A map's own opacity setting (percent) multiplied by the claim's opacity (percent). */
	public static int scaleOpacity(int mapOpacity, int claimOpacity) {
		return Math.round(mapOpacity * effectiveOpacity(claimOpacity) / 100f);
	}

	/**
	 * The text of the picker's hex field: RRGGBB at 100 %, otherwise AARRGGBB with the opacity as alpha.
	 */
	public static String toPickerHex(int rgb, int opacity) {
		rgb &= 0xFFFFFF;
		if(effectiveOpacity(opacity) == FULL_OPACITY)
			return String.format("%06X", rgb);
		return String.format("%02X%06X", opacityToAlpha(opacity), rgb);
	}

	/**
	 * Parses the picker's hex field. 1 to 6 digits are an RGB colour (the opacity stays as it is), 8 digits are
	 * AARRGGBB. Returns {@code {rgb, opacity}} with opacity -1 when the text has none, or null when invalid.
	 */
	@Nullable
	public static int[] parsePickerHex(String text) {
		if(text == null || !text.matches("^[0-9A-Fa-f]{1,6}$|^[0-9A-Fa-f]{8}$"))
			return null;
		long value = Long.parseLong(text, 16);
		int rgb = (int) (value & 0xFFFFFF);
		int opacity = text.length() == 8 ? alphaToOpacity((int) (value >>> 24)) : -1;
		return new int[]{rgb, opacity};
	}

	/** RGB (0xRRGGBB) to HSL: hue 0 - 360, saturation and lightness 0 - 1. */
	public static float[] rgbToHsl(int rgb) {
		float r = (rgb >> 16 & 255) / 255f;
		float g = (rgb >> 8 & 255) / 255f;
		float b = (rgb & 255) / 255f;
		float max = Math.max(r, Math.max(g, b));
		float min = Math.min(r, Math.min(g, b));
		float l = (max + min) / 2;
		float d = max - min;
		if(d == 0)
			return new float[]{0, 0, l};
		float s = d / (1 - Math.abs(2 * l - 1));
		float h;
		if(max == r)
			h = ((g - b) / d) % 6;
		else if(max == g)
			h = (b - r) / d + 2;
		else
			h = (r - g) / d + 4;
		h *= 60;
		if(h < 0)
			h += 360;
		return new float[]{h, Math.min(1, s), l};
	}

	/** HSL (hue 0 - 360, saturation and lightness 0 - 1) to RGB (0xRRGGBB). */
	public static int hslToRgb(float h, float s, float l) {
		h = ((h % 360) + 360) % 360;
		float c = (1 - Math.abs(2 * l - 1)) * s;
		float x = c * (1 - Math.abs((h / 60) % 2 - 1));
		float m = l - c / 2;
		float r, g, b;
		if(h < 60) { r = c; g = x; b = 0; }
		else if(h < 120) { r = x; g = c; b = 0; }
		else if(h < 180) { r = 0; g = c; b = x; }
		else if(h < 240) { r = 0; g = x; b = c; }
		else if(h < 300) { r = x; g = 0; b = c; }
		else { r = c; g = 0; b = x; }
		return toByte(r + m) << 16 | toByte(g + m) << 8 | toByte(b + m);
	}

	private static int toByte(float channel) {
		return Math.max(0, Math.min(255, Math.round(channel * 255)));
	}

}
