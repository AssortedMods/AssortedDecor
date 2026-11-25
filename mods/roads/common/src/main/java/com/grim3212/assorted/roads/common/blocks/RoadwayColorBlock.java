package com.grim3212.assorted.roads.common.blocks;

import com.grim3212.assorted.lib.core.block.ICanColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class RoadwayColorBlock extends Block implements ICanColor {

	private final DyeColor color;

	public RoadwayColorBlock(DyeColor color, Properties props) {
		super(props);
		this.color = color;
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (!player.getAbilities().mayBuild) {
			return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
		} else {
			if (itemStack.is(Items.WATER_BUCKET)) {
				level.setBlock(pos, RoadsBlocks.ROADWAY.get().defaultBlockState(), 3);
				return ItemInteractionResult.sidedSuccess(level.isClientSide());
			}
			return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
		}
	}

	@Override
	public DyeColor currentColor(BlockState state) {
		return this.color;
	}

	@Override
	public BlockState stateForColor(BlockState stat, DyeColor color) {
		return RoadsBlocks.ROADWAY_COLORS.get(color).get().defaultBlockState();
	}
}
