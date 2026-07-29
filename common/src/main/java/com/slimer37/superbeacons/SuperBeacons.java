package com.slimer37.superbeacons;

import com.slimer37.superbeacons.block.ModBlockEntities;
import com.slimer37.superbeacons.effects.ModEffects;
import com.slimer37.superbeacons.menu.ModMenuTypes;
import com.slimer37.superbeacons.networking.ModPackets;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.blay09.mods.balm.core.BalmRegistrars;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.slimer37.superbeacons.block.ModBlocks;
import com.slimer37.superbeacons.item.ModItems;

public class SuperBeacons {

    public static final Logger logger = LoggerFactory.getLogger(SuperBeacons.class);

    public static final String MOD_ID = "superbeacons";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static SuperBeaconsConfig config() {
        return Balm.config().getActiveConfig(SuperBeaconsConfig.class);
    }

    public static void initialize(BalmRegistrars registrars) {
        Balm.getConfig().registerConfig(SuperBeaconsConfig.class);

        registrars.blocks(ModBlocks::initialize);
        registrars.items(ModItems::initialize);
        registrars.creativeModeTabs(ModItems::initialize);
        registrars.blockEntityTypes(ModBlockEntities::initialize);
        registrars.registrar(Registries.MOB_EFFECT, ModEffects::initialize);
        registrars.menuTypes(ModMenuTypes::initialize);

        ModPackets.initialize(Balm.networking());
    }

}
