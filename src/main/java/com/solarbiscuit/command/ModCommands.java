package com.solarbiscuit.command;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.faction.Faction;
import com.solarbiscuit.network.ModNetwork;
import com.solarbiscuit.network.TogglePopupsPacket;
import com.solarbiscuit.reputation.ReputationService;
import com.solarbiscuit.reputation.ReputationThresholds;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;
import java.util.Locale;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ModCommands {
    private static final DynamicCommandExceptionType UNKNOWN_FACTION =
            new DynamicCommandExceptionType(name -> Component.translatable("command.solarsmobs.unknown_faction", name));

    private static final SuggestionProvider<CommandSourceStack> FACTIONS = (ctx, builder) ->
            SharedSuggestionProvider.suggest(
                    Arrays.stream(Faction.values()).map(f -> f.name().toLowerCase(Locale.ROOT)), builder);

    private ModCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("solarsmobs")
                .then(Commands.literal("help").executes(ModCommands::help))
                .then(Commands.literal("popups")
                        .executes(ctx -> popups(ctx, TogglePopupsPacket.TOGGLE))
                        .then(Commands.literal("on").executes(ctx -> popups(ctx, TogglePopupsPacket.ON)))
                        .then(Commands.literal("off").executes(ctx -> popups(ctx, TogglePopupsPacket.OFF)))
                        .then(Commands.literal("toggle").executes(ctx -> popups(ctx, TogglePopupsPacket.TOGGLE))))
                .then(Commands.literal("reputation")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ModCommands::showReputation))
                        .then(Commands.literal("add")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("faction", StringArgumentType.word()).suggests(FACTIONS)
                                        .then(Commands.argument("amount", IntegerArgumentType.integer())
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(ctx -> mutate(ctx, Mutate.ADD))))))
                        .then(Commands.literal("subtract")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("faction", StringArgumentType.word()).suggests(FACTIONS)
                                        .then(Commands.argument("amount", IntegerArgumentType.integer())
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(ctx -> mutate(ctx, Mutate.SUBTRACT))))))
                        .then(Commands.literal("set")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("faction", StringArgumentType.word()).suggests(FACTIONS)
                                        .then(Commands.argument("amount", IntegerArgumentType.integer())
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(ctx -> mutate(ctx, Mutate.SET))))))
                        .then(Commands.literal("reset")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ModCommands::resetAll)))));
    }

    private static int help(CommandContext<CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(() -> Component.translatable("command.solarsmobs.help"), false);
        return 1;
    }

    private static int popups(CommandContext<CommandSourceStack> ctx, byte mode) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ModNetwork.sendTo(player, new TogglePopupsPacket(mode));
        ctx.getSource().sendSuccess(() -> Component.translatable("command.solarsmobs.popups.sent"), false);
        return 1;
    }

    private static int showReputation(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        CommandSourceStack source = ctx.getSource();
        Component summary = ReputationScoreboards.summary(target);
        source.sendSuccess(() -> Component.translatable("command.solarsmobs.reputation.header", target.getName())
                .append(Component.literal("\n")).append(summary), true);
        if (source.getEntity() instanceof ServerPlayer viewer) {
            ReputationScoreboards.show(viewer, target);
        }
        return 1;
    }

    private static int resetAll(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        ReputationService.resetAll(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.solarsmobs.reputation.reset", target.getName()), true);
        return 1;
    }

    private static int mutate(CommandContext<CommandSourceStack> ctx, Mutate mode) throws CommandSyntaxException {
        Faction faction = parseFaction(StringArgumentType.getString(ctx, "faction"));
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int result = switch (mode) {
            case ADD -> ReputationService.adjust(target, faction, amount);
            case SUBTRACT -> ReputationService.adjust(target, faction, -amount);
            case SET -> ReputationService.set(target, faction, amount);
        };
        ctx.getSource().sendSuccess(() -> Component.translatable("command.solarsmobs.reputation.set",
                target.getName(), ReputationThresholds.factionName(faction), result), true);
        return 1;
    }

    private static Faction parseFaction(String raw) throws CommandSyntaxException {
        try {
            return Faction.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            throw UNKNOWN_FACTION.create(raw);
        }
    }

    private enum Mutate {
        ADD, SUBTRACT, SET
    }
}
