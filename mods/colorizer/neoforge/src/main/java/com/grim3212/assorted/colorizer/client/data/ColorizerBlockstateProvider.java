package com.grim3212.assorted.colorizer.client.data;

import com.grim3212.assorted.colorizer.Constants;
import com.grim3212.assorted.colorizer.api.util.VerticalSlabType;
import com.grim3212.assorted.colorizer.common.blocks.ColorizerBlocks;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerDoorBlock;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerFenceBlock;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerFenceGateBlock;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerFireplaceBaseBlock;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerFireplaceBlock;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerLampPost;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerSlabBlock;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerStairsBlock;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerStoolBlock;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerTableBlock;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerTrapDoorBlock;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerVerticalSlabBlock;
import com.grim3212.assorted.colorizer.common.blocks.colorizer.ColorizerWallBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.function.Consumer;

/**
 * Block states, block models and the block items' models, the colorizer loader models included.
 * {@link ColorizerItemModelProvider} owns every other item, so the two never write the same file.
 */
public class ColorizerBlockstateProvider extends BlockStateProvider {

    static final ResourceLocation MC_BLOCK = ResourceLocation.withDefaultNamespace("block/block");
    private static final ResourceLocation TINTED_CUBE = resource("block/tinted_cube");

    /** Every colorizer model draws {@code block/colorizer} as its particle, and so does an empty one. */
    static final ResourceLocation COLORIZER_TEXTURE = resource("block/colorizer");

    public ColorizerBlockstateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Colorizer block states";
    }

    @Override
    protected void registerStatesAndModels() {
        // The shape colorizer itself inherits: a full cube whose faces all read #stored and carry tint
        // index 0, which is where the colorizer's block colour tints it.
        defaultPerspective(this.models().getBuilder(TINTED_CUBE.toString()).parent(unchecked(MC_BLOCK))
                .texture("particle", COLORIZER_TEXTURE).texture("stored", COLORIZER_TEXTURE)
                .element().from(0, 0, 0).to(16, 16, 16).allFaces((dir, face) -> face.texture("#stored").cullface(dir).tintindex(0)).end());

        colorizer(ColorizerBlocks.COLORIZER.get(), TINTED_CUBE);
        colorizerRotate(ColorizerBlocks.COLORIZER_CHAIR.get(), resource("block/chair"));
        ModelFile counterModel = colorizerSide(ColorizerBlocks.COLORIZER_COUNTER.get(), resource("block/counter"));
        colorizerTable(counterModel);
        colorizerStool();
        colorizerFence();
        colorizerFenceGate();
        colorizerWall();
        colorizerTrapDoor();
        colorizerDoor();
        colorizerStairs();
        colorizerSlab();
        colorizerVerticalSlab();
        colorizerLampPost();

        colorizerObj(ColorizerBlocks.COLORIZER_SLOPE.get(), resource("models/block/slope.obj"));
        colorizerObj(ColorizerBlocks.COLORIZER_SLOPED_ANGLE.get(), resource("models/block/sloped_angle.obj"));
        colorizerObj(ColorizerBlocks.COLORIZER_SLOPED_INTERSECTION.get(), resource("models/block/sloped_intersection.obj"));
        colorizerObj(ColorizerBlocks.COLORIZER_OBLIQUE_SLOPE.get(), resource("models/block/oblique_slope.obj"));
        colorizerObj(ColorizerBlocks.COLORIZER_CORNER.get(), resource("models/block/corner.obj"));
        colorizerObj(ColorizerBlocks.COLORIZER_SLANTED_CORNER.get(), resource("models/block/slanted_corner.obj"));
        colorizerObjSide(ColorizerBlocks.COLORIZER_PYRAMID.get(), resource("models/block/pyramid.obj"));
        colorizerObjSide(ColorizerBlocks.COLORIZER_FULL_PYRAMID.get(), resource("models/block/full_pyramid.obj"));
        colorizerObjSide(ColorizerBlocks.COLORIZER_SLOPED_POST.get(), resource("models/block/sloped_post.obj"));

        colorizerChimney();
        colorizerFireplace();
        colorizerFirepit();
        colorizerFireringStove();

        new ColorizerBuildingModels(this).run();
    }

    // ------------------------------------------------------------------ colorizers

    /**
     * A colorizer whose model is the same for every block state.
     */
    private void colorizer(Block b, ResourceLocation parent) {
        ModelFile model = colorizerModel("block/" + name(b), parent, builder -> {});
        this.simpleBlock(b, model);
        colorizerItem(b, model);
    }

    /**
     * A colorizer placed against a face, rotated by {@code HALF} and its horizontal facing - the chair
     * and every OBJ slope shape.
     */
    private void colorizerRotate(Block b, ResourceLocation parent) {
        colorizerRotateState(b, colorizerModel("block/" + name(b), parent, builder -> {}));
    }

    private void colorizerRotateState(Block b, ModelFile model) {
        this.getVariantBuilder(b).forAllStatesExcept(state -> {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            Half half = state.getValue(BlockStateProperties.HALF);
            int yRot = ((int) facing.getClockWise().toYRot() + (half == Half.TOP ? 270 : 90)) % 360;
            boolean uvLock = yRot != 0 || half == Half.TOP;
            return variant(model, half == Half.TOP ? 180 : 0, yRot, uvLock);
        }, BlockStateProperties.WATERLOGGED);
        colorizerItem(b, model);
    }

    /**
     * A colorizer attached to any of the six faces - the counter, the pyramids and the sloped post.
     */
    private ModelFile colorizerSide(Block b, ResourceLocation parent) {
        ModelFile model = defaultPerspective(colorizerBuilder("block/" + name(b), parent, builder -> {}));
        colorizerSideState(b, model);
        return model;
    }

    private void colorizerSideState(Block b, ModelFile model) {
        this.getVariantBuilder(b).forAllStatesExcept(state -> {
            AttachFace face = state.getValue(BlockStateProperties.ATTACH_FACE);
            return variant(model, face.ordinal() * 90, sideYRot(face, state.getValue(BlockStateProperties.HORIZONTAL_FACING)), false);
        }, BlockStateProperties.WATERLOGGED);
        colorizerItem(b, model);
    }

    private void colorizerObj(Block b, ResourceLocation objModel) {
        colorizerRotateState(b, colorizerObjModel("block/" + name(b), objModel));
    }

    private void colorizerObjSide(Block b, ResourceLocation objModel) {
        colorizerSideState(b, colorizerObjModel("block/" + name(b), objModel));
    }

    private void colorizerChimney() {
        Block b = ColorizerBlocks.COLORIZER_CHIMNEY.get();
        ModelFile model = colorizerModel("block/" + name(b), resource("block/chimney"),
                builder -> builder.addTexture("top", resource("block/chimney_top")));

        this.simpleBlock(b, model);
        colorizerItem(b, model);
    }

    private void colorizerStool() {
        Block b = ColorizerBlocks.COLORIZER_STOOL.get();
        ModelFile stool = colorizerModel("block/colorizer_stool", resource("block/stool"), builder -> {});
        ModelFile stoolUp = colorizerModel("block/colorizer_stool_up", resource("block/stool_up"), builder -> {});

        this.getVariantBuilder(b).forAllStatesExcept(state -> {
            AttachFace face = state.getValue(BlockStateProperties.ATTACH_FACE);
            return variant(state.getValue(ColorizerStoolBlock.UP) ? stoolUp : stool, face.ordinal() * 90,
                    sideYRot(face, state.getValue(BlockStateProperties.HORIZONTAL_FACING)), false);
        }, BlockStateProperties.WATERLOGGED);

        colorizerItem(b, stool);
    }

    /**
     * The table, chosen from six connection flags plus its attached face and facing.
     */
    private void colorizerTable(ModelFile counterModel) {
        Block b = ColorizerBlocks.COLORIZER_TABLE.get();
        ModelFile tableN = colorizerModel("block/colorizer_table_n", resource("block/table_n"), builder -> {});
        ModelFile tableSE = colorizerModel("block/colorizer_table_se", resource("block/table_se"), builder -> {});
        ModelFile tableNWall = colorizerModel("block/colorizer_table_n_wall", resource("block/table_n_wall"), builder -> {});
        ModelFile tableSEWall = colorizerModel("block/colorizer_table_se_wall", resource("block/table_se_wall"), builder -> {});
        ModelFile table = colorizerModel("block/colorizer_table", resource("block/table"), builder -> {});

        this.getVariantBuilder(b).forAllStatesExcept(state -> {
            boolean east = state.getValue(ColorizerTableBlock.EAST);
            boolean north = state.getValue(ColorizerTableBlock.NORTH);
            boolean south = state.getValue(ColorizerTableBlock.SOUTH);
            boolean west = state.getValue(ColorizerTableBlock.WEST);
            boolean up = state.getValue(ColorizerTableBlock.UP);
            boolean down = state.getValue(ColorizerTableBlock.DOWN);

            AttachFace face = state.getValue(BlockStateProperties.ATTACH_FACE);
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);

            int numConnections = countConnections(east, north, south, west, up, down);

            if (numConnections >= 3) {
                return variant(counterModel, face.ordinal() * 90, ((int) facing.toYRot() + 180) % 360, true);
            } else if (numConnections == 2) {
                boolean oppositeEnds = (north && south) || (west && east) || (up && down);

                if (oppositeEnds) {
                    return variant(counterModel, face.ordinal() * 90, ((int) facing.toYRot() + 180) % 360, true);
                }

                int rotY = west && south ? 90 : north && west ? 180 : north && east ? 270 : 0;
                int rotX = 0;

                if (face == AttachFace.CEILING) {
                    rotY += 90;
                } else if (face == AttachFace.WALL) {
                    rotY = ((((int) facing.toYRot() + 180)) % 360) + 270;

                    if (facing == Direction.NORTH)
                        rotX = down && east ? 0 : down && west ? 270 : up && west ? 180 : 90;
                    else if (facing == Direction.SOUTH)
                        rotX = down && east ? 270 : down && west ? 0 : up && west ? 90 : 180;
                    else if (facing == Direction.EAST)
                        rotX = south && up ? 90 : north && up ? 180 : north && down ? 270 : 0;
                    else if (facing == Direction.WEST)
                        rotX = south && up ? 180 : north && up ? 90 : north && down ? 0 : 270;

                    return variant(tableSEWall, rotX, rotY, true);
                }

                return variant(tableSE, (face.ordinal() * 90) + rotX, rotY, true);
            } else if (numConnections == 1) {
                int rotY = west ? 270 : east ? 90 : south ? 180 : 0;
                int rotX = 0;

                if (face == AttachFace.CEILING) {
                    rotY += 180;
                } else if (face == AttachFace.WALL) {
                    rotY = (((int) facing.toYRot() + 180)) % 360;
                    rotY += up ? 180 : down ? 0 : 270;
                    boolean flag = (south && facing == Direction.EAST) || (east && facing == Direction.NORTH) || (north && facing == Direction.WEST) || (west && facing == Direction.SOUTH);

                    rotX = up ? 180 : flag ? 180 : 0;

                    if (!(up || down)) {
                        return variant(tableNWall, rotX, rotY, true);
                    }
                }

                return variant(tableN, (face.ordinal() * 90) + rotX, rotY, true);
            }

            return variant(table, face.ordinal() * 90, ((int) facing.toYRot() + 180) % 360, true);
        }, ColorizerTableBlock.WATERLOGGED);

        colorizerItem(b, table);
    }

    private void colorizerFence() {
        ColorizerFenceBlock b = (ColorizerFenceBlock) ColorizerBlocks.COLORIZER_FENCE.get();
        ModelFile post = colorizerModel("block/colorizer_fence_post", resource("block/fence_post"), builder -> {});
        ModelFile side = colorizerModel("block/colorizer_fence_side", resource("block/fence_side"), builder -> {});

        this.fourWayBlock(b, post, side);

        colorizerItemModel(b, resource("item/fence_inventory"), builder -> {});
    }

    private void colorizerFenceGate() {
        ColorizerFenceGateBlock b = (ColorizerFenceGateBlock) ColorizerBlocks.COLORIZER_FENCE_GATE.get();
        ModelFile closed = colorizerModel("block/colorizer_fence_gate", resource("block/fence_gate"), builder -> {});
        ModelFile open = colorizerModel("block/colorizer_fence_gate_open", resource("block/fence_gate_open"), builder -> {});
        ModelFile closedWall = colorizerModel("block/colorizer_fence_gate_wall", resource("block/fence_gate_wall"), builder -> {});
        ModelFile openWall = colorizerModel("block/colorizer_fence_gate_wall_open", resource("block/fence_gate_wall_open"), builder -> {});

        this.fenceGateBlock(b, closed, open, closedWall, openWall);

        colorizerItem(b, closed);
    }

    private void colorizerWall() {
        ColorizerWallBlock b = (ColorizerWallBlock) ColorizerBlocks.COLORIZER_WALL.get();
        ModelFile post = colorizerModel("block/colorizer_wall_post", resource("block/wall_post"), builder -> {});
        ModelFile lowSide = colorizerModel("block/colorizer_wall_side", resource("block/wall_side"), builder -> {});
        ModelFile tallSide = colorizerModel("block/colorizer_wall_side_tall", resource("block/wall_side_tall"), builder -> {});

        this.wallBlock(b, post, lowSide, tallSide);

        colorizerItemModel(b, resource("item/wall_inventory"), builder -> {});
    }

    private void colorizerTrapDoor() {
        ColorizerTrapDoorBlock b = (ColorizerTrapDoorBlock) ColorizerBlocks.COLORIZER_TRAP_DOOR.get();
        ModelFile bottom = colorizerModel("block/colorizer_trapdoor_bottom", resource("block/trapdoor_bottom"), builder -> {});
        ModelFile top = colorizerModel("block/colorizer_trapdoor_top", resource("block/trapdoor_top"), builder -> {});
        ModelFile open = colorizerModel("block/colorizer_trapdoor_open", resource("block/trapdoor_open"), builder -> {});

        this.trapdoorBlock(b, bottom, top, open, true);

        colorizerItem(b, bottom);
    }

    private void colorizerDoor() {
        ColorizerDoorBlock b = (ColorizerDoorBlock) ColorizerBlocks.COLORIZER_DOOR.get();
        this.doorBlock(b, colorizerDoorPart("door_bottom_left"), colorizerDoorPart("door_bottom_left_open"),
                colorizerDoorPart("door_bottom_right"), colorizerDoorPart("door_bottom_right_open"),
                colorizerDoorPart("door_top_left"), colorizerDoorPart("door_top_left_open"),
                colorizerDoorPart("door_top_right"), colorizerDoorPart("door_top_right_open"));

        colorizerItemModel(b, resource("item/door"), builder -> {});
    }

    private ModelFile colorizerDoorPart(String part) {
        return colorizerModel("block/colorizer_" + part, resource("block/" + part), builder -> {});
    }

    private void colorizerStairs() {
        ColorizerStairsBlock b = (ColorizerStairsBlock) ColorizerBlocks.COLORIZER_STAIRS.get();
        ModelFile straight = colorizerModel("block/colorizer_stairs", resource("block/stairs"), builder -> {});
        ModelFile inner = colorizerModel("block/colorizer_inner_stairs", resource("block/inner_stairs"), builder -> {});
        ModelFile outer = colorizerModel("block/colorizer_outer_stairs", resource("block/outer_stairs"), builder -> {});

        this.stairsBlock(b, straight, inner, outer);

        colorizerItem(b, straight);
    }

    private void colorizerSlab() {
        ColorizerSlabBlock b = (ColorizerSlabBlock) ColorizerBlocks.COLORIZER_SLAB.get();
        ModelFile bottom = colorizerModel("block/colorizer_slab", resource("block/slab"), builder -> {});
        ModelFile top = colorizerModel("block/colorizer_slab_top", resource("block/slab_top"), builder -> {});

        this.slabBlock(b, bottom, top, unchecked(resource("block/colorizer")));

        colorizerItem(b, bottom);
    }

    /**
     * The vertical slab: one model, turned by the blockstate for each facing.
     */
    private void colorizerVerticalSlab() {
        Block b = ColorizerBlocks.COLORIZER_VERTICAL_SLAB.get();
        ModelFile slab = colorizerModel("block/colorizer_vertical_slab", resource("block/vertical_slab"), builder -> {});
        ModelFile full = unchecked(resource("block/colorizer"));

        this.getVariantBuilder(b).forAllStatesExcept(state -> {
            VerticalSlabType type = state.getValue(ColorizerVerticalSlabBlock.TYPE);
            return switch (type) {
                case NORTH -> variant(slab, 0, 0, false);
                case SOUTH -> variant(slab, 0, 180, false);
                case WEST -> variant(slab, 0, 270, false);
                case EAST -> variant(slab, 0, 90, false);
                case DOUBLE -> variant(full, 0, 0, false);
            };
        }, BlockStateProperties.WATERLOGGED);

        colorizerItem(b, slab);
    }

    private void colorizerLampPost() {
        Block b = ColorizerBlocks.COLORIZER_LAMP_POST.get();
        ModelFile bottom = colorizerModel("block/colorizer_lamp_post_bottom", resource("block/lamp_post_bottom"), builder -> {});
        ModelFile middle = colorizerModel("block/colorizer_lamp_post_middle", resource("block/lamp_post_middle"), builder -> {});
        ModelFile top = colorizerModel("block/colorizer_lamp_post_top", resource("block/lamp_post_top"),
                builder -> builder.addTexture("lamp", ResourceLocation.withDefaultNamespace("block/glowstone")));

        this.getVariantBuilder(b).forAllStatesExcept(state -> variant(switch (state.getValue(ColorizerLampPost.PART)) {
            case BOTTOM -> bottom;
            case MIDDLE -> middle;
            case TOP -> top;
        }, 0, 0, false), BlockStateProperties.WATERLOGGED);

        colorizerItemModel(b, resource("item/lamp_post_inventory"),
                builder -> builder.addTexture("lamp", ResourceLocation.withDefaultNamespace("block/glowstone")));
    }

    private void colorizerFireplace() {
        Block b = ColorizerBlocks.COLORIZER_FIREPLACE.get();
        ModelFile plain = fireplacePart("colorizer_fireplace", "fireplace");
        ModelFile n = fireplacePart("colorizer_fireplace_n", "fireplace_n");
        ModelFile ne = fireplacePart("colorizer_fireplace_ne", "fireplace_ne");
        ModelFile ns = fireplacePart("colorizer_fireplace_ns", "fireplace_ns");
        ModelFile fire = unchecked(resource("block/fire"));

        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(b);
        fireplacePart(builder, plain, 0, false, false, false, false);

        fireplacePart(builder, n, 90, true, false, false, false);
        fireplacePart(builder, n, 270, false, true, false, false);
        fireplacePart(builder, n, 180, false, false, true, false);
        fireplacePart(builder, n, 0, false, false, false, true);

        fireplacePart(builder, ne, 0, true, false, false, true);
        fireplacePart(builder, ne, 180, false, true, true, false);
        fireplacePart(builder, ne, 270, false, true, false, true);
        fireplacePart(builder, ne, 90, true, false, true, false);

        fireplacePart(builder, ns, 0, true, true, false, false);
        fireplacePart(builder, ns, 0, false, false, true, true);
        fireplacePart(builder, ns, 0, false, true, true, true);
        fireplacePart(builder, ns, 0, true, false, true, true);
        fireplacePart(builder, ns, 0, true, true, false, true);
        fireplacePart(builder, ns, 0, true, true, true, false);
        fireplacePart(builder, ns, 0, true, true, true, true);

        builder.part().modelFile(fire).addModel().condition(ColorizerFireplaceBaseBlock.ACTIVE, true).end();

        colorizerItem(b, plain);
    }

    // The first part has no rotation and no uv lock; every connected one is uv locked.
    private static void fireplacePart(MultiPartBlockStateBuilder builder, ModelFile model, int yRot, boolean east, boolean west, boolean south, boolean north) {
        boolean connected = east || west || south || north;
        builder.part().modelFile(model).rotationY(yRot).uvLock(connected).addModel()
                .condition(ColorizerFireplaceBlock.EAST, east)
                .condition(ColorizerFireplaceBlock.WEST, west)
                .condition(ColorizerFireplaceBlock.SOUTH, south)
                .condition(ColorizerFireplaceBlock.NORTH, north)
                .end();
    }

    private ModelFile fireplacePart(String name, String parent) {
        return colorizerModel("block/" + name, resource("block/" + parent),
                builder -> builder.addTexture("wood", ResourceLocation.withDefaultNamespace("block/oak_planks")));
    }

    private void colorizerFirepit() {
        ModelFile firepit = colorizerModel("block/colorizer_firepit", resource("block/firepit"),
                builder -> builder.addTexture("wood", ResourceLocation.withDefaultNamespace("block/oak_planks")));
        ModelFile covered = colorizerModel("block/colorizer_firepit_covered", resource("block/firepit_covered"),
                builder -> builder.addTexture("wood", ResourceLocation.withDefaultNamespace("block/oak_planks")).addTexture("net", resource("block/net")));

        fireplaceBase(ColorizerBlocks.COLORIZER_FIREPIT.get(), firepit, resource("block/fire_high"));
        fireplaceBase(ColorizerBlocks.COLORIZER_FIREPIT_COVERED.get(), covered, resource("block/fire_high"));
    }

    private void colorizerFireringStove() {
        ModelFile firering = colorizerModel("block/colorizer_firering", resource("block/firering"),
                builder -> builder.addTexture("wood", ResourceLocation.withDefaultNamespace("block/oak_planks")));
        ModelFile stove = colorizerModel("block/colorizer_stove", resource("block/stove"),
                builder -> builder.addTexture("wood", ResourceLocation.withDefaultNamespace("block/oak_planks")).addTexture("net", resource("block/net")));

        fireplaceBase(ColorizerBlocks.COLORIZER_FIRERING.get(), firering, resource("block/fire"));
        fireplaceBase(ColorizerBlocks.COLORIZER_STOVE.get(), stove, resource("block/fire_high"));
    }

    /**
     * A fire pit, fire ring or stove: the body always draws, and the flame is a second part shown
     * while the block is active.
     */
    private void fireplaceBase(Block b, ModelFile body, ResourceLocation fire) {
        this.getMultipartBuilder(b)
                .part().modelFile(body).addModel().end()
                .part().modelFile(unchecked(fire)).addModel().condition(ColorizerFireplaceBaseBlock.ACTIVE, true).end();

        colorizerItem(b, body);
    }

    // ------------------------------------------------------------------ colorizer plumbing

    /**
     * The item model of a colorizer block: a child of its block model, which bakes through the
     * colorizer loader and draws the stack's stored block through its item overrides.
     */
    void colorizerItem(Block b, ModelFile model) {
        this.itemModels().getBuilder(name(b)).parent(model);
    }

    /**
     * An item that has a colorizer shape of its own (the fence, wall, door and lamp post): the item
     * model is itself a colorizer loader model over the inventory template.
     */
    private void colorizerItemModel(Block b, ResourceLocation parent, Consumer<ColorizerModelBuilder<ItemModelBuilder>> extra) {
        ItemModelBuilder builder = this.itemModels().getBuilder(name(b)).parent(unchecked(parent)).texture("particle", COLORIZER_TEXTURE);
        ColorizerModelBuilder<ItemModelBuilder> loader = builder.customLoader(ColorizerModelBuilder::begin).colorizer(parent);
        extra.accept(loader);
    }

    ModelFile colorizerModel(String path, ResourceLocation parent, Consumer<ColorizerModelBuilder<BlockModelBuilder>> extra) {
        return colorizerBuilder(path, parent, extra);
    }

    /**
     * The shape template is named twice: inside the {@code colorizer} object, which the loader
     * bakes, and as the json's own {@code parent}, which is where the item takes the template's
     * display transforms from. The loader's geometry still wins over the parent's.
     */
    private BlockModelBuilder colorizerBuilder(String path, ResourceLocation parent, Consumer<ColorizerModelBuilder<BlockModelBuilder>> extra) {
        BlockModelBuilder builder = this.models().getBuilder(resource(path).toString()).parent(unchecked(parent)).texture("particle", COLORIZER_TEXTURE);
        extra.accept(builder.customLoader(ColorizerModelBuilder::begin).colorizer(parent));
        return builder;
    }

    private ModelFile colorizerObjModel(String path, ResourceLocation objModel) {
        BlockModelBuilder builder = this.models().getBuilder(resource(path).toString()).texture("particle", COLORIZER_TEXTURE);
        builder.customLoader(ColorizerObjModelBuilder::begin).objModel(objModel);
        return defaultPerspectiveFlipped(builder);
    }

    /**
     * The block sized item perspectives of {@code tinted_cube} and the counter.
     */
    static <T extends ModelBuilder<T>> T defaultPerspective(T builder) {
        return perspectives(builder, 225.0F);
    }

    /**
     * The same perspectives with the GUI view turned the other way, which is what every OBJ colorizer
     * uses.
     */
    private static <T extends ModelBuilder<T>> T defaultPerspectiveFlipped(T builder) {
        return perspectives(builder, 30.0F);
    }

    private static <T extends ModelBuilder<T>> T perspectives(T builder, float guiYRot) {
        return builder.transforms()
                .transform(ItemDisplayContext.GUI).rotation(30.0F, guiYRot, 0.0F).translation(0.0F, 0.0F, 0.0F).scale(0.625F).end()
                .transform(ItemDisplayContext.GROUND).rotation(0.0F, 0.0F, 0.0F).translation(0.0F, 3.0F, 0.0F).scale(0.25F).end()
                .transform(ItemDisplayContext.FIXED).rotation(0.0F, 0.0F, 0.0F).translation(0.0F, 0.0F, 0.0F).scale(0.5F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75.0F, 45.0F, 0.0F).translation(0.0F, 2.5F, 0.0F).scale(0.375F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0.0F, 45.0F, 0.0F).translation(0.0F, 0.0F, 0.0F).scale(0.4F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(0.0F, 225.0F, 0.0F).translation(0.0F, 0.0F, 0.0F).scale(0.4F).end()
                .end();
    }

    // ------------------------------------------------------------------ helpers

    private static int countConnections(boolean... connections) {
        int numTrue = 0;
        for (boolean connection : connections) {
            numTrue += connection ? 1 : 0;
        }
        return numTrue;
    }

    private static int sideYRot(AttachFace face, Direction facing) {
        return (((int) facing.toYRot() + 180) + (face == AttachFace.CEILING ? 180 : 0)) % 360;
    }

    /**
     * A model with an explicit rotation. Angles are reduced modulo 360, since some table branches
     * sum past it and a blockstate rotation only takes 0, 90, 180 or 270.
     */
    static ConfiguredModel[] variant(ModelFile model, int xRot, int yRot, boolean uvLock) {
        return ConfiguredModel.builder().modelFile(model).rotationX(Math.floorMod(xRot, 360)).rotationY(Math.floorMod(yRot, 360)).uvLock(uvLock).build();
    }

    static ModelFile unchecked(ResourceLocation model) {
        return new ModelFile.UncheckedModelFile(model);
    }

    static String name(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).getPath();
    }

    static ResourceLocation resource(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
    }
}
