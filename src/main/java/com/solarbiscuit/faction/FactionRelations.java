package com.solarbiscuit.faction;

import com.solarbiscuit.compat.curios.CuriosCompat;
import com.solarbiscuit.compat.ratrep.RatRepCompat;
import com.solarbiscuit.ratlib.entity.EntityRelations;
import com.solarbiscuit.ratlib.faction.Factioned;
import com.solarbiscuit.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import com.solarbiscuit.entity.thief.ThiefEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * Solar's Mobs item-protection rules on top of RatRep's faction matrix.
 */
public final class FactionRelations {
    private FactionRelations() {}

    public static List<ResourceLocation> enemiesOf(ResourceLocation faction) {
        return RatRepCompat.enemiesOf(faction);
    }

    public static boolean cannotAttackPlayer(Factioned mob, LivingEntity target) {
        return RatRepCompat.cannotAttackPlayer(mob, target);
    }

    public static boolean shouldHuntPlayer(Factioned mob, Player player) {
        return RatRepCompat.shouldHuntPlayer(mob, player);
    }

    public static boolean isAetherFoe(LivingEntity target) {
        return RatRepCompat.isFoeOf(FactionIds.AETHER, target);
    }

    public static boolean isNatureFoe(LivingEntity target) {
        return RatRepCompat.isFoeOf(FactionIds.NATURE, target);
    }

    public static boolean isMagicFoe(LivingEntity target) {
        return RatRepCompat.isFoeOf(FactionIds.MAGIC, target);
    }

    public static boolean isEvilFoe(LivingEntity target) {
        return RatRepCompat.isFoeOf(FactionIds.EVIL, target);
    }

    public static boolean isMonsterFoe(LivingEntity target) {
        if (target == null || target instanceof Player || !target.isAlive()) {
            return false;
        }
        if (target instanceof Factioned factioned) {
            ResourceLocation faction = factioned.getFactionId();
            return FactionIds.EVIL.equals(faction) || FactionIds.NETHER.equals(faction);
        }
        return target instanceof Enemy;
    }

    public static boolean sameOwner(LivingEntity a, LivingEntity b) {
        return EntityRelations.sameOwner(a, b);
    }

    public static boolean hasThievesGuildProtection(LivingEntity entity) {
        Item necklace = ModItems.THIEVES_GUILD_NECKLACE.get();
        return EntityRelations.isHolding(entity, necklace)
                || CuriosCompat.isEquipped(entity, necklace);
    }

    public static boolean hasHolyCross(LivingEntity entity) {
        Item cross = ModItems.HOLY_CROSS.get();
        return EntityRelations.isHolding(entity, cross)
                || CuriosCompat.isEquipped(entity, cross);
    }

    public static boolean hasSacredEnderRing(LivingEntity entity) {
        Item ring = ModItems.SACRED_ENDER_RING.get();
        return EntityRelations.isHolding(entity, ring)
                || CuriosCompat.isEquipped(entity, ring);
    }

    /**
     * A tamed mob leaves Thieves alone while its owner wears the Thieves Guild necklace, unless the
     * Thief started a fight with either of them. Registered as a RatLib target rule.
     */
    public static boolean thiefSparedFor(Mob attacker, LivingEntity target) {
        return target instanceof ThiefEntity
                && attacker instanceof TamableAnimal pet
                && pet.isTame()
                && pet.getOwner() instanceof Player owner
                && hasThievesGuildProtection(owner)
                && owner.getLastHurtByMob() != target
                && attacker.getLastHurtByMob() != target;
    }

    public static boolean thiefShouldHuntPlayer(Player player) {
        if (RatRepCompat.isMaxAlly(player, FactionIds.EVIL)) {
            return false;
        }
        if (RatRepCompat.isMortalEnemy(player, FactionIds.EVIL)) {
            return true;
        }
        return !hasThievesGuildProtection(player);
    }
}
