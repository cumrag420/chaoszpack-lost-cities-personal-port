package com.chaoszpack.port.survivalinstinct.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class ApplianceMagazineItem
extends Item {
    public ApplianceMagazineItem() {
        super(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON));
    }
}

