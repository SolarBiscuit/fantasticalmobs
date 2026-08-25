package com.solarbiscuit.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Vanilla seeds plus any registered item whose id path contains {@code seed}
 * (Mystical Agriculture, Botania, Croptopia, Garden Trails, and other crop mods).
 */
public final class SeedItems {
    private SeedItems() {}

    public static List<Item> all() {
        Set<Item> seeds = new LinkedHashSet<>(vanilla());
        for (Item item : ForgeRegistries.ITEMS) {
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
            if (id == null || item == Items.AIR || "minecraft".equals(id.getNamespace())) {
                continue;
            }
            String path = id.getPath().toLowerCase(Locale.ROOT);
            if (path.contains("sapling") || path.contains("spawn_egg")) {
                continue;
            }
            if (path.contains("seed")) {
                seeds.add(item);
            }
        }
        return new ArrayList<>(seeds);
    }

    public static List<ItemStack> randomDistinct(RandomSource random, int types, int minCount, int maxCount) {
        List<Item> pool = new ArrayList<>(all());
        List<ItemStack> drops = new ArrayList<>();
        int pick = Math.min(types, pool.size());
        for (int i = 0; i < pick; i++) {
            Item item = pool.remove(random.nextInt(pool.size()));
            int count = minCount + random.nextInt(Math.max(1, maxCount - minCount + 1));
            drops.add(new ItemStack(item, count));
        }
        return drops;
    }

    private static List<Item> vanilla() {
        return List.of(
                Items.WHEAT_SEEDS,
                Items.BEETROOT_SEEDS,
                Items.PUMPKIN_SEEDS,
                Items.MELON_SEEDS,
                Items.TORCHFLOWER_SEEDS,
                Items.PITCHER_POD,
                Items.COCOA_BEANS
        );
    }
}
