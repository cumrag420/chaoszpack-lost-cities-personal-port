package com.chaoszpack.port.survivalinstinct.potion;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class DashOnCooldownMobEffect extends MobEffect {
    public DashOnCooldownMobEffect() {
        super(MobEffectCategory.NEUTRAL, -1781788);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
