package com.chaoszpack.port.survivalinstinct.item.inventory;

import com.chaoszpack.port.survivalinstinct.client.gui.GabageBagGUIScreen;
import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModItems;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.items.ComponentItemHandler;

@EventBusSubscriber(modid = "survival_instinct", bus = EventBusSubscriber.Bus.MOD)
public class GarbageBagInventoryCapability extends ComponentItemHandler {
    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.ItemHandler.ITEM, (stack, context) -> new GarbageBagInventoryCapability(stack), SurvivalInstinctModItems.GARBAGE_BAG.get());
    }

    public GarbageBagInventoryCapability(ItemStack stack) {
        super(stack, DataComponents.CONTAINER, 9);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
        return stack.getItem() != SurvivalInstinctModItems.GARBAGE_BAG.get();
    }

    @EventBusSubscriber(value = {Dist.CLIENT})
    public static class ClientEvents {
        @SubscribeEvent
        @OnlyIn(Dist.CLIENT)
        public static void onItemDropped(ItemTossEvent event) {
            if (event.getEntity().getItem().getItem() == SurvivalInstinctModItems.GARBAGE_BAG.get()
                    && Minecraft.getInstance().screen instanceof GabageBagGUIScreen
                    && Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.closeContainer();
            }
        }
    }
}
