package com.grim3212.assorted.roads;

import com.grim3212.assorted.roads.client.data.RoadsLanguageProvider;
import com.grim3212.assorted.roads.client.data.RoadsManualProvider;
import com.grim3212.assorted.roads.client.data.RoadsBlockstateProvider;
import com.grim3212.assorted.roads.client.data.RoadsItemModelProvider;
import com.grim3212.assorted.roads.data.RoadsBlockLoot;
import com.grim3212.assorted.roads.data.RoadsBlockTagProvider;
import com.grim3212.assorted.roads.data.RoadsItemTagProvider;
import com.grim3212.assorted.roads.data.RoadsRecipes;
import com.grim3212.assorted.lib.data.ForgeBlockTagProvider;
import com.grim3212.assorted.lib.data.ForgeItemTagProvider;
import com.grim3212.assorted.lib.data.ForgeRegistryEntries;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.minecraft.data.DataGenerator;

import java.util.concurrent.CompletableFuture;

@Mod(Constants.MOD_ID)
public class AssortedRoadsNeoForge {

    /**
     * {@code FMLJavaModLoadingContext} is gone; the mod event bus and the mod container are injected
     * into the {@code @Mod} constructor instead.
     */
    public AssortedRoadsNeoForge(IEventBus modBus, ModContainer modContainer) {
        modBus.addListener(this::gatherData);

        RoadsCommonMod.init();
    }

    /** One event for both halves; the data run's --server and --client flags pick which providers run. */
    private void gatherData(final GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();

        ForgeRegistryEntries.of(Constants.MOD_ID).recipes(RoadsRecipes::new).blockLoot(RoadsBlockLoot::new).addTo(event);
        ForgeBlockTagProvider blockTagProvider = generator.addProvider(event.includeServer(), new ForgeBlockTagProvider(packOutput, lookupProvider, Constants.MOD_ID, fileHelper, new RoadsBlockTagProvider(packOutput, lookupProvider)));
        generator.addProvider(event.includeServer(), new ForgeItemTagProvider(packOutput, lookupProvider, blockTagProvider.contentsGetter(), Constants.MOD_ID, fileHelper, new RoadsItemTagProvider(packOutput, lookupProvider, blockTagProvider.contentsGetter())));

        generator.addProvider(event.includeClient(), new RoadsBlockstateProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new RoadsItemModelProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new RoadsLanguageProvider(packOutput));
        generator.addProvider(event.includeClient(), new RoadsManualProvider(packOutput));
    }
}
