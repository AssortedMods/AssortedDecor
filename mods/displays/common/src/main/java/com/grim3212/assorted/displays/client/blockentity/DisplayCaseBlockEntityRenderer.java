package com.grim3212.assorted.displays.client.blockentity;

import com.grim3212.assorted.displays.common.blocks.DisplayCaseBlock;
import com.grim3212.assorted.displays.common.blocks.MuseumDisplayCaseBlock;
import com.grim3212.assorted.displays.common.blocks.blockentity.DisplayCaseBlockEntity;
import com.grim3212.assorted.lib.annotations.LoaderImplement;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Draws a display case's items on their shelves, and the museum case's placard. */
public class DisplayCaseBlockEntityRenderer implements BlockEntityRenderer<DisplayCaseBlockEntity> {

    /** The museum case shows its items a block up, in the glass half standing on the plinth. */
    private static final float MUSEUM_FLOOR = 1.0F;

    private static final float PLACARD_Y = 0.5F;
    private static final float PLACARD_Z = 0.52F;
    /** The widest the name may be drawn, in blocks: the dark field of the plate it sits on. */
    private static final float PLACARD_WIDTH = 0.5625F;
    private static final float PLACARD_SCALE = 0.010416667F;
    private static final int PLACARD_COLOR = -1;

    private final ItemRenderer itemRenderer;
    private final Font font;

    public DisplayCaseBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
        this.font = context.getFont();
    }

    @Override
    public void render(DisplayCaseBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState blockState = blockEntity.getBlockState();
        Level level = blockEntity.getLevel();
        boolean museum = blockState.getBlock() instanceof MuseumDisplayCaseBlock;

        Direction facing = blockState.getValue(DisplayCaseBlock.FACING);
        int size = blockState.getValue(DisplayCaseBlock.SIZE);
        float floorY = museum ? MUSEUM_FLOOR : 0.0F;
        // The plinth is a block away from the glass the items are in, so their light is read there.
        int itemLight = museum && level != null ? LevelRenderer.getLightColor(level, blockEntity.getBlockPos().above()) : packedLight;

        int seed = (int) blockEntity.getBlockPos().asLong();
        for (int slot = 0; slot < DisplayCaseBlock.SLOTS; slot++) {
            ItemStack item = blockEntity.getItem(slot);
            if (item.isEmpty() || !DisplayCaseBlock.isShown(size, slot)) {
                continue;
            }

            double across = (DisplayCaseBlock.column(slot) + 0.5D) / size;
            double depth = (DisplayCaseBlock.row(slot) + 0.5D) / size;
            float scale = DisplayCaseBlock.itemScale(size);

            // On its shelf: the same heights the riser is modelled at and the hit boxes measure from.
            poseStack.pushPose();
            poseStack.translate(DisplayCaseBlock.localX(facing, across, depth),
                    floorY + DisplayCaseBlock.shelfY(size, DisplayCaseBlock.row(slot)) + scale / 2.0F,
                    DisplayCaseBlock.localZ(facing, across, depth));
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.scale(scale, scale, scale);
            this.itemRenderer.renderStatic(item, ItemDisplayContext.FIXED, itemLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, level, seed + slot);
            poseStack.popPose();
        }

        Component name = museum ? blockEntity.getCustomName() : null;
        if (name != null) {
            int width = this.font.width(name);
            float placardScale = width > 0 ? Math.min(PLACARD_SCALE, PLACARD_WIDTH / width) : PLACARD_SCALE;

            poseStack.pushPose();
            poseStack.translate(0.5F, PLACARD_Y, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.translate(0.0F, 0.0F, PLACARD_Z);
            // Negative Y because the font draws downwards.
            poseStack.scale(placardScale, -placardScale, placardScale);
            this.font.drawInBatch(name.getVisualOrderText(), -width / 2.0F, -4.0F, PLACARD_COLOR, false, poseStack.last().pose(), buffer, Font.DisplayMode.POLYGON_OFFSET, 0, packedLight);
            poseStack.popPose();
        }
    }

    /**
     * NeoForge culls a renderer by this box, the block alone unless told otherwise, and the museum case draws its
     * items a block above the plinth that holds them. Fabric culls by chunk section only, so it never asks.
     */
    @LoaderImplement(loader = LoaderImplement.Loader.FORGE, value = "IBlockEntityRendererExtension")
    public AABB getRenderBoundingBox(DisplayCaseBlockEntity blockEntity) {
        AABB block = new AABB(blockEntity.getBlockPos());
        return blockEntity.getBlockState().getBlock() instanceof MuseumDisplayCaseBlock ? block.expandTowards(0.0D, MUSEUM_FLOOR, 0.0D) : block;
    }
}
