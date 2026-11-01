package com.solarbiscuit.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;

public final class SolarCombat {
    private SolarCombat() {}

    public static boolean bounceArrow(LivingEntity entity, DamageSource source, float chance) {
        if (entity.level().isClientSide || !(source.getDirectEntity() instanceof AbstractArrow)) {
            return false;
        }
        if (entity.getRandom().nextFloat() >= chance) {
            return false;
        }
        entity.playSound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.8F + entity.getRandom().nextFloat() * 0.4F);
        return true;
    }
}
