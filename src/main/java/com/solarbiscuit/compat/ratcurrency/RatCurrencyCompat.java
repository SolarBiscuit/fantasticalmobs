package com.solarbiscuit.compat.ratcurrency;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public final class RatCurrencyCompat {
    public static final String MOD_ID = "ratcurrency";
    public static final int COINS_PER_TIER = 100;
    public static final String[] TIER_PATHS = {
            "copper_coin", "silver_coin", "gold_coin", "platinum_coin",
            "sapphire_coin", "emerald_coin", "ruby_coin", "diamond_coin", "netherite_coin"
    };

    private RatCurrencyCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    @SuppressWarnings("removal")
    public static Item coin(String path) {
        if (!isLoaded()) {
            return Items.AIR;
        }
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(MOD_ID, path));
        return item == null ? Items.AIR : item;
    }

    public static boolean isGoldCoin(ItemStack stack) {
        Item gold = coin("gold_coin");
        return gold != Items.AIR && stack.is(gold);
    }

    public static ItemStack stack(String path, int count) {
        Item item = coin(path);
        if (item == Items.AIR || count <= 0) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item, count);
    }

    public static int tierIndex(String path) {
        for (int i = 0; i < TIER_PATHS.length; i++) {
            if (TIER_PATHS[i].equals(path)) {
                return i;
            }
        }
        return -1;
    }

    public static DualCost exact(String path, int count, int emeraldFallback) {
        ItemStack coins = stack(path, count);
        if (!coins.isEmpty()) {
            return new DualCost(coins, ItemStack.EMPTY);
        }
        return DualCost.emeralds(emeraldFallback);
    }

    /**
     * Floor of {@code floorCount} of {@code floorPath}, plus 0–100 extra of that same coin
     * (at most one full next tier). Result is at most two stacks (higher tier first).
     */
    public static DualCost floorWithVariance(String floorPath, int floorCount, RandomSource random, int emeraldFallback) {
        int extra = random.nextInt(COINS_PER_TIER + 1);
        return fromFloorAndExtra(floorPath, floorCount, extra, emeraldFallback);
    }

    public static DualCost fromFloorAndExtra(String floorPath, int floorCount, int extra, int emeraldFallback) {
        int total = floorCount + Math.max(0, extra);
        int index = tierIndex(floorPath);
        if (index < 0 || !isLoaded()) {
            return DualCost.emeralds(emeraldFallback);
        }
        if (total >= COINS_PER_TIER && index + 1 < TIER_PATHS.length) {
            int nextCount = total / COINS_PER_TIER;
            int remainder = total % COINS_PER_TIER;
            ItemStack higher = stack(TIER_PATHS[index + 1], nextCount);
            ItemStack lower = stack(floorPath, remainder);
            if (higher.isEmpty()) {
                return DualCost.emeralds(emeraldFallback);
            }
            return new DualCost(higher, lower);
        }
        ItemStack coins = stack(floorPath, total);
        if (coins.isEmpty()) {
            return DualCost.emeralds(emeraldFallback);
        }
        return new DualCost(coins, ItemStack.EMPTY);
    }

    public record DualCost(ItemStack primary, ItemStack secondary) {
        public static DualCost emeralds(int count) {
            return new DualCost(new ItemStack(Items.EMERALD, Math.max(1, count)), ItemStack.EMPTY);
        }

        public MerchantOffer toOffer(ItemStack result, int maxUses, int xp) {
            if (secondary.isEmpty()) {
                return new MerchantOffer(primary.copy(), result, maxUses, xp, 0.05F);
            }
            return new MerchantOffer(primary.copy(), secondary.copy(), result, maxUses, xp, 0.05F);
        }
    }
}
