package com.solarbiscuit.compat.swordblocking;

import net.minecraftforge.fml.ModList;

public final class SwordBlockingCompat {
    public static final String MOD_ID = "swordblockingmechanics";

    private SwordBlockingCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID)
                || ModList.get().isLoaded("sword_blocking_mechanics")
                || ModList.get().isLoaded("puffish_skills");
    }
}
