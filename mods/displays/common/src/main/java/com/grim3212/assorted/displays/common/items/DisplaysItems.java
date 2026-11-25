package com.grim3212.assorted.displays.common.items;

import com.grim3212.assorted.displays.common.blocks.DisplaysBlocks;
import com.grim3212.assorted.lib.registry.IRegistryObject;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class DisplaysItems {

    public static final IRegistryObject<ResizingToolItem> RESIZING_TOOL = register("resizing_tool", props -> new ResizingToolItem(props.stacksTo(1)));

    private static <T extends Item> IRegistryObject<T> register(final String name, final Function<Item.Properties, ? extends T> factory) {
        return DisplaysBlocks.ITEMS.register(name, () -> factory.apply(new Item.Properties()));
    }

    public static void init() {
    }
}
