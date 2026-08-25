package com.solarbiscuit.entity.milliner;

import com.solarbiscuit.compat.ratcurrency.RatCurrencyCompat;
import com.solarbiscuit.compat.simplehats.SimpleHatsCompat;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class MillinerTrades {
    private MillinerTrades() {}

    static MerchantOffers createOffers(RandomSource random) {
        MerchantOffers offers = new MerchantOffers();
        if (SimpleHatsCompat.isLoaded()) {
            addHatbagOffer(offers, "hatbag_common", RatCurrencyCompat.exact("silver_coin", 50, 16));
            addHatbagOffer(offers, "hatbag_uncommon", RatCurrencyCompat.exact("gold_coin", 1, 20));
            addHatbagOffer(offers, "hatbag_rare", RatCurrencyCompat.exact("sapphire_coin", 1, 32));
            addHatbagOffer(offers, "hatbag_epic", RatCurrencyCompat.exact("ruby_coin", 1, 48));
            List<Item> hats = simpleHats();
            Collections.shuffle(hats, new java.util.Random(random.nextLong()));
            int hatTrades = Math.min(6, hats.size());
            for (int i = 0; i < hatTrades; i++) {
                ItemStack hat = new ItemStack(hats.get(i));
                offers.add(hatPrice(hat, random).toOffer(hat, 4, 4));
            }
        } else {
            List<Item> hats = fallbackHats();
            Collections.shuffle(hats, new java.util.Random(random.nextLong()));
            int hatTrades = Math.min(5, hats.size());
            for (int i = 0; i < hatTrades; i++) {
                ItemStack hat = new ItemStack(hats.get(i));
                offers.add(hatPrice(hat, random).toOffer(hat, 6, 2));
            }
            addVanillaHelmets(offers, random);
        }
        if (offers.isEmpty()) {
            offers.add(new MerchantOffer(new ItemStack(Items.EMERALD, 12), new ItemStack(Items.LEATHER_HELMET), 8, 2, 0.05F));
        }
        return offers;
    }

    private static RatCurrencyCompat.DualCost hatPrice(ItemStack hat, RandomSource random) {
        Rarity rarity = hat.getItem().getRarity(hat);
        return switch (rarity) {
            case EPIC -> RatCurrencyCompat.floorWithVariance("ruby_coin", 1, random, 48);
            case RARE -> RatCurrencyCompat.floorWithVariance("sapphire_coin", 1, random, 32);
            case UNCOMMON -> RatCurrencyCompat.floorWithVariance("gold_coin", 1, random, 20);
            default -> RatCurrencyCompat.floorWithVariance("silver_coin", 75, random, 16);
        };
    }

    private static void addHatbagOffer(MerchantOffers offers, String path, RatCurrencyCompat.DualCost cost) {
        Item bag = ForgeRegistries.ITEMS.getValue(
                new net.minecraft.resources.ResourceLocation(SimpleHatsCompat.MOD_ID, path));
        if (bag == null || bag == Items.AIR) {
            return;
        }
        offers.add(cost.toOffer(new ItemStack(bag), 8, 3));
    }

    private static List<Item> simpleHats() {
        List<Item> hats = new ArrayList<>();
        for (Item item : ForgeRegistries.ITEMS) {
            var id = ForgeRegistries.ITEMS.getKey(item);
            if (id == null || !SimpleHatsCompat.MOD_ID.equals(id.getNamespace())) {
                continue;
            }
            if (id.getPath().startsWith("hatbag")) {
                continue;
            }
            hats.add(item);
        }
        return hats;
    }

    private static List<Item> fallbackHats() {
        List<Item> hats = new ArrayList<>();
        for (Item item : ForgeRegistries.ITEMS) {
            var id = ForgeRegistries.ITEMS.getKey(item);
            if (id == null || item == Items.AIR) {
                continue;
            }
            if (isHatToken(id.getPath()) && item != Items.LEATHER_HELMET && item != Items.IRON_HELMET
                    && item != Items.GOLDEN_HELMET && item != Items.DIAMOND_HELMET
                    && item != Items.CHAINMAIL_HELMET && item != Items.NETHERITE_HELMET
                    && item != Items.TURTLE_HELMET) {
                hats.add(item);
            }
        }
        return hats;
    }

    private static boolean isHatToken(String path) {
        String lower = path.toLowerCase(Locale.ROOT);
        if (lower.contains("hatchet") || lower.contains("thatch") || lower.contains("chat") || lower.contains("what")) {
            return false;
        }
        return lower.equals("hat") || lower.startsWith("hat_") || lower.endsWith("_hat")
                || lower.contains("_hat_") || lower.contains("hats") || lower.contains("hatbag");
    }

    private static void addVanillaHelmets(MerchantOffers offers, RandomSource random) {
        addEnchantedHelmet(offers, random, Items.LEATHER_HELMET, Items.LEATHER, 5, "gold_coin", 20, 16);
        addEnchantedHelmet(offers, random, Items.IRON_HELMET, Items.IRON_INGOT, 5, "platinum_coin", 1, 20);
        addEnchantedHelmet(offers, random, Items.GOLDEN_HELMET, Items.GOLD_INGOT, 5, "platinum_coin", 2, 24);
        addEnchantedHelmet(offers, random, Items.DIAMOND_HELMET, Items.DIAMOND, 5, "sapphire_coin", 1, 32);
        addEnchantedHelmet(offers, random, Items.TURTLE_HELMET, Items.SCUTE, 5, "platinum_coin", 1, 20);
        addEnchantedHelmet(offers, random, Items.NETHERITE_HELMET, Items.NETHERITE_INGOT, 1, "sapphire_coin", 4, 48);
    }

    private static void addEnchantedHelmet(MerchantOffers offers, RandomSource random, Item helmet, Item material,
                                           int craftCount, String coinPath, int coinBase, int emeraldFallback) {
        ItemStack result = EnchantmentHelper.enchantItem(random, new ItemStack(helmet), 5 + random.nextInt(21), false);
        float premium = enchantPremium(result);
        RatCurrencyCompat.DualCost cost;
        if (RatCurrencyCompat.isLoaded() && RatCurrencyCompat.coin(coinPath) != Items.AIR) {
            int coins = Math.max(1, Math.round(coinBase * (1.0F + premium)));
            cost = RatCurrencyCompat.exact(coinPath, coins, emeraldFallback);
        } else {
            int count = Math.max(1, Math.round(craftCount * (1.0F + premium)));
            ItemStack pay = material == Items.NETHERITE_INGOT
                    ? new ItemStack(Items.DIAMOND, Math.max(5, Math.round(5 * (1.0F + premium))))
                    : new ItemStack(material, Math.min(count, 64));
            cost = new RatCurrencyCompat.DualCost(pay, ItemStack.EMPTY);
        }
        offers.add(cost.toOffer(result, 3, 5));
    }

    private static float enchantPremium(ItemStack stack) {
        Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(stack);
        int value = 0;
        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            value += entry.getKey().getMinCost(entry.getValue());
        }
        float t = Math.min(1.0F, value / 40.0F);
        return 0.20F + 0.50F * t;
    }
}
