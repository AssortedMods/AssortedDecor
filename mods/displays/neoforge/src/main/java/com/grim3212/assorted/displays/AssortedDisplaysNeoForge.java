package com.grim3212.assorted.displays;

import com.grim3212.assorted.displays.client.data.DisplaysLanguageProvider;
import com.grim3212.assorted.displays.client.data.DisplaysManualProvider;
import com.grim3212.assorted.displays.client.data.DisplaysBlockstateProvider;
import com.grim3212.assorted.displays.client.data.DisplaysItemModelProvider;
import com.grim3212.assorted.displays.common.blocks.blockentity.DisplaysBlockEntityTypes;
import com.grim3212.assorted.displays.data.DisplaysBlockLoot;
import com.grim3212.assorted.displays.data.DisplaysBlockTagProvider;
import com.grim3212.assorted.displays.data.DisplaysDataMapProvider;
import com.grim3212.assorted.displays.data.DisplaysRecipes;
import com.grim3212.assorted.lib.data.ForgeBlockTagProvider;
import com.grim3212.assorted.lib.data.ForgeRegistryEntries;
import com.grim3212.assorted.lib.inventory.ForgePlatformInventoryStorageHandlerUnsided;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.minecraft.data.DataGenerator;

import java.util.concurrent.CompletableFuture;

@Mod(Constants.MOD_ID)
public class AssortedDisplaysNeoForge {

    /**
     * {@code FMLJavaModLoadingContext} is gone; the mod event bus and the mod container are injected
     * into the {@code @Mod} constructor instead.
     */
    public AssortedDisplaysNeoForge(IEventBus modBus, ModContainer modContainer) {
        modBus.addListener(this::gatherData);
        modBus.addListener(this::registerCapabilities);

        DisplaysCommonMod.init();
    }

    /** One event for both halves; the data run's --server and --client flags pick which providers run. */
    private void gatherData(final GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();

        ForgeRegistryEntries.of(Constants.MOD_ID).recipes(DisplaysRecipes::new).blockLoot(DisplaysBlockLoot::new).addTo(event);
        generator.addProvider(event.includeServer(), new DisplaysDataMapProvider(packOutput, lookupProvider));
        generator.addProvider(event.includeServer(), new ForgeBlockTagProvider(packOutput, lookupProvider, Constants.MOD_ID, fileHelper, new DisplaysBlockTagProvider(packOutput, lookupProvider)));

        generator.addProvider(event.includeClient(), new DisplaysBlockstateProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new DisplaysItemModelProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new DisplaysLanguageProvider(packOutput));
        generator.addProvider(event.includeClient(), new DisplaysManualProvider(packOutput));
    }

    /**
     * Exposes the cage's inventory as {@code Capabilities.ItemHandler.BLOCK} through the library's unsided
     * handler, the NeoForge side of Fabric's {@code ItemStorage.SIDED}.
     */
    private void registerCapabilities(final RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DisplaysBlockEntityTypes.CAGE.get(), (blockEntity, side) -> {
            if (blockEntity.isRemoved()) {
                return null;
            }
            return ((ForgePlatformInventoryStorageHandlerUnsided) blockEntity.getStorageHandler()).getCapability();
        });
    }
}
