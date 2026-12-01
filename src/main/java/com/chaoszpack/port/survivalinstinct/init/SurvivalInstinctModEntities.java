package com.chaoszpack.port.survivalinstinct.init;

import com.chaoszpack.port.survivalinstinct.entity.HomemadeBombProyectileEntity;
import com.chaoszpack.port.survivalinstinct.entity.MolotovEntity;
import com.chaoszpack.port.survivalinstinct.entity.NailProyectileEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SurvivalInstinctModEntities {
    public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(Registries.ENTITY_TYPE, "survival_instinct");
    public static final DeferredHolder<EntityType<?>, EntityType<HomemadeBombProyectileEntity>> HOMEMADE_BOMB_PROYECTILE = register(
            "homemade_bomb_proyectile",
            EntityType.Builder.<HomemadeBombProyectileEntity>of(HomemadeBombProyectileEntity::new, MobCategory.MISC)
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(64)
                    .setUpdateInterval(1)
                    .sized(0.5f, 0.5f));
    public static final DeferredHolder<EntityType<?>, EntityType<MolotovEntity>> MOLOTOV = register(
            "molotov",
            EntityType.Builder.<MolotovEntity>of(MolotovEntity::new, MobCategory.MISC)
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(64)
                    .setUpdateInterval(1)
                    .sized(0.5f, 0.5f));
    public static final DeferredHolder<EntityType<?>, EntityType<NailProyectileEntity>> NAIL_PROYECTILE = register(
            "nail_proyectile",
            EntityType.Builder.<NailProyectileEntity>of(NailProyectileEntity::new, MobCategory.MISC)
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(64)
                    .setUpdateInterval(1)
                    .sized(0.5f, 0.5f));

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
        return REGISTRY.register(registryname, () -> entityTypeBuilder.build(registryname));
    }
}
