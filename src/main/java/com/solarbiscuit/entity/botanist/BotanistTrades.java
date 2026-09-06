package com.solarbiscuit.entity.botanist;

import com.solarbiscuit.compat.mysticalagriculture.MysticalAgricultureCompat;
import com.solarbiscuit.ratlib.economy.CoinServices;
import com.solarbiscuit.util.SeedItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class BotanistTrades {
    private BotanistTrades() {}

    static MerchantOffers createOffers(RandomSource random) {
        List<Item> vanilla = new ArrayList<>();
        List<Item> pouches = new ArrayList<>();
        Map<Integer, List<Item>> byTier = new HashMap<>();
        for (int tier = 1; tier <= 6; tier++) {
            byTier.put(tier, new ArrayList<>());
        }
        for (Item item : SeedItems.all()) {
            if (MysticalAgricultureCompat.isSeedPouch(item)) {
                pouches.add(item);
                continue;
            }
            int tier = MysticalAgricultureCompat.cropTier(item);
            if (tier >= 1 && tier <= 6) {
                byTier.get(tier).add(item);
            } else {
                vanilla.add(item);
            }
        }

        MerchantOffers offers = new MerchantOffers();
        List<ItemStack> food = foodCosts();
        Collections.shuffle(food, rng(random));
        Collections.shuffle(vanilla, rng(random));
        int foodTrades = Math.min(6, Math.min(food.size(), Math.max(1, vanilla.size())));
        for (int i = 0; i < foodTrades; i++) {
            Item seed = vanilla.get(i % vanilla.size());
            int count = 2 + random.nextInt(4);
            offers.add(new MerchantOffer(food.get(i).copy(), new ItemStack(seed, count), 16, 2, 0.05F));
        }

        if (!pouches.isEmpty()) {
            Item pouch = pouches.get(random.nextInt(pouches.size()));
            int pouchCost = 3 + random.nextInt(10);
            ItemStack coins = CoinServices.get().stack("gold_coin", pouchCost);
            ItemStack payment = coins.isEmpty() ? new ItemStack(Items.EMERALD, pouchCost) : coins;
            offers.add(new MerchantOffer(payment, new ItemStack(pouch), 8, 4, 0.05F));
        }

        addTierTrades(offers, byTier.get(1), "gold_coin", 1, 4, 1, 2, 12, 2, 3, random);
        addTierTrades(offers, byTier.get(2), "gold_coin", 4, 10, 1, 2, 8, 3, 2, random);
        addTierTrades(offers, byTier.get(3), "platinum_coin", 2, 8, 1, 1, 6, 4, 2, random);
        addTierTrades(offers, byTier.get(4), "platinum_coin", 4, 12, 1, 1, 4, 6, 1, random);
        if (!byTier.get(5).isEmpty() && random.nextBoolean()) {
            addTierTrades(offers, byTier.get(5), "sapphire_coin", 4, 12, 1, 1, 2, 8, 1, random);
        }
        if (!byTier.get(6).isEmpty() && random.nextInt(8) == 0) {
            addTierTrades(offers, byTier.get(6), "netherite_coin", 1, 3, 1, 1, 1, 12, 1, random);
        }

        while (offers.size() > 12) {
            offers.remove(offers.size() - 1);
        }
        return offers;
    }

    private static void addTierTrades(MerchantOffers offers, List<Item> seeds, String coin, int minCost, int maxCost,
                                     int minCount, int maxCount, int maxUses, int xp, int copies, RandomSource random) {
        if (seeds.isEmpty() || copies <= 0) {
            return;
        }
        List<Item> shuffled = new ArrayList<>(seeds);
        Collections.shuffle(shuffled, rng(random));
        int n = Math.min(copies, shuffled.size());
        for (int i = 0; i < n; i++) {
            int cost = minCost + random.nextInt(Math.max(1, maxCost - minCost + 1));
            int count = minCount + random.nextInt(Math.max(1, maxCount - minCount + 1));
            int emeraldFallback = Math.max(8, cost * (1 + tierIndex(coin)));
            offers.add(coinOrEmerald(coin, cost, emeraldFallback, new ItemStack(shuffled.get(i), count), maxUses, xp, random));
        }
    }

    private static MerchantOffer coinOrEmerald(String coinPath, int count, int emeraldFallback, ItemStack result,
                                               int maxUses, int xp, RandomSource random) {
        ItemStack coins = CoinServices.get().stack(coinPath, count);
        if (coins.isEmpty() && "sapphire_coin".equals(coinPath)) {
            coins = CoinServices.get().stack("platinum_coin", count);
        }
        if (!coins.isEmpty()) {
            return new MerchantOffer(coins, result, maxUses, xp, 0.05F);
        }
        Item expensive = switch (coinPath) {
            case "netherite_coin" -> Items.NETHERITE_INGOT;
            case "platinum_coin", "sapphire_coin" -> Items.DIAMOND;
            case "gold_coin" -> Items.GOLD_INGOT;
            default -> Items.EMERALD;
        };
        int fallbackCount = "netherite_coin".equals(coinPath) ? Math.max(1, count) : Math.max(4, emeraldFallback / 2);
        return new MerchantOffer(new ItemStack(expensive, fallbackCount), result, maxUses, xp, 0.05F);
    }

    private static int tierIndex(String path) {
        int idx = CoinServices.get().tierIndex(path);
        return Math.max(0, idx);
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
        return costs;
    }

    private static java.util.Random rng(RandomSource random) {
        return new java.util.Random(random.nextLong());
    }
}
