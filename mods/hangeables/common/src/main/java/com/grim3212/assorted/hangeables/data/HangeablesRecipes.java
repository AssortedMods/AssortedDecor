package com.grim3212.assorted.hangeables.data;

import com.grim3212.assorted.hangeables.Constants;
import com.grim3212.assorted.hangeables.common.blocks.HangeablesBlocks;
import com.grim3212.assorted.hangeables.common.items.HangeablesItems;
import com.grim3212.assorted.lib.core.conditions.ConditionalRecipeProvider;
import com.grim3212.assorted.lib.util.LibCommonTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class HangeablesRecipes extends ConditionalRecipeProvider {

    public HangeablesRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MOD_ID);
    }

    @Override
    public void registerConditions() {
    }

    @Override
    public void buildRecipes() {
        super.buildRecipes();

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HangeablesItems.WALLPAPER.get()).define('X', ItemTags.WOOL).define('#', Items.PAPER).pattern("#X").pattern("#X").pattern("#X").unlockedBy("has_paper", has(Items.PAPER)).save(this.output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HangeablesItems.WOOD_FRAME.get()).define('X', ItemTags.PLANKS).pattern("  X").pattern(" X ").pattern("X  ").unlockedBy("has_planks", has(ItemTags.PLANKS)).save(this.output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HangeablesItems.IRON_FRAME.get()).define('X', LibCommonTags.Items.INGOTS_IRON).pattern("  X").pattern(" X ").pattern("X  ").unlockedBy("has_iron", has(LibCommonTags.Items.INGOTS_IRON)).save(this.output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HangeablesBlocks.CALENDAR.get()).define('#', Items.PAPER).pattern("##").pattern("##").pattern("##").unlockedBy("has_paper", has(Items.PAPER)).save(this.output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HangeablesBlocks.WALL_CLOCK.get()).define('#', ItemTags.PLANKS).define('C', Items.CLOCK).pattern("###").pattern("#C#").pattern("###").unlockedBy("has_clock", has(Items.CLOCK)).save(this.output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HangeablesBlocks.WALL_CLOCK.get()).define('#', ItemTags.PLANKS).define('R', LibCommonTags.Items.DUSTS_REDSTONE).define('G', LibCommonTags.Items.INGOTS_GOLD).pattern("#G#").pattern("GRG").pattern("#G#").unlockedBy("has_redstone", has(LibCommonTags.Items.DUSTS_REDSTONE)).unlockedBy("has_gold", has(LibCommonTags.Items.INGOTS_GOLD)).save(this.output, key("wall_clock_alt"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HangeablesItems.NEON_SIGN.get(), 3).define('X', LibCommonTags.Items.OBSIDIAN).define('G', ItemTags.PLANKS).define('C', LibCommonTags.Items.DUSTS_REDSTONE).pattern("XXX").pattern("XCX").pattern(" G ").unlockedBy("has_obsidian", has(LibCommonTags.Items.OBSIDIAN)).save(this.output);
    }

    private static ResourceLocation key(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
    }
}
