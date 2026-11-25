package com.grim3212.assorted.lights.client;

import com.grim3212.assorted.lib.platform.ClientServices;
import com.grim3212.assorted.lights.common.blocks.FluroBlock;
import com.grim3212.assorted.lights.common.blocks.LightsBlocks;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.function.Supplier;

public class LightsClient {

    public static void init() {
        // The sixteen fluro blocks share one texture, tinted by their own map colour.
        Supplier<List<Block>> fluros = () -> FluroBlock.FLURO_BY_DYE.values().stream().map(x -> (Block) x.get()).toList();
        ClientServices.CLIENT.registerBlockColor((state, level, pos, tintIndex) -> FastColor.ARGB32.opaque(state.getBlock().defaultMapColor().col), fluros);

        // Item colours carry an alpha channel, so the unpacked RGB has to be made opaque explicitly.
        ClientServices.CLIENT.registerItemColor((stack, tintIndex) -> {
            Block block = Block.byItem(stack.getItem());
            return FastColor.ARGB32.opaque(block.defaultMapColor().col);
        }, fluros::get);

        // The layer the block models name, for Fabric, which ignores "render_type".
        ClientServices.CLIENT.registerBlockRenderType(RenderType.cutout(), () -> List.of(LightsBlocks.ILLUMINATION_TUBE.get(), LightsBlocks.ILLUMINATION_PLATE.get(),
                LightsBlocks.PAPER_LANTERN.get(), LightsBlocks.BONE_LANTERN.get(), LightsBlocks.IRON_LANTERN.get()));
    }
}
