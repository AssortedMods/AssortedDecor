package com.grim3212.assorted.decorations.client.data;

import com.grim3212.assorted.decorations.Constants;
import com.grim3212.assorted.decorations.common.items.DecorationsItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models for everything but block items, which {@link DecorationsBlockstateProvider} models. */
public class DecorationsItemModelProvider extends ItemModelProvider {

    public DecorationsItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Decorations item models";
    }

    @Override
    protected void registerModels() {
        this.basicItem(DecorationsItems.UNFIRED_PLANTER_POT.get());
        this.basicItem(DecorationsItems.UNFIRED_CLAY_DECORATION.get());
    }
}
