package com.chaoszpack.port.loot;

import com.chaoszpack.port.ChaosZPackPortMod;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Handles first-open tracking, IRL-timed loot regeneration for Watchtower (24h)
 * and Police/Military/Aircraft Carrier (4h) containers, and post-generation stack consolidation.
 */
@EventBusSubscriber(modid = ChaosZPackPortMod.MODID)
public final class LootRegenEvents {
    private LootRegenEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (!(be instanceof RandomizableContainer rc) || !(be instanceof Container container)) {
            return;
        }

        LootRegenSavedData data = LootRegenSavedData.get(serverLevel);
        String cKey = LootRegenSavedData.containerKey(serverLevel, pos);
        long now = System.currentTimeMillis();

        ResourceKey<LootTable> currentTable = rc.getLootTable();
        if (currentTable != null) {
            ContainerLootOrganizer.markPending(serverLevel, pos);
            ResourceLocation tableId = currentTable.location();
            if (LootRegenSavedData.getCooldownMs(tableId) > 0L) {
                data.recordContainerLooted(cKey, tableId, now);
            }
            return;
        }

        LootRegenSavedData.ContainerRecord rec = data.getContainerRecord(cKey);
        if (rec == null) {
            return;
        }
        long cooldownMs = LootRegenSavedData.getCooldownMs(rec.lootTable());
        if (cooldownMs <= 0L) {
            return;
        }

        if ((now - rec.lastLootedEpochMs()) >= cooldownMs) {
            container.clearContent();
            data.resetSectorGunCount(LootRegenSavedData.sectorKey(serverLevel, pos));
            ResourceKey<LootTable> tableKey = ResourceKey.create(Registries.LOOT_TABLE, rec.lootTable());
            rc.setLootTable(tableKey, serverLevel.getRandom().nextLong());
            be.setChanged();
            ContainerLootOrganizer.markPending(serverLevel, pos);
            data.recordContainerLooted(cKey, rec.lootTable(), now);
        }
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        AbstractContainerMenu menu = event.getContainer();
        Container playerInv = player.getInventory();
        Set<Container> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        boolean updatedAny = false;

        for (Slot slot : menu.slots) {
            Container slotContainer = slot.container;
            if (slotContainer == playerInv || !seen.add(slotContainer)) {
                continue;
            }
            if (ContainerLootOrganizer.consumePendingForContainer(serverLevel, slotContainer)) {
                if (ContainerLootOrganizer.mergeAndCompact(slotContainer)) {
                    updatedAny = true;
                }
            }
        }

        if (updatedAny) {
            menu.broadcastChanges();
        }
    }

    @SubscribeEvent
    public static void onServerTickPost(ServerTickEvent.Post event) {
        ContainerLootOrganizer.flushPending(event.getServer());
    }
}
