package com.solarbiscuit.compat.patchouli;

import com.solarbiscuit.SolarsMobs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;

public final class PatchouliCompat {
    public static final String MOD_ID = "patchouli";

    @SuppressWarnings("removal")
    public static final ResourceLocation BOOK_ID = new ResourceLocation(SolarsMobs.MOD_ID, "solars_mobs_guide");

    private PatchouliCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static void openBook(ServerPlayer player) {
        if (!isLoaded()) {
            return;
        }
        Open.open(player);
    }

    private static final class Open {
        private static void open(ServerPlayer player) {
            vazkii.patchouli.api.PatchouliAPI.get().openBookGUI(player, BOOK_ID);
        }
    }
}
