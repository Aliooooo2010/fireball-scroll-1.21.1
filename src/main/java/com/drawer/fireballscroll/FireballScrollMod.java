package com.drawer.fireballscroll;

import com.drawer.fireballscroll.registry.ModDataComponents;
import com.drawer.fireballscroll.registry.ModEntities;
import com.drawer.fireballscroll.registry.ModItems;
import com.drawer.fireballscroll.registry.ModSounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(FireballScrollMod.MOD_ID)
public class FireballScrollMod {
    public static final String MOD_ID = "fireballscroll";

    public FireballScrollMod(IEventBus modEventBus) {
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
    }
}
