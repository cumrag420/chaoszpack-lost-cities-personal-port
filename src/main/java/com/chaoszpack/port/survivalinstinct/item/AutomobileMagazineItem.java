package com.chaoszpack.port.survivalinstinct.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class AutomobileMagazineItem
extends Item {
    public AutomobileMagazineItem() {
        super(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON));
    }
}

