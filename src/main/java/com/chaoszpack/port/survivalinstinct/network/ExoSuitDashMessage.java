package com.chaoszpack.port.survivalinstinct.network;

import com.chaoszpack.port.survivalinstinct.SurvivalInstinctMod;
import com.chaoszpack.port.survivalinstinct.procedures.ExoSuitDashOnKeyPressedProcedure;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(modid = "survival_instinct", bus = EventBusSubscriber.Bus.MOD)
public record ExoSuitDashMessage(int eventType, int pressedMs) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ExoSuitDashMessage> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(SurvivalInstinctMod.MODID, "exo_suit_dash"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExoSuitDashMessage> STREAM_CODEC = StreamCodec.of(
        (RegistryFriendlyByteBuf buffer, ExoSuitDashMessage message) -> {
            buffer.writeInt(message.eventType);
            buffer.writeInt(message.pressedMs);
        },
        (RegistryFriendlyByteBuf buffer) -> new ExoSuitDashMessage(buffer.readInt(), buffer.readInt())
    );

    @Override
    public CustomPacketPayload.Type<ExoSuitDashMessage> type() {
        return TYPE;
    }

    public static void handleData(ExoSuitDashMessage message, IPayloadContext context) {
        if (context.flow().isServerbound()) {
            context.enqueueWork(() -> pressAction(context.player(), message.eventType, message.pressedMs))
                .exceptionally(e -> {
                    SurvivalInstinctMod.LOGGER.error("Failed to handle ExoSuitDashMessage", e);
                    return null;
                });
        }
    }

    public static void pressAction(Player entity, int type, int pressedms) {
        Level world = entity.level();
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        if (!world.hasChunkAt(entity.blockPosition())) {
            return;
        }
        if (type == 0) {
            ExoSuitDashOnKeyPressedProcedure.execute(world, x, y, z, entity);
        }
    }

    @SubscribeEvent
    public static void registerMessage(FMLCommonSetupEvent event) {
        SurvivalInstinctMod.addNetworkMessage(TYPE, STREAM_CODEC, ExoSuitDashMessage::handleData);
    }
}
