/*
 * Open Parties and Claims - adds chunk claims and player parties to Minecraft
 * Copyright (C) 2022-2026, Xaero <xaero1996@gmail.com> and contributors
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

package xaero.pac.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * [Team Claims] A row of the player config screen: the value element of an option, a reset button after it (only while
 * {@code resetVisible} says so) and a background that alternates from row to row. The row is {@link #WIDTH} wide, the
 * value element is {@link #WIDTH} minus the {@link #RESET_SLOT} of the reset button.
 */
public final class ConfigOptionRowListElement extends WidgetListElement<ConfigOptionRowListElement> {

	public static final int WIDTH = 200;
	public static final int RESET_SLOT = 20;
	private static final int RESET_WIDTH = 18;
	private static final int BACKGROUND_EVEN = 0x30000000;
	private static final int BACKGROUND_ODD = 0x60000000;

	private final WidgetListElement<?> valueElement;
	private final BooleanSupplier resetVisible;
	private final Runnable resetAction;
	private Button resetButton;
	private boolean odd;
	//[Team Claims] the claim colour row has a button that opens the colour picker, between the value and the reset button
	public static final int PICKER_SLOT = 20;
	private Consumer<WidgetListScreen> pickerAction;
	private boolean pickerActive;

	public ConfigOptionRowListElement(int h, WidgetListElement<?> valueElement, BooleanSupplier resetVisible, Runnable resetAction) {
		super(WIDTH, h, true, null, valueElement.getTooltip());
		this.valueElement = valueElement;
		this.resetVisible = resetVisible;
		this.resetAction = resetAction;
	}

	public void setOdd(boolean odd) {
		this.odd = odd;
	}

	/**
	 * [Team Claims] Adds the colour picker button; the value element must be {@link #PICKER_SLOT} narrower.
	 *
	 * @param active  false makes it inactive like the value of a read-only row
	 */
	public void setPicker(Consumer<WidgetListScreen> action, boolean active) {
		this.pickerAction = action;
		this.pickerActive = active;
	}

	@Override
	public AbstractWidget screenInit(int x, int y, WidgetListScreen screen, List<EditBox> tickableBoxes) {
		this.x = x;
		this.y = y;
		AbstractWidget widget = valueElement.screenInit(x, y, screen, tickableBoxes);
		Minecraft minecraft = Minecraft.getInstance();
		//the button is always there, render() shows it only while resetVisible says so (the value can change without a relayout)
		resetButton = screen.addRenderableWidget(new ResetButton(x + w - RESET_WIDTH, y, RESET_WIDTH, h, b -> {
			resetAction.run();
			screen.init(minecraft, screen.width, screen.height);
		}));
		resetButton.setTooltip(Tooltip.create(Component.translatable("gui.xaero_pac_config_reset_tooltip")));
		resetButton.visible = resetButton.active = resetVisible.getAsBoolean();
		if(pickerAction != null) {
			Button pickerButton = screen.addRenderableWidget(new PickerButton(x + w - RESET_SLOT - PICKER_SLOT, y, RESET_WIDTH, h, b -> pickerAction.accept(screen)));
			pickerButton.setTooltip(Tooltip.create(Component.translatable("gui.xaero_pac_color_picker_open")));
			pickerButton.active = pickerActive;
		}
		return widget;
	}

	@Override
	public boolean isOver(int mouseX, int mouseY) {
		return valueElement.isOver(mouseX, mouseY);
	}

	@Override
	public void render(GuiGraphics guiGraphics) {
		if(resetButton != null)
			resetButton.visible = resetButton.active = resetVisible.getAsBoolean();
		valueElement.render(guiGraphics);
	}

	@Override
	public void renderRowBackground(GuiGraphics guiGraphics) {
		guiGraphics.fill(x - 2, y - 2, x + w + 2, y + h + 2, odd ? BACKGROUND_ODD : BACKGROUND_EVEN);
	}

	/**
	 * The reset button draws its arrow icon with filled pixels: the "↺" glyph is only in the fallback font, where it comes out tiny.
	 */
	private static final class ResetButton extends Button {

		private static final String[] ICON = {
				"..XXX..X.",
				".X....XXX",
				"X......X.",
				"X......X.",
				"X......X.",
				".X....X..",
				"..XXXX..."
		};

		private ResetButton(int x, int y, int width, int height, OnPress onPress) {
			super(x, y, width, height, Component.translatable("gui.xaero_pac_config_reset_tooltip"), onPress, DEFAULT_NARRATION);
		}

		@Override
		public void renderString(GuiGraphics guiGraphics, Font font, int color) {
			int left = getX() + (getWidth() - ICON[0].length()) / 2;
			int top = getY() + (getHeight() - ICON.length) / 2;
			for(int row = 0; row < ICON.length; row++)
				for(int column = 0; column < ICON[row].length(); column++)
					if(ICON[row].charAt(column) == 'X')
						guiGraphics.fill(left + column, top + row, left + column + 1, top + row + 1, color);
		}

	}

	/**
	 * [Team Claims] The colour picker button draws four coloured squares instead of text.
	 */
	private static final class PickerButton extends Button {

		private static final int[] COLORS = {0xFFFF5555, 0xFF55FF55, 0xFF5599FF, 0xFFFFDD44};

		private PickerButton(int x, int y, int width, int height, OnPress onPress) {
			super(x, y, width, height, Component.translatable("gui.xaero_pac_color_picker_open"), onPress, DEFAULT_NARRATION);
		}

		@Override
		public void renderString(GuiGraphics guiGraphics, Font font, int color) {
			int left = getX() + (getWidth() - 10) / 2;
			int top = getY() + (getHeight() - 10) / 2;
			for(int i = 0; i < COLORS.length; i++) {
				int squareX = left + i % 2 * 5;
				int squareY = top + i / 2 * 5;
				guiGraphics.fill(squareX, squareY, squareX + 5, squareY + 5, active ? COLORS[i] : 0xFF707070);
			}
		}

	}

}
