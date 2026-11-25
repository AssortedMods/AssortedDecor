package com.grim3212.assorted.colorizer.client.data;

import com.grim3212.assorted.colorizer.common.blocks.ColorizerBlocks;
import com.grim3212.assorted.colorizer.common.blocks.building.BeamBlock;
import com.grim3212.assorted.colorizer.common.blocks.building.ColumnBlock;
import com.grim3212.assorted.colorizer.common.blocks.building.ColumnPart;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * Models for the colorizer panel, beam and column, the building block shapes cut from a colorizer.
 * UVs are left to follow the boxes, as the 1.2.4 renderer drew them.
 */
final class ColorizerBuildingModels {

    private final ColorizerBlockstateProvider provider;

    ColorizerBuildingModels(ColorizerBlockstateProvider provider) {
        this.provider = provider;
    }

    void run() {
        Colorized models = new Colorized(this.provider);
        this.panel(ColorizerBlocks.COLORIZER_PANEL.get(), models);
        this.beam(ColorizerBlocks.COLORIZER_BEAM.get(), models);
        this.column(ColorizerBlocks.COLORIZER_COLUMN.get(), models);
    }

    /** One model per part, upright; the blockstate lays it along X or Z with its capital towards {@link ColumnBlock#top}. */
    private void column(Block column, Colorized models) {
        Map<ColumnPart, ModelFile> parts = new EnumMap<>(ColumnPart.class);
        for (ColumnPart part : ColumnPart.values()) {
            parts.put(part, models.model(column, builder -> {
                switch (part) {
                    case SHAFT -> box(builder, 2, 0, 2, 14, 16, 14);
                    case BASE -> {
                        box(builder, 0, 0, 0, 16, 6, 16);
                        box(builder, 2, 6, 2, 14, 16, 14, Direction.DOWN);
                    }
                    case CAPITAL -> {
                        box(builder, 2, 0, 2, 14, 10, 14, Direction.UP);
                        box(builder, 0, 10, 0, 16, 16, 16);
                    }
                    case SINGLE -> {
                        box(builder, 0, 0, 0, 16, 6, 16);
                        box(builder, 2, 6, 2, 14, 10, 14, Direction.UP, Direction.DOWN);
                        box(builder, 0, 10, 0, 16, 16, 16);
                    }
                }
            }, "_" + part.getSerializedName()));
        }
        this.provider.getVariantBuilder(column).forAllStatesExcept(state -> {
            ModelFile model = parts.get(state.getValue(ColumnBlock.PART));
            return switch (state.getValue(ColumnBlock.AXIS)) {
                case Y -> ColorizerBlockstateProvider.variant(model, 0, 0, false);
                case Z -> ColorizerBlockstateProvider.variant(model, 90, 0, false);
                case X -> ColorizerBlockstateProvider.variant(model, 90, 90, false);
            };
        }, ColumnBlock.WATERLOGGED);
        models.item(column, parts.get(ColumnPart.SINGLE));
    }

    /**
     * A board per face. Where two walls meet, the one clockwise keeps its full length, and walls step in
     * a pixel for a floor or ceiling, so no two boards overlap.
     */
    private void panel(Block panel, Colorized models) {
        ModelFile up = models.model(panel, builder -> box(builder, 0, 15, 0, 16, 16, 16), "_up");
        ModelFile down = models.model(panel, builder -> box(builder, 0, 0, 0, 16, 1, 16), "_down");
        MultiPartBlockStateBuilder generator = this.provider.getMultipartBuilder(panel);
        generator.part().modelFile(up).addModel().condition(MultifaceBlock.getFaceProperty(Direction.UP), true).end();
        generator.part().modelFile(down).addModel().condition(MultifaceBlock.getFaceProperty(Direction.DOWN), true).end();

        for (int mask = 0; mask < 8; mask++) {
            boolean yields = (mask & 1) != 0, ceiling = (mask & 2) != 0, floor = (mask & 4) != 0;
            ModelFile model = models.model(panel, builder -> box(builder, 0, floor ? 1 : 0, 0, yields ? 15 : 16, ceiling ? 15 : 16, 1),
                    "_wall" + (yields ? "_short" : "") + (ceiling ? "_under_ceiling" : "") + (floor ? "_over_floor" : ""));
            for (Direction face : Direction.Plane.HORIZONTAL) {
                generator.part().modelFile(model).rotationY(yRot(face)).addModel()
                        .condition(MultifaceBlock.getFaceProperty(face), true)
                        .condition(MultifaceBlock.getFaceProperty(face.getClockWise()), yields)
                        .condition(MultifaceBlock.getFaceProperty(Direction.UP), ceiling)
                        .condition(MultifaceBlock.getFaceProperty(Direction.DOWN), floor)
                        .end();
            }
        }
        models.item(panel, down);
    }

    private void beam(Block beam, Colorized models) {
        Map<Half, ModelFile> cores = new EnumMap<>(Half.class);
        cores.put(Half.TOP, models.model(beam, builder -> box(builder, 5, 10, 0, 11, 16, 16), "_top"));
        cores.put(Half.BOTTOM, models.model(beam, builder -> box(builder, 5, 0, 0, 11, 6, 16), "_bottom"));
        // An arm stops at the core, so its inner face is buried and left out.
        Map<Half, ModelFile> arms = new EnumMap<>(Half.class);
        arms.put(Half.TOP, models.model(beam, builder -> box(builder, 5, 10, 0, 11, 16, 5, Direction.SOUTH), "_arm_top"));
        arms.put(Half.BOTTOM, models.model(beam, builder -> box(builder, 5, 0, 0, 11, 6, 5, Direction.SOUTH), "_arm_bottom"));

        MultiPartBlockStateBuilder generator = this.provider.getMultipartBuilder(beam);
        for (Half half : Half.values()) {
            generator.part().modelFile(cores.get(half)).addModel().condition(BeamBlock.HALF, half).condition(BeamBlock.AXIS, Direction.Axis.Z).end();
            generator.part().modelFile(cores.get(half)).rotationY(90).addModel().condition(BeamBlock.HALF, half).condition(BeamBlock.AXIS, Direction.Axis.X).end();
            for (Direction side : Direction.Plane.HORIZONTAL) {
                generator.part().modelFile(arms.get(half)).rotationY(yRot(side)).addModel().condition(BeamBlock.HALF, half).condition(BeamBlock.arm(side), true).end();
            }
        }
        models.item(beam, cores.get(Half.BOTTOM));
    }

    private static int yRot(Direction facing) {
        return switch (facing) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
    }

    /**
     * A box whose faces on the edge of the block cull against it, less any faces buried in another box.
     * Every face draws {@code #stored}, tinted as the stored block is.
     */
    private static void box(BlockModelBuilder builder, float x1, float y1, float z1, float x2, float y2, float z2, Direction... hidden) {
        builder.element().from(x1, y1, z1).to(x2, y2, z2).allFacesExcept((dir, face) -> {
            face.texture("#stored").tintindex(0);
            if (onEdge(dir, x1, y1, z1, x2, y2, z2)) {
                face.cullface(dir);
            }
        }, Set.of(hidden)).end();
    }

    private static boolean onEdge(Direction dir, float x1, float y1, float z1, float x2, float y2, float z2) {
        return switch (dir) {
            case DOWN -> y1 == 0;
            case UP -> y2 == 16;
            case NORTH -> z1 == 0;
            case SOUTH -> z2 == 16;
            case WEST -> x1 == 0;
            case EAST -> x2 == 16;
        };
    }
}
