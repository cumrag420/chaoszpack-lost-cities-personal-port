#!/usr/bin/env python3
"""Port Survival Instinct 1.20.1 Forge decompiled Java sources to NeoForge 1.21.1."""

import json
import re
from pathlib import Path

SCRATCH = Path("/home/cumrag/.gemini/antigravity/brain/18aa6c27-2e05-4d59-9d58-383ef862c2f0/scratch")
SRG_MAP = json.loads((SCRATCH / "srg_to_mojang.json").read_text())
SRC_ROOT = Path("work_decompiled/survival_instinct/decompiled/net/mcreator/survivalinstinct")
OUT_ROOT = Path("src/main/java/com/chaoszpack/port/survivalinstinct")

SRG_PAT = re.compile(r"\b([mf]_\d+_)\b")

TOOL_LEVEL_MAP = {
    "0": "BlockTags.INCORRECT_FOR_WOODEN_TOOL",
    "1": "BlockTags.INCORRECT_FOR_STONE_TOOL",
    "2": "BlockTags.INCORRECT_FOR_IRON_TOOL",
    "3": "BlockTags.INCORRECT_FOR_DIAMOND_TOOL",
    "4": "BlockTags.INCORRECT_FOR_NETHERITE_TOOL",
}

MOB_EFFECT_RENAMES = {
    "MobEffects.DIG_SPEED": "MobEffects.HASTE",
    "MobEffects.DIG_SLOWDOWN": "MobEffects.MINING_FATIGUE",
    "MobEffects.DAMAGE_BOOST": "MobEffects.STRENGTH",
    "MobEffects.HEAL": "MobEffects.INSTANT_HEALTH",
    "MobEffects.HARM": "MobEffects.INSTANT_DAMAGE",
    "MobEffects.JUMP": "MobEffects.JUMP_BOOST",
    "MobEffects.CONFUSION": "MobEffects.NAUSEA",
    "MobEffects.DAMAGE_RESISTANCE": "MobEffects.RESISTANCE",
    "MobEffects.MOVEMENT_SPEED": "MobEffects.SPEED",
    "MobEffects.MOVEMENT_SLOWDOWN": "MobEffects.SLOWNESS",
}


def apply_srg(txt: str) -> str:
    return SRG_PAT.sub(lambda m: SRG_MAP.get(m.group(1), m.group(1)), txt)


def strip_cfr_header(txt: str) -> str:
    if txt.startswith("/*"):
        end = txt.find("*/")
        if end != -1:
            txt = txt[end + 2 :].lstrip("\r\n")
    return txt


def common_transforms(txt: str) -> str:
    txt = txt.replace("net.mcreator.survivalinstinct", "com.chaoszpack.port.survivalinstinct")

    # MobEffects 1.21 renames
    for old_eff, new_eff in MOB_EFFECT_RENAMES.items():
        txt = txt.replace(old_eff, new_eff)

    # ResourceLocation constructors -> 1.21.1 static factories
    txt = re.sub(
        r"new ResourceLocation\(\s*([^,\)]+?)\s*,\s*([^\)]+?)\s*\)",
        r"ResourceLocation.fromNamespaceAndPath(\1, \2)",
        txt,
    )
    txt = re.sub(
        r"new ResourceLocation\(\s*([^\)]+?)\s*\)",
        r"ResourceLocation.parse(\1)",
        txt,
    )

    # RegistryObject -> DeferredHolder
    txt = txt.replace("net.minecraftforge.registries.RegistryObject", "net.neoforged.neoforge.registries.DeferredHolder")
    txt = txt.replace("net.minecraftforge.registries.DeferredRegister", "net.neoforged.neoforge.registries.DeferredRegister")
    txt = txt.replace("net.minecraftforge.registries.ForgeRegistries", "net.minecraft.core.registries.BuiltInRegistries")
    txt = txt.replace("import net.minecraftforge.registries.IForgeRegistry;\n", "")
    txt = txt.replace(" *  net.minecraftforge.registries.IForgeRegistry\n", "")

    # DeferredRegister.create
    txt = re.sub(
        r'DeferredRegister\.create\(\s*\(IForgeRegistry\)\s*ForgeRegistries\.BLOCKS\s*,\s*"survival_instinct"\s*\)',
        'DeferredRegister.create(Registries.BLOCK, "survival_instinct")',
        txt,
    )
    txt = re.sub(
        r'DeferredRegister\.create\(\s*\(IForgeRegistry\)\s*ForgeRegistries\.ITEMS\s*,\s*"survival_instinct"\s*\)',
        'DeferredRegister.create(Registries.ITEM, "survival_instinct")',
        txt,
    )
    txt = re.sub(
        r'DeferredRegister\.create\(\s*\(IForgeRegistry\)\s*ForgeRegistries\.BLOCK_ENTITY_TYPES\s*,\s*"survival_instinct"\s*\)',
        'DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "survival_instinct")',
        txt,
    )
    txt = re.sub(
        r'DeferredRegister\.create\(\s*\(IForgeRegistry\)\s*ForgeRegistries\.ENTITY_TYPES\s*,\s*"survival_instinct"\s*\)',
        'DeferredRegister.create(Registries.ENTITY_TYPE, "survival_instinct")',
        txt,
    )
    txt = re.sub(
        r'DeferredRegister\.create\(\s*\(IForgeRegistry\)\s*ForgeRegistries\.MENU_TYPES\s*,\s*"survival_instinct"\s*\)',
        'DeferredRegister.create(Registries.MENU, "survival_instinct")',
        txt,
    )
    txt = re.sub(
        r'DeferredRegister\.create\(\s*\(IForgeRegistry\)\s*ForgeRegistries\.MOB_EFFECTS\s*,\s*"survival_instinct"\s*\)',
        'DeferredRegister.create(Registries.MOB_EFFECT, "survival_instinct")',
        txt,
    )
    txt = re.sub(
        r'DeferredRegister\.create\(\s*\(IForgeRegistry\)\s*ForgeRegistries\.SOUND_EVENTS\s*,\s*"survival_instinct"\s*\)',
        'DeferredRegister.create(Registries.SOUND_EVENT, "survival_instinct")',
        txt,
    )
    txt = txt.replace("(ResourceKey)Registries.CREATIVE_MODE_TAB", "Registries.CREATIVE_MODE_TAB")

    # ForgeRegistries -> BuiltInRegistries calls
    txt = txt.replace("ForgeRegistries.SOUND_EVENTS.getValue(", "BuiltInRegistries.SOUND_EVENT.get(")
    txt = txt.replace("ForgeRegistries.BLOCKS.getValue(", "BuiltInRegistries.BLOCK.get(")
    txt = txt.replace("ForgeRegistries.ITEMS.getValue(", "BuiltInRegistries.ITEM.get(")
    txt = txt.replace("ForgeRegistries.ENTITY_TYPES.getValue(", "BuiltInRegistries.ENTITY_TYPE.get(")
    txt = txt.replace("ForgeRegistries.ITEMS.getKey(", "BuiltInRegistries.ITEM.getKey(")
    txt = txt.replace("ForgeRegistries.BLOCKS.getKey(", "BuiltInRegistries.BLOCK.getKey(")
    txt = txt.replace("ForgeRegistries.ENTITY_TYPES.getKey(", "BuiltInRegistries.ENTITY_TYPE.getKey(")

    # Forge -> NeoForge package moves
    txt = txt.replace("net.minecraftforge.api.distmarker", "net.neoforged.api.distmarker")
    txt = txt.replace("net.minecraftforge.client.event", "net.neoforged.neoforge.client.event")
    txt = txt.replace("net.minecraftforge.client.extensions.common", "net.neoforged.neoforge.client.extensions.common")
    txt = txt.replace("net.minecraftforge.common.MinecraftForge", "net.neoforged.neoforge.common.NeoForge")
    txt = txt.replace("MinecraftForge.EVENT_BUS", "NeoForge.EVENT_BUS")
    txt = txt.replace("net.minecraftforge.common.capabilities.ForgeCapabilities", "net.neoforged.neoforge.capabilities.Capabilities")
    txt = txt.replace("net.minecraftforge.common.extensions.IForgeMenuType", "net.neoforged.neoforge.common.extensions.IMenuTypeExtension")
    txt = txt.replace("IForgeMenuType.create(", "IMenuTypeExtension.create(")
    txt = txt.replace("net.minecraftforge.event.entity", "net.neoforged.neoforge.event.entity")
    txt = txt.replace("net.minecraftforge.event.furnace", "net.neoforged.neoforge.event.furnace")
    txt = txt.replace("net.minecraftforge.eventbus.api", "net.neoforged.bus.api")
    txt = txt.replace("net.minecraftforge.fml.common.Mod", "net.neoforged.fml.common.EventBusSubscriber")
    txt = txt.replace("net.minecraftforge.fml.event.lifecycle", "net.neoforged.fml.event.lifecycle")
    txt = txt.replace("net.minecraftforge.fml.util.thread", "net.neoforged.fml.util.thread")
    txt = txt.replace("net.minecraftforge.items", "net.neoforged.neoforge.items")

    # @Mod.EventBusSubscriber -> @EventBusSubscriber
    txt = txt.replace("@Mod.EventBusSubscriber(bus=Mod.EventBusSubscriber.Bus.MOD", "@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD")
    txt = txt.replace("@Mod.EventBusSubscriber(", "@EventBusSubscriber(")
    txt = txt.replace("@Mod.EventBusSubscriber", "@EventBusSubscriber")

    # FoodProperties 1.21.1
    txt = txt.replace(".saturationMod(", ".saturationModifier(")
    txt = txt.replace(".alwaysEat()", ".alwaysEdible()")

    # Item.appendHoverText & getUseDuration 1.21.1
    txt = re.sub(
        r"public void appendHoverText\(ItemStack (\w+), Level (\w+), List<Component> (\w+), TooltipFlag (\w+)\)\s*\{\s*super\.appendHoverText\(\1, \2, \3, \4\);",
        r"public void appendHoverText(ItemStack \1, Item.TooltipContext \2, List<Component> \3, TooltipFlag \4) {\n        super.appendHoverText(\1, \2, \3, \4);",
        txt,
    )
    txt = re.sub(
        r"public int getUseDuration\(ItemStack (\w+)\)",
        r"public int getUseDuration(ItemStack \1, LivingEntity entity)",
        txt,
    )

    # MobEffect 1.21.1: remove (MobEffect) casts on DeferredHolder & RegistryObject -> DeferredHolder
    txt = re.sub(
        r"\(MobEffect\)(SurvivalInstinctModMobEffects\.\w+)\.get\(\)",
        r"\1",
        txt,
    )
    txt = re.sub(
        r"(SurvivalInstinctModMobEffects\.\w+)\.get\(\)",
        r"\1",
        txt,
    )

    # RegistryObject<BlockEntityType<?>> -> DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> etc.
    txt = re.sub(r"\bRegistryObject<Block>", "DeferredHolder<Block, Block>", txt)
    txt = re.sub(r"\bRegistryObject<Item>", "DeferredHolder<Item, Item>", txt)
    txt = re.sub(r"\bRegistryObject<MobEffect>", "DeferredHolder<MobEffect, MobEffect>", txt)
    txt = re.sub(r"\bRegistryObject<SoundEvent>", "DeferredHolder<SoundEvent, SoundEvent>", txt)
    txt = re.sub(r"\bRegistryObject<CreativeModeTab>", "DeferredHolder<CreativeModeTab, CreativeModeTab>", txt)
    txt = re.sub(r"\bRegistryObject<BlockEntityType<\?>>", "DeferredHolder<BlockEntityType<?>, BlockEntityType<?>>", txt)
    txt = re.sub(r"\bRegistryObject<EntityType<([^>]+)>>", r"DeferredHolder<EntityType<?>, EntityType<\1>>", txt)
    txt = re.sub(r"\bRegistryObject<MenuType<([^>]+)>>", r"DeferredHolder<MenuType<?>, MenuType<\1>>", txt)

    # Fix CFR Tiered tool items (SwordItem, AxeItem, PickaxeItem, ShovelItem, HoeItem)
    # Remove getLevel() and add getIncorrectBlocksForDrops()
    if "implements Tier" in txt or "new Tier(){" in txt:
        m = re.search(r"public int getLevel\(\)\s*\{\s*return (\d);\s*\}", txt)
        lvl = m.group(1) if m else "2"
        tag = TOOL_LEVEL_MAP.get(lvl, "BlockTags.INCORRECT_FOR_IRON_TOOL")
        txt = re.sub(
            r"public int getLevel\(\)\s*\{\s*return \d;\s*\}",
            f"public TagKey<Block> getIncorrectBlocksForDrops() {{\n                return {tag};\n            }}",
            txt,
        )
        # Ensure BlockTags & TagKey & Block imports
        if "BlockTags." in txt and "import net.minecraft.tags.BlockTags;" not in txt:
            txt = txt.replace(
                "import net.minecraft.world.item.Tier;",
                "import net.minecraft.tags.BlockTags;\nimport net.minecraft.tags.TagKey;\nimport net.minecraft.world.item.Tier;\nimport net.minecraft.world.level.block.Block;",
            )
        # Convert super(new Tier(){...}, dmg, spd, new Item.Properties()) -> super(tier, new Item.Properties().attributes(ToolClass.createAttributes(tier, dmg, spd)))
        for cls in ("SwordItem", "AxeItem", "PickaxeItem", "ShovelItem", "HoeItem"):
            pat_super = re.compile(
                rf"extends {cls}\s*\{{\s*public (\w+)\(\)\s*\{{\s*super\((new Tier\(\)\{{.*?\n\s*\}}),\s*([^,]+),\s*([^,]+),\s*(new Item\.Properties\(\)[^\;]*?)\);",
                re.DOTALL,
            )
            def repl_tool(match, c=cls):
                ctor_name, tier_expr, dmg, spd, props = match.groups()
                return (
                    f"extends {c} {{\n"
                    f"    private static final Tier TIER = {tier_expr};\n"
                    f"    public {ctor_name}() {{\n"
                    f"        super(TIER, ({props}).attributes({c}.createAttributes(TIER, {dmg}, {spd})));"
                )
            txt = pat_super.sub(repl_tool, txt)

    return txt


def main():
    if OUT_ROOT.exists():
        import shutil
        shutil.rmtree(OUT_ROOT)
    OUT_ROOT.mkdir(parents=True, exist_ok=True)

    armor_materials = []  # collect (const_name, mat_name, dur_mult, defense_arr, ench, sound_expr, repair_expr, tough, kb, class_name)

    count = 0
    for f in sorted(SRC_ROOT.rglob("*.java")):
        rel = f.relative_to(SRC_ROOT)
        if rel.name == "SurvivalInstinctModBrewingRecipes.java":
            continue
        txt = f.read_text(encoding="utf-8", errors="replace")
        txt = strip_cfr_header(txt)
        txt = apply_srg(txt)
        txt = common_transforms(txt)

        # Fix Model...<T> unbound type parameter inside armor initializeClient
        txt = re.sub(r"new (Model\w+)<T>\(", r"new \1<>(", txt)

        # Check if this is an ArmorItem subclass with inline ArmorMaterial
        if "extends ArmorItem" in txt and "new ArmorMaterial(){" in txt:
            # Extract fields from inline ArmorMaterial
            dur_m = re.search(r"return \(new int\[\]\{13, 15, 16, 11\}\)\[.*?\] \* (\d+);", txt)
            def_m = re.search(r"return \(new int\[\]\{(\d+), (\d+), (\d+), (\d+)\}\)\[", txt)
            enc_m = re.search(r"public int getEnchantmentValue\(\)\s*\{\s*return (\d+);\s*\}", txt)
            snd_m = re.search(r"public SoundEvent getEquipSound\(\)\s*\{\s*return \(SoundEvent\)(.+?);\s*\}", txt)
            rep_m = re.search(r"public Ingredient getRepairIngredient\(\)\s*\{\s*return (.+?);\s*\}", txt)
            nam_m = re.search(r'public String getName\(\)\s*\{\s*return "([^"]+)";\s*\}', txt)
            tou_m = re.search(r"public float getToughness\(\)\s*\{\s*return ([0-9.f]+);\s*\}", txt)
            kb_m = re.search(r"public float getKnockbackResistance\(\)\s*\{\s*return ([0-9.f]+);\s*\}", txt)
            cls_m = re.search(r"public abstract class (\w+)\s+extends ArmorItem", txt)

            if all([dur_m, def_m, enc_m, snd_m, rep_m, nam_m, tou_m, kb_m, cls_m]):
                cls_name = cls_m.group(1)
                const_name = re.sub(r"(?<!^)(?=[A-Z])", "_", cls_name).upper()
                mat_name = nam_m.group(1)
                dur_mult = int(dur_m.group(1))
                d_boots, d_legs, d_chest, d_helm = def_m.groups()
                ench = enc_m.group(1)
                snd_expr = snd_m.group(1).strip()
                rep_expr = rep_m.group(1).strip()
                tough = tou_m.group(1)
                kb = kb_m.group(1)

                armor_materials.append((
                    const_name, mat_name, dur_mult,
                    (d_boots, d_legs, d_chest, d_helm),
                    ench, snd_expr, rep_expr, tough, kb
                ))

                # Replace constructor super(new ArmorMaterial(){...}, type, properties)
                txt = re.sub(
                    r"super\(new ArmorMaterial\(\)\{.*?\n\s*\},\s*type,\s*properties\);",
                    f"super(SurvivalInstinctModArmorMaterials.{const_name}, type, properties.durability(type.getDurability({dur_mult})));",
                    txt,
                    flags=re.DOTALL,
                )
                # Ensure import of SurvivalInstinctModArmorMaterials
                txt = txt.replace(
                    "import net.minecraft.world.item.ArmorMaterial;",
                    "import net.minecraft.world.item.ArmorMaterial;\nimport com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModArmorMaterials;",
                )
                # Update getArmorTexture(ItemStack, Entity, EquipmentSlot, String) -> 1.21.1 signature
                txt = re.sub(
                    r'public String getArmorTexture\(ItemStack stack, Entity entity, EquipmentSlot slot, String type\)\s*\{\s*return "([^"]+)";\s*\}',
                    r'@Override\n        public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {\n            return ResourceLocation.parse("\1");\n        }',
                    txt,
                )

        dst = OUT_ROOT / rel
        dst.parent.mkdir(parents=True, exist_ok=True)
        dst.write_text(txt, encoding="utf-8")
        count += 1

    # Write SurvivalInstinctModArmorMaterials.java
    am_lines = [
        "package com.chaoszpack.port.survivalinstinct.init;",
        "",
        "import java.util.EnumMap;",
        "import java.util.List;",
        "import java.util.function.Supplier;",
        "import net.minecraft.Util;",
        "import net.minecraft.core.Holder;",
        "import net.minecraft.core.registries.BuiltInRegistries;",
        "import net.minecraft.core.registries.Registries;",
        "import net.minecraft.resources.ResourceLocation;",
        "import net.minecraft.sounds.SoundEvent;",
        "import net.minecraft.world.item.ArmorItem;",
        "import net.minecraft.world.item.ArmorMaterial;",
        "import net.minecraft.world.item.ItemStack;",
        "import net.minecraft.world.item.Items;",
        "import net.minecraft.world.item.crafting.Ingredient;",
        "import net.minecraft.world.level.ItemLike;",
        "import net.minecraft.world.level.block.Blocks;",
        "import net.neoforged.neoforge.registries.DeferredHolder;",
        "import net.neoforged.neoforge.registries.DeferredRegister;",
        "",
        "public class SurvivalInstinctModArmorMaterials {",
        '    public static final DeferredRegister<ArmorMaterial> REGISTRY = DeferredRegister.create(Registries.ARMOR_MATERIAL, "survival_instinct");',
        "",
    ]

    seen_consts = set()
    for const_name, mat_name, dur_mult, (db, dl, dc, dh), ench, snd_expr, rep_expr, tough, kb in armor_materials:
        if const_name in seen_consts:
            continue
        seen_consts.add(const_name)
        # Convert BuiltInRegistries.SOUND_EVENT.get(...) -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(...)
        snd_holder = f"BuiltInRegistries.SOUND_EVENT.wrapAsHolder({snd_expr})"
        am_lines.extend([
            f'    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> {const_name} = REGISTRY.register("{mat_name}", () -> new ArmorMaterial(',
            f"        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {{",
            f"            map.put(ArmorItem.Type.BOOTS, {db});",
            f"            map.put(ArmorItem.Type.LEGGINGS, {dl});",
            f"            map.put(ArmorItem.Type.CHESTPLATE, {dc});",
            f"            map.put(ArmorItem.Type.HELMET, {dh});",
            f"            map.put(ArmorItem.Type.BODY, {dc});",
            f"        }}),",
            f"        {ench},",
            f"        {snd_holder},",
            f"        () -> {rep_expr},",
            f'        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("survival_instinct", "{mat_name}"))),',
            f"        {tough},",
            f"        {kb}",
            f"    ));",
        ])

    am_lines.append("}")
    (OUT_ROOT / "init" / "SurvivalInstinctModArmorMaterials.java").write_text("\n".join(am_lines) + "\n", encoding="utf-8")

    print(f"Ported {count} Java files + generated SurvivalInstinctModArmorMaterials ({len(seen_consts)} materials)")


if __name__ == "__main__":
    main()
