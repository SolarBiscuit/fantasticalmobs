package com.solarbiscuit.entity.travelingwizard;

import com.solarbiscuit.compat.EconomyCompat;
import com.solarbiscuit.ratlib.economy.CoinPrices;
import com.solarbiscuit.ratlib.economy.DualCost;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class TravelingWizardTrades {
    private TravelingWizardTrades() {}

    static MerchantOffers createOffers(RandomSource random) {
        List<ItemStack> goods = catalog();
        Collections.shuffle(goods, new java.util.Random(random.nextLong()));
        List<ItemStack> costs = magicCosts();
        Collections.shuffle(costs, new java.util.Random(random.nextLong()));

        MerchantOffers offers = new MerchantOffers();
        for (int i = 0; i < Math.min(10, goods.size()); i++) {
            ItemStack good = goods.get(i).copy();
            ItemStack fallback = i < costs.size() ? costs.get(i) : new ItemStack(Items.EMERALD, 3);
            offers.add(coinCostFor(good, fallback, random).toOffer(good, 8, 4));
        }
        return offers;
    }

    private static DualCost coinCostFor(ItemStack good, ItemStack fallback, RandomSource random) {
        if (!EconomyCompat.coinsEnabled()) {
            return new DualCost(fallback.copy(), ItemStack.EMPTY);
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(good.getItem());
        String path = id == null ? "" : id.getPath();
        String coin;
        int count;
        if (path.contains("alfsteel") || path.contains("alfheim_rune")) {
            coin = "sapphire_coin";
            count = 5 + random.nextInt(6);
        } else if (path.contains("rune") || path.contains("tome") || path.contains("token")) {
            boolean platinum = random.nextBoolean();
            coin = platinum ? "platinum_coin" : "sapphire_coin";
            count = platinum ? 10 + random.nextInt(11) : 4;
        } else if (path.contains("ingot") || path.contains("infused") || path.contains("dreamwood") || path.contains("pearl")) {
            coin = "platinum_coin";
            count = 4 + random.nextInt(6);
        } else {
            coin = "gold_coin";
            count = 36 + random.nextInt(37);
        }
        return CoinPrices.coinsOr(true, coin, count, fallback.getItem(), fallback.getCount());
    }

    private static List<ItemStack> catalog() {
        List<ItemStack> goods = new ArrayList<>();
        add(goods, "botania", "manasteel_ingot", 1);
        add(goods, "botania", "mana_pearl", 1);
        add(goods, "botania", "livingwood_twig", 4);
        add(goods, "botania", "mana_powder", 4);
        add(goods, "botania", "rune_earth", 1);
        add(goods, "botania", "rune_air", 1);
        add(goods, "botania", "rune_fire", 1);
        add(goods, "botania", "rune_water", 1);
        add(goods, "mythicbotany", "alfsteel_ingot", 1);
        add(goods, "mythicbotany", "dreamwood", 2);
        add(goods, "mythicbotany", "alfheim_rune", 1);
        add(goods, "naturesaura", "gold_leaf", 4);
        add(goods, "naturesaura", "infused_iron", 1);
        add(goods, "naturesaura", "token_joy", 1);
        add(goods, "naturesaura", "aura_bottle", 1);
        add(goods, "quark", "ancient_tome", 1);
        add(goods, "voidscape", "voidic_tome", 1);
        add(goods, "voidscape", "titanite_tome", 1);
        add(goods, "voidscape", "ichor_tome", 1);
        add(goods, "voidscape", "corrupt_tome", 1);
        if (goods.isEmpty()) {
            goods.add(new ItemStack(Items.BOOK, 2));
            goods.add(new ItemStack(Items.LAPIS_LAZULI, 4));
            goods.add(new ItemStack(Items.AMETHYST_SHARD, 2));
            goods.add(new ItemStack(Items.ENDER_PEARL, 1));
        }
        return goods;
    }

    private static List<ItemStack> magicCosts() {
        List<ItemStack> costs = new ArrayList<>();
        costs.add(new ItemStack(Items.EMERALD, 6));
        costs.add(new ItemStack(Items.EMERALD, 9));
        costs.add(new ItemStack(Items.GOLD_INGOT, 6));
        costs.add(new ItemStack(Items.GOLD_INGOT, 9));
        costs.add(new ItemStack(Items.LAPIS_LAZULI, 18));
        costs.add(new ItemStack(Items.BOOK, 6));
        costs.add(new ItemStack(Items.GLOWSTONE_DUST, 24));
        costs.add(new ItemStack(Items.AMETHYST_SHARD, 12));
        costs.add(new ItemStack(Items.ENDER_PEARL, 3));
        costs.add(new ItemStack(Items.REDSTONE, 24));
        return costs;
    }

    @SuppressWarnings("removal")
    private static void add(List<ItemStack> goods, String namespace, String path, int count) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(namespace, path));
        if (item != null && item != Items.AIR) {
            goods.add(new ItemStack(item, count));
        }
    }
}
