package com.slimer37.superbeacons.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import static com.slimer37.superbeacons.SuperBeacons.id;

public class MaxHealthEffect extends MobEffect {
    private static final int HEALTH_BUFF = 4;

    protected MaxHealthEffect(MobEffectCategory category, int color)
    {
        super(category, color);
        this.addAttributeModifier(Attributes.MAX_HEALTH, id("max_health"), HEALTH_BUFF, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public void onEffectStarted(LivingEntity livingEntity, int amplifier) {
        super.onEffectStarted(livingEntity, amplifier);
        livingEntity.heal(HEALTH_BUFF * amplifier);
    }
}
