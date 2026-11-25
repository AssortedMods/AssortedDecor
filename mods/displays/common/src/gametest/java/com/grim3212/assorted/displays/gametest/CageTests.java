package com.grim3212.assorted.displays.gametest;

import com.grim3212.assorted.displays.common.blocks.DisplaysBlocks;
import com.grim3212.assorted.displays.common.blocks.blockentity.CageBlockEntity;
import com.grim3212.assorted.lib.core.inventory.IMenuDataProvider;
import com.grim3212.assorted.lib.core.inventory.MenuData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.GameType;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static com.grim3212.assorted.displays.gametest.DisplaysTestSupport.MAIN;

/**
 * The cage: the mob it builds from what is caged, and its menu.
 */
final class CageTests {

    private CageTests() {
    }

    static void register(BiConsumer<String, Consumer<GameTestHelper>> out) {
        out.accept("cage_holds_mob_and_drops_it", CageTests::cageHoldsMobAndDropsIt);
        out.accept("cage_menu_rebuilds_on_the_client", CageTests::cageMenuRebuildsOnTheClient);
        out.accept("cage_shows_a_mob_from_a_tagged_component", CageTests::cageShowsAMobFromATaggedComponent);
    }

    /**
     * A cage builds its display mob from the caged stack, reports it to a comparator, and gives the
     * stack back when broken. The drop moved to {@code CageBlockEntity#preRemoveSideEffects} during
     * the port because the block entity is gone by the time the block's removal hook runs.
     */
    private static void cageHoldsMobAndDropsIt(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(MAIN);

        helper.setBlock(MAIN, DisplaysBlocks.CAGE.get());
        CageBlockEntity cage = helper.<CageBlockEntity>getBlockEntity(MAIN);

        ItemStack egg = new ItemStack(Items.PIG_SPAWN_EGG);
        helper.assertTrue(CageBlockEntity.isValidCage(egg) != null, "cage rejected a spawn egg");
        cage.getItemStackStorageHandler().setStackInSlot(0, egg);

        Entity caged = cage.getCachedEntity();
        helper.assertTrue(caged != null && caged.getType() == EntityType.PIG, "cage did not build a pig out of the spawn egg");
        // The display mob is never added to a level. Rendering any living entity reads its id, and on
        // 1.21.1 an entity is given one from a counter as it is built, so it has one without joining a
        // level (see CageBlockEntity#storeEntity).
        helper.assertTrue(caged.getId() > 0, "the caged mob was built without an entity id");
        helper.assertTrue(level.getBlockState(pos).getAnalogOutputSignal(level, pos) > 0,
                "a stocked cage gave a comparator nothing to read");

        helper.destroyBlock(MAIN);
        helper.succeedWhen(() -> helper.assertItemEntityPresent(Items.PIG_SPAWN_EGG, MAIN, 3.0D));
    }

    /**
     * Any item whose mob sits in a component tagged #cage_entity_data goes in a cage, the way a filled pokeball does. The
     * test data tags vanilla's entity data, so a plain stick carrying a pig stands in for an item from another mod.
     */
    private static void cageShowsAMobFromATaggedComponent(GameTestHelper helper) {
        helper.setBlock(MAIN, DisplaysBlocks.CAGE.get());
        CageBlockEntity cage = helper.<CageBlockEntity>getBlockEntity(MAIN);

        ItemStack stick = new ItemStack(Items.STICK);
        helper.assertTrue(CageBlockEntity.isValidCage(stick) == null, "cage took a stick with no mob in it");
        // Saved facing east, the way a mob caught mid-turn is.
        CompoundTag pig = new CompoundTag();
        ListTag rotation = new ListTag();
        rotation.add(FloatTag.valueOf(90.0F));
        rotation.add(FloatTag.valueOf(0.0F));
        pig.put("Rotation", rotation);
        pig.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.PIG).toString());
        stick.set(DataComponents.ENTITY_DATA, CustomData.of(pig));
        helper.assertTrue(CageBlockEntity.isValidCage(stick) != null, "cage rejected an item holding a mob in a tagged component");

        cage.getItemStackStorageHandler().setStackInSlot(0, stick);
        Entity caged = cage.getCachedEntity();
        helper.assertTrue(caged != null && caged.getType() == EntityType.PIG, "cage did not build a pig out of the tagged component");
        // A body a frame behind its own turn is drawn swinging between the two angles.
        LivingEntity living = (LivingEntity) caged;
        helper.assertValueEqual(living.yBodyRotO, living.yBodyRot, "the caged mob's body angle a frame ago");
        helper.assertValueEqual(living.yHeadRotO, living.yHeadRot, "the caged mob's head angle a frame ago");
        helper.assertValueEqual(living.yBodyRot, 0.0F, "the caged mob's body angle, which faces forward like a spawn egg's,");
        helper.succeed();
    }

    /**
     * The cage's client menu needs nothing from the server, so it opens as a vanilla menu: the
     * client builds it from the menu type alone, and it matches what the server opened.
     */
    private static void cageMenuRebuildsOnTheClient(GameTestHelper helper) {
        helper.setBlock(MAIN, DisplaysBlocks.CAGE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        MenuProvider provider = helper.getBlockState(MAIN).getMenuProvider(helper.getLevel(), helper.absolutePos(MAIN));
        if (provider == null) {
            helper.fail("the cage has no menu provider");
            return;
        }
        helper.assertFalse(provider instanceof IMenuDataProvider<?>, "the cage provides menu data it does not need");

        AbstractContainerMenu server = provider.createMenu(1, player.getInventory(), player);
        helper.assertFalse(MenuData.hasData(server.getType()), "the cage opens a menu type that expects data");

        AbstractContainerMenu client = server.getType().create(1, player.getInventory());
        helper.assertTrue(client.getClass() == server.getClass(), "the cage built a " + client.getClass().getSimpleName() + " on the client");
        helper.assertValueEqual(client.slots.size(), server.slots.size(), "cage client menu slots");

        helper.succeed();
    }
}
