package com.grim3212.assorted.roads.client.data;

import com.grim3212.assorted.roads.Constants;
import com.grim3212.assorted.roads.common.blocks.RoadsBlocks;
import com.grim3212.assorted.roads.common.blocks.RoadwayLightBlock;
import com.grim3212.assorted.roads.common.blocks.RoadwayManholeBlock;
import com.grim3212.assorted.roads.common.blocks.RoadwayWhiteBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Block states, block models and the block items' models. {@link RoadsItemModelProvider} owns every
 * other item, so the two never write the same file.
 */
public class RoadsBlockstateProvider extends BlockStateProvider {

    public RoadsBlockstateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MOD_ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Roads block states";
    }

    @Override
    protected void registerStatesAndModels() {
        this.simpleBlockWithItem(RoadsBlocks.SIDEWALK.get(), this.cubeAll(RoadsBlocks.SIDEWALK.get()));
        this.simpleBlockWithItem(RoadsBlocks.STONE_PATH.get(), this.cubeAll(RoadsBlocks.STONE_PATH.get()));

        roadway(RoadsBlocks.ROADWAY.get());
        RoadsBlocks.ROADWAY_COLORS.forEach((color, roadway) -> {
            if (color != DyeColor.WHITE) {
                roadway(roadway.get());
            }
        });
        roadwayWhite();
        roadwayLight();
        roadwayManhole();
    }

    /** A plain roadway: one cube model, plus the blockstate and item model pointing at it. */
    private void roadway(Block b) {
        String name = name(b);
        this.simpleBlockWithItem(b, roadwayModel(name, "block/roadways/" + name));
    }

    private ModelFile roadwayModel(String name, String top) {
        return this.models().cubeBottomTop(name, modLoc("block/roadways/roadway_side"), modLoc("block/roadways/roadway_bottom"), modLoc(top));
    }

    private void roadwayWhite() {
        Block b = RoadsBlocks.ROADWAY_COLORS.get(DyeColor.WHITE).get();
        List<ModelFile> models = new ArrayList<>();
        for (int type = 0; type <= 11; type++) {
            models.add(roadwayModel("roadway_white_" + type, "block/roadways/roadway_white_" + type));
        }

        this.getVariantBuilder(b).forAllStates(state -> ConfiguredModel.builder().modelFile(models.get(state.getValue(RoadwayWhiteBlock.TYPE))).build());
        this.simpleBlockItem(b, models.get(11));
    }

    private void roadwayLight() {
        Block b = RoadsBlocks.ROADWAY_LIGHT.get();
        ModelFile on = roadwayModel("roadway_light_on", "block/roadways/roadway_light_on");
        ModelFile off = roadwayModel("roadway_light_off", "block/roadways/roadway_light_off");

        this.getVariantBuilder(b).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(RoadwayLightBlock.ACTIVE) ? on : off).build());
        this.simpleBlockItem(b, on);
    }

    private void roadwayManhole() {
        Block b = RoadsBlocks.ROADWAY_MANHOLE.get();
        ModelFile open = manholeModel("roadway_manhole_open", "block/roadways/roadway_manhole_bottom", "block/roadways/roadway_manhole_open");
        ModelFile closed = manholeModel("roadway_manhole_closed", "block/roadways/roadway_manhole_closed", "block/roadways/roadway_manhole_closed");

        this.getVariantBuilder(b).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(RoadwayManholeBlock.OPEN) ? open : closed).build());
        this.simpleBlockItem(b, closed);
    }

    private ModelFile manholeModel(String name, String bottom, String top) {
        return this.models().cubeBottomTop(name, modLoc("block/roadways/roadway_side"), modLoc(bottom), modLoc(top));
    }

    private static String name(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).getPath();
    }
}
