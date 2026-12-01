package com.chaoszpack.port.loot;

import com.chaoszpack.port.ChaosZPackPortMod;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;

/**
 * Enforces a per-building-sector firearm cap across vanilla and modded lootable containers
 * without stripping ammo, food, medical supplies, or other non-gun loot.
 */
public class GunCapLootModifier extends LootModifier {
    private static final ResourceLocation TACZ_GUN_ITEM = ResourceLocation.fromNamespaceAndPath("tacz", "modern_kinetic_gun");

    public static final MapCodec<GunCapLootModifier> CODEC = RecordCodecBuilder.mapCodec(
            inst -> codecStart(inst).apply(inst, GunCapLootModifier::new)
    );

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ChaosZPackPortMod.MODID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<GunCapLootModifier>> GUN_CAP =
            SERIALIZERS.register("gun_cap", () -> CODEC);

    public GunCapLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        ServerLevel level = context.getLevel();
        Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
        if (origin != null) {
            ContainerLootOrganizer.markPending(level, BlockPos.containing(origin));
        }

        boolean hasGun = false;
        for (ItemStack stack : generatedLoot) {
            if (TACZ_GUN_ITEM.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
                hasGun = true;
                break;
            }
        }
        if (!hasGun) {
            return generatedLoot;
        }

        BlockPos pos = origin != null ? BlockPos.containing(origin) : BlockPos.ZERO;
        ResourceLocation tableId = context.getQueriedLootTableId();

        String sectorKey = LootRegenSavedData.sectorKey(level, pos);
        int cap = LootRegenSavedData.getGunCapForLootTable(tableId);
        LootRegenSavedData data = LootRegenSavedData.get(level);

        Iterator<ItemStack> it = generatedLoot.iterator();
        while (it.hasNext()) {
            ItemStack stack = it.next();
            if (TACZ_GUN_ITEM.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
                if (!data.tryConsumeGunSlot(sectorKey, cap)) {
                    it.remove();
                }
            }
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
