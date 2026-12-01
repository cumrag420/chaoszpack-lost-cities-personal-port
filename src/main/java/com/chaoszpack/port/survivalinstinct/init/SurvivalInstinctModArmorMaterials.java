package com.chaoszpack.port.survivalinstinct.init;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SurvivalInstinctModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> REGISTRY = DeferredRegister.create(Registries.ARMOR_MATERIAL, "survival_instinct");

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ARTIC_GUILLIE_ITEM = REGISTRY.register("artic_guillie", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.cherry_leaves.place"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "artic_guillie"))),
        1.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BLACK_HUNTER_ITEM = REGISTRY.register("black_hunter", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.BATTERIES.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "black_hunter"))),
        2.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BLACK_JUGGERNAUT_ITEM = REGISTRY.register("black_juggernaut", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_IV_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "black_juggernaut"))),
        3.0f,
        0.1f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BLACK_RECLUIT_ARMOR_ITEM = REGISTRY.register("black_recluit_armor", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_I_KEVLAR.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "black_recluit_armor"))),
        0.5f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BLACK_ROCKIE_ARMOR_ITEM = REGISTRY.register("black_rockie_armor", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "black_rockie_armor"))),
        2.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CHICKEN_HEAD_ITEM = REGISTRY.register("chicken_head", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)Items.FEATHER), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "chicken_head"))),
        0.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CLOTH_BALACLAVA_ITEM = REGISTRY.register("cloth_balaclava", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        12,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.CLOTH.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "cloth_balaclava"))),
        0.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DESERT_HUNTER_ITEM = REGISTRY.register("desert_hunter", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.BATTERIES.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "desert_hunter"))),
        2.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DESERT_JUGGERNAUT_ITEM = REGISTRY.register("desert_juggernaut", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_IV_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "desert_juggernaut"))),
        3.0f,
        0.1f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DESERT_RECLUIT_ARMOR_ITEM = REGISTRY.register("desert_recluit_armor", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_I_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "desert_recluit_armor"))),
        0.5f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DESERT_ROCKIE_ARMOR_ITEM = REGISTRY.register("desert_rockie_armor", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "desert_rockie_armor"))),
        2.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> EXO_HEAVY_BLACK_ITEM = REGISTRY.register("exo_heavy_black", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        16,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of(),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "exo_heavy_black"))),
        4.0f,
        0.1f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> EXO_HEAVY_DESERT_ITEM = REGISTRY.register("exo_heavy_desert", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        16,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of(),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "exo_heavy_desert"))),
        4.0f,
        0.1f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> EXO_HEAVY_GREEN_ITEM = REGISTRY.register("exo_heavy_green", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        16,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of(),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "exo_heavy_green"))),
        4.0f,
        0.1f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> EXO_ITEM = REGISTRY.register("exo", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_netherite"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.STEELLIUM.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.BATTERIES.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "exo"))),
        2.0f,
        0.1f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FIRE_FIGHTER_ITEM = REGISTRY.register("fire_fighter", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        12,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "fire_fighter"))),
        1.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GAS_MASK_ITEM = REGISTRY.register("gas_mask", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        12,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "gas_mask"))),
        0.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GREEN_HUNTER_ITEM = REGISTRY.register("green_hunter", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.BATTERIES.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "green_hunter"))),
        2.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GREEN_JUGGERNAUT_ITEM = REGISTRY.register("green_juggernaut", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_IV_KEVLAR.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "green_juggernaut"))),
        3.0f,
        0.1f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GREEN_RECLUIT_ARMOR_ITEM = REGISTRY.register("green_recluit_armor", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_I_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "green_recluit_armor"))),
        0.5f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GREEN_ROCKIE_ARMOR_ITEM = REGISTRY.register("green_rockie_armor", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "green_rockie_armor"))),
        2.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GUILLIE_ITEM = REGISTRY.register("guillie", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.cherry_leaves.place"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "guillie"))),
        1.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HAZMAT_ITEM = REGISTRY.register("hazmat", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        12,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "hazmat"))),
        2.5f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MILITARY_ITEM = REGISTRY.register("military", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "military"))),
        1.5f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MOTORCYCLE_ITEM = REGISTRY.register("motorcycle", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_I_KEVLAR.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "motorcycle"))),
        0.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NIGHT_VISION_GOGGLES_ITEM = REGISTRY.register("night_vision_goggles", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        6,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.BATTERIES.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "night_vision_goggles"))),
        0.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> POLICE_ITEM = REGISTRY.register("police", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_I_KEVLAR.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "police"))),
        0.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SPRUCE_GUILLIE_ITEM = REGISTRY.register("spruce_guillie", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        9,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.cherry_leaves.place"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.TIER_II_KEVLAR.get()), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "spruce_guillie"))),
        1.0f,
        0.0f
    ));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> WOOL_BALACLAVA_ITEM = REGISTRY.register("wool_balaclava", () -> new ArmorMaterial(
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 13);
            map.put(ArmorItem.Type.LEGGINGS, 15);
            map.put(ArmorItem.Type.CHESTPLATE, 16);
            map.put(ArmorItem.Type.HELMET, 11);
            map.put(ArmorItem.Type.BODY, 16);
        }),
        12,
        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_leather"))),
        () -> Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)Blocks.BLACK_WOOL), new ItemStack((ItemLike)SurvivalInstinctModItems.THREAD.get())}),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "wool_balaclava"))),
        0.0f,
        0.0f
    ));
}
