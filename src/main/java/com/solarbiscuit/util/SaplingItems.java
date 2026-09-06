package com.solarbiscuit.util;

import com.solarbiscuit.ratlib.util.ItemPathIndex;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Any registered item whose id path contains {@code sapling}, including modded saplings.
 */
public final class SaplingItems {
    private SaplingItems() {}

    public static List<Item> all() {
        return new ArrayList<>(ItemPathIndex.saplings());
    }

    public static ItemStack randomStack(int count) {
        return ItemPathIndex.randomSapling(count);
    }
}
