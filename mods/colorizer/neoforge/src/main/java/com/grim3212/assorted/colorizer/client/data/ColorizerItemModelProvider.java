package com.grim3212.assorted.colorizer.client.data;

import com.grim3212.assorted.colorizer.Constants;
import com.grim3212.assorted.colorizer.common.items.ColorizerItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models for everything but block items, which {@link ColorizerBlockstateProvider} models. */
public class ColorizerItemModelProvider extends ItemModelProvider {

    public ColorizerItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Colorizer item models";
    }

    @Override
    protected void registerModels() {
        colorizerBrush();
    }

    /**
     * The brush, drawn by the colorizer model loader: its bristles take the {@code #stored} texture
     * of the block it has picked up, read from the stack through the model's item overrides. Tint
     * index 0, which {@code item/brush} stamps on the bristle faces, colours a tinted stored block.
     */
    private void colorizerBrush() {
        Item item = ColorizerItems.COLORIZER_BRUSH.get();
        ResourceLocation brush = resource("item/brush");
        this.getBuilder(BuiltInRegistries.ITEM.getKey(item).getPath())
                .parent(ColorizerBlockstateProvider.unchecked(brush))
                .texture("particle", ColorizerBlockstateProvider.COLORIZER_TEXTURE)
                .customLoader(ColorizerModelBuilder::begin)
                .colorizer(brush)
                .addTexture("handle", resource("block/brush_handle"));
    }

    private static ResourceLocation resource(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
    }
}
