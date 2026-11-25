package com.grim3212.assorted.colorizer.client.data;

import com.google.common.base.Preconditions;
import com.google.gson.JsonObject;
import com.grim3212.assorted.colorizer.client.model.obj.ColorizerObjModel;
import com.grim3212.assorted.lib.client.data.LibCustomLoaderBuilder;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

/**
 * Writes the {@code assortedcolorizer:colorizer_obj} loader block into a colorizer model json: the
 * {@code model} key names the {@code .obj} file whose geometry the colorizer takes. Its textures go
 * in the ordinary model {@code textures} block.
 */
public class ColorizerObjModelBuilder<T extends ModelBuilder<T>> extends LibCustomLoaderBuilder<T> {

    public static <T extends ModelBuilder<T>> ColorizerObjModelBuilder<T> begin(T parent, ExistingFileHelper existingFileHelper) {
        return new ColorizerObjModelBuilder<>(parent, existingFileHelper);
    }

    private @Nullable ResourceLocation model;

    protected ColorizerObjModelBuilder(T parent, ExistingFileHelper existingFileHelper) {
        super(ColorizerObjModel.LOADER_NAME, parent, existingFileHelper, false);
    }

    /**
     * The {@code .obj} resource this colorizer takes its geometry from. Note this is a plain resource
     * path ({@code models/block/slope.obj}), not a model id.
     */
    public ColorizerObjModelBuilder<T> objModel(ResourceLocation model) {
        Preconditions.checkNotNull(model, "model must not be null");
        this.model = model;
        return this;
    }

    @Override
    public JsonObject toJson(JsonObject json) {
        json = super.toJson(json);

        Preconditions.checkNotNull(model, "model must not be null");

        json.addProperty("model", model.toString());
        return json;
    }
}
