package com.chaoszpack.port.survivalinstinct;

import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModArmorMaterials;
import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModBlockEntities;
import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModBlocks;
import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModEntities;
import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModItems;
import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModMenus;
import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModMobEffects;
import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModSounds;
import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModTabs;
import com.chaoszpack.port.survivalinstinct.network.ExoSuitDashMessage;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("survival_instinct")
public class SurvivalInstinctMod {
    public static final Logger LOGGER = LogManager.getLogger(SurvivalInstinctMod.class);
    public static final String MODID = "survival_instinct";
    private static boolean networkingRegistered = false;
    private static final Map<CustomPacketPayload.Type<?>, NetworkMessage<?>> MESSAGES = new HashMap<>();
    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

    private record NetworkMessage<T extends CustomPacketPayload>(StreamCodec<? super RegistryFriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
    }

    public SurvivalInstinctMod(IEventBus bus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.register(this);
        bus.addListener(this::registerNetworking);
        SurvivalInstinctModSounds.REGISTRY.register(bus);
        SurvivalInstinctModArmorMaterials.REGISTRY.register(bus);
        SurvivalInstinctModBlocks.REGISTRY.register(bus);
        SurvivalInstinctModBlockEntities.REGISTRY.register(bus);
        SurvivalInstinctModItems.REGISTRY.register(bus);
        SurvivalInstinctModEntities.REGISTRY.register(bus);
        SurvivalInstinctModTabs.REGISTRY.register(bus);
        SurvivalInstinctModMobEffects.REGISTRY.register(bus);
        SurvivalInstinctModMenus.REGISTRY.register(bus);
    }

    public static <T extends CustomPacketPayload> void addNetworkMessage(CustomPacketPayload.Type<T> id, StreamCodec<? super RegistryFriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        if (networkingRegistered) {
            throw new IllegalStateException("Cannot register new network messages after networking has been registered");
        }
        MESSAGES.put(id, new NetworkMessage<>(reader, handler));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void registerNetworking(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(MODID);
        MESSAGES.forEach((id, message) -> registrar.playBidirectional((CustomPacketPayload.Type) id, (StreamCodec) message.reader(), (IPayloadHandler) message.handler()));
        networkingRegistered = true;
    }

    public static void queueServerWork(int tick, Runnable action) {
        if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
            workQueue.add(new AbstractMap.SimpleEntry<>(action, tick));
        }
    }

    @SubscribeEvent
    public void tick(ServerTickEvent.Post event) {
        ArrayList<AbstractMap.SimpleEntry<Runnable, Integer>> actions = new ArrayList<>();
        workQueue.forEach(work -> {
            work.setValue(work.getValue() - 1);
            if (work.getValue() == 0) {
                actions.add(work);
            }
        });
        actions.forEach(e -> e.getKey().run());
        workQueue.removeAll(actions);
    }
}
