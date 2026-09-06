package com.solarbiscuit.compat.minecolonies;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;

public final class MineColoniesCompat {
    public static final String MOD_ID = "minecolonies";
    private static final double NEAR_RANGE_SQR = 96.0D * 96.0D;

    private MineColoniesCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static boolean nearColony(Level level, BlockPos pos) {
        if (!isLoaded()) {
            return false;
        }
        try {
            Class<?> managerClass = Class.forName("com.minecolonies.api.colony.IColonyManager");
            Object manager = managerClass.getMethod("getInstance").invoke(null);
            Object colony = managerClass.getMethod("getClosestColony", Level.class, BlockPos.class)
                    .invoke(manager, level, pos);
            if (colony == null) {
                return false;
            }
            Object center = colony.getClass().getMethod("getCenter").invoke(colony);
            if (center instanceof BlockPos colonyPos) {
                return colonyPos.distSqr(pos) <= NEAR_RANGE_SQR;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
