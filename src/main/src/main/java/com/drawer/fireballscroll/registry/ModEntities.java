package com.drawer.fireballscroll.registry;

import com.drawer.fireballscroll.FireballScrollMod;
import com.drawer.fireballscroll.entity.FireballProjectileEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, FireballScrollMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<FireballProjectileEntity>> CHARGING_FIREBALL =
            ENTITIES.register("charging_fireball", () ->
                    EntityType.Builder.<FireballProjectileEntity>of(FireballProjectileEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(8)
                            .updateInterval(1)
                            .build(FireballScrollMod.MOD_ID + ":charging_fireball")
            );
}
