package com.solarbiscuit.world;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public final class DimensionIds {
    private DimensionIds() {}

    public static boolean isAether(LevelAccessor level) {
        if (!(level instanceof Level world)) {
            return false;
        }
        return "aether".equals(world.dimension().location().getNamespace());
    }

    public static boolean isAether(ResourceLocation dimension) {
        return dimension != null && "aether".equals(dimension.getNamespace());
    }
}
