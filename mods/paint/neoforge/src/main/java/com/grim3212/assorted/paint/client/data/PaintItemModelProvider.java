package com.grim3212.assorted.paint.client.data;

import com.grim3212.assorted.paint.Constants;
import com.grim3212.assorted.paint.common.items.PaintItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models for the rollers, held like a tool; this mod has no blocks. */
public class PaintItemModelProvider extends ItemModelProvider {

    public PaintItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Paint item models";
    }

    @Override
    protected void registerModels() {
        this.handheld(PaintItems.PAINT_ROLLER.get());
        PaintItems.PAINT_ROLLER_COLORS.forEach((color, roller) -> this.handheld(roller.get()));
    }

    /** Held like a tool, with its texture at item/<id>. */
    private void handheld(Item item) {
        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        this.withExistingParent(name, "item/handheld").texture("layer0", modLoc("item/" + name));
    }
}
