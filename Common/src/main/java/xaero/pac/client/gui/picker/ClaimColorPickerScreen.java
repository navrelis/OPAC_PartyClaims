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

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import xaero.pac.client.gui.PlayerConfigScreen;
import xaero.pac.client.gui.TextWidgetListElement;
import xaero.pac.client.claims.xaeromaps.XaeroMap;
import xaero.pac.client.gui.XPACScreen;
import xaero.pac.client.gui.picker.ClaimColorPickerLayout.Box;
import xaero.pac.client.gui.picker.ClaimColorPickerModel.ColorMode;
import xaero.pac.client.gui.picker.ClaimColorPickerModel.HexResult;
import xaero.pac.client.gui.picker.ClaimColorPickerSave.Option;
import xaero.pac.client.gui.picker.ClaimColorPickerSave.Write;
import xaero.pac.client.player.config.PlayerConfigStringableOptionClientStorage;
import xaero.pac.common.claims.util.ClaimColors;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * [Team Claims] The claim colour picker, opened from the claim colour row of the player config screen. It edits the
 * claims colour and the claims opacity of the config the screen shows, and Done writes the changed ones through the
 * rows of that screen (their validators, permission checks and packets). The values and the decisions are in
 * {@link ClaimColorPickerModel} and {@link ClaimColorPickerSave}, the places in {@link ClaimColorPickerLayout}.
 */
public final class ClaimColorPickerScreen extends XPACScreen {

	private static final int TEXT_COLOR = 0xFFE0E0E0;
	private static final int HINT_COLOR = 0xFFFFCC55;
	private static final int WARNING_COLOR = 0xFFFF5555;
	private static final int SUCCESS_COLOR = 0xFF55FF55;
	private static final int VALID_TEXT_COLOR = 0xFFE0E0E0;
	private static final int INVALID_TEXT_COLOR = 0xFFFF5555;
	private static final int CHECKER_LIGHT = 0xFFCCCCCC;
	private static final int CHECKER_DARK = 0xFF8A8A8A;
	private static final int PREVIEW_BORDER = 0xFF000000;
	private static final String KEY = "gui.xaero_pac_color_picker_";

	/**
	 * The config the picker edits: the rows it writes through, the stored values, and whether the config is still the
	 * one it was opened for.
	 *
	 * @param opacityRow      null where the opacity is not shown
	 * @param serverConfirms  false for another player's config, where the server does not answer
	 */
	public record Target(TextWidgetListElement colorRow, @Nullable TextWidgetListElement opacityRow,
						 PlayerConfigStringableOptionClientStorage<Integer> colorOption,
						 @Nullable PlayerConfigStringableOptionClientStorage<Integer> opacityOption,
						 Supplier<Integer> colorNow, Supplier<Integer> opacityNow,
						 BooleanSupplier stillThere, boolean serverConfirms) {
	}

	private record StatusLine(Component text, int color) {
	}

	private final PlayerConfigScreen configScreen;
	private final Target target;
	private final ClaimColorPickerModel model;
	private ClaimColorPickerSave save;
	private boolean wrote;
	private Component problem;
	private ClaimColorPickerLayout layout;
	private final List<ValueSlider> sliders = new ArrayList<>();
	private EditBox hexBox;
	private boolean settingHex;
	private Button automaticButton;
	private Button doneButton;
	private Button cancelButton;
	@Nullable
	private final String mapNoteKey;

	public ClaimColorPickerScreen(PlayerConfigScreen configScreen, Target target, ClaimColorPickerModel model) {
		super(null, configScreen, Component.translatable(KEY + "title"));
		this.configScreen = configScreen;
		this.target = target;
		this.model = model;
		//read once: it doesn't change while the game runs
		this.mapNoteKey = ClaimColorPickerModel.mapNoteKey(model.isOpacityShown(),
				model.isOpacityShown() && XaeroMap.WORLD_MAP.getOpacitySupport() == XaeroMap.OpacitySupport.INACTIVE,
				model.isOpacityShown() && XaeroMap.MINIMAP.getOpacitySupport() == XaeroMap.OpacitySupport.INACTIVE);
	}

	@Override
	protected boolean isTitleShown() {
		return false;//the picker draws its own title, the small layouts have no room for both
	}

	@Override
	protected void init() {
		super.init();
		layout = ClaimColorPickerLayout.compute(width, height, model.isOpacityShown());
		sliders.clear();
		boolean color = model.isColorEditable();
		addSlider(layout.red, "red", 255, "", model::getRed, model::setRed, color);
		addSlider(layout.green, "green", 255, "", model::getGreen, model::setGreen, color);
		addSlider(layout.blue, "blue", 255, "", model::getBlue, model::setBlue, color);
		addSlider(layout.hue, "hue", 360, "", model::getHue, model::setHue, color);
		addSlider(layout.saturation, "saturation", 100, "%", model::getSaturation, model::setSaturation, color);
		addSlider(layout.lightness, "lightness", 100, "%", model::getLightness, model::setLightness, color);
		if(layout.opacity != null)
			addSlider(layout.opacity, "opacity", 100, "%", model::getOpacity, model::setOpacity, model.isOpacityEditable());

		Box hex = layout.hex;
		String hexKey = model.isOpacityShown() ? "hex" : "hex_no_opacity";
		hexBox = new EditBox(font, hex.x() + 1, hex.y() + 1, hex.w() - 2, hex.h() - 2, Component.translatable(KEY + hexKey));
		hexBox.setMaxLength(8);
		hexBox.setFilter(s -> s.matches("^[0-9A-Fa-f]*$"));
		hexBox.setTooltip(Tooltip.create(Component.translatable(KEY + hexKey)));
		setHex();
		hexBox.setResponder(this::onHexTyped);
		addRenderableWidget(hexBox);

		Box automatic = layout.automatic;
		automaticButton = addRenderableWidget(Button.builder(Component.translatable(KEY + "automatic"), b -> onAutomatic())
				.bounds(automatic.x(), automatic.y(), automatic.w(), automatic.h())
				.tooltip(Tooltip.create(Component.translatable(KEY + "automatic_tooltip"))).build());
		doneButton = addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onDone())
				.bounds(layout.done.x(), layout.done.y(), layout.done.w(), layout.done.h()).build());
		cancelButton = addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose())
				.bounds(layout.cancel.x(), layout.cancel.y(), layout.cancel.w(), layout.cancel.h()).build());
		updateActive();
	}

	private void addSlider(Box box, String key, int max, String suffix, IntSupplier getter, IntConsumer setter, boolean editable) {
		ValueSlider slider = new ValueSlider(box, key, max, suffix, getter, setter, editable);
		sliders.add(addRenderableWidget(slider));
	}

	private boolean isIdle() {
		return save == null || save.isDone();
	}

	private void updateActive() {
		boolean idle = isIdle();
		for(ValueSlider slider : sliders)
			slider.active = idle && slider.editable;
		hexBox.setEditable(idle && (model.isColorEditable() || model.isOpacityEditable()));
		automaticButton.active = idle && model.isColorEditable();
		doneButton.active = idle;
		cancelButton.active = idle;//a few seconds at most, so that nothing is left half done
	}

	private void setHex() {
		settingHex = true;
		hexBox.setValue(model.getHex());
		hexBox.setTextColor(VALID_TEXT_COLOR);
		settingHex = false;
	}

	/** After a change: the other controls follow it, old results and problems go away. */
	private void onModelChanged(@Nullable ValueSlider source, boolean fromHex) {
		for(ValueSlider slider : sliders)
			if(slider != source)
				slider.sync();
		if(!fromHex)
			setHex();
		problem = null;
		if(isIdle())
			save = null;
	}

	private void onHexTyped(String text) {
		if(settingHex)
			return;
		HexResult result = model.applyHex(text);
		hexBox.setTextColor(result == HexResult.APPLIED ? VALID_TEXT_COLOR : INVALID_TEXT_COLOR);
		if(result == HexResult.APPLIED) {
			onModelChanged(null, true);
			return;
		}
		problem = result == HexResult.INVALID ?
				Component.translatable(KEY + (model.isOpacityShown() ? "hex_invalid" : "hex_invalid_no_opacity")) :
				Component.translatable(KEY + "status_read_only", Component.translatable(KEY + "option_" + (model.isColorEditable() ? "opacity" : "color")));
	}

	private void onAutomatic() {
		model.setAutomatic();
		onModelChanged(null, false);
	}

	private PlayerConfigStringableOptionClientStorage<Integer> option(Option option) {
		return option == Option.COLOR ? target.colorOption() : target.opacityOption();
	}

	private void onDone() {
		List<Write> writes = ClaimColorPickerSave.writes(model);
		if(writes.isEmpty()) {
			onClose();
			return;
		}
		if(!ClaimColorPickerSave.isTargetUnchanged(target.stillThere().getAsBoolean(), target.colorNow().get(), target.opacityNow().get(), model)) {
			save = null;//the old result would hide the problem
			problem = Component.translatable(KEY + "status_changed");
			return;
		}
		problem = null;
		save = new ClaimColorPickerSave(target.serverConfirms());
		for(Write write : writes) {
			PlayerConfigStringableOptionClientStorage<Integer> option = option(write.option());
			TextWidgetListElement row = write.option() == Option.COLOR ? target.colorRow() : target.opacityRow();
			String text = write.value() == null ? "" : option.getStringWriterCast().apply(write.value());
			int count = option.getServerValueCount();
			save.sent(write, row.setValueAndConfirm(text), count);
		}
		wrote = true;
		if(save.isDone())
			onSaveDone();
		updateActive();
	}

	@Override
	public void tick() {
		super.tick();
		if(save == null || save.isDone())
			return;
		if(!target.stillThere().getAsBoolean()) {//the answers would go to the new config: stop waiting, result unknown
			save.configGone();
			onSaveDone();
			return;
		}
		save.tick(new ClaimColorPickerSave.Replies() {
			@Override
			public int count(Option option) {
				return option(option).getServerValueCount();
			}

			@Override
			public Integer value(Option option) {
				return option(option).getValue();
			}
		});
		if(save.isDone())
			onSaveDone();
	}

	private void onSaveDone() {
		boolean stillThere = target.stillThere().getAsBoolean();
		if(stillThere)//a replaced config already has the server's values
			for(Write write : save.toRevert())
				option(write.option()).setCastValue(write.before());
		if(save.isAllSaved()) {
			configScreen.refresh();//back to the config screen, rebuilt from the saved values
			return;
		}
		if(stillThere)//never from the storage of a replaced config; Done refuses to write to it anyway
			model.rebase(target.colorNow().get(), target.opacityNow().get());
		updateActive();
	}

	/** Cancel and Escape: nothing more is written; after a write the config screen is rebuilt from the stored values. */
	@Override
	public void onClose() {
		if(!isIdle())
			return;
		if(wrote)
			configScreen.refresh();
		else
			minecraft.setScreen(configScreen);
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partial) {
		super.render(guiGraphics, mouseX, mouseY, partial);
		guiGraphics.drawCenteredString(font, title, width / 2, layout.title.y(), TEXT_COLOR);
		renderPreview(guiGraphics, layout.oldPreview, model.getOldPreviewRgb(), model.getOldPreviewOpacity());
		renderPreview(guiGraphics, layout.newPreview, model.getNewPreviewRgb(), model.getNewPreviewOpacity());
		if(layout.oldPreview.contains(mouseX, mouseY))
			setTooltipForNextRenderPass(Component.translatable(KEY + "old"));
		else if(layout.newPreview.contains(mouseX, mouseY))
			setTooltipForNextRenderPass(Component.translatable(KEY + "new"));
		int y = layout.status.y();
		int linesLeft = ClaimColorPickerLayout.STATUS_LINES;
		for(StatusLine line : statusLines()) {
			for(FormattedCharSequence part : font.split(line.text(), layout.status.w())) {
				if(linesLeft-- <= 0)
					return;
				guiGraphics.drawString(font, part, layout.status.x(), y, line.color());
				y += ClaimColorPickerLayout.LINE_HEIGHT;
			}
		}
	}

	/** The colour on a checkerboard, so that the opacity shows; the automatic colour that is not known is "Auto". */
	private void renderPreview(GuiGraphics guiGraphics, Box box, @Nullable Integer rgb, int opacity) {
		int cell = layout.compact ? 3 : 5;
		for(int cy = 0; cy * cell < box.h(); cy++)
			for(int cx = 0; cx * cell < box.w(); cx++) {
				int x0 = box.x() + cx * cell;
				int y0 = box.y() + cy * cell;
				guiGraphics.fill(x0, y0, Math.min(x0 + cell, box.x() + box.w()), Math.min(y0 + cell, box.y() + box.h()),
						(cx + cy) % 2 == 0 ? CHECKER_LIGHT : CHECKER_DARK);
			}
		if(rgb != null)
			guiGraphics.fill(box.x(), box.y(), box.x() + box.w(), box.y() + box.h(), ClaimColors.opacityToAlpha(opacity) << 24 | rgb);
		else
			guiGraphics.drawCenteredString(font, Component.translatable(KEY + "auto_short"), box.x() + box.w() / 2, box.y() + (box.h() - 8) / 2, TEXT_COLOR);
		guiGraphics.renderOutline(box.x(), box.y(), box.w(), box.h(), PREVIEW_BORDER);
	}

	private List<StatusLine> statusLines() {
		List<StatusLine> lines = new ArrayList<>();
		if(!isIdle()) {
			lines.add(new StatusLine(Component.translatable(KEY + "status_waiting"), HINT_COLOR));
			return lines;
		}
		if(save != null) {
			for(ClaimColorPickerSave.Line line : save.lines()) {
				MutableComponent names = optionNames(line.options());
				int color = line.key().endsWith("_saved") ? SUCCESS_COLOR : line.key().endsWith("_unconfirmed") || line.key().endsWith("_unknown") ? HINT_COLOR : WARNING_COLOR;
				lines.add(new StatusLine(Component.translatable(line.key(), names), color));
			}
			return lines;
		}
		if(problem != null) {
			lines.add(new StatusLine(problem, WARNING_COLOR));
			return lines;
		}
		if(model.getColorMode() == ColorMode.AUTOMATIC)
			lines.add(new StatusLine(Component.translatable(KEY + "status_automatic"), TEXT_COLOR));
		else if(model.getColorMode() == ColorMode.INHERITED)
			lines.add(new StatusLine(Component.translatable(KEY + "status_inherited"), TEXT_COLOR));
		List<Option> readOnly = new ArrayList<>();//one line for both, so that the status lines are enough
		if(!model.isColorEditable())
			readOnly.add(Option.COLOR);
		if(model.isOpacityShown() && !model.isOpacityEditable())
			readOnly.add(Option.OPACITY);
		if(!readOnly.isEmpty())
			lines.add(new StatusLine(Component.translatable(KEY + "status_read_only", optionNames(readOnly)), HINT_COLOR));
		if(model.isOpacityShown() && model.isOpacityInherited())
			lines.add(new StatusLine(Component.translatable(KEY + "status_opacity_inherited"), TEXT_COLOR));
		if(mapNoteKey != null)//last: only shown while there is room, never instead of another line
			lines.add(new StatusLine(Component.translatable(mapNoteKey), HINT_COLOR));
		return lines;
	}

	private static MutableComponent optionNames(List<Option> options) {
		MutableComponent names = Component.empty();
		for(int i = 0; i < options.size(); i++) {
			if(i > 0)
				names.append(", ");
			names.append(Component.translatable(KEY + "option_" + options.get(i).name().toLowerCase()));
		}
		return names;
	}

	/**
	 * A slider of whole numbers from 0 to a maximum. The arrow keys move it by 1 (by 10 with Shift), and narration
	 * reads the full name.
	 */
	private final class ValueSlider extends AbstractSliderButton {

		private final Component shortName;
		private final Component fullName;
		private final int max;
		private final String suffix;
		private final IntSupplier getter;
		private final IntConsumer setter;
		private final boolean editable;

		private ValueSlider(Box box, String key, int max, String suffix, IntSupplier getter, IntConsumer setter, boolean editable) {
			super(box.x(), box.y(), box.w(), box.h(), Component.empty(), 0);
			this.shortName = Component.translatable(KEY + key + "_short");
			this.fullName = Component.translatable(KEY + key);
			this.max = max;
			this.suffix = suffix;
			this.getter = getter;
			this.setter = setter;
			this.editable = editable;
			setTooltip(Tooltip.create(fullName));
			sync();
		}

		private void sync() {
			value = getter.getAsInt() / (double) max;
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.empty().append(shortName).append(": " + getter.getAsInt() + suffix));
		}

		@Override
		protected void applyValue() {
			int newValue = (int) Math.round(value * max);
			if(newValue != getter.getAsInt()) {
				setter.accept(newValue);
				onModelChanged(this, false);
			}
			updateMessage();
		}

		@Override
		public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
			if(active && (keyCode == InputConstants.KEY_LEFT || keyCode == InputConstants.KEY_RIGHT)) {
				int step = (hasShiftDown() ? 10 : 1) * (keyCode == InputConstants.KEY_LEFT ? -1 : 1);
				value = Math.max(0, Math.min(max, getter.getAsInt() + step)) / (double) max;
				applyValue();
				return true;
			}
			return super.keyPressed(keyCode, scanCode, modifiers);
		}

		@Override
		protected MutableComponent createNarrationMessage() {
			return Component.translatable("gui.narrate.slider", Component.empty().append(fullName).append(": " + getter.getAsInt() + suffix));
		}

	}

}
