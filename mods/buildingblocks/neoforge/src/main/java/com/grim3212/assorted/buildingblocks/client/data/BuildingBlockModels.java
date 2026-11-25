package com.grim3212.assorted.buildingblocks.client.data;

import com.grim3212.assorted.buildingblocks.Constants;
import com.grim3212.assorted.buildingblocks.common.blocks.BuildingBlocksBlocks;
import com.grim3212.assorted.buildingblocks.common.blocks.building.BeamBlock;
import com.grim3212.assorted.buildingblocks.common.blocks.building.BuildingBlocks;
import com.grim3212.assorted.buildingblocks.common.blocks.building.ColumnBlock;
import com.grim3212.assorted.buildingblocks.common.blocks.building.ColumnPart;
import com.grim3212.assorted.buildingblocks.common.blocks.building.CutShapes;
import com.grim3212.assorted.buildingblocks.common.blocks.building.HorizontalAxisBlock;
import com.grim3212.assorted.buildingblocks.common.blocks.building.StoneFamily;
import com.grim3212.assorted.buildingblocks.common.blocks.building.WoodSet;
import com.grim3212.assorted.lib.registry.IRegistryObject;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * Models for {@link BuildingBlocks} and the lumber mill, with their block items' models. UVs are left
 * to follow the boxes, as the 1.2.4 renderer drew them.
 */
final class BuildingBlockModels {

    private static final ResourceLocation MC_BLOCK = ResourceLocation.withDefaultNamespace("block/block");

    private final BlockStateProvider provider;

    BuildingBlockModels(BlockStateProvider provider) {
        this.provider = provider;
    }

    void run() {
        this.lumberMill();

        for (IRegistryObject<Block> cube : BuildingBlocks.cubes()) {
            Block block = cube.get();
            ResourceLocation texture = texture(name(block));
            ModelFile full = this.provider.models().cubeAll(name(block), texture);
            this.provider.simpleBlock(block, full);
            this.provider.simpleBlockItem(block, full);
            CutShapes cuts = BuildingBlocks.cuts().get(cube);
            if (cuts != null) {
                this.provider.slabBlock(cuts.slab().get(), this.provider.modLoc("block/" + name(block)), texture);
                this.blockItem(cuts.slab().get(), name(cuts.slab().get()));
                this.provider.stairsBlock(cuts.stairs().get(), texture);
                this.blockItem(cuts.stairs().get(), name(cuts.stairs().get()));
                if (cuts.wall() != null) {
                    this.provider.wallBlock(cuts.wall().get(), texture);
                    this.provider.simpleBlockItem(cuts.wall().get(), this.provider.models().wallInventory(name(cuts.wall().get()) + "_inventory", texture));
                }
            }
        }

        for (StoneFamily stone : BuildingBlocks.stones()) {
            Block fluted = stone.fluted().get();
            ModelFile flutedModel = this.provider.models().cubeColumn(name(fluted), texture(name(fluted)), texture(name(fluted) + "_top"));
            this.provider.getVariantBuilder(fluted).forAllStates(state -> {
                ConfiguredModel.Builder<?> model = ConfiguredModel.builder().modelFile(flutedModel);
                return switch (state.getValue(BlockStateProperties.AXIS)) {
                    case Y -> model.build();
                    case Z -> model.rotationX(90).build();
                    case X -> model.rotationX(90).rotationY(90).build();
                };
            });
            this.provider.simpleBlockItem(fluted, flutedModel);
            this.column(stone.column().get());
        }

        for (WoodSet wood : BuildingBlocks.woods()) {
            ResourceLocation planks = ResourceLocation.withDefaultNamespace("block/" + wood.name() + "_planks");
            this.panel(wood.panel().get(), planks);
            this.beam(wood.beam().get(), planks);
        }
        this.beam(BuildingBlocks.IRON_BEAM.get(), texture(name(BuildingBlocks.IRON_BRICKS.get())));

        this.meat();
    }

    /** Vanilla's stonecutter, retextured: its saw is the same animated blade. */
    private void lumberMill() {
        Block lumberMill = BuildingBlocksBlocks.LUMBER_MILL.get();
        ModelFile model = this.provider.models().withExistingParent(name(lumberMill), ResourceLocation.withDefaultNamespace("block/stonecutter"))
                .texture("particle", own("lumber_mill_bottom")).texture("top", own("lumber_mill_top")).texture("side", own("lumber_mill_side"))
                .texture("bottom", own("lumber_mill_bottom")).texture("saw", ResourceLocation.withDefaultNamespace("block/stonecutter_saw"));
        this.provider.getVariantBuilder(lumberMill).forAllStates(state -> ConfiguredModel.builder().modelFile(model)
                .rotationY(yRot(state.getValue(StonecutterBlock.FACING))).build());
        this.provider.simpleBlockItem(lumberMill, model);
    }

    /** Along X, the bone poking a pixel out of either cut end. */
    private void meat() {
        Block meat = BuildingBlocks.MEAT_BLOCK.get();
        BlockModelBuilder model = this.template(name(meat))
                .texture("particle", texture("meat_block")).texture("side", texture("meat_block")).texture("end", texture("meat_block_end"));
        model.element().from(1, 0, 0).to(15, 16, 16).allFaces((dir, face) -> face
                .texture(dir.getAxis() == Direction.Axis.X ? "#end" : "#side")
                .cullface(dir.getAxis() == Direction.Axis.X ? null : dir));
        model.element().from(0, 6, 6).to(16, 10, 10).allFaces((dir, face) -> face
                .texture(dir.getAxis() == Direction.Axis.X ? "#end" : "#side")
                .cullface(dir.getAxis() == Direction.Axis.X ? dir : null));
        this.provider.getVariantBuilder(meat).forAllStates(state -> ConfiguredModel.builder().modelFile(model)
                .rotationY(state.getValue(HorizontalAxisBlock.AXIS) == Direction.Axis.Z ? 90 : 0).build());
        this.provider.simpleBlockItem(meat, model);
    }

    /** One model per part, upright; the blockstate lays it along X or Z with its capital towards {@link ColumnBlock#top}. */
    private void column(Block column) {
        String name = name(column);
        Map<ColumnPart, ModelFile> parts = new EnumMap<>(ColumnPart.class);
        for (ColumnPart part : ColumnPart.values()) {
            BlockModelBuilder builder = this.template(name + "_" + part.getSerializedName())
                    .texture("particle", texture(name))
                    .texture("side", texture(part == ColumnPart.SHAFT ? name : name + "_" + part.getSerializedName()))
                    .texture("end", texture(name + "_top")).texture("plinth", texture(name + "_plinth"));
            switch (part) {
                case SHAFT -> box(builder, 2, 0, 2, 14, 16, 14, "#side", "#end", "#end");
                case BASE -> {
                    box(builder, 0, 0, 0, 16, 6, 16, "#side", "#plinth", "#plinth");
                    box(builder, 2, 6, 2, 14, 16, 14, "#side", "#end", "#end", Direction.DOWN);
                }
                case CAPITAL -> {
                    box(builder, 2, 0, 2, 14, 10, 14, "#side", "#end", "#end", Direction.UP);
                    box(builder, 0, 10, 0, 16, 16, 16, "#side", "#plinth", "#plinth");
                }
                case SINGLE -> {
                    box(builder, 0, 0, 0, 16, 6, 16, "#side", "#plinth", "#plinth");
                    box(builder, 2, 6, 2, 14, 10, 14, "#side", "#end", "#end", Direction.UP, Direction.DOWN);
                    box(builder, 0, 10, 0, 16, 16, 16, "#side", "#plinth", "#plinth");
                }
            }
            parts.put(part, builder);
        }
        this.provider.getVariantBuilder(column).forAllStatesExcept(state -> {
            ConfiguredModel.Builder<?> model = ConfiguredModel.builder().modelFile(parts.get(state.getValue(ColumnBlock.PART)));
            return switch (state.getValue(ColumnBlock.AXIS)) {
                case Y -> model.build();
                case Z -> model.rotationX(90).build();
                case X -> model.rotationX(90).rotationY(90).build();
            };
        }, ColumnBlock.WATERLOGGED);
        this.provider.simpleBlockItem(column, parts.get(ColumnPart.SINGLE));
    }

    /**
     * A board per face. Where two walls meet, the one clockwise keeps its full length, and walls step in
     * a pixel for a floor or ceiling, so no two boards overlap.
     */
    private void panel(Block panel, ResourceLocation texture) {
        String name = name(panel);
        BlockModelBuilder up = box(this.single(name + "_up", texture), 0, 15, 0, 16, 16, 16, "#texture", "#texture", "#texture");
        BlockModelBuilder down = box(this.single(name + "_down", texture), 0, 0, 0, 16, 1, 16, "#texture", "#texture", "#texture");
        MultiPartBlockStateBuilder generator = this.provider.getMultipartBuilder(panel)
                .part().modelFile(up).addModel().condition(MultifaceBlock.getFaceProperty(Direction.UP), true).end()
                .part().modelFile(down).addModel().condition(MultifaceBlock.getFaceProperty(Direction.DOWN), true).end();

        for (int mask = 0; mask < 8; mask++) {
            boolean yields = (mask & 1) != 0, ceiling = (mask & 2) != 0, floor = (mask & 4) != 0;
            BlockModelBuilder wall = box(this.single(name + "_wall" + (yields ? "_short" : "") + (ceiling ? "_under_ceiling" : "") + (floor ? "_over_floor" : ""), texture),
                    0, floor ? 1 : 0, 0, yields ? 15 : 16, ceiling ? 15 : 16, 1, "#texture", "#texture", "#texture");
            for (Direction face : Direction.Plane.HORIZONTAL) {
                generator.part().modelFile(wall).rotationY(yRot(face)).addModel()
                        .condition(MultifaceBlock.getFaceProperty(face), true)
                        .condition(MultifaceBlock.getFaceProperty(face.getClockWise()), yields)
                        .condition(MultifaceBlock.getFaceProperty(Direction.UP), ceiling)
                        .condition(MultifaceBlock.getFaceProperty(Direction.DOWN), floor).end();
            }
        }
        this.provider.simpleBlockItem(panel, down);
    }

    private void beam(Block beam, ResourceLocation texture) {
        String name = name(beam);
        Map<Half, ModelFile> cores = Map.of(
                Half.TOP, box(this.single(name + "_top", texture), 5, 10, 0, 11, 16, 16, "#texture", "#texture", "#texture"),
                Half.BOTTOM, box(this.single(name + "_bottom", texture), 5, 0, 0, 11, 6, 16, "#texture", "#texture", "#texture"));
        // An arm stops at the core, so its inner face is buried and left out.
        Map<Half, ModelFile> arms = Map.of(
                Half.TOP, box(this.single(name + "_arm_top", texture), 5, 10, 0, 11, 16, 5, "#texture", "#texture", "#texture", Direction.SOUTH),
                Half.BOTTOM, box(this.single(name + "_arm_bottom", texture), 5, 0, 0, 11, 6, 5, "#texture", "#texture", "#texture", Direction.SOUTH));

        MultiPartBlockStateBuilder generator = this.provider.getMultipartBuilder(beam);
        for (Half half : Half.values()) {
            generator.part().modelFile(cores.get(half)).addModel().condition(BeamBlock.HALF, half).condition(BeamBlock.AXIS, Direction.Axis.Z).end()
                    .part().modelFile(cores.get(half)).rotationY(90).addModel().condition(BeamBlock.HALF, half).condition(BeamBlock.AXIS, Direction.Axis.X).end();
            for (Direction side : Direction.Plane.HORIZONTAL) {
                generator.part().modelFile(arms.get(half)).rotationY(yRot(side)).addModel().condition(BeamBlock.HALF, half).condition(BeamBlock.arm(side), true).end();
            }
        }
        this.provider.simpleBlockItem(beam, cores.get(Half.BOTTOM));
    }

    private void blockItem(Block block, String model) {
        this.provider.simpleBlockItem(block, this.provider.models().getExistingFile(this.provider.modLoc("block/" + model)));
    }

    private static int yRot(Direction facing) {
        return switch (facing) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
    }

    private BlockModelBuilder template(String name) {
        return this.provider.models().withExistingParent(name, MC_BLOCK);
    }

    private BlockModelBuilder single(String name, ResourceLocation texture) {
        return this.template(name).texture("particle", texture).texture("texture", texture);
    }

    /** A box whose faces on the edge of the block cull against it, less any faces buried in another box. */
    private static BlockModelBuilder box(BlockModelBuilder builder, float x1, float y1, float z1, float x2, float y2, float z2,
                                         String side, String up, String down, Direction... hidden) {
        builder.element().from(x1, y1, z1).to(x2, y2, z2).allFacesExcept((dir, face) -> {
            face.texture(switch (dir) {
                case UP -> up;
                case DOWN -> down;
                default -> side;
            });
            if (onEdge(dir, x1, y1, z1, x2, y2, z2)) {
                face.cullface(dir);
            }
        }, Set.of(hidden));
        return builder;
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

    private static String name(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "block/building/" + name);
    }

    private static ResourceLocation own(String name) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name);
    }
}
