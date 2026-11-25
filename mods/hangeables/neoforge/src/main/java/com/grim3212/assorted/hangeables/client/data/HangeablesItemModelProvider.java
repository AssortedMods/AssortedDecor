package com.grim3212.assorted.hangeables.client.data;

import com.grim3212.assorted.hangeables.Constants;
import com.grim3212.assorted.hangeables.common.items.HangeablesItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models for everything but block items, which {@link HangeablesBlockstateProvider} models. */
public class HangeablesItemModelProvider extends ItemModelProvider {

    public HangeablesItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Hangeables item models";
    }

    @Override
    protected void registerModels() {
        // HangeablesItems.NEON_SIGN is a block item, so it belongs to HangeablesBlockstateProvider;
        // listing it here too would write models/item/neon_sign.json twice.
        this.basicItem(HangeablesItems.WALLPAPER.get());
        this.basicItem(HangeablesItems.WOOD_FRAME.get());
        this.basicItem(HangeablesItems.IRON_FRAME.get());
    }
}
