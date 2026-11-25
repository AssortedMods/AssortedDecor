package com.grim3212.assorted.colorizer.client.data;

import com.google.common.base.Preconditions;
import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.grim3212.assorted.colorizer.client.model.ColorizerUnbakedModel;
import com.grim3212.assorted.lib.client.data.LibCustomLoaderBuilder;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Writes the {@code assortedcolorizer:colorizer} loader block into a colorizer model json: a
 * {@code parent} plus a {@code textures} map inside {@code colorizer}, read by
 * {@link ColorizerUnbakedModel.Loader}. The loader replaces the geometry, so it takes no inline
 * elements. The OBJ loader is {@link ColorizerObjModelBuilder}. Used as
 * {@code builder.customLoader(ColorizerModelBuilder::begin)}.
 */
public class ColorizerModelBuilder<T extends ModelBuilder<T>> extends LibCustomLoaderBuilder<T> {

    public static <T extends ModelBuilder<T>> ColorizerModelBuilder<T> begin(T parent, ExistingFileHelper existingFileHelper) {
        return new ColorizerModelBuilder<>(parent, existingFileHelper);
    }

    private @Nullable ResourceLocation colorizer;
    private final Map<String, ResourceLocation> textures = Maps.newLinkedHashMap();

    protected ColorizerModelBuilder(T parent, ExistingFileHelper existingFileHelper) {
        super(ColorizerUnbakedModel.LOADER_NAME, parent, existingFileHelper, false);
    }

    /**
     * The model whose shape and remaining texture slots the colorizer inherits.
     */
    public ColorizerModelBuilder<T> colorizer(ResourceLocation colorizer) {
        Preconditions.checkNotNull(colorizer, "colorizer must not be null");
        this.colorizer = colorizer;
        return this;
    }

    /**
     * A texture slot filled in on the inherited model. The slot name carries no leading {@code #}:
     * that marks a reference to another slot, so {@code "#stored"} would declare a slot nothing could
     * ever find.
     */
    public ColorizerModelBuilder<T> addTexture(String name, ResourceLocation texture) {
        Preconditions.checkNotNull(texture, "texture must not be null");
        this.textures.put(name, texture);
        return this;
    }

    @Override
    public JsonObject toJson(JsonObject json) {
        json = super.toJson(json);

        Preconditions.checkNotNull(colorizer, "colorizer must not be null");

        JsonObject colorizerObj = new JsonObject();
        colorizerObj.addProperty("parent", colorizer.toString());

        if (!this.textures.isEmpty()) {
            JsonObject textureObj = new JsonObject();
            this.textures.forEach((k, v) -> textureObj.addProperty(k, v.toString()));
            colorizerObj.add("textures", textureObj);
        }

        json.add("colorizer", colorizerObj);
        return json;
    }
}
