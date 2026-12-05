package com.drawer.fireballscroll.registry;

import com.drawer.fireballscroll.FireballScrollMod;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.createRegistries(Registries.DATA_COMPONENT_TYPE, FireballScrollMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> CHARGE_PROGRESS =
            DATA_COMPONENTS.register("charge_progress", () ->
                    DataComponentType.<Float>builder()
                            .persistent(Codec.FLOAT)
                            .networkSynchronized(ByteBufCodecs.FLOAT)
                            .build()
            );
}
