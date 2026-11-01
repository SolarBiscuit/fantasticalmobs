package com.solarbiscuit.compat.touhou;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public final class TouhouLittleMaidCompat {
    public static final String MOD_ID = "touhou_little_maid";

    private TouhouLittleMaidCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    /** Touhou Little Maid's chess board, or EMPTY when the mod is missing. */
    @SuppressWarnings("removal")
    public static ItemStack chessBoard() {
        if (!isLoaded()) {
            return ItemStack.EMPTY;
        }
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(MOD_ID, "wchess"));
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }
}
