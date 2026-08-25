package com.solarbiscuit.entity.travelingwizard;

import com.solarbiscuit.compat.ratcurrency.RatCurrencyCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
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
            ItemStack cost = coinCostFor(good, random);
            if (cost.isEmpty() && i < costs.size()) {
                cost = costs.get(i).copy();
            } else if (cost.isEmpty()) {
                cost = new ItemStack(Items.EMERALD, 3);
            }
            offers.add(new MerchantOffer(cost, good, 8, 4, 0.05F));
        }
        return offers;
    }

    private static ItemStack coinCostFor(ItemStack good, RandomSource random) {
        if (!RatCurrencyCompat.isLoaded()) {
            return ItemStack.EMPTY;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(good.getItem());
        String path = id == null ? "" : id.getPath();
        if (path.contains("alfsteel") || path.contains("alfheim_rune")) {
            return RatCurrencyCompat.stack("sapphire_coin", 2 + random.nextInt(3));
        }
        if (path.contains("rune") || path.contains("tome") || path.contains("token")) {
            return random.nextBoolean()
                    ? RatCurrencyCompat.stack("platinum_coin", 4 + random.nextInt(5))
                    : RatCurrencyCompat.stack("sapphire_coin", 1);
        }
        if (path.contains("ingot") || path.contains("infused") || path.contains("dreamwood") || path.contains("pearl")) {
            return RatCurrencyCompat.stack("platinum_coin", 1 + random.nextInt(3));
        }
        return RatCurrencyCompat.stack("gold_coin", 16 + random.nextInt(17));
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
