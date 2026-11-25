package com.grim3212.assorted.colorizer.gametest;

import com.google.gson.JsonParser;
import com.grim3212.assorted.colorizer.Constants;
import com.grim3212.assorted.colorizer.common.blocks.ColorizerBlocks;
import com.grim3212.assorted.colorizer.common.blocks.blockentity.ColorizerBlockEntityTypes;
import com.grim3212.assorted.colorizer.common.items.ColorizerDataComponents;
import com.grim3212.assorted.lib.registry.IRegistryObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** A world saved when this was all one mod, Assorted Decor, still has these colorizers and brushes in it. */
final class AliasTests {

    private AliasTests() {
    }

    static void register(BiConsumer<String, Consumer<GameTestHelper>> out) {
        out.accept("assorteddecor_ids_still_load", AliasTests::assorteddecorIdsStillLoad);
    }

    private static void assorteddecorIdsStillLoad(GameTestHelper helper) {
        // The brush registers through ColorizerBlocks.ITEMS too, so this is every item.
        for (IRegistryObject<Item> item : ColorizerBlocks.ITEMS.getEntries()) {
            ItemStack stack = ItemStack.CODEC.parse(helper.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE),
                    JsonParser.parseString("{\"id\": \"" + old(item.getId()) + "\", \"count\": 1}")).getOrThrow();
            helper.assertTrue(stack.is(item.get()), "a stack saved as " + old(item.getId()) + " reads back as " + stack);
        }

        for (IRegistryObject<Block> block : ColorizerBlocks.BLOCKS.getEntries()) {
            helper.assertValueEqual(BuiltInRegistries.BLOCK.get(old(block.getId())), block.get(), "the block saved as " + old(block.getId()));
        }

        for (IRegistryObject<BlockEntityType<?>> type : ColorizerBlockEntityTypes.BLOCK_ENTITIES.getEntries()) {
            helper.assertValueEqual(BuiltInRegistries.BLOCK_ENTITY_TYPE.get(old(type.getId())), type.get(), "the block entity saved as " + old(type.getId()));
        }

        for (IRegistryObject<DataComponentType<?>> type : ColorizerDataComponents.DATA_COMPONENTS.getEntries()) {
            helper.assertValueEqual(BuiltInRegistries.DATA_COMPONENT_TYPE.get(old(type.getId())), type.get(), "the data component saved as " + old(type.getId()));
        }
        helper.succeed();
    }

    private static ResourceLocation old(ResourceLocation id) {
        return ResourceLocation.fromNamespaceAndPath(Constants.FAMILY_ID, id.getPath());
    }
}
