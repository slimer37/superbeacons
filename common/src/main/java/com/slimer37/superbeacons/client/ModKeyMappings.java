package com.slimer37.superbeacons.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.kuma.api.InputBinding;
import net.blay09.mods.kuma.api.Kuma;
import net.blay09.mods.kuma.api.ManagedKeyMapping;
import com.slimer37.superbeacons.SuperBeacons;

import static com.slimer37.superbeacons.SuperBeacons.id;

public class ModKeyMappings {

    public static ManagedKeyMapping yourKey;

    public static void initialize() {
        yourKey = Kuma.createKeyMapping(id("your_key"))
                .withDefault(InputBinding.key(InputConstants.KEY_B))
                .handleScreenInput(event -> {
                    SuperBeacons.logger.info("B was pressed - " + SuperBeacons.MOD_ID);
                    return true;
                })
                .build();
    }
}
