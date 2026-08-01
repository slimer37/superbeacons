package com.slimer37.superbeacons.block;

import com.slimer37.superbeacons.block.beacons.SuperBeaconBlock;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {

    public static DeferredBlock KILO_BEACON;
    public static DeferredBlock NETHER_STAR_BLOCK;

    public static void initialize(BalmBlockRegistrar blocks) {
        KILO_BEACON = blocks.register("kilo_beacon",
                        SuperBeaconBlock::new,
                        it -> it
                                .strength(3.0f)
                                .mapColor(MapColor.DIAMOND)
                                .lightLevel(s -> s.getValue(SuperBeaconBlock.HAS_CORE) ? 15 : 0)
                                .noOcclusion()
                                .isRedstoneConductor(ModBlocks::never))
                .withDefaultItem()
                .asDeferredBlock();

        NETHER_STAR_BLOCK = blocks.register("nether_star_block",
                        Block::new,
                        it -> it
                                .strength(2f, 1200f)
                                .mapColor(MapColor.LAPIS)
                                .lightLevel(s -> 15)
                                .sound(SoundType.AMETHYST)
                )
                .withDefaultItem()
                .asDeferredBlock();
    }

    private static boolean never(BlockState s, BlockGetter g, BlockPos p) {
        return false;
    }
}
