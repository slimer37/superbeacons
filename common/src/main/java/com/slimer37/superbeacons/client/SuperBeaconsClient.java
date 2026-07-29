package com.slimer37.superbeacons.client;

import com.slimer37.superbeacons.block.ModBlockEntities;
import com.slimer37.superbeacons.block.ModBlocks;
import com.slimer37.superbeacons.block.beacons.entity.SuperBeaconRenderer;
import com.slimer37.superbeacons.menu.ModMenuScreens;
import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.minecraft.client.renderer.RenderType;

public class SuperBeaconsClient {

    public static void initialize(BalmClientRegistrars registrars) {
        ModKeyMappings.initialize();

        registrars.blockRenderTypes(r ->
                r.setRenderLayer(ModBlocks.KILO_BEACON, RenderType.cutout())
        );

        registrars.blockEntityRenderers(r ->
                r.register(ModBlockEntities.SUPER_BEACON, context -> new SuperBeaconRenderer())
        );

        registrars.menuScreens(ModMenuScreens::initialize);
    }

}
