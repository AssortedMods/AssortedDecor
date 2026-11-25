package com.grim3212.assorted.buildingblocks.client.color;

import com.grim3212.assorted.buildingblocks.common.blocks.ColorChangingBlock;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;

/**
 * Tints a siding item with the map colour of the dye in its {@link DataComponents#BLOCK_STATE}, as
 * {@code ColorChangingItem} reads it for the name. Every face of the siding models carries tint index 0.
 */
public final class SidingItemColor implements ItemColor {

    @Override
    public int getColor(ItemStack itemStack, int tintIndex) {
        DyeColor color = itemStack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY)
                .get(ColorChangingBlock.COLOR);
        if (color == null) {
            return -1;
        }

        // The item renderer reads the alpha channel, so the map colour's RGB has to be made opaque.
        return FastColor.ARGB32.opaque(color.getMapColor().col);
    }
}
