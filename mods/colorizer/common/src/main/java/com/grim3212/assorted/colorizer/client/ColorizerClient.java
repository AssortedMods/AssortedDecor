package com.grim3212.assorted.colorizer.client;

import com.grim3212.assorted.colorizer.client.color.ColorizerItemColor;
import com.grim3212.assorted.colorizer.client.model.ColorizerUnbakedModel;
import com.grim3212.assorted.colorizer.client.model.obj.ColorizerObjModel;
import com.grim3212.assorted.colorizer.common.blocks.ColorizerBlocks;
import com.grim3212.assorted.colorizer.common.blocks.blockentity.ColorizerBlockEntity;
import com.grim3212.assorted.colorizer.common.items.ColorizerItems;
import com.grim3212.assorted.lib.platform.ClientServices;
import com.grim3212.assorted.lib.registry.IRegistryObject;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ColorizerClient {

    public static void init() {
        ClientServices.CLIENT.registerModelLoader(ColorizerUnbakedModel.LOADER_NAME, ColorizerUnbakedModel.Loader.INSTANCE);
        ClientServices.CLIENT.registerModelLoader(ColorizerObjModel.LOADER_NAME, ColorizerObjModel.Loader.INSTANCE);

        registerBlockColors();
        // The item form is drawn by the block model itself, resolved per stack through its item
        // overrides; only the tint of a stored grass or leaf block is left to an item colour.
        ClientServices.CLIENT.registerItemColor(new ColorizerItemColor(), ColorizerClient::tintedItems);

        // The flame of a lit fireplace, fire ring, fire pit or stove is a plain model part beside the
        // colorizer's own, cut out as fire.json says. On Fabric a plain part draws in its block's layer,
        // so these blocks are cut out there; the colorizer part still picks its stored block's layer.
        ClientServices.CLIENT.registerBlockRenderType(RenderType.cutout(), () -> List.of(
                ColorizerBlocks.COLORIZER_FIREPLACE.get(),
                ColorizerBlocks.COLORIZER_FIRERING.get(),
                ColorizerBlocks.COLORIZER_FIREPIT.get(),
                ColorizerBlocks.COLORIZER_FIREPIT_COVERED.get(),
                ColorizerBlocks.COLORIZER_STOVE.get()));
    }

    private static List<? extends ItemLike> tintedItems() {
        List<ItemLike> items = new ArrayList<>(ColorizerBlocks.colorizerBlocks().stream().map(IRegistryObject::get).toList());
        items.add(ColorizerItems.COLORIZER_BRUSH.get());
        return items;
    }

    // A placed colorizer is tinted as its stored block would be at the same position. Colours are
    // ARGB, so an opaque white is -1 rather than 0xFFFFFF.
    private static void registerBlockColors() {
        ClientServices.CLIENT.registerBlockColor((state, worldIn, pos, tintIndex) -> {
            if (worldIn != null && pos != null) {
                BlockEntity te = worldIn.getBlockEntity(pos);
                if (te instanceof ColorizerBlockEntity colorizer) {
                    BlockState stored = colorizer.getStoredBlockState();
                    if (!stored.isAir()) {
                        return ClientServices.CLIENT.getBlockColors().getColor(stored, worldIn, pos, tintIndex);
                    }
                }
            }
            return -1;
        }, () -> ColorizerBlocks.colorizerBlocks().stream().map(IRegistryObject::get).collect(Collectors.toList()));
    }
}
