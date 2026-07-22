package com.slimer37.superbeacons.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import static com.slimer37.superbeacons.SuperBeacons.id;

public class ModBlockTags {
    public static final TagKey<Block> SUPER_BEACONS = TagKey.create(Registries.BLOCK, id("super_beacons"));
}
