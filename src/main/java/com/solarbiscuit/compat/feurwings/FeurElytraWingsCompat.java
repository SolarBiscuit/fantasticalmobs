package com.solarbiscuit.compat.feurwings;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public final class FeurElytraWingsCompat {
    public static final String MOD_ID = "feur_elytra_wings";

    private FeurElytraWingsCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    /** Crystal Claw Wings (a Curios "back" item that also works as a chestplate), or EMPTY. */
    @SuppressWarnings("removal")
    public static ItemStack crystalClawWings() {
        if (!isLoaded()) {
            return ItemStack.EMPTY;
        }
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(MOD_ID, "crystal_claw_wings"));
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }
}
