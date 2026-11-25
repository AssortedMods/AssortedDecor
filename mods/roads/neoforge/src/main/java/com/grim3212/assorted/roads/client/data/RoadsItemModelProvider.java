package com.grim3212.assorted.roads.client.data;

import com.grim3212.assorted.roads.Constants;
import com.grim3212.assorted.roads.common.items.RoadsItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models for everything but block items, which {@link RoadsBlockstateProvider} models. */
public class RoadsItemModelProvider extends ItemModelProvider {

    public RoadsItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Roads item models";
    }

    @Override
    protected void registerModels() {
        // Both keep their texture at item/<id>, which basicItem derives on its own.
        this.basicItem(RoadsItems.TARBALL.get());
        this.basicItem(RoadsItems.ASPHALT.get());
    }
}
