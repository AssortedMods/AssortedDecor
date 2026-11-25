package com.grim3212.assorted.decorations.client;

import com.grim3212.assorted.decorations.common.blocks.DecorationsBlocks;
import com.grim3212.assorted.lib.platform.ClientServices;
import net.minecraft.client.renderer.RenderType;

import java.util.List;

public class DecorationsClient {

    public static void init() {
        // The layer the block models name, for Fabric, which ignores "render_type".
        ClientServices.CLIENT.registerBlockRenderType(RenderType.cutout(), () -> List.of(DecorationsBlocks.CLAY_DECORATION.get(), DecorationsBlocks.BONE_DECORATION.get()));
    }
}
