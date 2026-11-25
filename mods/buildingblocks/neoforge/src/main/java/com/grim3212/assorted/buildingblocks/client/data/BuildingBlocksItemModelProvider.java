package com.grim3212.assorted.buildingblocks.client.data;

import com.grim3212.assorted.buildingblocks.Constants;
import com.grim3212.assorted.buildingblocks.common.items.BuildingBlocksItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models for everything but block items, which {@link BuildingBlocksBlockstateProvider} models. */
public class BuildingBlocksItemModelProvider extends ItemModelProvider {

    public BuildingBlocksItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Building Blocks item models";
    }

    @Override
    protected void registerModels() {
        this.basicItem(BuildingBlocksItems.CHAIN_LINK.get());
    }
}
