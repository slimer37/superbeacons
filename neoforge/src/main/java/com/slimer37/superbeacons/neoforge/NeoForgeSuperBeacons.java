package com.slimer37.superbeacons.neoforge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import com.slimer37.superbeacons.SuperBeacons;

@Mod(SuperBeacons.MOD_ID)
public class NeoForgeSuperBeacons {

    public NeoForgeSuperBeacons(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);
        Balm.initializeMod(SuperBeacons.MOD_ID, context, SuperBeacons::initialize);
    }
}
