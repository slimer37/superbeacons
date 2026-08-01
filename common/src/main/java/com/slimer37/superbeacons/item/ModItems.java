package com.slimer37.superbeacons.item;

import com.slimer37.superbeacons.block.ModBlocks;
import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import com.slimer37.superbeacons.SuperBeacons;

import static com.slimer37.superbeacons.SuperBeacons.id;

public class ModItems {

    public static DeferredItem BEACON_CORE;

    public static void initialize(BalmItemRegistrar items) {
        BEACON_CORE = items.register("beacon_core", p -> new Item(p.stacksTo(1))).asDeferredItem();
    }

    public static void initialize(BalmCreativeModeTabRegistrar creativeModeTabs) {
        creativeModeTabs.register(SuperBeacons.MOD_ID, builder ->
                builder.title(Component.translatable(id("main").toLanguageKey("tab")))
                        .icon(() -> ModBlocks.KILO_BEACON.createStack())
                        .displayItems((displayParameters, output) -> {
                            output.accept(ModBlocks.KILO_BEACON);
                            output.accept(ModBlocks.NETHER_STAR_BLOCK);
                            output.accept(BEACON_CORE);
                        })
        );
    }

}
