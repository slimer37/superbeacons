package com.slimer37.superbeacons.block;

import com.slimer37.superbeacons.block.beacons.entity.SuperBeaconBlockEntity;
import net.blay09.mods.balm.world.level.block.entity.BalmBlockEntityTypeRegistrar;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {

    public static Holder<BlockEntityType<SuperBeaconBlockEntity>> SUPER_BEACON;

    public static void initialize(BalmBlockEntityTypeRegistrar blockEntities) {
        SUPER_BEACON = blockEntities.register("super_beacon", SuperBeaconBlockEntity::new, ModBlocks.KILO_BEACON).asHolder();
    }
}
