package com.grim3212.assorted.buildingblocks.client.data;

import com.grim3212.assorted.buildingblocks.Constants;
import com.grim3212.assorted.buildingblocks.client.color.SidingItemColor;
import com.grim3212.assorted.buildingblocks.common.blocks.BuildingBlocksBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Block states, block models and the block items' models. {@link BuildingBlocksItemModelProvider} models
 * the other items, so the two never write the same file.
 */
public class BuildingBlocksBlockstateProvider extends BlockStateProvider {

    private static final ResourceLocation MC_BLOCK = ResourceLocation.withDefaultNamespace("block/block");
    private static final ResourceLocation GENERATED = ResourceLocation.withDefaultNamespace("item/generated");

    public BuildingBlocksBlockstateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Constants.MOD_ID, exFileHelper);
    }

    @Override
    public String getName() {
        return "Assorted Building Blocks block states";
    }

    @Override
    protected void registerStatesAndModels() {
        Block decorativeStone = BuildingBlocksBlocks.DECORATIVE_STONE.get();
        this.simpleBlockWithItem(decorativeStone, this.cubeAll(decorativeStone));

        this.siding(BuildingBlocksBlocks.SIDING_HORIZONTAL.get());
        this.siding(BuildingBlocksBlocks.SIDING_VERTICAL.get());

        this.door(BuildingBlocksBlocks.QUARTZ_DOOR.get());
        this.door(BuildingBlocksBlocks.CHAIN_LINK_DOOR.get());
        this.door(BuildingBlocksBlocks.GLASS_DOOR.get());
        this.door(BuildingBlocksBlocks.STEEL_DOOR.get());

        this.chainLinkFence();

        new BuildingBlockModels(this).run();
    }

    /**
     * A siding block, tinted by the dye recorded in its block state. Every face carries tint index 0,
     * which the block colour and {@link SidingItemColor} answer for.
     */
    private void siding(Block b) {
        String name = name(b);
        ResourceLocation side = this.modLoc("block/" + name);
        ResourceLocation topBottom = this.modLoc("block/siding_top_bottom");

        BlockModelBuilder model = this.models().withExistingParent(name, MC_BLOCK)
                .texture("particle", side).texture("side", side).texture("top", topBottom).texture("bottom", topBottom);
        model.element().from(0, 0, 0).to(16, 16, 16).allFaces((dir, face) -> face.texture(switch (dir) {
            case DOWN -> "#bottom";
            case UP -> "#top";
            default -> "#side";
        }).cullface(dir).tintindex(0));

        this.simpleBlockWithItem(b, model);
    }

    /** A door, drawn from {@code block/<door>_bottom} and {@code _top}, with a flat {@code item/<door>} item. */
    private void door(DoorBlock door) {
        String name = name(door);
        this.doorBlock(door, this.modLoc("block/" + name + "_bottom"), this.modLoc("block/" + name + "_top"));
        this.itemModels().withExistingParent(name, GENERATED).texture("layer0", this.modLoc("item/" + name));
    }

    /**
     * The chain link fence is an {@code IronBarsBlock}, which is a glass pane in blockstate terms.
     * Both the pane face and the edge use the door's lower texture, exactly as in 1.20.1.
     */
    private void chainLinkFence() {
        Block b = BuildingBlocksBlocks.CHAIN_LINK_FENCE.get();
        ResourceLocation link = this.modLoc("block/chain_link_door_bottom");
        this.paneBlock(BuildingBlocksBlocks.CHAIN_LINK_FENCE.get(), link, link);
        this.itemModels().withExistingParent(name(b), GENERATED).texture("layer0", link);
    }

    private static String name(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).getPath();
    }
}
