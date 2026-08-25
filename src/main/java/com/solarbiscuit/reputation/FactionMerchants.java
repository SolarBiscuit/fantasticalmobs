package com.solarbiscuit.reputation;

import com.solarbiscuit.faction.Faction;
import com.solarbiscuit.network.ModNetwork;
import com.solarbiscuit.network.TradeReputationPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/**
 * Shared trader reputation: refuse at -500, discounts at +100/+250/+350/+500.
 * Call from every Solar's Mobs merchant {@code mobInteract}.
 */
public final class FactionMerchants {
    private FactionMerchants() {}

    public static InteractionResult interact(AbstractVillager villager, Player player, Faction faction) {
        if (!villager.isAlive() || player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (villager.isTrading()) {
            return InteractionResult.sidedSuccess(villager.level().isClientSide);
        }
        if (!villager.level().isClientSide) {
            int reputation = ReputationService.get(player, faction);
            if (ReputationThresholds.refusesTrade(reputation)) {
                villager.playSound(SoundEvents.VILLAGER_NO, 1.0F, 1.0F);
                player.displayClientMessage(Component.translatable(
                        "solarsmobs.reputation.refuse_trade", ReputationThresholds.factionName(faction)), true);
                return InteractionResult.sidedSuccess(false);
            }
            villager.getOffers();
            applyReputationPricing(player, faction, villager.getOffers());
            if (player instanceof ServerPlayer serverPlayer) {
                ModNetwork.sendTo(serverPlayer, new TradeReputationPacket(
                        faction, reputation, ReputationThresholds.discountPercent(reputation)));
            }
            villager.setTradingPlayer(player);
            villager.openTradingScreen(player, villager.getDisplayName(), 1);
            player.awardStat(Stats.TALKED_TO_VILLAGER);
        }
        return InteractionResult.sidedSuccess(villager.level().isClientSide);
    }

    public static void applyReputationPricing(Player player, Faction faction, MerchantOffers offers) {
        int percent = ReputationThresholds.discountPercent(ReputationService.get(player, faction));
        for (MerchantOffer offer : offers) {
            ItemStack base = offer.getBaseCostA();
            int original = base.getCount();
            if (percent <= 0) {
                offer.setSpecialPriceDiff(0);
                continue;
            }
            int discounted = Math.max(1, Math.round(original * (1.0F - percent / 100.0F)));
            discounted = Mth.clamp(discounted, 1, base.getMaxStackSize());
            offer.setSpecialPriceDiff(discounted - original);
        }
    }
}
