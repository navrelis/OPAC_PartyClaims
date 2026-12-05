package xaero.pac.client.teamclaims.pvp;

import xaero.pac.common.packet.teamclaims.ClientboundPvpStatePacket;
import xaero.pac.common.packet.teamclaims.ClientboundPvpStatePacket.PlayerRef;

import javax.annotation.Nullable;
import java.util.List;

/**
 * [Team Claims] The client's copy of its own PvP state, from {@link ClientboundPvpStatePacket} (packet 114). Empty
 * ({@link #isKnown()} false) until the server sent it and again after leaving the server. For showing only: every
 * change goes through the {@code /pvp} commands, e.g. {@code /pvp on}, {@code /pvp duel <name>},
 * {@code /pvp duel accept <name>}.
 */
public final class ClientPvpState {

    public static final ClientPvpState INSTANCE = new ClientPvpState();

    @Nullable private volatile ClientboundPvpStatePacket state;
    /** {@link System#currentTimeMillis()} when the combat cooldown ends, as of the last packet. */
    private volatile long cooldownEndMillis;

    private ClientPvpState() {}

    public void update(ClientboundPvpStatePacket packet) {
        cooldownEndMillis = System.currentTimeMillis() + packet.getCooldownSecondsLeft() * 1000L;
        state = packet;
    }

    public void reset() {
        state = null;
        cooldownEndMillis = 0;
    }

    /** Whether the server sent the PvP state (Team Claims runs there). */
    public boolean isKnown() { return state != null; }

    public boolean isPvpEnabled() {
        ClientboundPvpStatePacket s = state;
        return s == null || s.isPvpEnabled();
    }

    /** Whether the player may switch PvP themselves (server option {@code pvpToggleAllowed}). */
    public boolean isToggleAllowed() {
        ClientboundPvpStatePacket s = state;
        return s != null && s.isToggleAllowed();
    }

    /** Seconds until the player may switch PvP again after combat, counted down locally; 0 = may switch now. */
    public int getCooldownSecondsLeft() {
        long left = cooldownEndMillis - System.currentTimeMillis();
        return left <= 0 ? 0 : (int) ((left + 999) / 1000);
    }

    /** Party members who challenged this player and wait for an answer. */
    public List<PlayerRef> getIncomingRequests() {
        ClientboundPvpStatePacket s = state;
        return s == null ? List.of() : s.getIncomingRequests();
    }

    /** The player this player challenged, null when there is no open challenge. */
    @Nullable
    public PlayerRef getOutgoingRequest() {
        ClientboundPvpStatePacket s = state;
        return s == null ? null : s.getOutgoingRequest();
    }

    /** The opponent of the running duel, null when there is none. */
    @Nullable
    public PlayerRef getDuelOpponent() {
        ClientboundPvpStatePacket s = state;
        return s == null ? null : s.getDuelOpponent();
    }
}
