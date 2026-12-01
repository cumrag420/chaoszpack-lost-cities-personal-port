package com.chaoszpack.port.chaoscrafts;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers ChaosCrafts Device Mod and Security Essentials blocks/items under their original namespaces.
 */
public final class ChaosCraftsRegistries {
    public static final DeferredRegister.Blocks DEVICE_BLOCKS = DeferredRegister.createBlocks("chaoscrafts_device_mod");
    public static final DeferredRegister.Items DEVICE_ITEMS = DeferredRegister.createItems("chaoscrafts_device_mod");

    public static final DeferredBlock<Block> LAPTOP_BLACK = DEVICE_BLOCKS.register("laptop_black",
            () -> new Block(BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(2.0f, 3.0f).noOcclusion()));
    public static final DeferredBlock<Block> LAPTOP_WHITE = DEVICE_BLOCKS.register("laptop_white",
            () -> new Block(BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(2.0f, 3.0f).noOcclusion()));

    public static final DeferredItem<BlockItem> LAPTOP_BLACK_ITEM = DEVICE_ITEMS.register("laptop_black",
            () -> new BlockItem(LAPTOP_BLACK.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> LAPTOP_WHITE_ITEM = DEVICE_ITEMS.register("laptop_white",
            () -> new BlockItem(LAPTOP_WHITE.get(), new Item.Properties()));

    public static final DeferredRegister.Blocks SECURITY_BLOCKS = DeferredRegister.createBlocks("chaoscrafts_security_essentials");
    public static final DeferredRegister.Items SECURITY_ITEMS = DeferredRegister.createItems("chaoscrafts_security_essentials");

    public static final DeferredBlock<Block> SECURITY_CAMERA = SECURITY_BLOCKS.register("security_camera",
            () -> new Block(BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(5.0f, 6.0f).noOcclusion()));
    public static final DeferredBlock<Block> MINIGUN_TURRET = SECURITY_BLOCKS.register("minigun_turret",
            () -> new Block(BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(5.0f, 6.0f).noOcclusion()));

    public static final DeferredItem<BlockItem> SECURITY_CAMERA_ITEM = SECURITY_ITEMS.register("security_camera",
            () -> new BlockItem(SECURITY_CAMERA.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> MINIGUN_TURRET_ITEM = SECURITY_ITEMS.register("minigun_turret",
            () -> new BlockItem(MINIGUN_TURRET.get(), new Item.Properties()));
    public static final DeferredItem<Item> AMMO_BOX = SECURITY_ITEMS.register("ammo_box",
            () -> new Item(new Item.Properties().stacksTo(1)));

    private ChaosCraftsRegistries() {
    }

    public static void register(IEventBus modEventBus) {
        DEVICE_BLOCKS.register(modEventBus);
        DEVICE_ITEMS.register(modEventBus);
        SECURITY_BLOCKS.register(modEventBus);
        SECURITY_ITEMS.register(modEventBus);
    }
}
