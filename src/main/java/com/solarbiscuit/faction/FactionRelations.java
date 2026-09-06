package com.solarbiscuit.faction;

import com.solarbiscuit.compat.curios.CuriosCompat;
import com.solarbiscuit.entity.femboy.FemboyEntity;
import com.solarbiscuit.entity.thief.ThiefEntity;
import com.solarbiscuit.ratrep.faction.Factioned;
import com.solarbiscuit.ratrep.faction.Factions;
import com.solarbiscuit.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * Solar's Mobs item-protection and femboy rules on top of RatRep's faction matrix.
 */
public final class FactionRelations {
    private FactionRelations() {}

    public static List<ResourceLocation> enemiesOf(ResourceLocation faction) {
        return com.solarbiscuit.ratrep.faction.FactionRelations.enemiesOf(faction);
    }

    public static boolean cannotAttackPlayer(Factioned mob, LivingEntity target) {
        return com.solarbiscuit.ratrep.faction.FactionRelations.cannotAttackPlayer(mob, target);
    }

    public static boolean shouldHuntPlayer(Factioned mob, Player player) {
        return com.solarbiscuit.ratrep.faction.FactionRelations.shouldHuntPlayer(mob, player);
    }

    public static boolean isHolyFoe(LivingEntity target) {
        return com.solarbiscuit.ratrep.faction.FactionRelations.isFoeOf(Factions.HOLY, target);
    }

    public static boolean isNatureFoe(LivingEntity target) {
        return com.solarbiscuit.ratrep.faction.FactionRelations.isFoeOf(Factions.NATURE, target);
    }

    public static boolean isMagicFoe(LivingEntity target) {
        return com.solarbiscuit.ratrep.faction.FactionRelations.isFoeOf(Factions.MAGIC, target);
    }

    public static boolean isEvilFoe(LivingEntity target) {
        return com.solarbiscuit.ratrep.faction.FactionRelations.isFoeOf(Factions.EVIL, target);
    }

    public static boolean isMonsterFoe(LivingEntity target) {
        if (target == null || target instanceof Player || !target.isAlive()) {
            return false;
        }
        if (target instanceof Factioned factioned) {
            ResourceLocation faction = factioned.getFactionId();
            return Factions.EVIL.equals(faction) || Factions.DEMONIC.equals(faction);
        }
        return target instanceof Enemy;
    }

    public static boolean sameOwner(LivingEntity a, LivingEntity b) {
        return com.solarbiscuit.ratrep.faction.FactionRelations.sameOwner(a, b);
    }

    public static boolean hasThievesGuildProtection(LivingEntity entity) {
        Item necklace = ModItems.THIEVES_GUILD_NECKLACE.get();
        return com.solarbiscuit.ratrep.faction.FactionRelations.isHolding(entity, necklace)
                || CuriosCompat.isEquipped(entity, necklace);
    }

    public static boolean hasHolyCross(LivingEntity entity) {
        Item cross = ModItems.HOLY_CROSS.get();
        return com.solarbiscuit.ratrep.faction.FactionRelations.isHolding(entity, cross)
                || CuriosCompat.isEquipped(entity, cross);
    }

    public static boolean hasSacredEnderRing(LivingEntity entity) {
        Item ring = ModItems.SACRED_ENDER_RING.get();
        return com.solarbiscuit.ratrep.faction.FactionRelations.isHolding(entity, ring)
                || CuriosCompat.isEquipped(entity, ring);
    }

    public static boolean thiefShouldHuntPlayer(Player player) {
        if (com.solarbiscuit.ratrep.faction.FactionRelations.isMaxAlly(player, Factions.EVIL)) {
            return false;
        }
        if (com.solarbiscuit.ratrep.faction.FactionRelations.isMortalEnemy(player, Factions.EVIL)) {
            return true;
        }
        return !hasThievesGuildProtection(player);
    }

    public static ResourceLocation femboyFaction(FemboyEntity femboy) {
        return femboy.isTame() ? Factions.NEUTRAL : Factions.VIRTUE;
    }

    public static boolean canFemboyRetaliate(FemboyEntity femboy, LivingEntity attacker) {
        if (attacker == null || !attacker.isAlive()) {
            return false;
        }
        if (femboy.isOwnedBy(attacker)) {
            return false;
        }
        if (attacker instanceof Player player && cannotAttackPlayer(femboy, player)) {
            return false;
        }
        if (Factions.VIRTUE.equals(femboyFaction(femboy)) && attacker instanceof Player) {
            return false;
        }
        if (attacker instanceof TamableAnimal other && other.isTame() && sameOwner(femboy, other)) {
            return false;
        }
        return true;
    }

    public static boolean canFemboyTarget(FemboyEntity femboy, LivingEntity target) {
        if (target == null || !target.isAlive() || target instanceof Player) {
            return false;
        }
        if (target instanceof TamableAnimal other && other.isTame() && sameOwner(femboy, other)) {
            return false;
        }
        if (target instanceof ThiefEntity
                && femboy.isTame()
                && femboy.getOwner() instanceof Player owner
                && hasThievesGuildProtection(owner)
                && owner.getLastHurtByMob() != target
                && femboy.getLastHurtByMob() != target) {
            return false;
        }
        return true;
    }
}
