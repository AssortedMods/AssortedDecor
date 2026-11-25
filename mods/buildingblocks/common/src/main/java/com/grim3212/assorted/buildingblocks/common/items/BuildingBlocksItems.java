package com.grim3212.assorted.buildingblocks.common.items;

import com.grim3212.assorted.buildingblocks.common.blocks.BuildingBlocksBlocks;
import com.grim3212.assorted.lib.registry.IRegistryObject;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class BuildingBlocksItems {

    public static final IRegistryObject<Item> CHAIN_LINK = register("chain_link", props -> new Item(props));

    private static <T extends Item> IRegistryObject<T> register(final String name, final Function<Item.Properties, ? extends T> factory) {
        return BuildingBlocksBlocks.ITEMS.register(name, () -> factory.apply(new Item.Properties()));
    }

    public static void init() {
    }
}
