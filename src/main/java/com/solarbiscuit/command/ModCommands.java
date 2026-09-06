package com.solarbiscuit.command;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.ratrep.RatRep;
import com.solarbiscuit.ratrep.command.ReputationScoreboards;
import com.solarbiscuit.ratrep.faction.Faction;
import com.solarbiscuit.ratrep.faction.FactionRegistry;
import com.solarbiscuit.ratrep.network.TogglePopupsPacket;
import com.solarbiscuit.ratrep.reputation.ReputationService;
import com.solarbiscuit.ratrep.reputation.ReputationThresholds;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ModCommands {
    private static final DynamicCommandExceptionType UNKNOWN_FACTION =
            new DynamicCommandExceptionType(name -> Component.translatable("command.solarsmobs.unknown_faction", name));

    private static final SuggestionProvider<CommandSourceStack> FACTIONS = (ctx, builder) ->
            SharedSuggestionProvider.suggest(
                    FactionRegistry.all().stream().map(faction -> faction.id().toString()), builder);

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
                                .then(Commands.argument("faction", ResourceLocationArgument.id()).suggests(FACTIONS)
                                        .then(Commands.argument("amount", IntegerArgumentType.integer())
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(ctx -> mutate(ctx, Mutate.ADD))))))
                        .then(Commands.literal("subtract")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("faction", ResourceLocationArgument.id()).suggests(FACTIONS)
                                        .then(Commands.argument("amount", IntegerArgumentType.integer())
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(ctx -> mutate(ctx, Mutate.SUBTRACT))))))
                        .then(Commands.literal("set")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("faction", ResourceLocationArgument.id()).suggests(FACTIONS)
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
        RatRep.NETWORK.sendTo(player, new TogglePopupsPacket(mode));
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
        ResourceLocation factionId = parseFaction(ResourceLocationArgument.getId(ctx, "faction"));
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int result = switch (mode) {
            case ADD -> ReputationService.adjust(target, factionId, amount);
            case SUBTRACT -> ReputationService.adjust(target, factionId, -amount);
            case SET -> ReputationService.set(target, factionId, amount);
        };
        ctx.getSource().sendSuccess(() -> Component.translatable("command.solarsmobs.reputation.set",
                target.getName(), ReputationThresholds.factionName(factionId), result), true);
        return 1;
    }

    private static ResourceLocation parseFaction(ResourceLocation id) throws CommandSyntaxException {
        Faction faction = FactionRegistry.get(id);
        if (faction == null && id.getNamespace().equals("minecraft")) {
            faction = FactionRegistry.get(RatRep.id(id.getPath()));
            if (faction != null) {
                return faction.id();
            }
        }
        if (faction == null) {
            throw UNKNOWN_FACTION.create(id.toString());
        }
        return id;
    }

    private enum Mutate {
        ADD, SUBTRACT, SET
    }
}
