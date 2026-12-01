package com.chaoszpack.port.loot;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Tracks newly generated loot containers and consolidates identical item stacks
 * (such as scattered TaCZ ammo fragments) toward the top slots.
 */
public final class ContainerLootOrganizer {
    private static final Set<GlobalPos> PENDING_COMPACT = ConcurrentHashMap.newKeySet();

    private ContainerLootOrganizer() {
    }

    public static void markPending(ServerLevel level, BlockPos pos) {
        if (level != null && pos != null) {
            PENDING_COMPACT.add(GlobalPos.of(level.dimension(), pos.immutable()));
        }
    }

    public static boolean consumePendingForContainer(ServerLevel level, Container container) {
        ResourceKey<Level> dim = level.dimension();
        if (container instanceof BlockEntity be) {
            return PENDING_COMPACT.remove(GlobalPos.of(dim, be.getBlockPos()));
        }
        if (container instanceof CompoundContainer compound) {
            boolean matched = false;
            Iterator<GlobalPos> it = PENDING_COMPACT.iterator();
            while (it.hasNext()) {
                GlobalPos gp = it.next();
                if (!dim.equals(gp.dimension()) || !level.isLoaded(gp.pos())) {
                    continue;
                }
                BlockEntity be = level.getBlockEntity(gp.pos());
                if (be instanceof Container part && compound.contains(part)) {
                    it.remove();
                    matched = true;
                }
            }
            return matched;
        }
        return false;
    }

    public static void flushPending(MinecraftServer server) {
        if (PENDING_COMPACT.isEmpty()) {
            return;
        }
        Iterator<GlobalPos> it = PENDING_COMPACT.iterator();
        while (it.hasNext()) {
            GlobalPos gp = it.next();
            ServerLevel level = server.getLevel(gp.dimension());
            if (level == null || !level.isLoaded(gp.pos())) {
                it.remove();
                continue;
            }
            BlockEntity be = level.getBlockEntity(gp.pos());
            if (be instanceof RandomizableContainer rc && rc.getLootTable() != null) {
                // Loot hasn't been unpacked yet; wait until unpackLootTable runs.
                continue;
            }
            it.remove();
            if (be instanceof Container container) {
                mergeAndCompact(container);
            }
        }
    }

    /**
     * Merges identical stacks (matching item and data components up to max stack size)
     * and compacts non-empty stacks cleanly toward the first slots.
     */
    public static boolean mergeAndCompact(Container container) {
        int size = container.getContainerSize();
        if (size <= 0) {
            return false;
        }
        List<ItemStack> consolidated = new ArrayList<>();
        int containerMax = container.getMaxStackSize();

        for (int i = 0; i < size; i++) {
            ItemStack current = container.getItem(i);
            if (current.isEmpty()) {
                continue;
            }
            ItemStack remaining = current.copy();
            for (ItemStack existing : consolidated) {
                if (ItemStack.isSameItemSameComponents(existing, remaining)) {
                    int maxStack = Math.min(existing.getMaxStackSize(), containerMax);
                    int space = maxStack - existing.getCount();
                    if (space > 0) {
                        int transfer = Math.min(space, remaining.getCount());
                        existing.grow(transfer);
                        remaining.shrink(transfer);
                        if (remaining.isEmpty()) {
                            break;
                        }
                    }
                }
            }
            while (!remaining.isEmpty()) {
                int maxStack = Math.min(remaining.getMaxStackSize(), containerMax);
                int take = Math.min(maxStack, remaining.getCount());
                ItemStack slice = remaining.copy();
                slice.setCount(take);
                consolidated.add(slice);
                remaining.shrink(take);
            }
        }

        boolean changed = false;
        for (int i = 0; i < size; i++) {
            ItemStack desired = i < consolidated.size() ? consolidated.get(i) : ItemStack.EMPTY;
            ItemStack previous = container.getItem(i);
            if (!ItemStack.matches(previous, desired)) {
                container.setItem(i, desired);
                changed = true;
            }
        }
        if (changed) {
            container.setChanged();
        }
        return changed;
    }
}
