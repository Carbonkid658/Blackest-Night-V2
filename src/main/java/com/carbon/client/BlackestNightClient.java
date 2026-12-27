package com.carbon.client;

import net.fabricmc.api.ClientModInitializer;

public class BlackestNightClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SoulsHud.init();
    }
}
