package com.solarbiscuit.command;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.compat.ratrep.RatRepCompat;
import com.solarbiscuit.config.MobId;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ModCommands {
    private ModCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("solarsmobs")
                .then(Commands.literal("help").executes(ModCommands::help));
        RatRepCompat.addCommands(root);
        dispatcher.register(root);

        // /fanmob debug [all|<mob>]: loaded entity counts, ops only.
        dispatcher.register(Commands.literal("fanmob")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("debug")
                        .executes(ctx -> debugCounts(ctx, "all"))
                        .then(Commands.argument("mob", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(debugTargets(), builder))
                                .executes(ctx -> debugCounts(ctx, StringArgumentType.getString(ctx, "mob"))))));
    }

    private static List<String> debugTargets() {
        List<String> targets = new ArrayList<>();
        targets.add("all");
        for (MobId id : MobId.values()) {
            targets.add(id.path());
        }
        return targets;
    }

    /** Counts FantasticalMobs entities in loaded chunks: every mob, or one mob per dimension. */
    private static int debugCounts(CommandContext<CommandSourceStack> ctx, String target) {
        MobId only = null;
        if (!"all".equals(target)) {
            for (MobId id : MobId.values()) {
                if (id.path().equals(target)) {
                    only = id;
                }
            }
            if (only == null) {
                ctx.getSource().sendFailure(Component.translatable("command.solarsmobs.debug.unknown",
                        target, String.join(", ", debugTargets())));
                return 0;
            }
        }
        EnumMap<MobId, Integer> totals = new EnumMap<>(MobId.class);
        Map<ResourceLocation, Integer> perDimension = new LinkedHashMap<>();
        for (ServerLevel level : ctx.getSource().getServer().getAllLevels()) {
            int inLevel = 0;
            for (Entity entity : level.getAllEntities()) {
                MobId id = MobId.of(entity.getType());
                if (id == null || (only != null && id != only)) {
                    continue;
                }
                totals.merge(id, 1, Integer::sum);
                inLevel++;
            }
            perDimension.put(level.dimension().location(), inLevel);
        }
        int total = totals.values().stream().mapToInt(Integer::intValue).sum();
        if (only != null) {
            Component name = Component.translatable("entity.solarsmobs." + only.path());
            ctx.getSource().sendSuccess(() -> Component.translatable("command.solarsmobs.debug.mob", name, total), false);
            perDimension.forEach((dimension, count) -> ctx.getSource().sendSuccess(() ->
                    Component.translatable("command.solarsmobs.debug.entry", dimension.toString(), count), false));
            return total;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("command.solarsmobs.debug.header", total), false);
        for (MobId id : MobId.values()) {
            int count = totals.getOrDefault(id, 0);
            Component name = Component.translatable("entity.solarsmobs." + id.path());
            ctx.getSource().sendSuccess(() -> Component.translatable("command.solarsmobs.debug.entry", name, count), false);
        }
        return total;
    }

    private static int help(CommandContext<CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(() -> Component.translatable("command.solarsmobs.help"), false);
        return 1;
    }
}
