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

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * [Team Claims] Where the controls of the claim colour picker go, without any GUI code. A screen with room for it gets
 * rows of 20 pixels; a small one (down to about 213 x 120, GUI scale 4 in an 854 x 480 window) gets compact rows of 12.
 * <pre>
 * title
 * R  | H
 * G  | S
 * B  | L
 * opacity            (only with opacity support)
 * hex | automatic | old | new
 * status (3 lines)
 * done | cancel
 * </pre>
 */
public final class ClaimColorPickerLayout {

	public static final int MAX_WIDTH = 300;
	public static final int LINE_HEIGHT = 9;
	public static final int STATUS_LINES = 3;
	private static final int HEX_WIDTH = 58;

	public record Box(int x, int y, int w, int h) {
		public boolean overlaps(Box o) {
			return x < o.x + o.w && o.x < x + w && y < o.y + o.h && o.y < y + h;
		}

		public boolean isInside(int width, int height) {
			return x >= 0 && y >= 0 && x + w <= width && y + h <= height;
		}

		public boolean contains(double px, double py) {
			return px >= x && py >= y && px < x + w && py < y + h;
		}
	}

	public final boolean compact;
	public final Box title;
	public final Box red, green, blue, hue, saturation, lightness;
	@Nullable
	public final Box opacity;
	public final Box hex, automatic, oldPreview, newPreview;
	public final Box status;
	public final Box done, cancel;

	private ClaimColorPickerLayout(int width, int height, boolean opacityShown, boolean compact) {
		this.compact = compact;
		int rowHeight = compact ? 12 : 20;
		int gap = compact ? 1 : 4;
		int panelWidth = Math.min(MAX_WIDTH, width - 8);
		int x = (width - panelWidth) / 2;
		int y = Math.max(0, (height - height(opacityShown, compact)) / 2);
		title = new Box(x, y, panelWidth, LINE_HEIGHT);
		y += LINE_HEIGHT + (compact ? 2 : 6);
		int columnWidth = (panelWidth - gap) / 2;
		int rightX = x + panelWidth - columnWidth;
		red = new Box(x, y, columnWidth, rowHeight);
		hue = new Box(rightX, y, columnWidth, rowHeight);
		y += rowHeight + gap;
		green = new Box(x, y, columnWidth, rowHeight);
		saturation = new Box(rightX, y, columnWidth, rowHeight);
		y += rowHeight + gap;
		blue = new Box(x, y, columnWidth, rowHeight);
		lightness = new Box(rightX, y, columnWidth, rowHeight);
		y += rowHeight + gap;
		if(opacityShown) {
			opacity = new Box(x, y, panelWidth, rowHeight);
			y += rowHeight + gap;
		} else
			opacity = null;
		int automaticWidth = compact ? 72 : 90;
		hex = new Box(x, y, HEX_WIDTH, rowHeight);
		automatic = new Box(x + HEX_WIDTH + gap, y, automaticWidth, rowHeight);
		int previewX = automatic.x + automaticWidth + gap;
		int previewWidth = (x + panelWidth - previewX - 2) / 2;
		oldPreview = new Box(previewX, y, previewWidth, rowHeight);
		newPreview = new Box(x + panelWidth - previewWidth, y, previewWidth, rowHeight);
		y += rowHeight + gap;
		status = new Box(x, y, panelWidth, STATUS_LINES * LINE_HEIGHT);
		y += STATUS_LINES * LINE_HEIGHT + gap;
		done = new Box(x, y, columnWidth, rowHeight);
		cancel = new Box(rightX, y, columnWidth, rowHeight);
	}

	private static int height(boolean opacityShown, boolean compact) {
		int rowHeight = compact ? 12 : 20;
		int gap = compact ? 1 : 4;
		int rows = opacityShown ? 5 : 4;//3 slider rows, opacity, hex
		return LINE_HEIGHT + (compact ? 2 : 6) + rows * (rowHeight + gap) + STATUS_LINES * LINE_HEIGHT + gap + rowHeight;
	}

	/** The layout for a screen of this size (in GUI pixels): normal rows where they fit, otherwise compact ones. */
	public static ClaimColorPickerLayout compute(int width, int height, boolean opacityShown) {
		boolean compact = height < height(opacityShown, false) + 8 || width < 248;
		return new ClaimColorPickerLayout(width, height, opacityShown, compact);
	}

	/** All boxes, in Tab order, for checks. */
	public List<Box> boxes() {
		List<Box> boxes = new ArrayList<>(List.of(title, red, hue, green, saturation, blue, lightness));
		if(opacity != null)
			boxes.add(opacity);
		boxes.addAll(List.of(hex, automatic, oldPreview, newPreview, status, done, cancel));
		return boxes;
	}

}
