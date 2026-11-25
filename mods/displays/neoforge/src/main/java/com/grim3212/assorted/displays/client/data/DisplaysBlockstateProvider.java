package com.grim3212.assorted.displays.client.data;

import com.grim3212.assorted.displays.Constants;
import com.grim3212.assorted.displays.common.blocks.CopperFamily;
import com.grim3212.assorted.displays.common.blocks.DisplayCaseBlock;
import com.grim3212.assorted.displays.common.blocks.DisplaysBlocks;
import com.grim3212.assorted.displays.common.blocks.MuseumDisplayCaseBlock;
import com.grim3212.assorted.lib.registry.IRegistryObject;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Block states, block models and the block items' models. {@link DisplaysItemModelProvider} owns every
 * other item, so the two never write the same file.
 */
public class DisplaysBlockstateProvider extends BlockStateProvider {

    /** The frames' glass has see-through and part see-through texels; the museum glass and the cage only see-through ones. */
    private static final String TRANSLUCENT = "minecraft:translucent";
    private static final String CUTOUT = "minecraft:cutout";

    public DisplaysBlockstateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Displays block states";
    }

    @Override
    protected void registerStatesAndModels() {
        Block cage = DisplaysBlocks.CAGE.get();
        this.simpleBlockWithItem(cage, this.models().cubeAll(name(cage), this.blockTexture(cage)).renderType(CUTOUT));

        displayCases();
    }

    /** Every case's riser is made of whatever its frame is. */
    private void displayCases() {
        displayCase(DisplaysBlocks.WOODEN_DISPLAY_CASE.get(), mcLoc("block/oak_planks"));
        displayCase(DisplaysBlocks.STONE_DISPLAY_CASE.get(), mcLoc("block/stone"));
        displayCase(DisplaysBlocks.IRON_DISPLAY_CASE.get(), mcLoc("block/iron_block"));
        displayCase(DisplaysBlocks.GOLD_DISPLAY_CASE.get(), mcLoc("block/gold_block"));
        displayCase(DisplaysBlocks.DIAMOND_DISPLAY_CASE.get(), mcLoc("block/diamond_block"));

        copperDisplayCases();
        museumDisplayCase(DisplaysBlocks.MUSEUM_DISPLAY_CASE.get());
    }

    /**
     * A display case: the glass shell, and inside it a riser of one step per row, each one a row of
     * the case deep and taller than the one in front of it. A row of items stands on each step, which
     * is both what stops them floating and what the block's hit test measures its slot boxes from -
     * {@code DisplayCaseBlock.shelfY} holds the same heights.
     * <p>
     * The riser is inset a pixel all round so none of its faces land on the shell's, which would
     * leave the two fighting over the same plane.
     */
    private ModelFile caseModel(String name, int size, ResourceLocation frame, ResourceLocation shelf, String renderType) {
        BlockModelBuilder model = this.models().withExistingParent(name, mcLoc("block/block"))
                .texture("particle", frame).texture("all", frame).texture("shelf", shelf).renderType(renderType)
                .element().from(0, 0, 0).to(16, 16, 16).allFaces((dir, face) -> face.texture("#all").cullface(dir)).end();

        for (int row = 0; row < size; row++) {
            float front = 1.0F + 14.0F * row / size;
            float back = 1.0F + 14.0F * (row + 1) / size;
            float top = (float) (DisplayCaseBlock.shelfY(size, row) * 16.0D);
            // Its underside is never seen through the floor it stands on.
            model.element().from(1, 0, front).to(15, top, back)
                    .allFacesExcept((dir, face) -> face.texture("#shelf"), Set.of(Direction.DOWN)).end();
        }

        return model;
    }

    /**
     * The three models one case needs, keyed by size. The unsuffixed name is the case as it is
     * placed, showing a single item, which is also what its item form draws.
     */
    private Map<Integer, ModelFile> caseModels(String name, ResourceLocation frame, ResourceLocation shelf, String renderType) {
        Map<Integer, ModelFile> models = new HashMap<>();
        for (int size = 1; size <= DisplayCaseBlock.MAX_SIZE; size++) {
            models.put(size, caseModel(name + (size == 1 ? "" : "_" + size + "x" + size), size, frame, shelf, renderType));
        }
        return models;
    }

    /**
     * The dispatch every case shares: a riser per size, turned to the case's facing. The riser is
     * drawn facing north, so leaving off the rotation leaves every case but a north facing one with
     * its steps across the grain of the items standing on them.
     */
    private void displayCaseStates(Block b, Map<Integer, ModelFile> models) {
        this.getVariantBuilder(b).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models.get(state.getValue(DisplayCaseBlock.SIZE)))
                .rotationY(yRot(state.getValue(DisplayCaseBlock.FACING)))
                .build());
    }

    private void displayCase(Block b, ResourceLocation shelf) {
        Map<Integer, ModelFile> models = caseModels(name(b), modLoc("block/" + name(b)), shelf, TRANSLUCENT);
        displayCaseStates(b, models);
        this.simpleBlockItem(b, models.get(1));
    }

    /**
     * The four oxidation stages, each drawn by one model that its waxed twin points at too - waxed
     * copper is the same block to look at, and vanilla shares its model the same way. Each stage's
     * riser is copper of that same stage.
     */
    private void copperDisplayCases() {
        Map<WeatherState, ResourceLocation> shelves = new EnumMap<>(WeatherState.class);
        shelves.put(WeatherState.UNAFFECTED, mcLoc("block/copper_block"));
        shelves.put(WeatherState.EXPOSED, mcLoc("block/exposed_copper"));
        shelves.put(WeatherState.WEATHERED, mcLoc("block/weathered_copper"));
        shelves.put(WeatherState.OXIDIZED, mcLoc("block/oxidized_copper"));

        CopperFamily<IRegistryObject<DisplayCaseBlock>> cases = DisplaysBlocks.COPPER_DISPLAY_CASES;
        for (WeatherState state : WeatherState.values()) {
            Block unwaxed = cases.weathering().pick(state).get();
            Map<Integer, ModelFile> sized = caseModels(name(unwaxed), modLoc("block/" + name(unwaxed)), shelves.get(state), TRANSLUCENT);
            for (Block b : new Block[]{unwaxed, cases.waxed().pick(state).get()}) {
                displayCaseStates(b, sized);
                this.simpleBlockItem(b, sized.get(1));
            }
        }
    }

    private void museumDisplayCase(Block b) {
        ResourceLocation base = modLoc("block/museum_display_case_base");
        ResourceLocation glass = modLoc("block/museum_display_case");

        // A carpeted wooden block with its placard hung off the north face; the blockstate turns it
        // to the case's facing. The placard has holes in it, so the plinth is drawn cut out.
        ModelFile plinth = this.models().withExistingParent("museum_display_case_plinth", mcLoc("block/block"))
                .texture("particle", base).texture("side", base)
                .texture("top", modLoc("block/museum_display_case_base_top"))
                .texture("placard", modLoc("block/museum_display_case_placard"))
                .renderType(CUTOUT)
                .element().from(0, 0, 0).to(16, 16, 16).allFaces((dir, face) -> face.texture(dir == Direction.UP ? "#top" : "#side").cullface(dir)).end()
                .element().from(1, 4, -0.01F).to(15, 12, -0.01F).shade(false)
                .face(Direction.NORTH).texture("#placard").uvs(1, 4, 15, 12).end().end();
        // The museum riser is the plinth's own wood, so the case reads as one piece of furniture.
        Map<Integer, ModelFile> glassCases = caseModels("museum_display_case_glass", glass, base, CUTOUT);

        // Only the glass half has a riser, but both halves carry the size, so the plinth answers
        // every size with the one model it has.
        this.getVariantBuilder(b).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(MuseumDisplayCaseBlock.HALF) == DoubleBlockHalf.LOWER ? plinth : glassCases.get(state.getValue(DisplayCaseBlock.SIZE)))
                .rotationY(yRot(state.getValue(DisplayCaseBlock.FACING)))
                .build());

        // The 1.4.6 icon, which shows both halves at once - neither block model does.
        this.itemModels().withExistingParent(name(b), mcLoc("item/generated")).texture("layer0", modLoc("item/" + name(b)));
    }

    /** Vanilla's horizontal facing rotation: modelled facing north, turned clockwise from there. */
    private static int yRot(Direction facing) {
        return switch (facing) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
    }

    private static String name(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).getPath();
    }
}
