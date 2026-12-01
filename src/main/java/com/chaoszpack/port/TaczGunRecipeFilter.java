package com.chaoszpack.port;

import com.tacz.guns.crafting.GunSmithTableRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Non-destructively removes TaCZ firearm crafting recipes (outputting {@code tacz:modern_kinetic_gun})
 * from {@link RecipeManager} in memory without modifying external {@code tacz_default_gun} files.
 *
 * <p>TaCZ's Gunsmith Table UI and crafting packet handler resolve recipes directly from Minecraft's
 * {@link RecipeManager}, so filtering on server start, {@code /reload} datapack sync, and client
 * recipe sync disables gun crafting while keeping ammo, attachments, and blocks craftable.
 */
@EventBusSubscriber(modid = ChaosZPackPortMod.MODID)
public final class TaczGunRecipeFilter {
    private static final Logger LOGGER = LogManager.getLogger(TaczGunRecipeFilter.class);
    private static final ResourceLocation TACZ_GUN_ITEM = ResourceLocation.fromNamespaceAndPath("tacz", "modern_kinetic_gun");

    private TaczGunRecipeFilter() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onServerStarted(ServerStartedEvent event) {
        stripGunRecipes(event.getServer().getRecipeManager());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) {
            stripGunRecipes(event.getPlayerList().getServer().getRecipeManager());
        }
    }

    private static void stripGunRecipes(RecipeManager recipeManager) {
        List<RecipeHolder<?>> kept = new ArrayList<>();
        int removed = 0;
        for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
            if (isGunSmithFirearmRecipe(holder)) {
                removed++;
            } else {
                kept.add(holder);
            }
        }
        if (removed > 0) {
            recipeManager.replaceRecipes(kept);
            LOGGER.info("[ChaosZPack] Filtered {} TaCZ firearm crafting recipes (ammo & attachments kept)", removed);
        }
    }

    private static boolean isGunSmithFirearmRecipe(RecipeHolder<?> holder) {
        if (!(holder.value() instanceof GunSmithTableRecipe gunRecipe)) {
            return false;
        }
        ItemStack output = gunRecipe.getOutput();
        if (!output.isEmpty() && TACZ_GUN_ITEM.equals(BuiltInRegistries.ITEM.getKey(output.getItem()))) {
            return true;
        }
        return "tacz".equals(holder.id().getNamespace()) && holder.id().getPath().startsWith("gun/");
    }

    @EventBusSubscriber(modid = ChaosZPackPortMod.MODID, value = Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onRecipesUpdated(RecipesUpdatedEvent event) {
            stripGunRecipes(event.getRecipeManager());
        }
    }
}
