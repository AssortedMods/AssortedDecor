package com.grim3212.assorted.buildingblocks;

import com.grim3212.assorted.buildingblocks.client.data.BuildingBlocksLanguageProvider;
import com.grim3212.assorted.buildingblocks.client.data.BuildingBlocksManualProvider;
import com.grim3212.assorted.buildingblocks.client.data.BuildingBlocksBlockstateProvider;
import com.grim3212.assorted.buildingblocks.client.data.BuildingBlocksItemModelProvider;
import com.grim3212.assorted.buildingblocks.data.BuildingBlocksBlockLoot;
import com.grim3212.assorted.buildingblocks.data.BuildingBlocksBlockTagProvider;
import com.grim3212.assorted.buildingblocks.data.BuildingBlocksItemTagProvider;
import com.grim3212.assorted.buildingblocks.data.BuildingBlocksRecipes;
import com.grim3212.assorted.lib.data.ForgeBlockTagProvider;
import com.grim3212.assorted.lib.data.ForgeItemTagProvider;
import com.grim3212.assorted.lib.data.ForgeRegistryEntries;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@Mod(Constants.MOD_ID)
public class AssortedBuildingBlocksNeoForge {

    /**
     * {@code FMLJavaModLoadingContext} is gone; the mod event bus and the mod container are injected
     * into the {@code @Mod} constructor instead.
     */
    public AssortedBuildingBlocksNeoForge(IEventBus modBus, ModContainer modContainer) {
        modBus.addListener(this::gatherData);

        BuildingBlocksCommonMod.init();
    }

    /** One event for both halves; each provider is added for the half its output belongs to. */
    private void gatherData(final GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();

        ForgeRegistryEntries.of(Constants.MOD_ID).recipes(BuildingBlocksRecipes::new).blockLoot(BuildingBlocksBlockLoot::new).addTo(event);
        ForgeBlockTagProvider blockTagProvider = generator.addProvider(event.includeServer(), new ForgeBlockTagProvider(packOutput, lookupProvider, Constants.MOD_ID, fileHelper, new BuildingBlocksBlockTagProvider(packOutput, lookupProvider)));
        generator.addProvider(event.includeServer(), new ForgeItemTagProvider(packOutput, lookupProvider, blockTagProvider.contentsGetter(), Constants.MOD_ID, fileHelper, new BuildingBlocksItemTagProvider(packOutput, lookupProvider, blockTagProvider.contentsGetter())));

        generator.addProvider(event.includeClient(), new BuildingBlocksBlockstateProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new BuildingBlocksItemModelProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new BuildingBlocksLanguageProvider(packOutput));
        generator.addProvider(event.includeClient(), new BuildingBlocksManualProvider(packOutput));
    }
}
