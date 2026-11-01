package com.solarbiscuit.compat.simplehats;

import net.minecraftforge.fml.ModList;

public final class SimpleHatsCompat {
    public static final String MOD_ID = "simplehats";

    private SimpleHatsCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }
}
