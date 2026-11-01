package com.solarbiscuit.compat.fantasyweapons;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public final class FantasyWeaponsCompat {
    public static final String MOD_ID = "fantasy_weapons";

    private FantasyWeaponsCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    /** The named Fantasy Weapons item, or EMPTY when the mod (or that item) is missing. */
    @SuppressWarnings("removal")
    public static ItemStack weapon(String path) {
        if (!isLoaded()) {
            return ItemStack.EMPTY;
        }
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(MOD_ID, path));
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }
}
