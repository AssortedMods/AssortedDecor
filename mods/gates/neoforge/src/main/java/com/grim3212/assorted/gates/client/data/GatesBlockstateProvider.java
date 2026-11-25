package com.grim3212.assorted.gates.client.data;

import com.grim3212.assorted.gates.Constants;
import com.grim3212.assorted.gates.common.blocks.GateBlock;
import com.grim3212.assorted.gates.common.blocks.GatesBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Block states, block models and the block items' models. {@link GatesItemModelProvider} owns every
 * other item, so the two never write the same file.
 *
 * <p>The gates are modelled facing east, a two pixel plane a pixel in from the east side, as
 * GrimPack drew them; the blockstate turns them. The castle gate is a post and a crossbar, the
 * garage door a solid panel, and the open top block is the part left hanging from the ceiling.
 */
public class GatesBlockstateProvider extends BlockStateProvider {

    public GatesBlockstateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Gates block states";
    }

    @Override
    protected void registerStatesAndModels() {
        Block castleGate = GatesBlocks.CASTLE_GATE.get();
        gate(castleGate, castleGateClosed(castleGate), castleGateOpenTop(castleGate));

        Block garageDoor = GatesBlocks.GARAGE_DOOR.get();
        gate(garageDoor, garageDoorClosed(garageDoor), garageDoorOpenTop(garageDoor));
    }

    /** A gate model's textures. The garage door's panel has holes in it, so it is drawn cut out. */
    private BlockModelBuilder base(Block b, String suffix) {
        String name = name(b);
        ResourceLocation texture = modLoc("block/" + name);
        BlockModelBuilder model = this.models().withExistingParent(name + suffix, mcLoc("block/block")).texture("particle", texture).texture("texture", texture);
        return b == GatesBlocks.GARAGE_DOOR.get() ? model.renderType("minecraft:cutout") : model;
    }

    private ModelFile castleGateClosed(Block b) {
        return base(b, "")
                .element().from(12, 0, 6).to(14, 16, 10).allFaces((dir, face) -> {
                    face.texture("#texture");
                    switch (dir) {
                        case DOWN -> face.uvs(4, 10, 2, 6).cullface(Direction.DOWN);
                        case UP -> face.uvs(12, 6, 14, 10).cullface(Direction.UP);
                        case NORTH -> face.uvs(2, 0, 4, 16);
                        case SOUTH -> face.uvs(12, 0, 14, 16);
                        case WEST, EAST -> face.uvs(6, 0, 10, 16);
                    }
                }).end()
                .element().from(12, 6, 0).to(14, 10, 16).allFaces((dir, face) -> {
                    face.texture("#texture");
                    switch (dir) {
                        case DOWN -> face.uvs(4, 16, 2, 0);
                        case UP -> face.uvs(12, 0, 14, 16);
                        case NORTH -> face.uvs(2, 6, 4, 10).cullface(Direction.NORTH);
                        case SOUTH -> face.uvs(12, 6, 14, 10).cullface(Direction.SOUTH);
                        case WEST, EAST -> face.uvs(0, 6, 16, 10);
                    }
                }).end();
    }

    private ModelFile castleGateOpenTop(Block b) {
        return base(b, "_open_top")
                .element().from(12, 7, 6).to(14, 16, 10).allFaces((dir, face) -> {
                    face.texture("#texture");
                    switch (dir) {
                        case DOWN -> face.uvs(4, 10, 2, 6);
                        case UP -> face.uvs(12, 6, 14, 10).cullface(Direction.UP);
                        case NORTH -> face.uvs(2, 0, 4, 9);
                        case SOUTH -> face.uvs(12, 0, 14, 9);
                        case WEST, EAST -> face.uvs(6, 0, 10, 9);
                    }
                }).end()
                .element().from(12, 14, 0).to(14, 16, 16).allFaces((dir, face) -> {
                    face.texture("#texture");
                    switch (dir) {
                        case DOWN -> face.uvs(4, 16, 2, 0);
                        case UP -> face.uvs(12, 0, 14, 16).cullface(Direction.UP);
                        case NORTH -> face.uvs(2, 0, 4, 2).cullface(Direction.NORTH);
                        case SOUTH -> face.uvs(12, 0, 14, 2).cullface(Direction.SOUTH);
                        case WEST, EAST -> face.uvs(0, 0, 16, 2);
                    }
                }).end();
    }

    private ModelFile garageDoorClosed(Block b) {
        return base(b, "")
                .element().from(12, 0, 0).to(14, 16, 16).allFaces((dir, face) -> {
                    face.texture("#texture");
                    switch (dir) {
                        case DOWN -> face.uvs(4, 16, 2, 0).cullface(Direction.DOWN);
                        case UP -> face.uvs(12, 0, 14, 16).cullface(Direction.UP);
                        case NORTH -> face.uvs(2, 0, 4, 16).cullface(Direction.NORTH);
                        case SOUTH -> face.uvs(12, 0, 14, 16).cullface(Direction.SOUTH);
                        case WEST, EAST -> face.uvs(0, 0, 16, 16);
                    }
                }).end();
    }

    private ModelFile garageDoorOpenTop(Block b) {
        return base(b, "_open_top")
                .element().from(12, 7, 0).to(14, 16, 16).allFaces((dir, face) -> {
                    face.texture("#texture");
                    switch (dir) {
                        case DOWN -> face.uvs(4, 16, 2, 0);
                        case UP -> face.uvs(12, 0, 14, 16).cullface(Direction.UP);
                        case NORTH -> face.uvs(2, 7, 4, 16).cullface(Direction.NORTH);
                        case SOUTH -> face.uvs(12, 7, 14, 16).cullface(Direction.SOUTH);
                        case WEST, EAST -> face.uvs(0, 7, 16, 16);
                    }
                }).end();
    }

    /** Closed, the open top, and nothing for the rest of an open gate; turned from east to its facing. */
    private void gate(Block b, ModelFile closed, ModelFile openTop) {
        // An open gate below its top block: nothing to draw, only the particle for breaking it.
        ModelFile hidden = this.models().withExistingParent(name(b) + "_open", mcLoc("block/block")).texture("particle", modLoc("block/" + name(b)));

        this.getVariantBuilder(b).forAllStates(state -> {
            boolean open = state.getValue(GateBlock.OPEN);
            ModelFile model = !open ? closed : state.getValue(GateBlock.TOP) ? openTop : hidden;
            int y = switch (state.getValue(GateBlock.FACING)) {
                case SOUTH -> 90;
                case WEST -> 180;
                case NORTH -> 270;
                default -> 0;
            };
            return ConfiguredModel.builder().modelFile(model).rotationY(y).build();
        });

        this.simpleBlockItem(b, closed);
    }

    private static String name(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).getPath();
    }
}
