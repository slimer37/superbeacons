package com.slimer37.superbeacons.effects;

import net.blay09.mods.balm.core.BalmRegistrar;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class ModEffects {
    public static Holder<MobEffect> SURVIVAL_FLIGHT;

    public static void initialize(BalmRegistrar.Scoped<MobEffect> effects) {
        SURVIVAL_FLIGHT = effects.register("survival_flight", id -> new SurvivalFlightEffect(MobEffectCategory.BENEFICIAL, 0x00FF00));
    }
}
