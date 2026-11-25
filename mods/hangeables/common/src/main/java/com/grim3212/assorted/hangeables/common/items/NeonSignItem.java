package com.grim3212.assorted.hangeables.common.items;

import com.grim3212.assorted.hangeables.common.blocks.HangeablesBlocks;
import com.grim3212.assorted.hangeables.common.blocks.blockentity.NeonSignBlockEntity;
import com.grim3212.assorted.hangeables.common.network.NeonOpenPacket;
import com.grim3212.assorted.lib.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class NeonSignItem extends StandingAndWallBlockItem {

    public NeonSignItem(Item.Properties props) {
        super(HangeablesBlocks.NEON_SIGN.get(), HangeablesBlocks.NEON_SIGN_WALL.get(), props, Direction.DOWN);
    }

    /**
     * Vanilla's sign item: data on the stack is applied only for an operator (the neon sign block entity is op-only),
     * and a sign that took no data opens its editor.
     */
    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack, BlockState state) {
        boolean applied = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        if (!level.isClientSide() && !applied && player != null && level.getBlockEntity(pos) instanceof NeonSignBlockEntity sign) {
            sign.setOwner(player);
            Services.NETWORK.sendTo(player, new NeonOpenPacket(pos));
        }
        return applied;
    }
}
