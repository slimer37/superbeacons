package com.slimer37.superbeacons.networking;

import net.blay09.mods.balm.api.network.BalmNetworking;

public class ModPackets {
    public static void initialize(BalmNetworking networking) {
        networking.registerServerboundPacket(ServerboundSetSuperBeaconPacket.TYPE,
                ServerboundSetSuperBeaconPacket.class,
                ServerboundSetSuperBeaconPacket.STREAM_CODEC,
                ServerboundSetSuperBeaconPacket::handle);
    }
}
