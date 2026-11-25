package com.grim3212.assorted.colorizer.gametest;

import com.grim3212.assorted.colorizer.common.items.ColorizerDataComponents;
import com.grim3212.assorted.colorizer.common.items.ColorizerItems;
import com.grim3212.assorted.lib.platform.Services;
import com.grim3212.assorted.lib.util.NBTHelper;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static com.grim3212.assorted.lib.test.TestSupport.*;

/**
 * Item tooltip lines, which come from data components. NeoForge also builds the full tooltip on the
 * server, so there it is checked too. Fabric adds them on the client only, which no server test sees.
 */
final class TooltipTests {

    private TooltipTests() {
    }

    static void register(BiConsumer<String, Consumer<GameTestHelper>> out) {
        out.accept("colorizer_brush_tooltip_names_its_block", TooltipTests::colorizerBrushTooltipNamesItsBlock);
    }

    /** The brush's {@code colorizer_brush_info} line says it is empty, then names what it picked up. */
    private static void colorizerBrushTooltipNamesItsBlock(GameTestHelper helper) {
        ItemStack brush = new ItemStack(ColorizerItems.COLORIZER_BRUSH.get());
        assertLine(helper, brush, "tooltip.colorizer_brush.empty");

        NBTHelper.putTag(brush, "stored_state", NbtUtils.writeBlockState(Blocks.GOLD_BLOCK.defaultBlockState()));
        assertLine(helper, brush, "tooltip.colorizer_brush.stored");
        helper.succeed();
    }

    private static void assertLine(GameTestHelper helper, ItemStack stack, String key) {
        helper.assertValueEqual(tooltipKeys(helper, stack, ColorizerDataComponents.COLORIZER_BRUSH_INFO.get()), List.of(key), "the brush's tooltip");

        // NeoForge adds the component's lines on the server too; Fabric only on the client.
        if (onNeoForge()) {
            List<String> full = fullTooltipKeys(helper, stack);
            helper.assertTrue(full.contains(key), key + " is missing from the brush's tooltip " + full);
        }
    }
}
