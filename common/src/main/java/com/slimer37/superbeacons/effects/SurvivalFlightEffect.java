package com.slimer37.superbeacons.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import static com.slimer37.superbeacons.SuperBeacons.id;

public class SurvivalFlightEffect extends MobEffect {
    protected SurvivalFlightEffect(MobEffectCategory category, int color) {
        super(category, color);

        this.addAttributeModifier(Attributes.FALL_DAMAGE_MULTIPLIER, id("survival_flight"), -1f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
        if (livingEntity instanceof Player player && !player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
        }

        return super.applyEffectTick(livingEntity, amplifier);
    }

    public static <T extends Entity> void onEffectRemoved(T entity, MobEffectInstance instance) {
        if (instance.getEffect().value() instanceof SurvivalFlightEffect && entity instanceof Player player && !player.isCreative() && !player.isSpectator()) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
    }
}
