package com.solarbiscuit.entity.botanist;

import com.solarbiscuit.compat.ratcurrency.RatCurrencyCompat;
import com.solarbiscuit.util.SeedItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class BotanistTrades {
    private BotanistTrades() {}

    static MerchantOffers createOffers(RandomSource random) {
        List<ItemStack> costs = foodCosts();
        Collections.shuffle(costs, new java.util.Random(random.nextLong()));
        List<Item> seeds = new ArrayList<>(SeedItems.all());
        Collections.shuffle(seeds, new java.util.Random(random.nextLong()));

        MerchantOffers offers = new MerchantOffers();
        int tradeCount = Math.min(12, Math.min(costs.size(), Math.max(1, seeds.size())));
        for (int i = 0; i < tradeCount; i++) {
            Item seed = seeds.get(i % seeds.size());
            int seedCount = 2 + random.nextInt(4);
            offers.add(new MerchantOffer(costs.get(i).copy(), new ItemStack(seed, seedCount), 16, 2, 0.05F));
        }
        return offers;
    }

    private static List<ItemStack> foodCosts() {
        List<ItemStack> costs = new ArrayList<>();
        costs.add(new ItemStack(Items.WHEAT, 8));
        costs.add(new ItemStack(Items.POTATO, 10));
        costs.add(new ItemStack(Items.CARROT, 8));
        costs.add(new ItemStack(Items.BEETROOT, 6));
        costs.add(new ItemStack(Items.APPLE, 4));
        costs.add(new ItemStack(Items.SWEET_BERRIES, 8));
        costs.add(new ItemStack(Items.MELON_SLICE, 6));
        costs.add(new ItemStack(Items.PUMPKIN, 2));
        costs.add(new ItemStack(Items.BROWN_MUSHROOM, 4));
        costs.add(new ItemStack(Items.RED_MUSHROOM, 4));
        costs.add(new ItemStack(Items.BONE_MEAL, 6));
        costs.add(new ItemStack(Items.OAK_SAPLING, 2));
        addCost(costs, RatCurrencyCompat.stack("copper_coin", 4));
        addCost(costs, RatCurrencyCompat.stack("copper_coin", 8));
        addCost(costs, RatCurrencyCompat.stack("copper_coin", 12));
        return costs;
    }

    private static void addCost(List<ItemStack> costs, ItemStack stack) {
        if (!stack.isEmpty()) {
            costs.add(stack);
        }
    }
}
