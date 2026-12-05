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
import java.util.Objects;

/**
 * [Team Claims] What the claim colour picker's Done writes and what came of it, without any GUI code.
 * <p>
 * Done writes only the options that changed, each through the config screen's own row (one option per packet, as the
 * rows do). The server answers a write with the option's value: the written value when it was saved, the old value
 * when it was refused. A write without an answer runs into a timeout. Changes to another player's config are never
 * answered by the server, so they are reported as sent but not confirmed. When the config is replaced while a write
 * waits for its answer, the result of that write is unknown.
 */
public final class ClaimColorPickerSave {

	public enum Option { COLOR, OPACITY }

	public enum Status { WAITING, SAVED, REFUSED, NO_REPLY, UNCONFIRMED, UNKNOWN }

	/** About 5 seconds. */
	public static final int TIMEOUT_TICKS = 100;

	/** A value to write. {@code before} is the stored value before the write. */
	public record Write(Option option, @Nullable Integer value, @Nullable Integer before) {
	}

	/** What the screen can read from the client's config storage. */
	public interface Replies {
		/** How many values the server has sent for the option so far. */
		int count(Option option);

		/** The option's value in the client's storage. */
		@Nullable
		Integer value(Option option);
	}

	/** A line of the result: a translation key and the options it names. */
	public record Line(String key, List<Option> options) {
	}

	private static final class Pending {
		private final Write write;
		private final int countAtSend;
		private Status status;

		private Pending(Write write, int countAtSend, Status status) {
			this.write = write;
			this.countAtSend = countAtSend;
			this.status = status;
		}
	}

	private final boolean serverConfirms;
	private final List<Pending> pending = new ArrayList<>();
	private int ticks;

	/**
	 * @param serverConfirms  false for another player's config, where the server never answers
	 */
	public ClaimColorPickerSave(boolean serverConfirms) {
		this.serverConfirms = serverConfirms;
	}

	/** The writes of Done: only the options that can be edited and changed, the colour first. */
	public static List<Write> writes(ClaimColorPickerModel model) {
		List<Write> writes = new ArrayList<>();
		if(model.isColorChanged())
			writes.add(new Write(Option.COLOR, model.getColorToStore(), model.getStartColor()));
		if(model.isOpacityChanged())
			writes.add(new Write(Option.OPACITY, model.getOpacityToStore(), model.getStartOpacity()));
		return writes;
	}

	/**
	 * Whether Done may write: the config is still the one the picker was opened for (not deleted, replaced or being
	 * synced) and still has the values the picker started from. Otherwise nothing is written.
	 */
	public static boolean isTargetUnchanged(boolean configStillThere, @Nullable Integer colorNow, @Nullable Integer opacityNow, ClaimColorPickerModel model) {
		return configStillThere
				&& Objects.equals(colorNow, model.getStartColor())
				&& (!model.isOpacityShown() || Objects.equals(opacityNow, model.getStartOpacity()));
	}

	/**
	 * Notes a write.
	 *
	 * @param sent        whether the row sent it (false when the row's validator refused the value)
	 * @param countAtSend {@link Replies#count} right before it was sent
	 */
	public void sent(Write write, boolean sent, int countAtSend) {
		Status status = !sent ? Status.REFUSED : serverConfirms ? Status.WAITING : Status.UNCONFIRMED;
		pending.add(new Pending(write, countAtSend, status));
	}

	/** Checks for answers once per client tick. */
	public void tick(Replies replies) {
		if(isDone())
			return;
		ticks++;
		for(Pending p : pending) {
			if(p.status != Status.WAITING)
				continue;
			if(replies.count(p.write.option()) > p.countAtSend)
				p.status = Objects.equals(replies.value(p.write.option()), p.write.value()) ? Status.SAVED : Status.REFUSED;
			else if(ticks >= TIMEOUT_TICKS)
				p.status = Status.NO_REPLY;
		}
	}

	/**
	 * The config is no longer the one written to (deleted, replaced or being synced): stops waiting at once. The writes
	 * still waiting get an unknown result; their answers would go to the new config, which already has the server's
	 * values, so nothing is put back. Writes that were already answered keep their result.
	 */
	public void configGone() {
		for(Pending p : pending)
			if(p.status == Status.WAITING)
				p.status = Status.UNKNOWN;
	}

	public boolean isDone() {
		for(Pending p : pending)
			if(p.status == Status.WAITING)
				return false;
		return true;
	}

	public boolean isAllSaved() {
		for(Pending p : pending)
			if(p.status != Status.SAVED)
				return false;
		return true;
	}

	@Nullable
	public Status statusOf(Option option) {
		for(Pending p : pending)
			if(p.write.option() == option)
				return p.status;
		return null;
	}

	/**
	 * The writes without an answer. The screen puts their old value back into the client's storage, so that nothing
	 * looks saved that may not be (an answer that comes later still sets the server's value).
	 */
	public List<Write> toRevert() {
		List<Write> result = new ArrayList<>();
		for(Pending p : pending)
			if(p.status == Status.NO_REPLY)
				result.add(p.write);
		return result;
	}

	/** The result, one line per kind of answer, in a fixed order. */
	public List<Line> lines() {
		List<Line> lines = new ArrayList<>();
		addLine(lines, Status.REFUSED, "gui.xaero_pac_color_picker_result_refused");
		addLine(lines, Status.NO_REPLY, "gui.xaero_pac_color_picker_result_no_reply");
		addLine(lines, Status.UNKNOWN, "gui.xaero_pac_color_picker_result_unknown");
		addLine(lines, Status.UNCONFIRMED, "gui.xaero_pac_color_picker_result_unconfirmed");
		addLine(lines, Status.SAVED, "gui.xaero_pac_color_picker_result_saved");
		return lines;
	}

	private void addLine(List<Line> lines, Status status, String key) {
		List<Option> options = new ArrayList<>();
		for(Pending p : pending)
			if(p.status == status)
				options.add(p.write.option());
		if(!options.isEmpty())
			lines.add(new Line(key, options));
	}

}
