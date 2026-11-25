package com.grim3212.assorted.decorations;

import com.grim3212.assorted.decorations.client.DecorationsClient;
import net.fabricmc.api.ClientModInitializer;

public class AssortedDecorationsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DecorationsClient.init();
    }
}
