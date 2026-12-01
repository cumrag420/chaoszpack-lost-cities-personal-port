package com.chaoszpack.port.loot;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Persistent overworld SavedData tracking per-building-sector firearm caps
 * and IRL-timed container loot regeneration timestamps.
 */
public class LootRegenSavedData extends SavedData {
    private static final String DATA_NAME = "chaoszpack_loot_regen";

    public static final long WATCHTOWER_COOLDOWN_MS = 86_400_000L; // 24 IRL hours
    public static final long TACTICAL_COOLDOWN_MS = 14_400_000L;   // 4 IRL hours

    private static final Set<String> TACTICAL_REGEN_TABLES = Set.of(
            "chaoszpack_lc_loot:chests/police",
            "chaoszpack_lc_loot:chests/military",
            "chaoszpack_lc_loot:chests/bigbuildings",
            "chaoszpack_lc_loot:chests/firestation",
            "chaoszpack_lc_loot:chests/hospital",
            "chaoszpack_lc_loot:chests/observatory",
            "survival_instinct:chests/military_loot",
            "survival_instinct:chests/facility_loot",
            "survival_instinct:chests/facility_office",
            "survival_instinct:chests/fire_station"
    );

    private static final Set<String> LARGE_STRUCTURE_TABLES = Set.of(
            "chaoszpack_lc_loot:chests/military",
            "chaoszpack_lc_loot:chests/bigbuildings",
            "chaoszpack_lc_loot:chests/hospital",
            "chaoszpack_lc_loot:chests/firestation",
            "chaoszpack_lc_loot:chests/observatory",
            "survival_instinct:chests/military_loot",
            "survival_instinct:chests/facility_loot",
            "survival_instinct:chests/facility_office",
            "survival_instinct:chests/fire_station"
    );

    private static final Set<String> MEDIUM_STRUCTURE_TABLES = Set.of(
            "chaoszpack_lc_loot:chests/watchtower",
            "chaoszpack_lc_loot:chests/police",
            "chaoszpack_lc_loot:chests/school"
    );

    public record ContainerRecord(ResourceLocation lootTable, long lastLootedEpochMs) {
    }

    private final Map<String, Integer> sectorGunCounts = new HashMap<>();
    private final Map<String, ContainerRecord> containers = new HashMap<>();

    public static LootRegenSavedData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(LootRegenSavedData::new, LootRegenSavedData::load),
                DATA_NAME
        );
    }

    public static String sectorKey(ServerLevel level, BlockPos pos) {
        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        return level.dimension().location() + ":" + (chunkX >> 1) + ":" + (chunkZ >> 1);
    }

    public static String containerKey(ServerLevel level, BlockPos pos) {
        return level.dimension().location() + "@" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    public static long getCooldownMs(ResourceLocation lootTableId) {
        if (lootTableId == null) {
            return -1L;
        }
        String id = lootTableId.toString();
        if ("chaoszpack_lc_loot:chests/watchtower".equals(id)) {
            return WATCHTOWER_COOLDOWN_MS;
        }
        if (TACTICAL_REGEN_TABLES.contains(id)) {
            return TACTICAL_COOLDOWN_MS;
        }
        return -1L;
    }

    public static int getGunCapForLootTable(ResourceLocation lootTableId) {
        if (lootTableId == null) {
            return 1;
        }
        String id = lootTableId.toString();
        if (LARGE_STRUCTURE_TABLES.contains(id)) {
            return 4;
        }
        if (MEDIUM_STRUCTURE_TABLES.contains(id)) {
            return 2;
        }
        return 1;
    }

    public boolean tryConsumeGunSlot(String sectorKey, int cap) {
        int count = sectorGunCounts.getOrDefault(sectorKey, 0);
        if (count >= cap) {
            return false;
        }
        sectorGunCounts.put(sectorKey, count + 1);
        setDirty();
        return true;
    }

    public void resetSectorGunCount(String sectorKey) {
        if (sectorGunCounts.remove(sectorKey) != null) {
            setDirty();
        }
    }

    public ContainerRecord getContainerRecord(String key) {
        return containers.get(key);
    }

    public void recordContainerLooted(String key, ResourceLocation lootTable, long epochMs) {
        containers.put(key, new ContainerRecord(lootTable, epochMs));
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag sectorsTag = new CompoundTag();
        for (Map.Entry<String, Integer> entry : sectorGunCounts.entrySet()) {
            sectorsTag.putInt(entry.getKey(), entry.getValue());
        }
        tag.put("SectorGunCounts", sectorsTag);

        ListTag containersList = new ListTag();
        for (Map.Entry<String, ContainerRecord> entry : containers.entrySet()) {
            CompoundTag recTag = new CompoundTag();
            recTag.putString("Key", entry.getKey());
            recTag.putString("LootTable", entry.getValue().lootTable().toString());
            recTag.putLong("LastLooted", entry.getValue().lastLootedEpochMs());
            containersList.add(recTag);
        }
        tag.put("Containers", containersList);
        return tag;
    }

    public static LootRegenSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        LootRegenSavedData data = new LootRegenSavedData();
        if (tag.contains("SectorGunCounts", Tag.TAG_COMPOUND)) {
            CompoundTag sectorsTag = tag.getCompound("SectorGunCounts");
            for (String key : sectorsTag.getAllKeys()) {
                data.sectorGunCounts.put(key, sectorsTag.getInt(key));
            }
        }
        if (tag.contains("Containers", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Containers", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag recTag = list.getCompound(i);
                String key = recTag.getString("Key");
                ResourceLocation table = ResourceLocation.tryParse(recTag.getString("LootTable"));
                long lastLooted = recTag.getLong("LastLooted");
                if (!key.isEmpty() && table != null) {
                    data.containers.put(key, new ContainerRecord(table, lastLooted));
                }
            }
        }
        return data;
    }
}
