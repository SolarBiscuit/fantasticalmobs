package com.solarbiscuit.util;

import com.solarbiscuit.ratlib.util.ItemPathIndex;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Vanilla seeds plus any registered item whose id path contains {@code seed}.
 */
public final class SeedItems {
    private SeedItems() {}

    public static List<Item> all() {
        return new ArrayList<>(ItemPathIndex.seeds());
    }

    public static List<ItemStack> randomDistinct(RandomSource random, int types, int minCount, int maxCount) {
        List<Item> pool = all();
        List<ItemStack> drops = new ArrayList<>();
        int pick = Math.min(types, pool.size());
        for (int i = 0; i < pick; i++) {
            Item item = pool.remove(random.nextInt(pool.size()));
            int count = minCount + random.nextInt(Math.max(1, maxCount - minCount + 1));
            drops.add(new ItemStack(item, count));
        }
        return drops;
    }
}
