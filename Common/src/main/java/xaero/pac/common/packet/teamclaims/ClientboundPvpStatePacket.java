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

package xaero.pac.common.packet.teamclaims;

import net.minecraft.network.FriendlyByteBuf;
import xaero.pac.client.teamclaims.pvp.ClientPvpState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * [Team Claims] Packet 114: the PvP state of the receiving player. Sent after login, on every change (switch, duel
 * requests, duel start/end) and when the combat cooldown of the switch starts, grows by a second or more, or ends.
 * The client only shows it ({@link ClientPvpState}); every action goes through the {@code /pvp} commands, which the
 * server checks.
 */
public class ClientboundPvpStatePacket {

	public static final int MAX_NAME_LENGTH = 32;
	public static final int MAX_INCOMING = 64;
	public static final int MAX_COOLDOWN_SECONDS = 3600;

	/** A player, by id and the name they had when the packet was made. */
	public record PlayerRef(UUID id, String name) {}

	private final boolean pvpEnabled;
	private final boolean toggleAllowed;
	private final int cooldownSecondsLeft;
	private final List<PlayerRef> incomingRequests;
	@Nullable private final PlayerRef outgoingRequest;
	@Nullable private final PlayerRef duelOpponent;

	public ClientboundPvpStatePacket(boolean pvpEnabled, boolean toggleAllowed, int cooldownSecondsLeft,
			List<PlayerRef> incomingRequests, @Nullable PlayerRef outgoingRequest, @Nullable PlayerRef duelOpponent) {
		this.pvpEnabled = pvpEnabled;
		this.toggleAllowed = toggleAllowed;
		this.cooldownSecondsLeft = cooldownSecondsLeft;
		this.incomingRequests = List.copyOf(incomingRequests);
		this.outgoingRequest = outgoingRequest;
		this.duelOpponent = duelOpponent;
	}

	public boolean isPvpEnabled() { return pvpEnabled; }
	public boolean isToggleAllowed() { return toggleAllowed; }
	public int getCooldownSecondsLeft() { return cooldownSecondsLeft; }
	public List<PlayerRef> getIncomingRequests() { return incomingRequests; }
	@Nullable public PlayerRef getOutgoingRequest() { return outgoingRequest; }
	@Nullable public PlayerRef getDuelOpponent() { return duelOpponent; }

	@Override
	public boolean equals(Object o) {
		return o instanceof ClientboundPvpStatePacket p && pvpEnabled == p.pvpEnabled && toggleAllowed == p.toggleAllowed
				&& cooldownSecondsLeft == p.cooldownSecondsLeft && incomingRequests.equals(p.incomingRequests)
				&& java.util.Objects.equals(outgoingRequest, p.outgoingRequest) && java.util.Objects.equals(duelOpponent, p.duelOpponent);
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(pvpEnabled, toggleAllowed, cooldownSecondsLeft, incomingRequests, outgoingRequest, duelOpponent);
	}

	private static void writeRef(FriendlyByteBuf output, PlayerRef ref) {
		output.writeUUID(ref.id());
		TeamClaimsPacketUtil.writeString(output, ref.name(), MAX_NAME_LENGTH);
	}

	private static PlayerRef readRef(FriendlyByteBuf input) {
		return new PlayerRef(input.readUUID(), TeamClaimsPacketUtil.readString(input, MAX_NAME_LENGTH));
	}

	private static void writeNullableRef(FriendlyByteBuf output, @Nullable PlayerRef ref) {
		output.writeBoolean(ref != null);
		if(ref != null)
			writeRef(output, ref);
	}

	@Nullable
	private static PlayerRef readNullableRef(FriendlyByteBuf input) {
		return input.readBoolean() ? readRef(input) : null;
	}

	public static class Codec implements BiConsumer<ClientboundPvpStatePacket, FriendlyByteBuf>, Function<FriendlyByteBuf, ClientboundPvpStatePacket> {

		@Override
		public ClientboundPvpStatePacket apply(FriendlyByteBuf input) {
			try {
				boolean pvpEnabled = input.readBoolean();
				boolean toggleAllowed = input.readBoolean();
				int cooldown = TeamClaimsPacketUtil.readCount(input, MAX_COOLDOWN_SECONDS);
				int count = TeamClaimsPacketUtil.readCount(input, MAX_INCOMING);
				List<PlayerRef> incoming = new ArrayList<>(count);
				for(int i = 0; i < count; i++)
					incoming.add(readRef(input));
				PlayerRef outgoing = readNullableRef(input);
				PlayerRef opponent = readNullableRef(input);
				if(input.readableBytes() != 0)
					return null;
				return new ClientboundPvpStatePacket(pvpEnabled, toggleAllowed, cooldown, incoming, outgoing, opponent);
			} catch(Throwable t) {
				return null;
			}
		}

		@Override
		public void accept(ClientboundPvpStatePacket t, FriendlyByteBuf u) {
			u.writeBoolean(t.pvpEnabled);
			u.writeBoolean(t.toggleAllowed);
			u.writeVarInt(Math.max(0, Math.min(MAX_COOLDOWN_SECONDS, t.cooldownSecondsLeft)));
			int count = Math.min(MAX_INCOMING, t.incomingRequests.size());
			u.writeVarInt(count);
			for(int i = 0; i < count; i++)
				writeRef(u, t.incomingRequests.get(i));
			writeNullableRef(u, t.outgoingRequest);
			writeNullableRef(u, t.duelOpponent);
		}

	}

	public static class ClientHandler implements Consumer<ClientboundPvpStatePacket> {

		@Override
		public void accept(ClientboundPvpStatePacket t) {
			if(t == null)
				return;
			ClientPvpState.INSTANCE.update(t);
		}

	}

}
