package com.slimer37.superbeacons.menu;

import net.blay09.mods.balm.client.gui.screens.inventory.BalmMenuScreenRegistrar;

public class ModMenuScreens {
    public static void initialize(BalmMenuScreenRegistrar menuScreens) {
        menuScreens.register(ModMenuTypes.SUPER_BEACON_MENU, SuperBeaconScreen::new);
    }
}
