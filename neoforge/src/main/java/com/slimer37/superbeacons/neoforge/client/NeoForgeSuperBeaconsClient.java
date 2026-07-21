package com.slimer37.superbeacons.neoforge.client;

import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import com.slimer37.superbeacons.SuperBeacons;
import com.slimer37.superbeacons.client.SuperBeaconsClient;

@Mod(value = SuperBeacons.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeSuperBeaconsClient {

    public NeoForgeSuperBeaconsClient(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);
        BalmClient.initializeMod(SuperBeacons.MOD_ID, context, SuperBeaconsClient::initialize);
    }
}
