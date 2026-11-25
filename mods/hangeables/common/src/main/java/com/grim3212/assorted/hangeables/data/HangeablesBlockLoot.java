package com.grim3212.assorted.hangeables.data;

import com.grim3212.assorted.hangeables.common.blocks.HangeablesBlocks;
import com.grim3212.assorted.hangeables.common.items.HangeablesItems;
import com.grim3212.assorted.lib.data.LibBlockLootProvider;
import net.minecraft.core.HolderLookup;

import java.util.function.Supplier;
import java.util.stream.Collectors;

public class HangeablesBlockLoot extends LibBlockLootProvider {

    public HangeablesBlockLoot(HolderLookup.Provider registries) {
        super(registries, () -> HangeablesBlocks.BLOCKS.getEntries().stream().map(Supplier::get).collect(Collectors.toList()));
    }

    @Override
    public void generate() {
        this.dropSelf(HangeablesBlocks.NEON_SIGN.get());
        // The wall form has no item of its own; it drops the neon sign, as a vanilla wall sign drops its sign.
        this.dropOther(HangeablesBlocks.NEON_SIGN_WALL.get(), HangeablesItems.NEON_SIGN.get());
        this.dropSelf(HangeablesBlocks.CALENDAR.get());
        this.dropSelf(HangeablesBlocks.WALL_CLOCK.get());
    }
}
