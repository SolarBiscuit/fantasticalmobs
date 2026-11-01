package com.solarbiscuit.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.Path;

/**
 * Sprint-jumps 1-block obstacles when the current path goes up.
 */
public final class SolarNavigation {
    private SolarNavigation() {}

    public static boolean tickSprintJump(Mob mob, int cooldownTicks) {
        if (mob.level().isClientSide || !mob.onGround() || cooldownTicks > 0) {
            return false;
        }
        Path path = mob.getNavigation().getPath();
        if (path == null || path.isDone()) {
            mob.setSprinting(mob.getTarget() != null);
            return false;
        }
        BlockPos next = path.getNextNodePos();
        BlockPos feet = mob.blockPosition();
        int dy = next.getY() - feet.getY();
        int dist = Math.abs(next.getX() - feet.getX()) + Math.abs(next.getZ() - feet.getZ());
        if (dy >= 1 && dy <= 2 && dist <= 2) {
            mob.setSprinting(true);
            mob.getJumpControl().jump();
            return true;
        }
        mob.setSprinting(mob.getTarget() != null && dist > 1);
        return false;
    }
}
