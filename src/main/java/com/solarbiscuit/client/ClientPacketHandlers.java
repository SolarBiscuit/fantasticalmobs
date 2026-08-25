package com.solarbiscuit.client;

import com.solarbiscuit.config.SolarsMobsClientConfig;
import com.solarbiscuit.faction.Faction;
import com.solarbiscuit.network.TogglePopupsPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;

public final class ClientPacketHandlers {
    private ClientPacketHandlers() {}

    public static void handleSyncReputation(EnumMap<Faction, Integer> scores) {
        ClientReputation.replace(scores);
    }

    public static void handleReputationPopup(Faction faction, int oldValue, int newValue, int benefitThreshold) {
        ReputationHudOverlay.show(faction, oldValue, newValue, benefitThreshold);
    }

    public static void handleTradeReputation(Faction faction, int reputation, int discountPercent) {
        ClientReputation.setTradeOverlay(faction, reputation, discountPercent);
    }

    public static void handleTogglePopups(byte mode) {
        boolean enabled = SolarsMobsClientConfig.REPUTATION_POPUPS.get();
        boolean next = switch (mode) {
            case TogglePopupsPacket.ON -> true;
            case TogglePopupsPacket.OFF -> false;
            default -> !enabled;
        };
        SolarsMobsClientConfig.REPUTATION_POPUPS.set(next);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.translatable(
                    next ? "command.solarsmobs.popups.on" : "command.solarsmobs.popups.off"), true);
        }
    }
}
