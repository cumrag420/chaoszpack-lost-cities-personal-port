package com.chaoszpack.port.survivalinstinct.item;

import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModItems;
import com.chaoszpack.port.survivalinstinct.procedures.BleedingHitWeaponProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public class GlaiveCircularSawItem
extends AxeItem {
    private static final Tier TIER = new Tier(){

            public int getUses() {
                return 190;
            }

            public float getSpeed() {
                return 10.0f;
            }

            public float getAttackDamageBonus() {
                return 8.0f;
            }

            public TagKey<Block> getIncorrectBlocksForDrops() {
                return BlockTags.INCORRECT_FOR_IRON_TOOL;
            }

            public int getEnchantmentValue() {
                return 2;
            }

            public Ingredient getRepairIngredient() {
                return Ingredient.of((ItemStack[])new ItemStack[]{new ItemStack((ItemLike)SurvivalInstinctModItems.BATTERIES.get())});
            }
        };
    public GlaiveCircularSawItem() {
        super(TIER, (new Item.Properties()).attributes(AxeItem.createAttributes(TIER, 1.0f, -3.1f)));
    }

    public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
        boolean retval = super.hurtEnemy(itemstack, entity, sourceentity);
        BleedingHitWeaponProcedure.execute((Entity)entity);
        return retval;
    }
}

