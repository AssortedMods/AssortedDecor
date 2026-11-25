package com.grim3212.assorted.hangeables;

import com.grim3212.assorted.hangeables.client.data.HangeablesLanguageProvider;
import com.grim3212.assorted.hangeables.client.data.HangeablesManualProvider;
import com.grim3212.assorted.hangeables.client.data.HangeablesBlockstateProvider;
import com.grim3212.assorted.hangeables.client.data.HangeablesItemModelProvider;
import com.grim3212.assorted.hangeables.data.HangeablesBlockLoot;
import com.grim3212.assorted.hangeables.data.HangeablesBlockTagProvider;
import com.grim3212.assorted.hangeables.data.HangeablesItemTagProvider;
import com.grim3212.assorted.hangeables.data.HangeablesRecipes;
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
public class AssortedHangeablesNeoForge {

    public AssortedHangeablesNeoForge(IEventBus modBus, ModContainer modContainer) {
        modBus.addListener(this::gatherData);

        HangeablesCommonMod.init();
    }

    /** One event for both halves; each provider is added for the half its output belongs to. */
    private void gatherData(final GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();

        ForgeRegistryEntries.of(Constants.MOD_ID).recipes(HangeablesRecipes::new).blockLoot(HangeablesBlockLoot::new).addTo(event);
        ForgeBlockTagProvider blockTagProvider = generator.addProvider(event.includeServer(), new ForgeBlockTagProvider(packOutput, lookupProvider, Constants.MOD_ID, fileHelper, new HangeablesBlockTagProvider(packOutput, lookupProvider)));
        generator.addProvider(event.includeServer(), new ForgeItemTagProvider(packOutput, lookupProvider, blockTagProvider.contentsGetter(), Constants.MOD_ID, fileHelper, new HangeablesItemTagProvider(packOutput, lookupProvider, blockTagProvider.contentsGetter())));

        generator.addProvider(event.includeClient(), new HangeablesBlockstateProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new HangeablesItemModelProvider(packOutput, fileHelper));
        generator.addProvider(event.includeClient(), new HangeablesLanguageProvider(packOutput));
        generator.addProvider(event.includeClient(), new HangeablesManualProvider(packOutput));
    }
}
