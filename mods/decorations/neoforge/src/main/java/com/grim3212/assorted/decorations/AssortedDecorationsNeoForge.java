package com.grim3212.assorted.decorations;

import com.grim3212.assorted.decorations.client.data.DecorationsLanguageProvider;
import com.grim3212.assorted.decorations.client.data.DecorationsManualProvider;
import com.grim3212.assorted.decorations.client.data.DecorationsBlockstateProvider;
import com.grim3212.assorted.decorations.client.data.DecorationsItemModelProvider;
import com.grim3212.assorted.decorations.data.DecorationsBlockLoot;
import com.grim3212.assorted.decorations.data.DecorationsBlockTagProvider;
import com.grim3212.assorted.decorations.data.DecorationsRecipes;
import com.grim3212.assorted.lib.data.ForgeBlockTagProvider;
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
public class AssortedDecorationsNeoForge {

    /**
     * {@code FMLJavaModLoadingContext} is gone; the mod event bus and the mod container are injected
     * into the {@code @Mod} constructor instead.
     */
    public AssortedDecorationsNeoForge(IEventBus modBus, ModContainer modContainer) {
        modBus.addListener(this::gatherData);

        DecorationsCommonMod.init();
    }

    /** One event for both halves; the data run's --server and --client flags pick which providers run. */
    private void gatherData(final GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();

        ForgeRegistryEntries.of(Constants.MOD_ID).recipes(DecorationsRecipes::new).blockLoot(DecorationsBlockLoot::new).addTo(event);
        generator.addProvider(event.includeServer(), new ForgeBlockTagProvider(packOutput, lookupProvider, Constants.MOD_ID, fileHelper, new DecorationsBlockTagProvider(packOutput, lookupProvider)));

        generator.addProvider(event.includeClient(), new DecorationsBlockstateProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new DecorationsItemModelProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new DecorationsLanguageProvider(packOutput));
        generator.addProvider(event.includeClient(), new DecorationsManualProvider(packOutput));
    }
}
