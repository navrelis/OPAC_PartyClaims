package xaero.pac.client.gui.hub;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import xaero.pac.client.command.util.CommandUtil;
import xaero.pac.client.gui.party.PartyRules;
import xaero.pac.client.teamclaims.pvp.ClientPvpState;
import xaero.pac.common.packet.teamclaims.ClientboundPvpStatePacket.PlayerRef;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * [Team Claims] What the hub shows of the PvP state ({@link ClientPvpState}) and the {@code /pvp} commands its buttons
 * send. The screens read the state every tick, so they follow each new state packet by themselves.
 */
public final class PvpHubLogic {

	/**
	 * The duel button(s) of a party member row.
	 */
	public enum DuelAction {
		NONE,
		/** "Duel": challenge the member. */
		CHALLENGE,
		/** "Duel", disabled: the player is in a duel or already challenged someone else. */
		CHALLENGE_BLOCKED,
		/** "Cancel request": the player challenged this member. */
		CANCEL_REQUEST,
		/** "Accept" and "Decline": this member challenged the player. */
		ANSWER,
		/** "End duel": the player is dueling this member. */
		END
	}

	private PvpHubLogic() {
	}

	public static DuelAction getDuelAction(ClientPvpState pvp, UUID memberId, String memberName, boolean self, boolean online) {
		if(!pvp.isKnown() || self || !PartyRules.isSafePlayerName(memberName))
			return DuelAction.NONE;
		PlayerRef opponent = pvp.getDuelOpponent();
		if(opponent != null && opponent.id().equals(memberId))
			return DuelAction.END;
		PlayerRef outgoing = pvp.getOutgoingRequest();
		if(outgoing != null && outgoing.id().equals(memberId))
			return DuelAction.CANCEL_REQUEST;
		for(PlayerRef incoming : pvp.getIncomingRequests())
			if(incoming.id().equals(memberId))
				return DuelAction.ANSWER;
		if(!online)
			return DuelAction.NONE;
		return opponent != null || outgoing != null ? DuelAction.CHALLENGE_BLOCKED : DuelAction.CHALLENGE;
	}

	/**
	 * Gets the line about the duel of the player: the running duel, else the own challenge, else the challenges
	 * received; null when there is none.
	 */
	@Nullable
	public static Component getDuelStatus(ClientPvpState pvp) {
		PlayerRef opponent = pvp.getDuelOpponent();
		if(opponent != null)
			return Component.translatable("gui.xaero_pac_hub_pvp_status_dueling", opponent.name());
		PlayerRef outgoing = pvp.getOutgoingRequest();
		if(outgoing != null)
			return Component.translatable("gui.xaero_pac_hub_pvp_status_challenged", outgoing.name());
		if(!pvp.getIncomingRequests().isEmpty()) {
			StringBuilder names = new StringBuilder();
			for(PlayerRef incoming : pvp.getIncomingRequests())
				names.append(names.isEmpty() ? "" : ", ").append(incoming.name());
			return Component.translatable("gui.xaero_pac_hub_pvp_status_request_from", names.toString());
		}
		return null;
	}

	public static void sendToggle(Minecraft minecraft, boolean enable) {
		send(minecraft, enable ? "pvp on" : "pvp off");
	}

	public static void sendChallenge(Minecraft minecraft, String name) {
		if(PartyRules.isSafePlayerName(name))
			send(minecraft, "pvp duel " + name);
	}

	public static void sendAnswer(Minecraft minecraft, String name, boolean accept) {
		if(PartyRules.isSafePlayerName(name))
			send(minecraft, "pvp duel " + (accept ? "accept " : "decline ") + name);
	}

	/**
	 * Withdraws the own challenge or ends the running duel.
	 */
	public static void sendCancel(Minecraft minecraft) {
		send(minecraft, "pvp duel cancel");
	}

	private static void send(Minecraft minecraft, String command) {
		if(minecraft.player != null)
			CommandUtil.sendCommand(minecraft, command);
	}

}
