package com.solarbiscuit.command;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.faction.Faction;
import com.solarbiscuit.reputation.PlayerReputation;
import com.solarbiscuit.reputation.ReputationService;
import com.solarbiscuit.reputation.ReputationThresholds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ReputationScoreboards {
    private static final String OBJECTIVE_ID = "sm_rep";
    private static final int DISPLAY_TICKS = 260;
    private static final Map<UUID, Integer> REMAINING = new ConcurrentHashMap<>();

    private ReputationScoreboards() {}

    public static Component summary(ServerPlayer target) {
        MutableComponent text = Component.empty();
        for (Faction faction : Faction.values()) {
            int value = ReputationService.get(target, faction);
            text.append(ReputationThresholds.factionName(faction).copy().withStyle(styleFor(value)))
                    .append(Component.literal(": " + value).withStyle(styleFor(value)))
                    .append(Component.literal("\n"));
        }
        return text;
    }

    public static void show(ServerPlayer viewer, ServerPlayer target) {
        Scoreboard board = new Scoreboard();
        Objective objective = board.addObjective(
                OBJECTIVE_ID,
                ObjectiveCriteria.DUMMY,
                Component.translatable("command.solarsmobs.reputation.sidebar", target.getName()),
                ObjectiveCriteria.RenderType.INTEGER);
        viewer.connection.send(new ClientboundSetObjectivePacket(objective, ClientboundSetObjectivePacket.METHOD_ADD));
        for (Faction faction : Faction.values()) {
            int value = ReputationService.get(target, faction);
            String entry = colorCode(value) + faction.name().charAt(0)
                    + faction.name().substring(1).toLowerCase(Locale.ROOT);
            if (entry.length() > 40) {
                entry = entry.substring(0, 40);
            }
            viewer.connection.send(new ClientboundSetScorePacket(
                    ServerScoreboard.Method.CHANGE, OBJECTIVE_ID, entry, value));
        }
        viewer.connection.send(new ClientboundSetDisplayObjectivePacket(Scoreboard.DISPLAY_SLOT_SIDEBAR, objective));
        REMAINING.put(viewer.getUUID(), DISPLAY_TICKS);
    }

    public static void hide(ServerPlayer viewer) {
        Scoreboard board = new Scoreboard();
        Objective objective = board.addObjective(
                OBJECTIVE_ID,
                ObjectiveCriteria.DUMMY,
                Component.literal("Reputation"),
                ObjectiveCriteria.RenderType.INTEGER);
        viewer.connection.send(new ClientboundSetDisplayObjectivePacket(Scoreboard.DISPLAY_SLOT_SIDEBAR, null));
        viewer.connection.send(new ClientboundSetObjectivePacket(objective, ClientboundSetObjectivePacket.METHOD_REMOVE));
        REMAINING.remove(viewer.getUUID());
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        Iterator<Map.Entry<UUID, Integer>> it = REMAINING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> entry = it.next();
            int left = entry.getValue() - 1;
            if (left <= 0) {
                ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
                it.remove();
                if (player != null) {
                    hide(player);
                }
            } else {
                entry.setValue(left);
            }
        }
    }

    public static Style styleFor(int value) {
        if (value >= PlayerReputation.MAX) {
            return Style.EMPTY.withColor(ChatFormatting.GOLD);
        }
        if (value > 250) {
            return Style.EMPTY.withColor(ChatFormatting.DARK_GREEN);
        }
        if (value > 0) {
            return Style.EMPTY.withColor(ChatFormatting.GREEN);
        }
        if (value == 0) {
            return Style.EMPTY.withColor(ChatFormatting.WHITE);
        }
        if (value <= PlayerReputation.MIN) {
            return Style.EMPTY.withColor(ChatFormatting.DARK_RED);
        }
        if (value <= -250) {
            return Style.EMPTY.withColor(TextColor.fromRgb(0xE53935));
        }
        return Style.EMPTY.withColor(TextColor.fromRgb(0xFF8888));
    }

    private static String colorCode(int value) {
        if (value >= PlayerReputation.MAX) {
            return ChatFormatting.GOLD.toString();
        }
        if (value > 250) {
            return ChatFormatting.DARK_GREEN.toString();
        }
        if (value > 0) {
            return ChatFormatting.GREEN.toString();
        }
        if (value == 0) {
            return ChatFormatting.WHITE.toString();
        }
        if (value <= PlayerReputation.MIN) {
            return ChatFormatting.DARK_RED.toString();
        }
        if (value <= -250) {
            return ChatFormatting.RED.toString();
        }
        return ChatFormatting.RED.toString();
    }
}
