package xaero.pac.teamclaims.pvp;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The persisted PvP state of the players of a world: the PvP switch of every player who (or whose admin) set it, and
 * who dismissed the join reminder. A {@link SavedData} of the overworld ({@link PvpManager#DATA_NAME}), next to Team
 * Claims' other data. Players without an entry follow {@code pvpDefaultEnabled}. Server-thread confined.
 */
public final class PvpSavedData extends SavedData {

    private final Map<UUID, Boolean> pvp = new HashMap<>();
    private final Set<UUID> dismissed = new HashSet<>();

    public PvpSavedData() {}

    /** The saved switch of the player, null when they never set one. */
    @Nullable
    public Boolean getPvp(UUID playerId) {
        return pvp.get(playerId);
    }

    public void setPvp(UUID playerId, boolean enabled) {
        if (!Boolean.valueOf(enabled).equals(pvp.put(playerId, enabled))) setDirty();
    }

    public boolean isReminderDismissed(UUID playerId) {
        return dismissed.contains(playerId);
    }

    public void dismissReminder(UUID playerId) {
        if (dismissed.add(playerId)) setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag players = new ListTag();
        for (Map.Entry<UUID, Boolean> entry : pvp.entrySet()) {
            CompoundTag player = new CompoundTag();
            player.put("id", NbtUtils.createUUID(entry.getKey()));
            player.putBoolean("pvp", entry.getValue());
            players.add(player);
        }
        tag.put("pvp", players);
        ListTag dismissedList = new ListTag();
        for (UUID id : dismissed) dismissedList.add(NbtUtils.createUUID(id));
        tag.put("reminderDismissed", dismissedList);
        return tag;
    }

    public static PvpSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        PvpSavedData data = new PvpSavedData();
        for (Tag element : tag.getList("pvp", Tag.TAG_COMPOUND)) {
            CompoundTag player = (CompoundTag) element;
            if (player.hasUUID("id")) data.pvp.put(player.getUUID("id"), player.getBoolean("pvp"));
        }
        for (Tag element : tag.getList("reminderDismissed", Tag.TAG_INT_ARRAY)) {
            try {
                data.dismissed.add(NbtUtils.loadUUID(element));
            } catch (IllegalArgumentException ignored) {
                // a broken entry only loses that one dismissal
            }
        }
        return data;
    }
}
