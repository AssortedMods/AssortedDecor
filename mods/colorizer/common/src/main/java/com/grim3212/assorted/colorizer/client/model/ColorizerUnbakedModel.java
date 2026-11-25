package com.grim3212.assorted.colorizer.client.model;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.grim3212.assorted.colorizer.Constants;
import com.grim3212.assorted.lib.client.model.loaders.IModelSpecification;
import com.grim3212.assorted.lib.client.model.loaders.IModelSpecificationLoader;
import com.grim3212.assorted.lib.client.model.loaders.context.IModelBakingContext;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ColorizerUnbakedModel implements IModelSpecification<ColorizerUnbakedModel> {

    public static final ResourceLocation LOADER_NAME = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "colorizer");

    private final Colorizer unbakedColorizer;

    private ColorizerUnbakedModel(Colorizer unbakedColorizer) {
        this.unbakedColorizer = unbakedColorizer;
    }

    /**
     * The item form is drawn from the stack's stored block, so the json's own overrides are not used.
     */
    @Override
    public BakedModel bake(IModelBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides) {
        UnbakedModel parent = baker.getModel(this.unbakedColorizer.parent());
        parent.resolveParents(baker::getModel);
        return new ColorizerBakedModel(context, this.unbakedColorizer, parent, baker, spriteGetter, modelState, this.unbakedColorizer.parent());
    }

    /**
     * The shape template, which nothing else references: without its parents resolved every
     * colorizer bakes to the missing model.
     */
    @Override
    public Collection<ResourceLocation> getDependencies() {
        return List.of(this.unbakedColorizer.parent());
    }

    /**
     * The {@code "colorizer"} object of a colorizer model json: the parent to take the shape from
     * and the texture slots it still needs.
     */
    public record Colorizer(ResourceLocation parent, ImmutableMap<String, String> textures) {
    }

    public static final class Loader implements IModelSpecificationLoader<ColorizerUnbakedModel> {
        public static final Loader INSTANCE = new Loader();

        @Override
        public ColorizerUnbakedModel read(JsonDeserializationContext deserializationContext, JsonObject jsonObject) {
            if (!jsonObject.has("colorizer"))
                throw new JsonParseException("Colorizer Loader requires a 'colorizer' key holding the model to colorize.");

            JsonObject colorizer = GsonHelper.getAsJsonObject(jsonObject, "colorizer");
            ResourceLocation parent = ResourceLocation.parse(GsonHelper.getAsString(colorizer, "parent"));

            ImmutableMap.Builder<String, String> textures = ImmutableMap.builder();
            if (colorizer.has("textures")) {
                for (Map.Entry<String, JsonElement> entry : GsonHelper.getAsJsonObject(colorizer, "textures").entrySet()) {
                    textures.put(entry.getKey(), entry.getValue().getAsString());
                }
            }

            return new ColorizerUnbakedModel(new Colorizer(parent, textures.build()));
        }
    }
}
