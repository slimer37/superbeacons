package com.slimer37.superbeacons.mixin;

import com.slimer37.superbeacons.effects.SurvivalFlightEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class SurvivalFlightMixin extends Entity {

    public SurvivalFlightMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(at = @At("TAIL"), method = "onEffectRemoved")
    private void onEffectRemoved(MobEffectInstance effectInstance, CallbackInfo info) {
        if (!this.level().isClientSide) {
            SurvivalFlightEffect.onEffectRemoved(this, effectInstance);
        }
    }
}
