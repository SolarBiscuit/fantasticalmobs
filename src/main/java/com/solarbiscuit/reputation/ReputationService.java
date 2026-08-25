package com.solarbiscuit.reputation;

import com.solarbiscuit.advancement.ModAdvancements;
import com.solarbiscuit.faction.Faction;
import com.solarbiscuit.network.ModNetwork;
import com.solarbiscuit.network.ReputationPopupPacket;
import com.solarbiscuit.network.SyncReputationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.OptionalInt;

public final class ReputationService {
    private ReputationService() {}

    public static PlayerReputation get(Player player) {
        return player.getCapability(ModCapabilities.REPUTATION).orElseGet(PlayerReputation::new);
    }

    public static int get(Player player, Faction faction) {
        return get(player).get(faction);
    }

    public static int set(Player player, Faction faction, int value) {
        int old = get(player, faction);
        int neu = get(player).set(faction, value);
        onChanged(player, faction, old, neu);
        return neu;
    }

    public static int adjust(Player player, Faction faction, int delta) {
        if (delta == 0) {
            return get(player, faction);
        }
        return set(player, faction, get(player, faction) + delta);
    }

    public static void sync(ServerPlayer player) {
        ModNetwork.sendTo(player, SyncReputationPacket.of(get(player).snapshot()));
    }

    /** Sets every faction to 0 without firing milestone HUD popups. */
    public static void resetAll(Player player) {
        PlayerReputation reputation = get(player);
        for (Faction faction : Faction.values()) {
            reputation.set(faction, 0);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            sync(serverPlayer);
        }
    }

    private static void onChanged(Player player, Faction faction, int oldValue, int newValue) {
        if (oldValue == newValue || player.level().isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        sync(serverPlayer);
        if (ReputationThresholds.isMaxAlly(newValue) && !ReputationThresholds.isMaxAlly(oldValue)) {
            ModAdvancements.award(serverPlayer, ModAdvancements.TRUE_ALLY, "max_reputation");
            ModAdvancements.award(serverPlayer, ModAdvancements.trueAlly(faction), "max_reputation");
        }
        if (ReputationThresholds.isMortalEnemy(newValue) && !ReputationThresholds.isMortalEnemy(oldValue)) {
            ModAdvancements.award(serverPlayer, ModAdvancements.MORTAL_ENEMY, "min_reputation");
        }
        if (ReputationThresholds.crossedMilestone(oldValue, newValue)) {
            OptionalInt benefit = ReputationThresholds.newestBenefitThreshold(oldValue, newValue);
            ModNetwork.sendTo(serverPlayer, new ReputationPopupPacket(
                    faction, oldValue, newValue, benefit.orElse(0)));
        }
    }
}
