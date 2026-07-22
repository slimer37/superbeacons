package com.slimer37.superbeacons.block;

import com.slimer37.superbeacons.block.beacons.SuperBeaconBlock;
import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {

    public static DeferredBlock KILO_BEACON;

    public static void initialize(BalmBlockRegistrar blocks) {
        KILO_BEACON = blocks.register("kilo_beacon",
                        SuperBeaconBlock::new,
                        it -> it.strength(1.5f)
                                .mapColor(MapColor.DIAMOND)
                                .lightLevel(s -> 15)
                                .noOcclusion())
                .withDefaultItem()
                .asDeferredBlock();
    }

}
