package com.slimer37.superbeacons.menu;

import com.slimer37.superbeacons.block.beacons.entity.SuperBeaconBlockEntity;
import net.blay09.mods.balm.api.menu.BalmMenuFactory;
import net.blay09.mods.balm.world.inventory.BalmMenuTypeRegistrar;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class ModMenuTypes {
    public static Holder<MenuType<SuperBeaconMenu>> SUPER_BEACON_MENU;

    public static void initialize(BalmMenuTypeRegistrar menuTypes) {
        SUPER_BEACON_MENU = menuTypes.register("super_beacon_menu", new BalmMenuFactory<SuperBeaconMenu, SuperBeaconMenu.Data>() {
            @Override
            public SuperBeaconMenu create(int syncId, Inventory inventory, SuperBeaconMenu.Data data) {
                final var blockEntity = inventory.player.level().getBlockEntity(data.pos());
                if (blockEntity instanceof SuperBeaconBlockEntity beacon) {
                    return new SuperBeaconMenu(syncId, inventory, beacon);
                }
                return null;
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, SuperBeaconMenu.Data> getStreamCodec() {
                return SuperBeaconMenu.STREAM_CODEC;
            }
        }).asHolder();
    }
}
