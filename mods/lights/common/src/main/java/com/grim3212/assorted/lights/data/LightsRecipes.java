package com.grim3212.assorted.lights.data;

import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.core.HolderLookup;
import com.grim3212.assorted.lights.Constants;
import com.grim3212.assorted.lights.api.LightsTags;
import com.grim3212.assorted.lights.common.blocks.FluroBlock;
import com.grim3212.assorted.lights.common.blocks.LightsBlocks;
import com.grim3212.assorted.lib.core.conditions.ConditionalRecipeProvider;
import com.grim3212.assorted.lib.util.DyeHelper;
import com.grim3212.assorted.lib.util.LibCommonTags;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

public class LightsRecipes extends ConditionalRecipeProvider {

    public LightsRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MOD_ID);
    }

    @Override
    public void registerConditions() {
        // Extra conditions for tag availability
        this.addConditions(itemTagExists(LightsTags.Items.INGOTS_ALUMINUM), LightsBlocks.ILLUMINATION_PLATE.getId(), LightsBlocks.ILLUMINATION_TUBE.getId());
    }

    @Override
    public void buildRecipes() {
        super.buildRecipes();

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightsBlocks.ILLUMINATION_TUBE.get(), 4).define('G', LibCommonTags.Items.GLASS).define('L', LibCommonTags.Items.DUSTS_GLOWSTONE).define('A', LibCommonTags.Items.INGOTS_IRON).pattern(" A ").pattern("GLG").pattern(" A ").unlockedBy("has_aluminum", has(LibCommonTags.Items.INGOTS_IRON)).unlockedBy("has_glowstone", has(LibCommonTags.Items.DUSTS_GLOWSTONE)).save(this.output, key("illumination_tube_iron"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightsBlocks.ILLUMINATION_PLATE.get(), 8).define('G', LibCommonTags.Items.GLASS_PANES).define('L', LightsBlocks.ILLUMINATION_TUBE.get()).define('A', LibCommonTags.Items.INGOTS_IRON).pattern("GGG").pattern("ALA").pattern("GGG").unlockedBy("has_aluminum", has(LibCommonTags.Items.INGOTS_IRON)).unlockedBy("has_glowstone", has(LibCommonTags.Items.DUSTS_GLOWSTONE)).save(this.output, key("illumination_plate_iron"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightsBlocks.ILLUMINATION_PLATE.get(), 8).define('G', LibCommonTags.Items.GLASS_PANES).define('L', LightsBlocks.ILLUMINATION_TUBE.get()).define('A', LightsTags.Items.INGOTS_ALUMINUM).pattern("GGG").pattern("ALA").pattern("GGG").unlockedBy("has_aluminum", has(LightsTags.Items.INGOTS_ALUMINUM)).unlockedBy("has_glowstone", has(LibCommonTags.Items.DUSTS_GLOWSTONE)).save(this.output, key(LightsBlocks.ILLUMINATION_PLATE.getId().getPath()));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightsBlocks.ILLUMINATION_TUBE.get(), 4).define('G', LibCommonTags.Items.GLASS).define('L', LibCommonTags.Items.DUSTS_GLOWSTONE).define('A', LightsTags.Items.INGOTS_ALUMINUM).pattern(" A ").pattern("GLG").pattern(" A ").unlockedBy("has_aluminum", has(LightsTags.Items.INGOTS_ALUMINUM)).unlockedBy("has_glowstone", has(LibCommonTags.Items.DUSTS_GLOWSTONE)).save(this.output, key(LightsBlocks.ILLUMINATION_TUBE.getId().getPath()));
        FluroBlock.FLURO_BY_DYE.entrySet().stream().forEach((x) -> {
            FluroBlock b = x.getValue().get();
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, b, 4).define('G', LibCommonTags.Items.GLASS).define('L', LightsBlocks.ILLUMINATION_TUBE.get()).define('A', DyeHelper.getDyeTag(b.getColor())).pattern("GAG").pattern("ALA").pattern("GAG").unlockedBy("has_dye", has(LibCommonTags.Items.DYES)).unlockedBy("has_tube", has(LightsBlocks.ILLUMINATION_TUBE.get())).save(this.output);
        });

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightsBlocks.PAPER_LANTERN.get()).define('P', Items.PAPER).define('C', LightsTags.Items.LANTERN_SOURCE).pattern(" P ").pattern("PCP").unlockedBy("has_lantern_input", has(LightsTags.Items.LANTERN_SOURCE)).save(this.output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightsBlocks.BONE_LANTERN.get()).define('P', LibCommonTags.Items.BONES).define('C', LightsTags.Items.LANTERN_SOURCE).pattern(" P ").pattern("PCP").unlockedBy("has_lantern_input", has(LightsTags.Items.LANTERN_SOURCE)).save(this.output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightsBlocks.IRON_LANTERN.get()).define('P', LibCommonTags.Items.INGOTS_IRON).define('C', LightsTags.Items.LANTERN_SOURCE).pattern(" P ").pattern("PCP").unlockedBy("has_lantern_input", has(LightsTags.Items.LANTERN_SOURCE)).save(this.output);
    }

    private static ResourceLocation key(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
    }
}
