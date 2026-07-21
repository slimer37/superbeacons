package com.slimer37.superbeacons.fabric.client;

import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ClientModInitializer;
import com.slimer37.superbeacons.SuperBeacons;
import com.slimer37.superbeacons.client.SuperBeaconsClient;

public class FabricSuperBeaconsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(SuperBeacons.MOD_ID, EmptyLoadContext.INSTANCE, SuperBeaconsClient::initialize);
    }
}
