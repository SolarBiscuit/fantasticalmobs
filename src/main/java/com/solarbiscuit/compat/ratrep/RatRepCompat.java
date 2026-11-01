package com.solarbiscuit.compat.ratrep;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.solarbiscuit.ratlib.compat.Mods;
import com.solarbiscuit.ratlib.faction.Factioned;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Soft RatRep bridge. Safe when RatRep is absent at runtime.
 */
public final class RatRepCompat {
    public static final String MOD_ID = "ratrep";

    private RatRepCompat() {}

    public static boolean isLoaded() {
        return Mods.loaded(MOD_ID);
    }

    public static void init() {
        if (isLoaded()) {
            RatRepAccess.init();
        }
    }

    public static void addCommands(LiteralArgumentBuilder<CommandSourceStack> root) {
        if (isLoaded()) {
            RatRepAccess.addCommands(root);
        }
    }

    public static List<ResourceLocation> enemiesOf(ResourceLocation faction) {
        return isLoaded() ? RatRepAccess.enemiesOf(faction) : List.of();
    }

    public static boolean cannotAttackPlayer(Factioned mob, LivingEntity target) {
        return isLoaded() && RatRepAccess.cannotAttackPlayer(mob, target);
    }

    public static boolean shouldHuntPlayer(Factioned mob, Player player) {
        return isLoaded() && RatRepAccess.shouldHuntPlayer(mob, player);
    }

    public static boolean isFoeOf(ResourceLocation faction, LivingEntity target) {
        return isLoaded() && RatRepAccess.isFoeOf(faction, target);
    }

    public static boolean isMaxAlly(Player player, ResourceLocation faction) {
        return isLoaded() && RatRepAccess.isMaxAlly(player, faction);
    }

    public static boolean isMortalEnemy(Player player, ResourceLocation faction) {
        return isLoaded() && RatRepAccess.isMortalEnemy(player, faction);
    }

    public static int adjust(Player player, ResourceLocation faction, int delta) {
        return isLoaded() ? RatRepAccess.adjust(player, faction, delta) : 0;
    }
}
