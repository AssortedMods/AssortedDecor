package com.grim3212.assorted.colorizer.common.items;

import com.grim3212.assorted.colorizer.common.blocks.ColorizerBlocks;
import com.grim3212.assorted.lib.registry.IRegistryObject;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class ColorizerItems {

    public static final IRegistryObject<ColorizerBrush> COLORIZER_BRUSH = register("colorizer_brush", props -> new ColorizerBrush(props));

    private static <T extends Item> IRegistryObject<T> register(final String name, final Function<Item.Properties, ? extends T> factory) {
        return ColorizerBlocks.ITEMS.register(name, () -> factory.apply(new Item.Properties()));
    }

    public static void init() {
    }
}
