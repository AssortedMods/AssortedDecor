package com.grim3212.assorted.colorizer.gametest;

import net.minecraft.locale.Language;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.server.MinecraftServer;
import com.grim3212.assorted.lib.platform.Services;
import java.io.BufferedReader;
import java.io.IOException;
import com.grim3212.assorted.colorizer.Constants;
import com.grim3212.assorted.colorizer.common.blocks.ColorizerBlocks;
import com.grim3212.assorted.colorizer.common.helpers.ColorizerCreativeItems;
import com.grim3212.assorted.lib.registry.IRegistryObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static com.grim3212.assorted.lib.test.TestSupport.*;
import static com.grim3212.assorted.colorizer.gametest.ColorizerTestSupport.*;

/**
 * What the mod ships: models and names, colorizer item models, loader keys both loaders read, and recipes that load.
 */
final class AssetTests {

    private AssetTests() {
    }

    static void register(BiConsumer<String, Consumer<GameTestHelper>> out) {
        out.accept("mod_assets_are_complete", AssetTests::modAssetsAreComplete);
        out.accept("colorizer_items_draw_their_stored_block", AssetTests::colorizerItemsDrawTheirStoredBlock);
        out.accept("loader_models_are_read_on_both_loaders", AssetTests::loaderModelsAreReadOnBothLoaders);
        out.accept("every_recipe_loads_or_is_conditioned_off", AssetTests::everyRecipeLoadsOrIsConditionedOff);
        out.accept("every_item_tag_has_a_name", AssetTests::everyItemTagHasAName);
        out.accept("crafting_recipes_answer_for_no_other", AssetTests::craftingRecipesAnswerForNoOther);
    }

    /**
     * The creative tab is registered, and every block and item has a model and a name. Every gap is
     * reported at once.
     */
    private static void modAssetsAreComplete(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.CREATIVE_MODE_TAB.containsKey(ColorizerCreativeItems.TAB),
                "the Assorted Decor creative tab is not registered");

        JsonObject lang = readJson("/assets/" + Constants.MOD_ID + "/lang/en_us.json");
        helper.assertTrue(lang != null, "/assets/" + Constants.MOD_ID + "/lang/en_us.json is not on the classpath");
        helper.assertTrue(lang.has("itemGroup." + Constants.FAMILY_ID), "the creative tab has no name in en_us.json");

        List<String> missing = new ArrayList<>();

        for (Map.Entry<ResourceKey<Block>, Block> entry : BuiltInRegistries.BLOCK.entrySet()) {
            ResourceLocation id = entry.getKey().location();
            if (!Constants.MOD_ID.equals(id.getNamespace())) {
                continue;
            }
            if (!resourceExists("/assets/" + id.getNamespace() + "/blockstates/" + id.getPath() + ".json")) {
                missing.add("blockstate for " + id);
            }
            if (!lang.has(entry.getValue().getDescriptionId())) {
                missing.add("name " + entry.getValue().getDescriptionId() + " for block " + id);
            }
        }

        for (Map.Entry<ResourceKey<Item>, Item> entry : BuiltInRegistries.ITEM.entrySet()) {
            ResourceLocation id = entry.getKey().location();
            if (!Constants.MOD_ID.equals(id.getNamespace())) {
                continue;
            }
            if (!resourceExists("/assets/" + id.getNamespace() + "/models/item/" + id.getPath() + ".json")) {
                missing.add("item model for " + id);
            }
            if (!lang.has(entry.getValue().getDescriptionId())) {
                missing.add("name " + entry.getValue().getDescriptionId() + " for item " + id);
            }
        }

        helper.assertTrue(missing.isEmpty(), missing.size() + " missing assets: " + String.join("; ", missing));
        helper.succeed();
    }

    /**
     * Every colorizer item model bakes through a colorizer loader, its own or a parent's: only that
     * model resolves a stack to its stored block through its item overrides. An item model that
     * reaches a plain template instead bakes the empty colorizer once and nothing warns.
     */
    private static void colorizerItemsDrawTheirStoredBlock(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        int checked = 0;

        for (IRegistryObject<? extends Block> registered : ColorizerBlocks.colorizerBlocks()) {
            Item item = registered.get().asItem();
            if (item == Items.AIR) {
                continue;
            }
            checked++;

            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            String loader = inheritedLoader(id.withPrefix("item/"));
            if (!COLORIZER_LOADERS.contains(loader)) {
                wrong.add(id + " is drawn by " + loader);
            }
        }

        helper.assertTrue(checked > 20, "only " + checked + " colorizer items were found to check");
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " colorizer item(s) cannot draw their stored block: " + String.join("; ", wrong));
        helper.succeed();
    }

    /** The loaders this mod registers, spelled out: their classes are client only. */
    private static final List<String> COLORIZER_LOADERS = List.of(Constants.MOD_ID + ":colorizer", Constants.MOD_ID + ":colorizer_obj");

    /** The {@code loader} a model json or the nearest of its parents in this mod names, or null. */
    private static String inheritedLoader(ResourceLocation model) {
        for (int depth = 0; depth < 8 && model != null && Constants.MOD_ID.equals(model.getNamespace()); depth++) {
            JsonObject json = readJson("/assets/" + model.getNamespace() + "/models/" + model.getPath() + ".json");
            if (json == null) {
                return null;
            }
            if (json.has("loader")) {
                return json.get("loader").getAsString();
            }
            model = json.has("parent") ? ResourceLocation.parse(json.get("parent").getAsString()) : null;
        }
        return null;
    }

    /**
     * Every colorizer block's blockstate reaches a colorizer loader model, named by the one
     * {@code "loader"} key both loaders read in 1.21.1 (Fabric through AssortedLib). A blockstate
     * pointing at a plain template bakes it once and draws the empty colorizer whatever is stored,
     * and the 26.x keys - a variant {@code "type"}, a model's {@code "fabric:type"} - are read by
     * neither loader here, so a json still leaning on one is wrong.
     */
    private static void loaderModelsAreReadOnBothLoaders(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        int loaderModels = 0;

        for (IRegistryObject<? extends Block> registered : ColorizerBlocks.colorizerBlocks()) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(registered.get());
            JsonObject blockstate = readJson("/assets/" + id.getNamespace() + "/blockstates/" + id.getPath() + ".json");
            if (blockstate == null) {
                wrong.add("no blockstate for " + id);
                continue;
            }

            boolean reachesLoader = false;
            for (JsonObject variant : blockstateVariants(blockstate)) {
                if (variant.has("type") || variant.has("fabric:type")) {
                    wrong.add("blockstate " + id.getPath() + " still has the 26.x key " + (variant.has("type") ? "type" : "fabric:type"));
                }

                String model = variant.has("model") ? variant.get("model").getAsString() : null;
                if (model == null || !model.startsWith(Constants.MOD_ID + ":")) {
                    continue;
                }
                ResourceLocation modelId = ResourceLocation.parse(model);
                JsonObject json = readJson("/assets/" + modelId.getNamespace() + "/models/" + modelId.getPath() + ".json");
                if (json == null) {
                    wrong.add("blockstate " + id.getPath() + " names " + model + ", which does not exist");
                    continue;
                }
                if (json.has("fabric:type")) {
                    wrong.add("model " + model + " still has the 26.x key fabric:type");
                }
                if (json.has("loader")) {
                    loaderModels++;
                    if (COLORIZER_LOADERS.contains(json.get("loader").getAsString())) {
                        reachesLoader = true;
                    } else {
                        wrong.add("model " + model + " names loader " + json.get("loader"));
                    }
                }
            }
            if (!reachesLoader) {
                wrong.add("no variant of " + id.getPath() + " reaches a colorizer loader model");
            }
        }

        helper.assertTrue(loaderModels > 0, "no colorizer loader models were found to check");
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " colorizer json(s) would draw a static model: " + String.join("; ", wrong));
        helper.succeed();
    }

    /**
     * Every recipe file either loaded or was skipped by this loader's own load conditions; anything
     * else failed to parse.
     */
    private static void everyRecipeLoadsOrIsConditionedOff(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        FileToIdConverter recipes = FileToIdConverter.json("recipe");
        String conditionsKey = Services.PLATFORM.getPlatformName().equals("Fabric") ? "fabric:load_conditions" : "neoforge:conditions";
        List<String> failed = new ArrayList<>();

        recipes.listMatchingResources(server.getResourceManager()).forEach((file, resource) -> {
            ResourceLocation id = recipes.fileToId(file);
            if (!id.getNamespace().equals(Constants.MOD_ID) || server.getRecipeManager().byKey(id).isPresent()) {
                return;
            }

            try (BufferedReader reader = resource.openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (!json.has(conditionsKey)) {
                    failed.add(id.toString());
                }
            } catch (IOException e) {
                failed.add(id + " (" + e.getMessage() + ")");
            }
        });

        helper.assertTrue(failed.isEmpty(), failed.size() + " recipes failed to load without being conditioned off: " + String.join(", ", failed.subList(0, Math.min(10, failed.size()))));
        helper.succeed();
    }

    /**
     * Every non-vanilla item tag has a {@code tag.item.<namespace>.<path>} name, the check Fabric
     * API warns about at dev startup. Both loaders name the standard c: tags, so anything missing
     * is ours.
     */
    private static void everyItemTagHasAName(GameTestHelper helper) {
        Language language = Language.getInstance();
        List<String> missing = helper.getLevel().registryAccess().lookupOrThrow(Registries.ITEM).listTags()
                .map(tag -> tag.key().location())
                .filter(id -> !"minecraft".equals(id.getNamespace()))
                .map(id -> "tag.item." + id.getNamespace() + "." + id.getPath().replace('/', '.'))
                .filter(key -> !language.has(key))
                .sorted()
                .toList();
        helper.assertTrue(missing.isEmpty(), "item tags with no name in any lang file: " + missing);
        helper.succeed();
    }

    /**
     * Each of this mod's crafting recipes, laid out in the grid, is answered by that recipe alone.
     * Vanilla matches shaped recipes mirrored too, so a mirror image of another recipe counts.
     */
    private static void craftingRecipesAnswerForNoOther(GameTestHelper helper) {
        List<RecipeHolder<CraftingRecipe>> crafting = new ArrayList<>();
        for (RecipeHolder<?> holder : helper.getLevel().getServer().getRecipeManager().getRecipes()) {
            if (holder.value() instanceof CraftingRecipe) {
                crafting.add(castCrafting(holder));
            }
        }

        List<String> clashes = new ArrayList<>();
        int checked = 0;
        for (RecipeHolder<CraftingRecipe> ours : crafting) {
            if (!Constants.MOD_ID.equals(ours.id().getNamespace())) {
                continue;
            }
            Optional<CraftingInput> grid = grid(ours.value());
            if (grid.isEmpty()) {
                continue;
            }
            checked++;
            for (RecipeHolder<CraftingRecipe> other : crafting) {
                if (other != ours && other.value().matches(grid.get(), helper.getLevel())) {
                    clashes.add(ours.id() + " is also " + other.id());
                }
            }
        }
        helper.assertTrue(checked > 25, "only " + checked + " of this mod's crafting recipes were laid out to check");
        helper.assertTrue(clashes.isEmpty(), clashes.size() + " recipe clash(es): " + String.join("; ", clashes));
        helper.succeed();
    }

    /** The grid a recipe asks for, filled with the first item each ingredient takes. */
    private static Optional<CraftingInput> grid(CraftingRecipe recipe) {
        List<ItemStack> items = new ArrayList<>();
        if (recipe instanceof ShapedRecipe shaped) {
            for (Ingredient ingredient : shaped.getIngredients()) {
                items.add(first(ingredient));
            }
            return Optional.of(CraftingInput.of(shaped.getWidth(), shaped.getHeight(), items));
        }
        if (recipe.isSpecial()) {
            return Optional.empty();
        }
        recipe.getIngredients().forEach(ingredient -> items.add(first(ingredient)));
        if (items.isEmpty() || items.size() > 9) {
            return Optional.empty();
        }
        int width = Math.min(3, items.size());
        int height = (items.size() + 2) / 3;
        while (items.size() < width * height) {
            items.add(ItemStack.EMPTY);
        }
        return Optional.of(CraftingInput.of(width, height, items));
    }

    private static ItemStack first(Ingredient ingredient) {
        ItemStack[] items = ingredient.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[0].copy();
    }

    @SuppressWarnings("unchecked")
    private static RecipeHolder<CraftingRecipe> castCrafting(RecipeHolder<?> holder) {
        return (RecipeHolder<CraftingRecipe>) holder;
    }
}
