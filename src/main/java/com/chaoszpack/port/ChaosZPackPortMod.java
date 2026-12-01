package com.chaoszpack.port;

import com.chaoszpack.port.chaoscrafts.ChaosCraftsRegistries;
import com.chaoszpack.port.loot.GunCapLootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;

/**
 * Entry point for the unified ChaosZPack NeoForge 1.21.1 port.
 *
 * <p>Bootstraps custom ChaosCrafts blocks/items, registers the per-building firearm loot cap
 * modifier, and keeps {@link SetupProfileInstaller#install()} as an idempotent fallback after
 * {@link EarlyBootstrapService} has already prepared configs and {@code tacz_default_gun} during
 * ModLauncher startup.
 */
@Mod("chaoszpack_port")
public class ChaosZPackPortMod {
    public static final String MODID = "chaoszpack_port";

    public ChaosZPackPortMod(IEventBus modEventBus, ModContainer modContainer) {
        // Idempotent fallback in case EarlyBootstrapService ran without FML paths/TaCZ loaded yet
        // (e.g., writes tacz/.export-state.json once TaCZ's GunMod class is on the game layer).
        SetupProfileInstaller.install();
        ChaosCraftsRegistries.register(modEventBus);
        GunCapLootModifier.SERIALIZERS.register(modEventBus);
        modEventBus.addListener(this::onConstructMod);
    }

    private void onConstructMod(FMLConstructModEvent event) {
        SetupProfileInstaller.install();
    }
}
