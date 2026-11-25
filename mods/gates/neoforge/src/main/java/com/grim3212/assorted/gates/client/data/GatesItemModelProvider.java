package com.grim3212.assorted.gates.client.data;

import com.grim3212.assorted.gates.Constants;
import com.grim3212.assorted.gates.common.items.GatesItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models for everything but block items, which {@link GatesBlockstateProvider} models. */
public class GatesItemModelProvider extends ItemModelProvider {

    public GatesItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Gates item models";
    }

    @Override
    protected void registerModels() {
        this.basicItem(GatesItems.GATE_GRATING.get());
        this.basicItem(GatesItems.GARAGE_PANEL.get());
        this.handheld(GatesItems.GATE_TRUMPET.get());
        this.basicItem(GatesItems.GARAGE_REMOTE.get());
    }

    /** Held like a tool, with its texture at item/<id>. */
    private void handheld(Item item) {
        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        this.withExistingParent(name, "item/handheld").texture("layer0", modLoc("item/" + name));
    }
}
