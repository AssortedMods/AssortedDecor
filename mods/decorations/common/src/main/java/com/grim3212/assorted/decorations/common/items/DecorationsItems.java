package com.grim3212.assorted.decorations.common.items;

import com.grim3212.assorted.decorations.common.blocks.DecorationsBlocks;
import com.grim3212.assorted.lib.registry.IRegistryObject;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class DecorationsItems {

    public static final IRegistryObject<Item> UNFIRED_PLANTER_POT = register("unfired_planter_pot", props -> new Item(props));
    public static final IRegistryObject<Item> UNFIRED_CLAY_DECORATION = register("unfired_clay_decoration", props -> new Item(props));

    private static <T extends Item> IRegistryObject<T> register(final String name, final Function<Item.Properties, ? extends T> factory) {
        return DecorationsBlocks.ITEMS.register(name, () -> factory.apply(new Item.Properties()));
    }

    public static void init() {
    }
}
