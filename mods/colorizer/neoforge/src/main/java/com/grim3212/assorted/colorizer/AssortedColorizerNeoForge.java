package com.grim3212.assorted.colorizer;

import com.grim3212.assorted.colorizer.client.data.ColorizerBlockstateProvider;
import com.grim3212.assorted.colorizer.client.data.ColorizerItemModelProvider;
import com.grim3212.assorted.colorizer.client.data.ColorizerLanguageProvider;
import com.grim3212.assorted.colorizer.client.data.ColorizerManualProvider;
import com.grim3212.assorted.colorizer.data.ColorizerBlockLoot;
import com.grim3212.assorted.colorizer.data.ColorizerBlockTagProvider;
import com.grim3212.assorted.colorizer.data.ColorizerItemTagProvider;
import com.grim3212.assorted.colorizer.data.ColorizerRecipes;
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
public class AssortedColorizerNeoForge {

    public AssortedColorizerNeoForge(IEventBus modBus, ModContainer modContainer) {
        modBus.addListener(this::gatherData);

        ColorizerCommonMod.init();
    }

    /** One event for both halves; the data run's --server and --client flags pick which providers run. */
    private void gatherData(final GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();

        ForgeRegistryEntries.of(Constants.MOD_ID).recipes(ColorizerRecipes::new).blockLoot(ColorizerBlockLoot::new).addTo(event);
        ForgeBlockTagProvider blockTagProvider = generator.addProvider(event.includeServer(), new ForgeBlockTagProvider(packOutput, lookupProvider, Constants.MOD_ID, fileHelper, new ColorizerBlockTagProvider(packOutput, lookupProvider)));
        generator.addProvider(event.includeServer(), new ForgeItemTagProvider(packOutput, lookupProvider, blockTagProvider.contentsGetter(), Constants.MOD_ID, fileHelper, new ColorizerItemTagProvider(packOutput, lookupProvider, blockTagProvider.contentsGetter())));

        // The two model providers split the mod between them so they never write the same file.
        generator.addProvider(event.includeClient(), new ColorizerBlockstateProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new ColorizerItemModelProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new ColorizerLanguageProvider(packOutput));
        generator.addProvider(event.includeClient(), new ColorizerManualProvider(packOutput));
    }
}
