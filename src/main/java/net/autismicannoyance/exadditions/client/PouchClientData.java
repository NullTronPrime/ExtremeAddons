package net.autismicannoyance.exadditions.client;

import net.minecraft.nbt.ListTag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Client-side storage for pouch dimension entity and block data.
 * This data is synced from the server via PouchEntitySyncPacket.
 */
@OnlyIn(Dist.CLIENT)
public class PouchClientData {
    private static final Map<UUID, ListTag> POUCH_ENTITY_DATA = new HashMap<>();
    private static final Map<UUID, ListTag> POUCH_BLOCK_DATA = new HashMap<>();
    private static final Map<UUID, Integer> POUCH_VIEW_RANGE = new HashMap<>();

    public static void updatePouchData(UUID pouchUUID, ListTag entityData, ListTag blockData, int viewRange) {
        POUCH_ENTITY_DATA.put(pouchUUID, entityData);
        POUCH_BLOCK_DATA.put(pouchUUID, blockData);
        POUCH_VIEW_RANGE.put(pouchUUID, Math.max(8, viewRange));
    }

    public static ListTag getEntityData(UUID pouchUUID) {
        return POUCH_ENTITY_DATA.getOrDefault(pouchUUID, new ListTag());
    }

    public static ListTag getBlockData(UUID pouchUUID) {
        return POUCH_BLOCK_DATA.getOrDefault(pouchUUID, new ListTag());
    }

    public static int getViewRange(UUID pouchUUID) {
        return POUCH_VIEW_RANGE.getOrDefault(pouchUUID, 8);
    }

    /**
     * Backwards-compatible alias for existing call sites.
     */
    public static ListTag getPouchData(UUID pouchUUID) {
        return getEntityData(pouchUUID);
    }

    public static void clear() {
        POUCH_ENTITY_DATA.clear();
        POUCH_BLOCK_DATA.clear();
        POUCH_VIEW_RANGE.clear();
    }
}
