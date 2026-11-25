package com.grim3212.assorted.displays.client.blockentity;

import com.grim3212.assorted.displays.client.DisplaysClient;
import com.grim3212.assorted.displays.common.blocks.blockentity.CageBlockEntity;
import com.grim3212.assorted.displays.common.helpers.CageLogic;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** Draws the caged entity spinning inside the cage, the way vanilla's {@code SpawnerRenderer} draws its mob. */
public class CageBlockEntityRenderer implements BlockEntityRenderer<CageBlockEntity> {

    private final EntityRenderDispatcher entityRenderer;

    public CageBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.entityRenderer = ctx.getEntityRenderer();
    }

    @Override
    public void render(CageBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (blockEntity.getItemStackStorageHandler().getStackInSlot(0).isEmpty()) {
            return;
        }

        CageLogic cageLogic = blockEntity.getCageLogic();
        Entity cageEntity = cageLogic.getEntity();
        if (cageEntity == null) {
            return;
        }

        float spin = (float) Mth.lerp((double) partialTicks, cageLogic.getPrevMobRotation(), cageLogic.getMobRotation()) * DisplaysClient.CLIENT_CONFIG.cageSpinMod.get().floatValue();
        float scale = 0.53125F;
        float maxLength = Math.max(cageEntity.getBbWidth(), cageEntity.getBbHeight());
        if (maxLength > 1.0F) {
            scale /= maxLength;
        }

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.translate(0.0D, (double) 0.4F, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        poseStack.translate(0.0D, (double) -0.2F, 0.0D);
        poseStack.scale(scale, scale, scale);

        // The cage never drew a shadow under the mob; the dispatcher's switch is shared, so it goes back on after.
        this.entityRenderer.setRenderShadow(false);
        this.entityRenderer.render(cageEntity, 0.0D, 0.0D, 0.0D, 0.0F, partialTicks, poseStack, buffer, packedLight);
        this.entityRenderer.setRenderShadow(true);

        poseStack.popPose();
    }
}
