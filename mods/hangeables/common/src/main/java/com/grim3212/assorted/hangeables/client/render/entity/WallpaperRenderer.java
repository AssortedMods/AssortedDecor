package com.grim3212.assorted.hangeables.client.render.entity;

import com.grim3212.assorted.hangeables.Constants;
import com.grim3212.assorted.hangeables.client.HangeablesClient;
import com.grim3212.assorted.hangeables.common.entity.WallpaperEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

/**
 * Draws a wallpaper as loose quads, like {@link FrameRenderer}. The facing only matters through the
 * yaw rotation, except for the top edge of a NORTH-facing wallpaper.
 */
public class WallpaperRenderer extends EntityRenderer<WallpaperEntity> {

    private static final ResourceLocation wallpaperTexture = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/wallpapers.png");

    private static final float MAX_UV = 0.0625F;
    private static final float SIDE_UV = 0.00195313F;

    public WallpaperRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(WallpaperEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);

        Direction direction = entity.getDirection();
        if (!direction.getAxis().isHorizontal()) {
            return;
        }

        poseStack.pushPose();

        poseStack.mulPose(Axis.YP.rotationDegrees(180 - direction.get2DDataValue() * 90));
        poseStack.scale(0.03125F, 0.03125F, 0.03125F);
        renderWallpaper(entity, direction, poseStack, buffer);

        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(WallpaperEntity entity) {
        return wallpaperTexture;
    }

    private void renderWallpaper(WallpaperEntity entity, Direction direction, PoseStack poseStack, MultiBufferSource bufferSource) {
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.entitySolid(wallpaperTexture));
        float minX = -16.0F;
        float minY = -16.0F;
        float minZ = 0.0F;

        float maxX = 16.0F;
        float maxY = 16.0F;
        float maxZ = HangeablesClient.CLIENT_CONFIG.wallpaperWidth.get().floatValue();

        float minU = entity.getWallpaperID() / 16 / 16.0F;
        float minV = entity.getWallpaperID() % 16 / 16.0F;

        int[] wallpaperColor = entity.getWallpaperColor();
        int color = FastColor.ARGB32.color(wallpaperColor[0], wallpaperColor[1], wallpaperColor[2]);
        // The wallpaper is lit from the block it is stuck to rather than from its own light probe.
        int light = LevelRenderer.getLightColor(entity.level(), entity.getPos());

        vertex(pose, buffer, minX, minY, minZ, color, minU + MAX_UV, minV + MAX_UV, light, 0.0F, 0.0F, 1.0F);
        vertex(pose, buffer, minX, maxY, minZ, color, minU + MAX_UV, minV, light, 0.0F, 0.0F, 1.0F);
        vertex(pose, buffer, maxX, maxY, minZ, color, minU, minV, light, 0.0F, 0.0F, 1.0F);
        vertex(pose, buffer, maxX, minY, minZ, color, minU, minV + MAX_UV, light, 0.0F, 0.0F, 1.0F);

        if (!entity.isBlockLeft) {
            vertex(pose, buffer, minX, maxY, maxZ, color, minU + MAX_UV, minV, light, -1.0F, 0.0F, 0.0F);
            vertex(pose, buffer, minX, maxY, minZ, color, minU + MAX_UV, minV, light, -1.0F, 0.0F, 0.0F);
            vertex(pose, buffer, minX, minY, minZ, color, minU + MAX_UV - SIDE_UV, minV + MAX_UV, light, -1.0F, 0.0F, 0.0F);
            vertex(pose, buffer, minX, minY, maxZ, color, minU + MAX_UV - SIDE_UV, minV + MAX_UV, light, -1.0F, 0.0F, 0.0F);
        }

        if (!entity.isBlockUp) {
            if (direction == Direction.NORTH) {
                vertex(pose, buffer, minX, maxY, minZ, color, minU + MAX_UV, minV, light, 0.0F, 1.0F, 0.0F);
                vertex(pose, buffer, minX, maxY, maxZ, color, minU + MAX_UV, minV + SIDE_UV, light, 0.0F, 1.0F, 0.0F);
                vertex(pose, buffer, maxX, maxY, maxZ, color, minU, minV + SIDE_UV, light, 0.0F, 1.0F, 0.0F);
                vertex(pose, buffer, maxX, maxY, minZ, color, minU, minV, light, 0.0F, 1.0F, 0.0F);
            } else {
                vertex(pose, buffer, maxX, maxY, maxZ, color, minU, minV + SIDE_UV, light, 0.0F, 1.0F, 0.0F);
                vertex(pose, buffer, maxX, maxY, minZ, color, minU, minV, light, 0.0F, 1.0F, 0.0F);
                vertex(pose, buffer, minX, maxY, minZ, color, minU + MAX_UV, minV, light, 0.0F, 1.0F, 0.0F);
                vertex(pose, buffer, minX, maxY, maxZ, color, minU + MAX_UV, minV + SIDE_UV, light, 0.0F, 1.0F, 0.0F);
            }
        }

        if (!entity.isBlockRight) {
            vertex(pose, buffer, maxX, minY, maxZ, color, minU + SIDE_UV, minV + MAX_UV, light, 1.0F, 0.0F, 0.0F);
            vertex(pose, buffer, maxX, minY, minZ, color, minU, minV + MAX_UV, light, 1.0F, 0.0F, 0.0F);
            vertex(pose, buffer, maxX, maxY, minZ, color, minU, minV, light, 1.0F, 0.0F, 0.0F);
            vertex(pose, buffer, maxX, maxY, maxZ, color, minU + SIDE_UV, minV, light, 1.0F, 0.0F, 0.0F);
        }

        if (!entity.isBlockDown) {
            vertex(pose, buffer, minX, minY, maxZ, color, minU + MAX_UV, minV + MAX_UV - SIDE_UV, light, 0.0F, -1.0F, 0.0F);
            vertex(pose, buffer, minX, minY, minZ, color, minU + MAX_UV, minV + MAX_UV, light, 0.0F, -1.0F, 0.0F);
            vertex(pose, buffer, maxX, minY, minZ, color, minU, minV + MAX_UV, light, 0.0F, -1.0F, 0.0F);
            vertex(pose, buffer, maxX, minY, maxZ, color, minU, minV + MAX_UV - SIDE_UV, light, 0.0F, -1.0F, 0.0F);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, int color, float u, float v, int lightCoords, float nx, float ny, float nz) {
        buffer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, nx, ny, nz);
    }
}
