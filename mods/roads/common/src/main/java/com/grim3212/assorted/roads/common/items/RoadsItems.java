package com.grim3212.assorted.roads.common.items;

import com.grim3212.assorted.roads.common.blocks.RoadsBlocks;
import com.grim3212.assorted.roads.Constants;
import com.grim3212.assorted.lib.registry.IRegistryObject;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class RoadsItems {

    public static final IRegistryObject<Item> TARBALL = register("tarball", props -> new Item(props));
    public static final IRegistryObject<AsphaltItem> ASPHALT = register("asphalt", props -> new AsphaltItem(props));

    private static <T extends Item> IRegistryObject<T> register(final String name, final Function<Item.Properties, ? extends T> factory) {
        return RoadsBlocks.ITEMS.register(name, () -> factory.apply(new Item.Properties()));
    }

    public static void init() {
    }
}
