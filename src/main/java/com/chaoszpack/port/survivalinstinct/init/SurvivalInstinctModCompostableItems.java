package com.chaoszpack.port.survivalinstinct.init;

import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ComposterBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@EventBusSubscriber(modid = "survival_instinct", bus = EventBusSubscriber.Bus.MOD)
public class SurvivalInstinctModCompostableItems {
    @SubscribeEvent
    public static void addComposterItems(FMLCommonSetupEvent event) {
        ComposterBlock.COMPOSTABLES.put((ItemLike)SurvivalInstinctModItems.ROTTEN_APPLE.get(), 0.7f);
        ComposterBlock.COMPOSTABLES.put((ItemLike)SurvivalInstinctModItems.ROTTEN_ORANGE.get(), 0.7f);
    }
}

