package com.grim3212.assorted.lights;

import com.grim3212.assorted.lights.client.data.LightsLanguageProvider;
import com.grim3212.assorted.lights.client.data.LightsManualProvider;
import com.grim3212.assorted.lights.client.data.LightsBlockstateProvider;
import com.grim3212.assorted.lights.data.LightsBlockLoot;
import com.grim3212.assorted.lights.data.LightsBlockTagProvider;
import com.grim3212.assorted.lights.data.LightsItemTagProvider;
import com.grim3212.assorted.lights.data.LightsRecipes;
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
public class AssortedLightsNeoForge {

    /**
     * {@code FMLJavaModLoadingContext} is gone; the mod event bus and the mod container are injected
     * into the {@code @Mod} constructor instead.
     */
    public AssortedLightsNeoForge(IEventBus modBus, ModContainer modContainer) {
        modBus.addListener(this::gatherData);

        LightsCommonMod.init();
    }

    /** One event for both halves; the data run's --server and --client flags pick which providers run. */
    private void gatherData(final GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();

        ForgeRegistryEntries.of(Constants.MOD_ID).recipes(LightsRecipes::new).blockLoot(LightsBlockLoot::new).addTo(event);
        ForgeBlockTagProvider blockTagProvider = generator.addProvider(event.includeServer(), new ForgeBlockTagProvider(packOutput, lookupProvider, Constants.MOD_ID, fileHelper, new LightsBlockTagProvider(packOutput, lookupProvider)));
        generator.addProvider(event.includeServer(), new ForgeItemTagProvider(packOutput, lookupProvider, blockTagProvider.contentsGetter(), Constants.MOD_ID, fileHelper, new LightsItemTagProvider(packOutput, lookupProvider, blockTagProvider.contentsGetter())));

        generator.addProvider(event.includeClient(), new LightsBlockstateProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new LightsLanguageProvider(packOutput));
        generator.addProvider(event.includeClient(), new LightsManualProvider(packOutput));
    }
}
