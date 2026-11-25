package com.grim3212.assorted.displays.client.data;

import com.grim3212.assorted.displays.Constants;
import com.grim3212.assorted.displays.common.items.DisplaysItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models for everything but block items, which {@link DisplaysBlockstateProvider} models. */
public class DisplaysItemModelProvider extends ItemModelProvider {

    public DisplaysItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Displays item models";
    }

    @Override
    protected void registerModels() {
        this.withExistingParent("resizing_tool", "item/handheld").texture("layer0", modLoc("item/resizing_tool"));
    }
}
