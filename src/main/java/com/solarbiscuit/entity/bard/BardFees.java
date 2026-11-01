package com.solarbiscuit.entity.bard;

import com.solarbiscuit.compat.EconomyCompat;
import com.solarbiscuit.item.GuitarPickItem;
import com.solarbiscuit.ratlib.economy.CoinService;
import com.solarbiscuit.ratlib.economy.CoinServices;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public final class BardFees {
    public static final int COOLDOWN_TICKS = 1200;
    public static final int DECAY_TICKS = 1200;
    public static final double FEE_PER_STACK = 1.05D;
    private static final double BASE_GOLD_COINS = 3.0D;

    private static final String KEY_COOLDOWN = "bardSongCooldownUntil";
    private static final String KEY_STACKS = "bardFeeStacks";
    private static final String KEY_FEE_TIME = "bardFeeGameTime";
    private static final String[] COIN_TIERS = {"copper_coin", "silver_coin", "gold_coin"};

    private BardFees() {}

    public static boolean isOnCooldown(Player player) {
        return cooldownRemaining(player) > 0;
    }

    public static int cooldownRemaining(Player player) {
        long until = persist(player).getLong(KEY_COOLDOWN);
        return (int) Math.max(0L, until - player.level().getGameTime());
    }

    public static int feeStacks(Player player) {
        CompoundTag tag = persist(player);
        long now = player.level().getGameTime();
        int stacks = Math.max(0, tag.getInt(KEY_STACKS));
        long last = tag.getLong(KEY_FEE_TIME);
        if (last <= 0L) {
            tag.putLong(KEY_FEE_TIME, now);
            save(player, tag);
            return stacks;
        }
        long elapsed = Math.max(0L, now - last);
        int decay = (int) (elapsed / DECAY_TICKS);
        if (decay > 0) {
            stacks = Math.max(0, stacks - decay);
            tag.putInt(KEY_STACKS, stacks);
            tag.putLong(KEY_FEE_TIME, last + (long) decay * DECAY_TICKS);
            save(player, tag);
        }
        return stacks;
    }

    public static void recordSuccessfulRequest(Player player) {
        CompoundTag tag = persist(player);
        int stacks = feeStacks(player);
        long now = player.level().getGameTime();
        tag.putInt(KEY_STACKS, stacks + 1);
        tag.putLong(KEY_COOLDOWN, now + COOLDOWN_TICKS);
        tag.putLong(KEY_FEE_TIME, now);
        save(player, tag);
    }

    public static boolean takePayment(ServerPlayer player) {
        boolean discount = GuitarPickItem.hasForDiscount(player);
        int stacks = feeStacks(player);
        if (EconomyCompat.coinsEnabled()) {
            return takeCopper(player, copperCost(stacks, discount));
        }
        return takeIngots(player, ingotCost(stacks, discount));
    }

    public static int copperCost(int stacks, boolean discount) {
        double cost = copperPerGold() * BASE_GOLD_COINS * Math.pow(FEE_PER_STACK, Math.max(0, stacks));
        if (discount) {
            cost *= 0.5D;
        }
        int copper = Math.max(1, (int) Math.round(cost));
        return Math.max(copperPerSilver(), copper);
    }

    public static String formatCost(int stacks, boolean discount) {
        if (!EconomyCompat.coinsEnabled()) {
            int ingots = ingotCost(stacks, discount);
            return Component.translatable("solarsmobs.bard.catalog.cost_ingots", ingots).getString();
        }
        int copper = copperCost(stacks, discount);
        List<ItemStack> mixed = CoinServices.get().mixedFromCopper(copper);
        if (mixed.isEmpty()) {
            return Component.translatable("solarsmobs.bard.catalog.cost_coin").getString();
        }
        StringBuilder builder = new StringBuilder();
        for (ItemStack stack : mixed) {
            if (stack.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(stack.getCount()).append(' ').append(stack.getHoverName().getString());
        }
        return builder.length() == 0
                ? Component.translatable("solarsmobs.bard.catalog.cost_coin").getString()
                : builder.toString();
    }

    private static int ingotCost(int stacks, boolean discount) {
        double goldCoins = BASE_GOLD_COINS * Math.pow(FEE_PER_STACK, Math.max(0, stacks));
        if (discount) {
            goldCoins *= 0.5D;
        }
        return Math.max(1, (int) Math.ceil(goldCoins / 2.0D));
    }

    private static boolean takeIngots(ServerPlayer player, int needed) {
        if (removeIngots(player, Items.GOLD_INGOT, needed)) {
            return true;
        }
        return removeIngots(player, Items.IRON_INGOT, needed);
    }

    private static boolean removeIngots(ServerPlayer player, net.minecraft.world.item.Item item, int needed) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        if (total < needed) {
            return false;
        }
        int remaining = needed;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(item)) {
                continue;
            }
            int take = Math.min(remaining, stack.getCount());
            stack.shrink(take);
            remaining -= take;
        }
        player.getInventory().setChanged();
        return true;
    }

    private static boolean takeCopper(ServerPlayer player, int needed) {
        CoinService coins = CoinServices.get();
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            total += copperValue(coins, player.getInventory().getItem(i));
        }
        if (total < needed) {
            return false;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (copperValue(coins, stack) > 0) {
                player.getInventory().setItem(i, ItemStack.EMPTY);
            }
        }
        player.getInventory().setChanged();
        int leftover = total - needed;
        if (leftover <= 0) {
            return true;
        }
        for (ItemStack give : coins.mixedFromCopper(leftover)) {
            ItemStack remain = coins.insert(player, give);
            if (!remain.isEmpty()) {
                player.drop(remain, false);
            }
        }
        return true;
    }

    private static int copperValue(CoinService coins, ItemStack stack) {
        if (stack.isEmpty() || !coins.isCoin(stack)) {
            return 0;
        }
        for (String path : COIN_TIERS) {
            if (stack.is(coins.coin(path))) {
                return unitCopper(coins, path) * stack.getCount();
            }
        }
        return 0;
    }

    private static int copperPerGold() {
        if (!EconomyCompat.coinsEnabled()) {
            return 1;
        }
        return Math.max(1, unitCopper(CoinServices.get(), "gold_coin"));
    }

    private static int copperPerSilver() {
        if (!EconomyCompat.coinsEnabled()) {
            return 1;
        }
        return Math.max(1, unitCopper(CoinServices.get(), "silver_coin"));
    }

    private static int unitCopper(CoinService coins, String path) {
        int index = Math.max(0, coins.tierIndex(path));
        int per = Math.max(1, coins.coinsPerTier());
        int unit = 1;
        for (int i = 0; i < index; i++) {
            unit *= per;
        }
        return unit;
    }

    private static CompoundTag persist(Player player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
        return persisted;
    }

    private static void save(Player player, CompoundTag persisted) {
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
    }
}
