package com.grim3212.assorted.decorations.client.data;

import com.grim3212.assorted.decorations.Constants;
import com.grim3212.assorted.decorations.common.blocks.BoneDecorationBlock;
import com.grim3212.assorted.decorations.common.blocks.ClayDecorationBlock;
import com.grim3212.assorted.decorations.common.blocks.DecorationsBlocks;
import com.grim3212.assorted.decorations.common.blocks.PlanterPotBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Block states, block models and the block items' models. {@link DecorationsItemModelProvider} owns
 * every other item, so the two never write the same file.
 */
public class DecorationsBlockstateProvider extends BlockStateProvider {

    /** The soils a planter pot's surface can be, indexed by {@link PlanterPotBlock#TOP}. */
    private static final String[] PLANTER_POT_SOILS = {"dirt", "sand", "gravel", "clay", "farmland", "netherrack", "soul_sand"};

    public DecorationsBlockstateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Decorations block states";
    }

    @Override
    protected void registerStatesAndModels() {
        decoration(DecorationsBlocks.CLAY_DECORATION.get(), ClayDecorationBlock.DECORATION, "clay_decoration");
        decoration(DecorationsBlocks.BONE_DECORATION.get(), BoneDecorationBlock.DECORATION, "bone_decoration");

        planterPot();
        fountain();
    }

    private void fountain() {
        Block b = DecorationsBlocks.FOUNTAIN.get();
        ModelFile model = this.models().cubeBottomTop(name(b), mcLoc("block/furnace_side"), mcLoc("block/furnace_top"), modLoc("block/fountain_top"));
        this.simpleBlockWithItem(b, model);
    }

    /**
     * A clay or bone decoration: one crossed-quad model per {@code decoration} value, with the item
     * showing the first of them as a flat sprite. The sprites have holes, so they are drawn cut out.
     */
    private void decoration(Block b, Property<Integer> property, String name) {
        List<ModelFile> models = new ArrayList<>();
        for (int decoration : property.getPossibleValues()) {
            models.add(this.models().cross(name + "_" + decoration, modLoc("block/decorations/" + name + "_" + decoration)).renderType("minecraft:cutout"));
        }

        this.getVariantBuilder(b).forAllStates(state -> ConfiguredModel.builder().modelFile(models.get(state.getValue(property))).build());

        this.itemModels().withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/decorations/" + name + "_0"));
    }

    private void planterPot() {
        Block b = DecorationsBlocks.PLANTER_POT.get();
        ResourceLocation pot = modLoc("block/planter_pot");

        // The planter pot with a hole in the bottom. {@code top} is filled in per soil by the seven
        // models that inherit this one.
        BlockModelBuilder potDown = this.models().withExistingParent("planter_pot_down", mcLoc("block/block"))
                .texture("particle", pot).texture("side", pot)
                .element().from(3, 0, 3).to(13, 16, 13).allFaces((dir, face) -> {
                    switch (dir) {
                        case EAST, NORTH, SOUTH, WEST -> face.texture("#side").uvs(3, 0, 13, 16);
                        case DOWN -> face.texture("#side").cullface(Direction.DOWN).uvs(13, 13, 3, 3);
                        case UP -> face.texture("#top").cullface(Direction.UP).uvs(3, 3, 13, 13);
                    }
                }).end();

        List<ModelFile> down = new ArrayList<>();
        List<ModelFile> up = new ArrayList<>();
        for (int top = 0; top < PLANTER_POT_SOILS.length; top++) {
            ResourceLocation soil = mcLoc("block/" + PLANTER_POT_SOILS[top]);
            down.add(this.models().getBuilder("planter_pot_down_" + top).parent(potDown).texture("top", soil));
            up.add(this.models().cubeTop("planter_pot_" + top, pot, soil).texture("particle", pot));
        }

        this.getVariantBuilder(b).forAllStates(state -> {
            int top = state.getValue(PlanterPotBlock.TOP);
            return ConfiguredModel.builder().modelFile(state.getValue(PlanterPotBlock.DOWN) ? down.get(top) : up.get(top)).build();
        });

        this.simpleBlockItem(b, up.get(0));
    }

    private static String name(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).getPath();
    }
}
