package com.grim3212.assorted.gates.common.items;

import com.grim3212.assorted.gates.common.sounds.GatesSounds;
import com.grim3212.assorted.gates.common.blocks.GatesBlocks;
import com.grim3212.assorted.lib.registry.IRegistryObject;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class GatesItems {

    public static final IRegistryObject<Item> GATE_GRATING = register("gate_grating", props -> new Item(props));
    public static final IRegistryObject<Item> GARAGE_PANEL = register("garage_panel", props -> new Item(props));
    public static final IRegistryObject<GateActivatorItem> GATE_TRUMPET = register("gate_trumpet", props -> new GateActivatorItem(GatesBlocks.CASTLE_GATE::get, GatesSounds.GATE_TRUMPET::get, 60, props.stacksTo(1)));
    public static final IRegistryObject<GateActivatorItem> GARAGE_REMOTE = register("garage_remote", props -> new GateActivatorItem(GatesBlocks.GARAGE_DOOR::get, GatesSounds.GARAGE_REMOTE::get, 18, props.stacksTo(1)));

    private static <T extends Item> IRegistryObject<T> register(final String name, final Function<Item.Properties, ? extends T> factory) {
        return GatesBlocks.ITEMS.register(name, () -> factory.apply(new Item.Properties()));
    }

    public static void init() {
    }
}
