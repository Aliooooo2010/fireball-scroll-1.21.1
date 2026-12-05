package com.drawer.fireballscroll.registry;

import com.drawer.fireballscroll.FireballScrollMod;
import com.drawer.fireballscroll.item.FireballScrollItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FireballScrollMod.MOD_ID);

    public static final DeferredItem<Item> FIREBALL_SCROLL = ITEMS.register("fireball_scroll",
            () -> new FireballScrollItem(new Item.Properties().stacksTo(1)));
}
