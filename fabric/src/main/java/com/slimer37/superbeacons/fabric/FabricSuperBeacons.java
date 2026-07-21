package com.slimer37.superbeacons.fabric;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import com.slimer37.superbeacons.SuperBeacons;

public class FabricSuperBeacons implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(SuperBeacons.MOD_ID, EmptyLoadContext.INSTANCE, SuperBeacons::initialize);
    }
}
