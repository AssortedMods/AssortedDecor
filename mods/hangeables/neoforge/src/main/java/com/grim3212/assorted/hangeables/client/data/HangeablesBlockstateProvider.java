package com.grim3212.assorted.hangeables.client.data;

import com.grim3212.assorted.hangeables.Constants;
import com.grim3212.assorted.hangeables.common.blocks.CalendarBlock;
import com.grim3212.assorted.hangeables.common.blocks.HangeablesBlocks;
import com.grim3212.assorted.hangeables.common.blocks.WallClockBlock;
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

import java.util.ArrayList;
import java.util.List;

/**
 * Block states, block models and the block items' models. {@link HangeablesItemModelProvider} models
 * the other items, so the two never write the same file.
 */
public class HangeablesBlockstateProvider extends BlockStateProvider {

    private static final ResourceLocation MC_BLOCK = ResourceLocation.withDefaultNamespace("block/block");
    private static final ResourceLocation GENERATED = ResourceLocation.withDefaultNamespace("item/generated");

    public HangeablesBlockstateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Constants.MOD_ID, exFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Hangeables block states";
    }

    @Override
    protected void registerStatesAndModels() {
        this.neonSigns();
        this.calendar();
        this.wallClock();
    }

    /**
     * Both neon signs draw only a particle; {@code NeonSignBlockEntityRenderer} draws the board. The
     * item, {@code HangeablesItems.NEON_SIGN}, is a block item, so its flat sprite is written here and
     * not by {@link HangeablesItemModelProvider}.
     */
    private void neonSigns() {
        ModelFile model = this.models().getBuilder(name(HangeablesBlocks.NEON_SIGN.get()))
                .texture("particle", ResourceLocation.withDefaultNamespace("block/obsidian"));

        this.simpleBlock(HangeablesBlocks.NEON_SIGN.get(), model);
        this.simpleBlock(HangeablesBlocks.NEON_SIGN_WALL.get(), model);

        this.flatItem("neon_sign");
    }

    private void calendar() {
        Block b = HangeablesBlocks.CALENDAR.get();
        ResourceLocation calendar = this.modLoc("block/calendar");
        BlockModelBuilder model = this.models().withExistingParent("calendar", MC_BLOCK)
                .texture("particle", calendar).texture("all", calendar);
        model.element().from(4, 2, 0).to(12, 15, 1).allFaces((dir, face) -> {
            switch (dir) {
                case EAST -> face.texture("#all").uvs(14, 1, 16, 15);
                case NORTH -> face.texture("#all").uvs(0, 0, 4, 16).cullface(Direction.NORTH);
                case SOUTH -> face.texture("#all").uvs(2.5F, 0F, 13.5F, 16F);
                case WEST -> face.texture("#all").uvs(0, 1, 2, 15);
                case DOWN -> face.texture("#all").uvs(12, 2, 4, 0);
                case UP -> face.texture("#all").uvs(4, 0, 12, 2);
            }
        });

        // South 0, west 90, north 180, east 270: the facing's own y rotation.
        this.getVariantBuilder(b).forAllStates(state -> ConfiguredModel.builder().modelFile(model)
                .rotationY((int) state.getValue(CalendarBlock.FACING).toYRot()).build());

        this.flatItem(name(b));
    }

    private void wallClock() {
        Block b = HangeablesBlocks.WALL_CLOCK.get();
        ResourceLocation planks = ResourceLocation.withDefaultNamespace("block/oak_planks");
        // {@code front} is deliberately left unset: the base model never fills it in, the sixty four dial models do.
        BlockModelBuilder body = this.models().withExistingParent("wall_clock", MC_BLOCK)
                .texture("particle", planks).texture("back", planks).texture("side", planks);
        body.element().from(0, 0, 0).to(2, 16, 16).allFaces((dir, face) -> {
            switch (dir) {
                case EAST -> face.texture("#front").uvs(0, 0, 16, 16);
                case NORTH -> face.texture("#side").uvs(14, 0, 16, 16).cullface(Direction.NORTH);
                case SOUTH -> face.texture("#side").uvs(0, 0, 2, 16).cullface(Direction.SOUTH);
                case WEST -> face.texture("#back").uvs(0, 0, 16, 16).cullface(Direction.WEST);
                case DOWN -> face.texture("#side").uvs(16, 16, 14, 0).cullface(Direction.DOWN);
                case UP -> face.texture("#side").uvs(0, 0, 2, 16).cullface(Direction.UP);
            }
        });

        List<ModelFile> dials = new ArrayList<>();
        for (int i = 0; i < 64; i++) {
            String dial = "wall_clock/wall_clock_" + (i + 1);
            dials.add(this.models().getBuilder("block/" + dial).parent(body).texture("front", this.modLoc("block/" + dial)));
        }

        // East 0, south 90, west 180, north 270: a quarter turn on from the facing's own y rotation.
        this.getVariantBuilder(b).forAllStates(state -> ConfiguredModel.builder().modelFile(dials.get(state.getValue(WallClockBlock.TIME)))
                .rotationY(((int) state.getValue(WallClockBlock.FACING).toYRot() + 90) % 360).build());

        this.flatItem(name(b));
    }

    private void flatItem(String name) {
        this.itemModels().withExistingParent(name, GENERATED).texture("layer0", this.modLoc("item/" + name));
    }

    private static String name(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).getPath();
    }
}
