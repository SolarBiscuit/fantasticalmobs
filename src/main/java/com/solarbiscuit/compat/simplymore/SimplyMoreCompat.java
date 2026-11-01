package com.solarbiscuit.compat.simplymore;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public final class SimplyMoreCompat {
    public static final String MOD_ID = "simplymore";

    private static volatile List<Item> cachedStaffs;

    private SimplyMoreCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static ItemStack randomQuarterstaff(RandomSource random) {
        if (!isLoaded()) {
            return ItemStack.EMPTY;
        }
        List<Item> staffs = quarterstaffs();
        if (staffs.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(staffs.get(random.nextInt(staffs.size())));
    }

    /** Registries are frozen after load, so the per-spawn registry scan is done once and cached. */
    private static List<Item> quarterstaffs() {
        List<Item> cached = cachedStaffs;
        if (cached == null) {
            List<Item> staffs = new ArrayList<>();
            for (Item item : ForgeRegistries.ITEMS) {
                ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
                if (id != null && MOD_ID.equals(id.getNamespace()) && id.getPath().contains("quarterstaff")) {
                    staffs.add(item);
                }
            }
            cached = List.copyOf(staffs);
            cachedStaffs = cached;
        }
        return cached;
    }
}
