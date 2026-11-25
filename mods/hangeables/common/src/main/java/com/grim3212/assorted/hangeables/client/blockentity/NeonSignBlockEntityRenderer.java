package com.grim3212.assorted.hangeables.client.blockentity;

import com.grim3212.assorted.hangeables.Constants;
import com.grim3212.assorted.hangeables.common.blocks.NeonSignStandingBlock;
import com.grim3212.assorted.hangeables.common.blocks.NeonSignWallBlock;
import com.grim3212.assorted.hangeables.common.blocks.blockentity.NeonSignBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws a neon sign: the board, its post and the four lines of text. The board texture depends on
 * {@link NeonSignBlockEntity#mode}, which a block model cannot see, so the board is a {@link
 * ModelPart} baked straight from a {@link LayerDefinition} (the vanilla sign mesh, matching the
 * 64x32 textures).
 */
public class NeonSignBlockEntityRenderer implements BlockEntityRenderer<NeonSignBlockEntity> {

    public static final ResourceLocation NEON_SIGN_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "model/neon_sign");
    public static final ResourceLocation NEON_SIGN_CLEAR_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "model/neon_sign_clear");
    public static final ResourceLocation NEON_SIGN_WHITE_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "model/neon_sign_white");
    public static final ResourceLocation VANILLA_SIGN = ResourceLocation.parse("entity/signs/oak");

    /** Opaque white. */
    private static final int TEXT_COLOR = -1;
    private static final int LINE_COUNT = 4;

    /**
     * The scale the 1.20.1 renderer drew the board at. Y and Z are negated because a sign mesh is
     * modelled upside down and facing away, exactly as vanilla did it.
     */
    private static final float BOARD_SCALE = 0.6666667F;

    private final Font font;
    private final ModelPart board;
    private final ModelPart stick;

    public NeonSignBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();

        ModelPart root = createSignLayer().bakeRoot();
        this.board = root.getChild("sign");
        this.stick = root.getChild("stick");
    }

    /**
     * The vanilla sign mesh: a 24x12x2 board and a 2x14x2 post on a 64x32 sheet.
     */
    private static LayerDefinition createSignLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("sign", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -14.0F, -1.0F, 24.0F, 12.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("stick", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void render(NeonSignBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState blockstate = blockEntity.getBlockState();
        boolean standing = blockstate.getBlock() instanceof NeonSignStandingBlock;
        boolean wall = blockstate.getBlock() instanceof NeonSignWallBlock;
        float yRot = standing ? -((float) (blockstate.getValue(StandingSignBlock.ROTATION) * 360) / 16.0F) : -blockstate.getValue(WallSignBlock.FACING).toYRot();

        FormattedCharSequence[] lines = new FormattedCharSequence[LINE_COUNT];
        float[] lineOffsets = new float[LINE_COUNT];
        for (int line = 0; line < LINE_COUNT; line++) {
            lines[line] = blockEntity.getText(line).getVisualOrderText();
            lineOffsets[line] = (float) -this.font.width(blockEntity.getText(line)) / 2;
        }

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        if (!standing) {
            poseStack.translate(0.0D, -0.3125D, -0.4375D);
        }

        this.renderBoard(signTextureFile(blockEntity.mode), standing, poseStack, buffer, packedLight);

        float f2 = 0.010416667F;
        poseStack.translate(0.0D, (double) 0.33333334F, (double) 0.046666667F);
        poseStack.scale(f2, -f2, f2);

        this.renderText(lines, lineOffsets, poseStack, buffer);

        // Clear sign renders text on both sides
        if (blockEntity.mode == 2 && !wall) {
            poseStack.translate(0.0D, 0.0D, -9.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            this.renderText(lines, lineOffsets, poseStack, buffer);
        }

        poseStack.popPose();
    }

    /**
     * The board is drawn straight off its texture file rather than through an atlas sprite: the three
     * mode textures are 64x32 entity sheets that are not on vanilla's sign atlas.
     */
    private void renderBoard(ResourceLocation texture, boolean standing, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        // Unculled, as vanilla's own sign model is drawn.
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));

        poseStack.pushPose();
        poseStack.scale(BOARD_SCALE, -BOARD_SCALE, -BOARD_SCALE);

        this.board.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        // A wall sign has nothing to stand on, so its post is left off.
        if (standing) {
            this.stick.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        }

        poseStack.popPose();
    }

    private void renderText(FormattedCharSequence[] lines, float[] lineOffsets, PoseStack poseStack, MultiBufferSource buffer) {
        int j1 = 20;

        for (int line = 0; line < LINE_COUNT; line++) {
            if (lines[line] == null) {
                continue;
            }

            // Full bright whatever the light around it, so the text glows in the dark.
            this.font.drawInBatch(lines[line], lineOffsets[line], (float) (line * 10 - j1), TEXT_COLOR, false, poseStack.last().pose(), buffer, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        }
    }

    public static ResourceLocation getSignTexture(int mode) {
        switch (mode) {
            case 0:
                return NEON_SIGN_TEXTURE;
            case 1:
                return NEON_SIGN_WHITE_TEXTURE;
            case 2:
                return NEON_SIGN_CLEAR_TEXTURE;
            default:
                return VANILLA_SIGN;
        }
    }

    /**
     * The same choice as {@link #getSignTexture(int)}, as the path of a texture file - what a
     * {@link RenderType} wants, as opposed to the sprite name an atlas material wants.
     */
    private static ResourceLocation signTextureFile(int mode) {
        ResourceLocation sprite = getSignTexture(mode);
        return sprite.withPath(path -> "textures/" + path + ".png");
    }
}
