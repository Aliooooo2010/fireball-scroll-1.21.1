package com.drawer.fireballscroll.registry;

import com.drawer.fireballscroll.FireballScrollMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, FireballScrollMod.MOD_ID);

    public static final Supplier<SoundEvent> SCROLL_CAST_WHOOSH = SOUND_EVENTS.register("scroll_cast_whoosh",
            () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(FireballScrollMod.MOD_ID, "scroll_cast_whoosh")
            ));
}
