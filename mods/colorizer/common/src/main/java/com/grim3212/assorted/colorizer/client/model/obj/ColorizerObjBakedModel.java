package com.grim3212.assorted.colorizer.client.model.obj;

import com.google.common.collect.ImmutableMap;
import com.grim3212.assorted.colorizer.client.model.ColorizerBaseBakedModel;
import com.grim3212.assorted.lib.client.model.loaders.context.IModelBakingContext;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public class ColorizerObjBakedModel extends ColorizerBaseBakedModel<ObjModelCopy> {

    public ColorizerObjBakedModel(IModelBakingContext context, ObjModelCopy objModel, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState transform, ResourceLocation name) {
        super(context, objModel, baker, spriteGetter, transform, name);
    }

    /**
     * Every face of the OBJ is drawn in the stored texture. The parsed model is shared between every
     * colorizer naming the same .obj file, so the texture is passed to the bake rather than set on it.
     */
    @Override
    protected BakedModel generateModel(ImmutableMap<String, String> textures) {
        TextureAtlasSprite stored = this.spriteGetter.apply(blockMaterial(textures.get("stored")));
        return this.model.bakeRetextured(this.context, this.spriteGetter, this.transform, ItemOverrides.EMPTY, stored);
    }
}
