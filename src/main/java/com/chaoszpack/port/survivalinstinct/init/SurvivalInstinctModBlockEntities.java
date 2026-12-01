package com.chaoszpack.port.survivalinstinct.init;

import com.chaoszpack.port.survivalinstinct.block.entity.CashRegisterBlockEntity;
import com.chaoszpack.port.survivalinstinct.block.entity.RefrigeratorBlockEntity;
import com.chaoszpack.port.survivalinstinct.block.entity.TrashCanBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = "survival_instinct", bus = EventBusSubscriber.Bus.MOD)
public class SurvivalInstinctModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "survival_instinct");
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RefrigeratorBlockEntity>> REFRIGERATOR = register("refrigerator", SurvivalInstinctModBlocks.REFRIGERATOR, RefrigeratorBlockEntity::new);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CashRegisterBlockEntity>> CASH_REGISTER = register("cash_register", SurvivalInstinctModBlocks.CASH_REGISTER, CashRegisterBlockEntity::new);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrashCanBlockEntity>> TRASH_CAN = register("trash_can", SurvivalInstinctModBlocks.TRASH_CAN, TrashCanBlockEntity::new);

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> register(
            String registryname, DeferredHolder<Block, Block> block, BlockEntityType.BlockEntitySupplier<T> supplier) {
        return REGISTRY.register(registryname, () -> BlockEntityType.Builder.of(supplier, block.get()).build(null));
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, REFRIGERATOR.get(), (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CASH_REGISTER.get(), (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TRASH_CAN.get(), (be, side) -> be.getItemHandler(side));
    }
}
