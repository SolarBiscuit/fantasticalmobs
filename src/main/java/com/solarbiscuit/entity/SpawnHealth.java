package com.solarbiscuit.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

/**
 * Tops a freshly spawned mob up to full health once its spawn gear's attribute modifiers apply.
 * Armor such as Fantasy Armor's Flesh of the Feaster set raises max health, but vanilla only applies
 * equipment modifiers on the entity's first tick, after spawn health was already set.
 */
public final class SpawnHealth {
    private static final String KEY = "solarsmobs.fillHealth";

    private SpawnHealth() {}

    /** Call when equipping spawn gear. */
    public static void mark(LivingEntity entity) {
        entity.getPersistentData().putBoolean(KEY, true);
    }

    public static void tick(LivingEntity entity) {
        // Runs for every living entity every tick. The tick event fires before equipment changes are
        // collected, so the first tick's modifiers are visible from the second tick on.
        if (entity.tickCount != 2 || entity.level().isClientSide) {
            return;
        }
        CompoundTag data = entity.getPersistentData();
        if (data.getBoolean(KEY)) {
            data.remove(KEY);
            entity.setHealth(entity.getMaxHealth());
        }
    }
}
