package com.grim3212.assorted.lights.client.data;

import com.grim3212.assorted.lights.Constants;
import com.grim3212.assorted.lights.common.blocks.FluroBlock;
import com.grim3212.assorted.lights.common.blocks.IlluminationTubeBlock;
import com.grim3212.assorted.lights.common.blocks.LightsBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Block states, block models and item models. Every item here is a block item, so this is the only model provider.
 * The tube, the plate and the lanterns have see-through texels, so their models are drawn cut out.
 */
public class LightsBlockstateProvider extends BlockStateProvider {

    private static final String CUTOUT = "minecraft:cutout";

    public LightsBlockstateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Lights block states";
    }

    @Override
    protected void registerStatesAndModels() {
        fluro();
        illuminationTube();
        illuminationPlate();

        cross(LightsBlocks.PAPER_LANTERN.get());
        cross(LightsBlocks.BONE_LANTERN.get());
        cross(LightsBlocks.IRON_LANTERN.get());
    }

    /**
     * The sixteen fluro blocks share one model, a full cube whose faces all carry tint index 0, and are told apart
     * by the block and item colours registered in {@code LightsClient}.
     */
    private void fluro() {
        ResourceLocation texture = modLoc("block/fluro");
        ModelFile model = this.models().withExistingParent("fluro", mcLoc("block/block"))
                .texture("particle", texture).texture("all", texture)
                .element().from(0, 0, 0).to(16, 16, 16).allFaces((dir, face) -> face.texture("#all").cullface(dir).tintindex(0)).end();

        FluroBlock.FLURO_BY_DYE.values().forEach(supplier -> this.simpleBlockWithItem(supplier.get(), model));
    }

    /** The tube is a torch: a standing model for the vertical facings and a wall model for the horizontal ones. */
    private void illuminationTube() {
        Block b = LightsBlocks.ILLUMINATION_TUBE.get();
        ResourceLocation tube = modLoc("block/illumination_tube");
        ModelFile standing = this.models().torch("illumination_tube", tube).renderType(CUTOUT);
        ModelFile wall = this.models().torchWall("illumination_tube_wall", tube).renderType(CUTOUT);

        this.getVariantBuilder(b).forAllStates(state -> orientTorch(standing, wall, state.getValue(IlluminationTubeBlock.FACING)));

        this.flatItem(b, tube);
    }

    private void illuminationPlate() {
        Block b = LightsBlocks.ILLUMINATION_PLATE.get();
        ResourceLocation plate = modLoc("block/illumination_plate");

        ModelFile floor = this.models().withExistingParent("illumination_plate", mcLoc("block/block"))
                .texture("particle", plate).texture("texture", plate).renderType(CUTOUT)
                .element().from(4, 0, 4).to(12, 2, 12).allFaces((dir, face) -> {
                    face.texture("#texture");
                    switch (dir) {
                        case EAST, NORTH, SOUTH, WEST -> face.uvs(4, 14, 12, 16);
                        case DOWN -> face.uvs(12, 12, 4, 4).cullface(Direction.DOWN);
                        case UP -> face.uvs(4, 4, 12, 12);
                    }
                }).end();

        ModelFile wall = this.models().withExistingParent("illumination_plate_wall", mcLoc("block/block"))
                .texture("particle", plate).texture("texture", plate).renderType(CUTOUT)
                .element().from(0, 4, 4).to(2, 12, 12).allFaces((dir, face) -> {
                    face.texture("#texture");
                    switch (dir) {
                        case EAST -> face.uvs(4, 4, 12, 12);
                        case NORTH -> face.uvs(14, 4, 16, 12);
                        case SOUTH -> face.uvs(0, 4, 2, 12);
                        case WEST -> face.uvs(4, 4, 12, 12).cullface(Direction.WEST);
                        case DOWN -> face.uvs(12, 16, 4, 14).rotation(ModelBuilder.FaceRotation.COUNTERCLOCKWISE_90);
                        case UP -> face.uvs(4, 14, 12, 16).rotation(ModelBuilder.FaceRotation.CLOCKWISE_90);
                    }
                }).end();

        this.getVariantBuilder(b).forAllStates(state -> orientTorch(floor, wall, state.getValue(IlluminationTubeBlock.FACING)));

        this.simpleBlockItem(b, wall);
    }

    /** A lantern drawn as two crossed quads, with a flat item sprite over the same texture. */
    private void cross(Block b) {
        ResourceLocation texture = modLoc("block/" + name(b));
        this.simpleBlock(b, this.models().cross(name(b), texture).renderType(CUTOUT));
        this.flatItem(b, texture);
    }

    private void flatItem(Block b, ResourceLocation texture) {
        this.itemModels().withExistingParent(name(b), mcLoc("item/generated")).texture("layer0", texture);
    }

    /**
     * A torch style facing: the vertical facings draw the standing model (flipped for {@code DOWN}) and
     * the horizontal ones draw the wall model turned to face outwards.
     */
    private static ConfiguredModel[] orientTorch(ModelFile standing, ModelFile wall, Direction dir) {
        if (dir == Direction.DOWN) {
            return ConfiguredModel.builder().modelFile(standing).rotationX(180).build();
        }

        if (dir == Direction.UP) {
            return ConfiguredModel.builder().modelFile(standing).build();
        }

        return ConfiguredModel.builder().modelFile(wall).rotationY(((int) dir.toYRot() + 90) % 360).build();
    }

    private static String name(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).getPath();
    }
}
