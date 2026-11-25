package com.grim3212.assorted.displays.client;

import com.grim3212.assorted.displays.client.blockentity.CageBlockEntityRenderer;
import com.grim3212.assorted.displays.client.blockentity.DisplayCaseBlockEntityRenderer;
import com.grim3212.assorted.displays.client.screen.CageScreen;
import com.grim3212.assorted.displays.common.blocks.DisplaysBlocks;
import com.grim3212.assorted.displays.common.blocks.blockentity.DisplaysBlockEntityTypes;
import com.grim3212.assorted.displays.common.inventory.DisplaysContainerTypes;
import com.grim3212.assorted.displays.config.DisplaysClientConfig;
import com.grim3212.assorted.lib.platform.ClientServices;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class DisplaysClient {

    public static final DisplaysClientConfig CLIENT_CONFIG = new DisplaysClientConfig();

    public static void init() {
        ClientServices.CLIENT.registerScreen(DisplaysContainerTypes.CAGE::get, CageScreen::new);

        ClientServices.CLIENT.registerBlockEntityRenderer(DisplaysBlockEntityTypes.CAGE::get, CageBlockEntityRenderer::new);
        ClientServices.CLIENT.registerBlockEntityRenderer(DisplaysBlockEntityTypes.DISPLAY_CASE::get, DisplayCaseBlockEntityRenderer::new);

        // The layers the block models name, for Fabric, which ignores "render_type": the cage's bars
        // and the museum case are cut out, every other case's glass is translucent.
        ClientServices.CLIENT.registerBlockRenderType(RenderType.cutout(), () -> List.of(DisplaysBlocks.CAGE.get(), DisplaysBlocks.MUSEUM_DISPLAY_CASE.get()));
        ClientServices.CLIENT.registerBlockRenderType(RenderType.translucent(), () -> DisplaysBlocks.displayCaseBlocks().stream()
                .filter(block -> block != DisplaysBlocks.MUSEUM_DISPLAY_CASE).map(block -> (Block) block.get()).toList());
    }
}
