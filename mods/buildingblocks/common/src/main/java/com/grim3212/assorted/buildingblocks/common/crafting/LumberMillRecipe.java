package com.grim3212.assorted.buildingblocks.common.crafting;

import com.grim3212.assorted.buildingblocks.common.blocks.BuildingBlocksBlocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** A stonecutter recipe for the lumber mill: one input, one result, picked from a list. */
public class LumberMillRecipe extends SingleItemRecipe {

    public static final RecipeSerializer<LumberMillRecipe> SERIALIZER = new SingleItemRecipe.Serializer<>(LumberMillRecipe::new) {
    };

    public LumberMillRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(BuildingBlocksRecipeTypes.LUMBER_MILL.get(), SERIALIZER, group, ingredient, result);
    }

    /** What is cut. */
    public Ingredient input() {
        return this.ingredient;
    }

    /** What one cut makes, for the lumber mill's buttons. */
    public ItemStack resultItem() {
        return this.result.copy();
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.ingredient.test(input.item());
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(BuildingBlocksBlocks.LUMBER_MILL.get());
    }
}
