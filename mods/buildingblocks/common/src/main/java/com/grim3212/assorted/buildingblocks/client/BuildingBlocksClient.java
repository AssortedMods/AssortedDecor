package com.grim3212.assorted.buildingblocks.client;

import com.grim3212.assorted.buildingblocks.client.color.SidingItemColor;
import com.grim3212.assorted.buildingblocks.client.screen.LumberMillScreen;
import com.grim3212.assorted.buildingblocks.common.blocks.BuildingBlocksBlocks;
import com.grim3212.assorted.buildingblocks.common.blocks.ColorChangingBlock;
import com.grim3212.assorted.buildingblocks.common.inventory.BuildingBlocksContainerTypes;
import com.grim3212.assorted.lib.platform.ClientServices;
import net.minecraft.util.FastColor;

import java.util.Arrays;

public class BuildingBlocksClient {

    public static void init() {
        ClientServices.CLIENT.registerScreen(BuildingBlocksContainerTypes.LUMBER_MILL::get, LumberMillScreen::new);

        ClientServices.CLIENT.registerBlockColor((state, level, pos, tintIndex) -> FastColor.ARGB32.opaque(state.getValue(ColorChangingBlock.COLOR).getMapColor().col), () -> Arrays.asList(BuildingBlocksBlocks.SIDING_HORIZONTAL.get(), BuildingBlocksBlocks.SIDING_VERTICAL.get()));

        // The siding items keep their colour in their block state component.
        ClientServices.CLIENT.registerItemColor(new SidingItemColor(), () -> Arrays.asList(BuildingBlocksBlocks.SIDING_HORIZONTAL.get(), BuildingBlocksBlocks.SIDING_VERTICAL.get()));
    }
}
