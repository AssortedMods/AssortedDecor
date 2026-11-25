package com.grim3212.assorted.paint.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonWriter;
import com.grim3212.assorted.lib.core.conditions.ConditionalRecipeProvider;
import com.grim3212.assorted.lib.util.DyeHelper;
import com.grim3212.assorted.lib.util.LibCommonTags;
import com.grim3212.assorted.paint.Constants;
import com.grim3212.assorted.paint.api.PaintTags;
import com.grim3212.assorted.paint.common.crafting.RollerDyeingRecipe;
import com.grim3212.assorted.paint.common.items.PaintItems;
import com.grim3212.assorted.paint.common.items.PaintRollerItem;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Every recipe that takes a paint roller. The ones that paint another part's blocks name them by id and load only
 * with that mod, so this mod never needs the others' code.
 */
public class PaintRecipes extends ConditionalRecipeProvider {

    private static final String ROADS = "assortedroads";
    private static final String LIGHTS = "assortedlights";
    private static final String BUILDING_BLOCKS = "assortedbuildingblocks";

    /** The state a siding block keeps its color in, spelled out as Assorted Building Blocks has it. */
    private static final EnumProperty<DyeColor> SIDING_COLOR = EnumProperty.create("color", DyeColor.class);

    /**
     * Stand-ins for another part's items, which are not registered while this mod's data is generated. 1.21.1's
     * recipe builders only take a registered item, so the recipe is built around these and each is swapped for the
     * real id as the json is written; neither can be crafted or used in a recipe of ours.
     */
    private static final Item RESULT_STAND_IN = Items.BARRIER;
    private static final Item INGREDIENT_STAND_IN = Items.STRUCTURE_VOID;

    /** What each recipe built around a stand-in really makes and takes, by recipe id. Files are written while recipes are still being built. */
    private final Map<ResourceLocation, Foreign> foreign = new ConcurrentHashMap<>();

    public PaintRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MOD_ID);
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache, HolderLookup.Provider registries) {
        return super.run(this.withForeignIds(cache), registries);
    }

    @Override
    public void registerConditions() {
        for (DyeColor color : DyeColor.values()) {
            this.addConditions(modLoaded(ROADS), prefix("roadway_" + color.getName()));
            this.addConditions(modLoaded(LIGHTS), prefix("fluro_" + color.getName() + "_paint_roll"));
            this.addConditions(modLoaded(BUILDING_BLOCKS), prefix("siding_vertical_" + color.getName()), prefix("siding_horizontal_" + color.getName()));
        }
    }

    @Override
    public void buildRecipes() {
        super.buildRecipes();

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PaintItems.PAINT_ROLLER.get()).define('S', LibCommonTags.Items.RODS_WOODEN).define('W', ItemTags.WOOL).pattern("WWW").pattern(" S ").pattern(" S ").unlockedBy("has_wool", has(ItemTags.WOOL)).save(this.output);

        // Wool and carpet go through one special recipe, as a per-color copy would clash with NeoForge's own dyeing.
        SpecialRecipeBuilder.special(RollerDyeingRecipe::new).save(this.output, key("roller_dyeing"));

        PaintItems.PAINT_ROLLER_COLORS.forEach((c, r) -> {
            PaintRollerItem roller = r.get();
            String color = c.getName();

            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, r.get()).requires(PaintItems.PAINT_ROLLER.get()).requires(difference(Ingredient.of(DyeHelper.getDyeTag(c)), Ingredient.of(PaintTags.Items.PAINT_ROLLERS))).unlockedBy("has_dye", has(DyeHelper.getDyeTag(c))).save(this.output);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, DyeHelper.CONCRETE_BY_DYE.get(c)).requires(roller).requires(LibCommonTags.Items.CONCRETE).unlockedBy("has_concrete", has(LibCommonTags.Items.CONCRETE)).save(this.output, key(name(DyeHelper.CONCRETE_BY_DYE.get(c).asItem()) + "_paint_roll"));
            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, DyeHelper.CONCRETE_POWDER_BY_DYE.get(c)).requires(roller).requires(LibCommonTags.Items.CONCRETE_POWDER).unlockedBy("has_concrete_powder", has(LibCommonTags.Items.CONCRETE_POWDER)).save(this.output, key(name(DyeHelper.CONCRETE_POWDER_BY_DYE.get(c).asItem()) + "_paint_roll"));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, RESULT_STAND_IN).requires(roller).requires(PaintTags.Items.FLURO).unlockedBy("has_fluro", has(PaintTags.Items.FLURO))
                    .save(this.output, this.foreign("fluro_" + color + "_paint_roll", id(LIGHTS, "fluro_" + color), 1, DataComponentPatch.EMPTY, null));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, RESULT_STAND_IN).requires(INGREDIENT_STAND_IN).requires(roller).unlockedBy("has_paint", has(roller))
                    .save(this.output, this.foreign("roadway_" + color, id(ROADS, "roadway_" + color), 1, DataComponentPatch.EMPTY, id(ROADS, "roadway")));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, RESULT_STAND_IN, 4).requires(PaintTags.Items.SIDING_BINDERS).requires(LibCommonTags.Items.COBBLESTONE).requires(roller).unlockedBy("has_binder", has(PaintTags.Items.SIDING_BINDERS))
                    .save(this.output, this.foreign("siding_vertical_" + color, id(BUILDING_BLOCKS, "siding_vertical"), 4, sidingColor(c), null));
            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, RESULT_STAND_IN, 4).requires(PaintTags.Items.SIDING_BINDERS).requires(ItemTags.PLANKS).requires(roller).unlockedBy("has_binder", has(PaintTags.Items.SIDING_BINDERS))
                    .save(this.output, this.foreign("siding_horizontal_" + color, id(BUILDING_BLOCKS, "siding_horizontal"), 4, sidingColor(c), null));
        });
    }

    /**
     * Notes what the recipe {@code path} really makes, and the item it takes in place of {@link #INGREDIENT_STAND_IN},
     * and hands back its id to save it under.
     */
    private ResourceLocation foreign(String path, ResourceLocation result, int count, DataComponentPatch components, @Nullable ResourceLocation ingredient) {
        ResourceLocation id = key(path);
        this.foreign.put(id, new Foreign(result, count, components, ingredient));
        return id;
    }

    /** The cache, with every recipe built around a stand-in written with the real ids instead. */
    private CachedOutput withForeignIds(CachedOutput output) {
        return (path, data, hash) -> {
            Foreign entry = this.foreignAt(path);
            if (entry == null) {
                output.writeIfNeeded(path, data, hash);
                return;
            }

            JsonObject json = JsonParser.parseString(new String(data, StandardCharsets.UTF_8)).getAsJsonObject();
            json.add("result", entry.resultJson());
            if (entry.ingredient() != null) {
                JsonArray ingredients = GsonHelper.getAsJsonArray(json, "ingredients");
                for (int i = 0; i < ingredients.size(); i++) {
                    if (ingredients.get(i).equals(itemJson(INGREDIENT_STAND_IN))) {
                        ingredients.set(i, itemJson(entry.ingredient()));
                    }
                }
            }
            writeStable(output, json, path);
        };
    }

    @Nullable
    private Foreign foreignAt(Path path) {
        for (Map.Entry<ResourceLocation, Foreign> entry : this.foreign.entrySet()) {
            ResourceLocation id = entry.getKey();
            if (path.endsWith(Path.of("data", id.getNamespace(), "recipe", id.getPath() + ".json"))) {
                return entry.getValue();
            }
        }
        return null;
    }

    private static JsonObject itemJson(Item item) {
        return itemJson(BuiltInRegistries.ITEM.getKey(item));
    }

    private static JsonObject itemJson(ResourceLocation id) {
        JsonObject json = new JsonObject();
        json.addProperty("item", id.toString());
        return json;
    }

    /** Written as {@code DataProvider#saveStable} does, so the file is the same every run. */
    private static void writeStable(CachedOutput output, JsonElement json, Path path) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        @SuppressWarnings("deprecation") // sha1 is what the data generator's cache compares against
        HashingOutputStream hashed = new HashingOutputStream(Hashing.sha1(), bytes);
        try (JsonWriter writer = new JsonWriter(new OutputStreamWriter(hashed, StandardCharsets.UTF_8))) {
            writer.setSerializeNulls(false);
            writer.setIndent("  ");
            GsonHelper.writeValue(writer, json, DataProvider.KEY_COMPARATOR);
        }
        output.writeIfNeeded(path, bytes.toByteArray(), hashed.hash());
    }

    private static ResourceLocation id(String modId, String path) {
        return ResourceLocation.fromNamespaceAndPath(modId, path);
    }

    /**
     * A siding's color rides along as its block state. Datagen cannot build the siding's ItemStack, as the item is
     * not registered here, so the recipe result carries the patch.
     */
    private static DataComponentPatch sidingColor(DyeColor color) {
        return DataComponentPatch.builder().set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(SIDING_COLOR, color)).build();
    }

    private static ResourceLocation key(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
    }

    /** What a recipe built around {@link #RESULT_STAND_IN} really makes, and takes. */
    private record Foreign(ResourceLocation result, int count, DataComponentPatch components, @Nullable ResourceLocation ingredient) {

        JsonObject resultJson() {
            JsonObject json = new JsonObject();
            json.addProperty("id", this.result.toString());
            json.addProperty("count", this.count);
            if (!this.components.isEmpty()) {
                json.add("components", DataComponentPatch.CODEC.encodeStart(JsonOps.INSTANCE, this.components).getOrThrow());
            }
            return json;
        }
    }
}
