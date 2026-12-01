package com.chaoszpack.port.survivalinstinct.init;

import com.chaoszpack.port.survivalinstinct.network.ExoSuitDashMessage;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "survival_instinct", bus = EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public class SurvivalInstinctModKeyMappings {
    public static final KeyMapping EXO_SUIT_DASH = new KeyMapping("key.survival_instinct.exo_suit_dash", GLFW.GLFW_KEY_X, "key.categories.movement") {
        private boolean isDownOld = false;

        @Override
        public void setDown(boolean isDown) {
            super.setDown(isDown);
            if (this.isDownOld != isDown && isDown) {
                PacketDistributor.sendToServer(new ExoSuitDashMessage(0, 0));
                if (Minecraft.getInstance().player != null) {
                    ExoSuitDashMessage.pressAction(Minecraft.getInstance().player, 0, 0);
                }
            }
            this.isDownOld = isDown;
        }
    };

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(EXO_SUIT_DASH);
    }

    @EventBusSubscriber(value = {Dist.CLIENT})
    public static class KeyEventListener {
        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            if (Minecraft.getInstance().screen == null) {
                EXO_SUIT_DASH.consumeClick();
            }
        }
    }
}
