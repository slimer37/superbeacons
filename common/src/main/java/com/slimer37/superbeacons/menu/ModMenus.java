package com.slimer37.superbeacons.menu;

import net.blay09.mods.balm.api.menu.BalmMenuFactory;
import net.blay09.mods.balm.world.inventory.BalmMenuTypeRegistrar;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class ModMenus {
    public static Holder<MenuType<SuperBeaconMenu>> SUPER_BEACON_MENU;

    public static void initialize(BalmMenuTypeRegistrar menuTypes) {
//        SUPER_BEACON_MENU = menuTypes.register("super_beacon_menu", new BalmMenuFactory<SuperBeaconMenu, SuperBeaconMenu.Data>() {
//            @Override
//            public SuperBeaconMenu create(int syncId, Inventory inventory, YourMenu.Data data) {
//                return new SuperBeaconMenu(syncId, inventory, data);
//            }
//
//            @Override
//            public StreamCodec<RegistryFriendlyByteBuf, YourMenu.Data> getStreamCodec() {
//                return SuperBeaconMenu.Data.STREAM_CODEC.cast();
//            }
//        }).asHolder();
    }
}
