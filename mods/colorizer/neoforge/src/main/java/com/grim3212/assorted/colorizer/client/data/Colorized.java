package com.grim3212.assorted.colorizer.client.data;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;

import java.util.function.Consumer;

/**
 * Colorizer models: each shape is written once as a {@code #stored} template, then as the colorizer
 * loader model that fills the template from the block stored in it.
 */
record Colorized(ColorizerBlockstateProvider provider) {

    /**
     * @param elements adds the template's boxes, every face drawing {@code #stored}
     */
    ModelFile model(Block block, Consumer<BlockModelBuilder> elements, String suffix) {
        String path = "block/" + ColorizerBlockstateProvider.name(block) + suffix;
        ResourceLocation template = ColorizerBlockstateProvider.resource(path + "_template");
        BlockModelBuilder shape = this.provider.models().getBuilder(template.toString())
                .parent(ColorizerBlockstateProvider.unchecked(ColorizerBlockstateProvider.MC_BLOCK))
                .texture("particle", ColorizerBlockstateProvider.COLORIZER_TEXTURE)
                .texture("stored", ColorizerBlockstateProvider.COLORIZER_TEXTURE);
        elements.accept(shape);
        return this.provider.colorizerModel(path, template, builder -> {
        });
    }

    void item(Block block, ModelFile model) {
        this.provider.colorizerItem(block, model);
    }
}
