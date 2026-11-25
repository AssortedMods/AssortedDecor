package com.grim3212.assorted.gates;

import com.grim3212.assorted.gates.client.GatesClient;
import net.fabricmc.api.ClientModInitializer;

public class AssortedGatesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        GatesClient.init();
    }
}
