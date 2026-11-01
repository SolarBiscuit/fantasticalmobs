package com.solarbiscuit.compat.curios;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Soft Curios bridge. Safe when Curios is absent at runtime.
 * Slot assignment is datapack-driven; see data/curios and data/solarsmobs/curios.
 */
public final class CuriosCompat {
    public static final String MOD_ID = "curios";
    public static final String BACK_SLOT = "back";
    public static final String HEAD_SLOT = "head";
    public static final String CHARM_SLOT = "charm";

    private CuriosCompat() {}

    public static boolean isLoaded() {
        return com.solarbiscuit.ratlib.compat.curios.CuriosCompat.isLoaded()
                && com.solarbiscuit.config.SolarsMobsCompatConfig.curiosEnabled();
    }

    public static boolean isEquipped(LivingEntity entity, Item item) {
        return com.solarbiscuit.ratlib.compat.curios.CuriosCompat.isEquipped(entity, item);
    }

    public static boolean canEquip(LivingEntity entity, String slotId, ItemStack stack) {
        return com.solarbiscuit.ratlib.compat.curios.CuriosCompat.canEquip(entity, slotId, stack);
    }

    public static ItemStack getStack(LivingEntity entity, String slotId) {
        return com.solarbiscuit.ratlib.compat.curios.CuriosCompat.getStack(entity, slotId);
    }

    public static void setStack(LivingEntity entity, String slotId, ItemStack stack) {
        com.solarbiscuit.ratlib.compat.curios.CuriosCompat.setStack(entity, slotId, stack);
    }

    public static void setStack(LivingEntity entity, String slotId, int index, ItemStack stack) {
        if (isLoaded()) {
            com.solarbiscuit.ratlib.compat.curios.CuriosCompat.setStackAt(entity, slotId, index, stack);
        }
    }

    /** Whether this entity has at least one slot of the given Curios type (assigned by data/curios entities files). */
    public static boolean hasSlot(LivingEntity entity, String slotId) {
        return isLoaded() && com.solarbiscuit.ratlib.compat.curios.CuriosCompat.slotCount(entity, slotId) > 0;
    }
}
