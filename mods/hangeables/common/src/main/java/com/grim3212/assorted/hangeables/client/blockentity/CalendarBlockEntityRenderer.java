package com.grim3212.assorted.hangeables.client.blockentity;

import com.grim3212.assorted.hangeables.api.util.DateHandler;
import com.grim3212.assorted.hangeables.common.blocks.CalendarBlock;
import com.grim3212.assorted.hangeables.common.blocks.blockentity.CalendarBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Draws the calendar's date as text on its page. */
public class CalendarBlockEntityRenderer implements BlockEntityRenderer<CalendarBlockEntity> {

    /** Opaque black: text with no alpha is not drawn. */
    private static final int TEXT_COLOR = 0xFF000000;

    private final Font font;

    public CalendarBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(CalendarBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (blockEntity.getLevel() == null) {
            return;
        }

        poseStack.pushPose();

        float f1 = 0.6666667F;
        float yRot = blockEntity.getBlockState().getValue(CalendarBlock.FACING).toYRot();

        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
        poseStack.translate(0.0F, -0.3125F, -0.4375F);

        float f3 = 0.015F * f1;
        poseStack.translate(0.0F, 0.19F * f1, 0.01F * f1);
        poseStack.scale(f3, -f3, f3);

        String[] lines = DateHandler.calculateDate(blockEntity.getLevel().getDayTime(), 1).split(",");
        for (int k = 0; k < lines.length; k++) {
            String line = lines[k];
            this.font.drawInBatch(line, (float) -this.font.width(line) / 2, k * 10 - lines.length * 5, TEXT_COLOR, false, poseStack.last().pose(), buffer, Font.DisplayMode.POLYGON_OFFSET, 0, packedLight);
        }

        poseStack.popPose();
    }
}
