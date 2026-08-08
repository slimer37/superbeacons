package com.slimer37.superbeacons.effects;

import net.blay09.mods.balm.core.BalmRegistrar;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import static com.slimer37.superbeacons.SuperBeacons.id;

public class ModEffects {
    public static Holder<MobEffect> SURVIVAL_FLIGHT;
    public static Holder<MobEffect> REACH;
    public static Holder<MobEffect> MAX_HEALTH;

    public static void initialize(BalmRegistrar.Scoped<MobEffect> effects) {
        SURVIVAL_FLIGHT = effects.register("survival_flight", id ->
                new SurvivalFlightEffect(MobEffectCategory.BENEFICIAL, 0x00FF00)
                        .addAttributeModifier(Attributes.FLYING_SPEED, id("survival_flight"), 1, AttributeModifier.Operation.ADD_VALUE));

        REACH = effects.register("reach", id ->
                new ReachEffect(MobEffectCategory.BENEFICIAL, 0x3E6AA3)
                        .addAttributeModifier(Attributes.BLOCK_INTERACTION_RANGE, id("reach"), 3, AttributeModifier.Operation.ADD_VALUE));

        MAX_HEALTH = effects.register("max_health", id ->
                new MaxHealthEffect(MobEffectCategory.BENEFICIAL, 0xE83A7A));
    }
}
