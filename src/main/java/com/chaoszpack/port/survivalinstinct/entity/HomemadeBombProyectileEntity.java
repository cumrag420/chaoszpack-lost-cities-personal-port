package com.chaoszpack.port.survivalinstinct.entity;

import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModEntities;
import com.chaoszpack.port.survivalinstinct.init.SurvivalInstinctModItems;
import com.chaoszpack.port.survivalinstinct.procedures.HomemadeBombProyectileProjectileExplosionProcedure;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(value = Dist.CLIENT, _interface = ItemSupplier.class)
public class HomemadeBombProyectileEntity extends AbstractArrow implements ItemSupplier {
    public static final ItemStack PROJECTILE_ITEM = new ItemStack(SurvivalInstinctModItems.HOMEMADE_IMPACT_BOMB.get());

    public HomemadeBombProyectileEntity(EntityType<? extends HomemadeBombProyectileEntity> type, Level world) {
        super(type, world);
    }

    public HomemadeBombProyectileEntity(EntityType<? extends HomemadeBombProyectileEntity> type, double x, double y, double z, Level world) {
        super(type, x, y, z, world, PROJECTILE_ITEM.copy(), null);
    }

    public HomemadeBombProyectileEntity(EntityType<? extends HomemadeBombProyectileEntity> type, LivingEntity entity, Level world) {
        super(type, entity, world, PROJECTILE_ITEM.copy(), null);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ItemStack getItem() {
        return PROJECTILE_ITEM.copy();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return PROJECTILE_ITEM.copy();
    }

    @Override
    protected void doPostHurtEffects(LivingEntity entity) {
        super.doPostHurtEffects(entity);
        entity.setArrowCount(entity.getArrowCount() - 1);
    }

    @Override
    public void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);
        HomemadeBombProyectileProjectileExplosionProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), entityHitResult.getEntity());
    }

    @Override
    public void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        HomemadeBombProyectileProjectileExplosionProcedure.execute(this.level(), blockHitResult.getBlockPos().getX(), blockHitResult.getBlockPos().getY(), blockHitResult.getBlockPos().getZ(), this.getOwner());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.inGround) {
            this.discard();
        }
    }

    public static HomemadeBombProyectileEntity shoot(Level world, LivingEntity entity, RandomSource source) {
        return shoot(world, entity, source, 0.7f, 3.0, 0);
    }

    public static HomemadeBombProyectileEntity shoot(Level world, LivingEntity entity, RandomSource source, float pullingPower) {
        return shoot(world, entity, source, pullingPower * 0.7f, 3.0, 0);
    }

    public static HomemadeBombProyectileEntity shoot(Level world, LivingEntity entity, RandomSource random, float power, double damage, int knockback) {
        HomemadeBombProyectileEntity entityarrow = new HomemadeBombProyectileEntity(SurvivalInstinctModEntities.HOMEMADE_BOMB_PROYECTILE.get(), entity, world);
        entityarrow.shoot(entity.getViewVector(1.0f).x, entity.getViewVector(1.0f).y, entity.getViewVector(1.0f).z, power * 2.0f, 0.0f);
        entityarrow.setSilent(true);
        entityarrow.setCritArrow(false);
        entityarrow.setBaseDamage(damage);
        world.addFreshEntity(entityarrow);
        SoundEvent snd = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.egg.throw"));
        if (snd != null) {
            world.playSound(null, entity.getX(), entity.getY(), entity.getZ(), snd, SoundSource.PLAYERS, 1.0f, 1.0f / (random.nextFloat() * 0.5f + 1.0f) + power / 2.0f);
        }
        return entityarrow;
    }

    public static HomemadeBombProyectileEntity shoot(LivingEntity entity, LivingEntity target) {
        HomemadeBombProyectileEntity entityarrow = new HomemadeBombProyectileEntity(SurvivalInstinctModEntities.HOMEMADE_BOMB_PROYECTILE.get(), entity, entity.level());
        double dx = target.getX() - entity.getX();
        double dy = target.getY() + target.getEyeHeight() - 1.1;
        double dz = target.getZ() - entity.getZ();
        entityarrow.shoot(dx, dy - entityarrow.getY() + Math.hypot(dx, dz) * 0.2f, dz, 1.4f, 12.0f);
        entityarrow.setSilent(true);
        entityarrow.setBaseDamage(3.0);
        entityarrow.setCritArrow(false);
        entity.level().addFreshEntity(entityarrow);
        SoundEvent snd = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.egg.throw"));
        if (snd != null) {
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), snd, SoundSource.PLAYERS, 1.0f, 1.0f / (RandomSource.create().nextFloat() * 0.5f + 1.0f));
        }
        return entityarrow;
    }
}
