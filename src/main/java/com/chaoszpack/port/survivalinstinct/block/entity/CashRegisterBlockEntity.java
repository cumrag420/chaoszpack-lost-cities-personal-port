package com.chaoszpack.port.survivalinstinct.block.entity;

import io.netty.buffer.Unpooled;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModBlockEntities;
import com.chaoszpack.port.survivalinstinct.world.inventory.CashRegisterGUIMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

public class CashRegisterBlockEntity
extends RandomizableContainerBlockEntity
implements WorldlyContainer {
    private NonNullList<ItemStack> stacks = NonNullList.withSize(9, ItemStack.EMPTY);
    private final IItemHandler[] handlers = java.util.Arrays.stream(Direction.values()).map(d -> new SidedInvWrapper(this, d)).toArray(IItemHandler[]::new);

    public CashRegisterBlockEntity(BlockPos position, BlockState state) {
        super((BlockEntityType)SurvivalInstinctModBlockEntities.CASH_REGISTER.get(), position, state);
    }

    @Override
    public void loadAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
        super.loadAdditional(compound, lookupProvider);
        if (!this.tryLoadLootTable(compound)) {
            this.stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        }
        ContainerHelper.loadAllItems(compound, this.stacks, lookupProvider);
    }

    @Override
    public void saveAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
        super.saveAdditional(compound, lookupProvider);
        if (!this.trySaveLootTable(compound)) {
            ContainerHelper.saveAllItems(compound, this.stacks, lookupProvider);
        }
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create((BlockEntity)this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider lookupProvider) {
        return this.saveWithFullMetadata(lookupProvider);
    }

    public int getContainerSize() {
        return this.stacks.size();
    }

    public boolean isEmpty() {
        for (ItemStack itemstack : this.stacks) {
            if (itemstack.isEmpty()) continue;
            return false;
        }
        return true;
    }

    public Component getDefaultName() {
        return Component.literal((String)"cash_register");
    }

    public int getMaxStackSize() {
        return 64;
    }

    public AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new CashRegisterGUIMenu(id, inventory, new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(this.worldPosition));
    }

    public Component getDisplayName() {
        return Component.literal((String)"Cash Register");
    }

    protected NonNullList<ItemStack> getItems() {
        return this.stacks;
    }

    protected void setItems(NonNullList<ItemStack> stacks) {
        this.stacks = stacks;
    }

    public boolean canPlaceItem(int index, ItemStack stack) {
        return true;
    }

    public int[] getSlotsForFace(Direction side) {
        return IntStream.range(0, this.getContainerSize()).toArray();
    }

    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return this.canPlaceItem(index, stack);
    }

    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        if (index == 0) {
            return false;
        }
        if (index == 1) {
            return false;
        }
        if (index == 2) {
            return false;
        }
        if (index == 3) {
            return false;
        }
        if (index == 4) {
            return false;
        }
        if (index == 5) {
            return false;
        }
        if (index == 6) {
            return false;
        }
        if (index == 7) {
            return false;
        }
        if (index == 8) {
            return false;
        }
        if (index == 9) {
            return false;
        }
        if (index == 10) {
            return false;
        }
        if (index == 11) {
            return false;
        }
        if (index == 12) {
            return false;
        }
        if (index == 13) {
            return false;
        }
        if (index == 14) {
            return false;
        }
        if (index == 15) {
            return false;
        }
        if (index == 16) {
            return false;
        }
        if (index == 17) {
            return false;
        }
        if (index == 18) {
            return false;
        }
        if (index == 19) {
            return false;
        }
        if (index == 20) {
            return false;
        }
        if (index == 21) {
            return false;
        }
        if (index == 22) {
            return false;
        }
        if (index == 23) {
            return false;
        }
        if (index == 24) {
            return false;
        }
        if (index == 25) {
            return false;
        }
        return index != 26;
    }

    @Nullable
    public IItemHandler getItemHandler(@Nullable Direction facing) {
        if (!this.remove && facing != null) {
            return this.handlers[facing.ordinal()];
        }
        return this.handlers[0];
    }
}
