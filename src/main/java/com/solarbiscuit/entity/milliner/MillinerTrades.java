package com.solarbiscuit.entity.milliner;

import com.solarbiscuit.ratlib.economy.CoinPrices;
import com.solarbiscuit.ratlib.economy.CoinServices;
import com.solarbiscuit.ratlib.economy.DualCost;
import com.solarbiscuit.compat.EconomyCompat;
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
    // Registries are frozen after load; these registry scans run once and are shared (immutable).
    private static volatile List<Item> simpleHats;
    private static volatile List<Item> simpleHatBags;
    private static volatile List<Item> fallbackHats;

    private MillinerTrades() {}

    static MerchantOffers createOffers(RandomSource random) {
        MerchantOffers offers = new MerchantOffers();
        if (SimpleHatsCompat.isLoaded()) {
            addHatbagOffer(offers, "hatbag_common", coinCost("silver_coin", 120, 36, random));
            addHatbagOffer(offers, "hatbag_uncommon", coinCost("gold_coin", 4, 48, random));
            addHatbagOffer(offers, "hatbag_rare", coinCost("sapphire_coin", 4, 72, random));
            addHatbagOffer(offers, "hatbag_epic", coinCost("ruby_coin", 4, 96, random));
            List<Item> hats = new ArrayList<>(simpleHats());
            Collections.shuffle(hats, new java.util.Random(random.nextLong()));
            int hatTrades = Math.min(6, hats.size());
            for (int i = 0; i < hatTrades; i++) {
                ItemStack hat = new ItemStack(hats.get(i));
                offers.add(hatPrice(hat, random).toOffer(hat, 4, 4));
            }
        } else {
            List<Item> hats = new ArrayList<>(fallbackHats());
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

    private static DualCost hatPrice(ItemStack hat, RandomSource random) {
        Rarity rarity = hat.getItem().getRarity(hat);
        return switch (rarity) {
            case EPIC -> coinCost("ruby_coin", 4, 96, random);
            case RARE -> coinCost("sapphire_coin", 4, 72, random);
            case UNCOMMON -> coinCost("gold_coin", 4, 48, random);
            default -> coinCost("silver_coin", 180, 36, random);
        };
    }

    private static DualCost coinCost(String coin, int count, int emerald, RandomSource random) {
        if (EconomyCompat.coinsEnabled()) {
            return CoinServices.get().floorWithVariance(coin, count, random, emerald);
        }
        return DualCost.emeralds(emerald);
    }

    private static void addHatbagOffer(MerchantOffers offers, String path, DualCost cost) {
        Item bag = ForgeRegistries.ITEMS.getValue(
                new net.minecraft.resources.ResourceLocation(SimpleHatsCompat.MOD_ID, path));
        if (bag == null || bag == Items.AIR) {
            return;
        }
        offers.add(cost.toOffer(new ItemStack(bag), 8, 3));
    }

    private static final List<Item> VANILLA_HELMETS = List.of(Items.LEATHER_HELMET, Items.IRON_HELMET,
            Items.GOLDEN_HELMET, Items.DIAMOND_HELMET, Items.TURTLE_HELMET, Items.NETHERITE_HELMET);

    /**
     * A hat for the Milliner to wear, from the same pool it sells: Simple Hats hats, else other mods'
     * hats, else the vanilla helmets it trades. Hat bags and hat scraps aren't wearable, so they're skipped.
     */
    static ItemStack randomWornHat(RandomSource random) {
        List<Item> pool = SimpleHatsCompat.isLoaded() ? wearable(simpleHats()) : List.of();
        if (pool.isEmpty()) {
            pool = wearable(fallbackHats());
        }
        if (pool.isEmpty()) {
            pool = VANILLA_HELMETS;
        }
        return new ItemStack(pool.get(random.nextInt(pool.size())));
    }

    private static List<Item> wearable(List<Item> items) {
        List<Item> hats = new ArrayList<>(items.size());
        for (Item item : items) {
            var id = ForgeRegistries.ITEMS.getKey(item);
            String path = id == null ? "" : id.getPath();
            if (!path.contains("hatbag") && !path.contains("scrap")) {
                hats.add(item);
            }
        }
        return hats;
    }

    /** Simple Hats items that aren't hatbags. Immutable; also used for Milliner death loot. */
    static List<Item> simpleHats() {
        List<Item> cached = simpleHats;
        if (cached == null) {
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
            cached = List.copyOf(hats);
            simpleHats = cached;
        }
        return cached;
    }

    /** Simple Hats hatbag items. Immutable. */
    static List<Item> simpleHatBags() {
        List<Item> cached = simpleHatBags;
        if (cached == null) {
            List<Item> bags = new ArrayList<>();
            for (Item item : ForgeRegistries.ITEMS) {
                var id = ForgeRegistries.ITEMS.getKey(item);
                if (id != null && SimpleHatsCompat.MOD_ID.equals(id.getNamespace()) && item != Items.AIR
                        && id.getPath().contains("hatbag")) {
                    bags.add(item);
                }
            }
            cached = List.copyOf(bags);
            simpleHatBags = cached;
        }
        return cached;
    }

    private static List<Item> fallbackHats() {
        List<Item> cached = fallbackHats;
        if (cached != null) {
            return cached;
        }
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
        cached = List.copyOf(hats);
        fallbackHats = cached;
        return cached;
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
        addEnchantedHelmet(offers, random, Items.LEATHER_HELMET, Items.LEATHER, 5, "gold_coin", 48);
        addEnchantedHelmet(offers, random, Items.IRON_HELMET, Items.IRON_INGOT, 5, "platinum_coin", 4);
        addEnchantedHelmet(offers, random, Items.GOLDEN_HELMET, Items.GOLD_INGOT, 5, "platinum_coin", 5);
        addEnchantedHelmet(offers, random, Items.DIAMOND_HELMET, Items.DIAMOND, 5, "sapphire_coin", 4);
        addEnchantedHelmet(offers, random, Items.TURTLE_HELMET, Items.SCUTE, 5, "platinum_coin", 4);
        addEnchantedHelmet(offers, random, Items.NETHERITE_HELMET, Items.NETHERITE_INGOT, 1, "sapphire_coin", 10);
    }

    private static void addEnchantedHelmet(MerchantOffers offers, RandomSource random, Item helmet, Item material,
                                           int craftCount, String coinPath, int coinBase) {
        ItemStack result = EnchantmentHelper.enchantItem(random, new ItemStack(helmet), 5 + random.nextInt(21), false);
        float premium = enchantPremium(result);
        int coins = Math.max(1, Math.round(coinBase * (1.0F + premium)));
        // Without coins, the helmet costs its crafting material (diamonds for netherite) with the same premium.
        Item payItem = material == Items.NETHERITE_INGOT ? Items.DIAMOND : material;
        int payCount = material == Items.NETHERITE_INGOT
                ? Math.max(5, Math.round(5 * (1.0F + premium)))
                : Math.max(1, Math.round(craftCount * (1.0F + premium)));
        offers.add(CoinPrices.coinsOr(EconomyCompat.coinsEnabled(), coinPath, coins, payItem, payCount)
                .toOffer(result, 3, 5));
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
