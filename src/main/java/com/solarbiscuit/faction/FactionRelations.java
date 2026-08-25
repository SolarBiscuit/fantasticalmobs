package com.solarbiscuit.faction;

import com.solarbiscuit.compat.curios.CuriosCompat;
import com.solarbiscuit.entity.femboy.FemboyEntity;
import com.solarbiscuit.entity.thief.ThiefEntity;
import com.solarbiscuit.registry.ModItems;
import com.solarbiscuit.reputation.ReputationService;
import com.solarbiscuit.reputation.ReputationThresholds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.UUID;

/**
 * Shared targeting rules for factioned mobs. Keep mob AI thin; put reusable policy here.
 * Reputation (+500 never attacked, -500 hunt-on-sight for combatants) is applied here so
 * future {@link Factioned} mobs inherit it automatically.
 */
public final class FactionRelations {
    private static final List<Faction> HOLY_ENEMIES = List.of(Faction.EVIL, Faction.DEMONIC, Faction.MAGIC);
    private static final List<Faction> NATURE_ENEMIES = List.of(Faction.EVIL, Faction.DEMONIC);
    private static final List<Faction> MAGIC_ENEMIES = List.of(Faction.EVIL, Faction.DEMONIC, Faction.HOLY);
    private static final List<Faction> EVIL_ENEMIES = List.of(Faction.NATURE, Faction.MAGIC, Faction.HOLY);
    private static final List<Faction> VIRTUE_ENEMIES = List.of(Faction.EVIL);
    private static final List<Faction> DEMONIC_ENEMIES = List.of(Faction.HOLY);
    private static final List<Faction> NONE = List.of();

    private FactionRelations() {}

    public static List<Faction> enemiesOf(Faction faction) {
        return switch (faction) {
            case HOLY -> HOLY_ENEMIES;
            case NATURE -> NATURE_ENEMIES;
            case MAGIC -> MAGIC_ENEMIES;
            case EVIL -> EVIL_ENEMIES;
            case VIRTUE -> VIRTUE_ENEMIES;
            case DEMONIC -> DEMONIC_ENEMIES;
            case NEUTRAL, ENDER -> NONE;
        };
    }

    public static boolean isMaxAlly(Player player, Faction faction) {
        return ReputationThresholds.isMaxAlly(ReputationService.get(player, faction));
    }

    public static boolean isMortalEnemy(Player player, Faction faction) {
        return ReputationThresholds.isMortalEnemy(ReputationService.get(player, faction));
    }

    /** +500: this faction never attacks the player, even if provoked. */
    public static boolean cannotAttackPlayer(Factioned mob, LivingEntity target) {
        return target instanceof Player player && isMaxAlly(player, mob.getFaction());
    }

    /**
     * -500: combatants attack on sight. Virtue never hunts players (traders refuse instead).
     */
    public static boolean shouldHuntPlayer(Factioned mob, Player player) {
        if (mob.getFaction() == Faction.VIRTUE) {
            return false;
        }
        if (isMaxAlly(player, mob.getFaction())) {
            return false;
        }
        return isMortalEnemy(player, mob.getFaction());
    }

    public static boolean mayTargetPlayer(Factioned mob, Player player) {
        if (cannotAttackPlayer(mob, player)) {
            return false;
        }
        return true;
    }

    public static boolean hasThievesGuildProtection(LivingEntity entity) {
        Item necklace = ModItems.THIEVES_GUILD_NECKLACE.get();
        return isHolding(entity, necklace) || CuriosCompat.isEquipped(entity, necklace);
    }

    public static boolean hasHolyCross(LivingEntity entity) {
        return isHolding(entity, ModItems.HOLY_CROSS.get())
                || CuriosCompat.isEquipped(entity, ModItems.HOLY_CROSS.get());
    }

    public static boolean hasSacredEnderRing(LivingEntity entity) {
        Item ring = ModItems.SACRED_ENDER_RING.get();
        return isHolding(entity, ring) || CuriosCompat.isEquipped(entity, ring);
    }

    private static boolean isHolding(LivingEntity entity, Item item) {
        return entity.getMainHandItem().is(item) || entity.getOffhandItem().is(item);
    }

    /** Evil thieves ignore necklace wearers until provoked, and never hunt +500 allies. */
    public static boolean thiefShouldHuntPlayer(Player player) {
        if (isMaxAlly(player, Faction.EVIL)) {
            return false;
        }
        if (isMortalEnemy(player, Faction.EVIL)) {
            return true;
        }
        return !hasThievesGuildProtection(player);
    }

    public static boolean isHolyFoe(LivingEntity target) {
        if (!(target instanceof Factioned factioned)) {
            return false;
        }
        Faction faction = factioned.getFaction();
        return faction == Faction.EVIL || faction == Faction.DEMONIC || faction == Faction.MAGIC;
    }

    public static boolean isNatureFoe(LivingEntity target) {
        return isFaction(target, Faction.EVIL, Faction.DEMONIC);
    }

    public static boolean isMagicFoe(LivingEntity target) {
        return isFaction(target, Faction.EVIL, Faction.DEMONIC, Faction.HOLY);
    }

    public static boolean isEvilFoe(LivingEntity target) {
        return isFaction(target, Faction.NATURE, Faction.MAGIC);
    }

    private static boolean isFaction(LivingEntity target, Faction... factions) {
        if (!(target instanceof Factioned factioned)) {
            return false;
        }
        Faction faction = factioned.getFaction();
        for (Faction candidate : factions) {
            if (faction == candidate) {
                return true;
            }
        }
        return false;
    }

    /** Vanilla-style hostiles (zombies, skeletons, etc.), excluding other Solar's Mobs friendlies. */
    public static boolean isMonsterFoe(LivingEntity target) {
        if (target == null || target instanceof Player || !target.isAlive()) {
            return false;
        }
        if (target instanceof Factioned factioned) {
            Faction faction = factioned.getFaction();
            return faction == Faction.EVIL || faction == Faction.DEMONIC;
        }
        return target instanceof net.minecraft.world.entity.monster.Enemy;
    }

    public static boolean sameOwner(LivingEntity a, LivingEntity b) {
        UUID ownerA = ownerId(a);
        UUID ownerB = ownerId(b);
        return ownerA != null && ownerA.equals(ownerB);
    }

    private static UUID ownerId(LivingEntity entity) {
        if (entity instanceof OwnableEntity ownable) {
            return ownable.getOwnerUUID();
        }
        return null;
    }

    /**
     * Untamed femboy = Virtue. Tamed = Neutral to everyone except the owner (never fights owner).
     */
    public static Faction femboyFaction(FemboyEntity femboy) {
        return femboy.isTame() ? Faction.NEUTRAL : Faction.VIRTUE;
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
        if (femboyFaction(femboy) == Faction.VIRTUE && attacker instanceof Player) {
            return false;
        }
        if (attacker instanceof TamableAnimal other && other.isTame() && sameOwner(femboy, other)) {
            return false;
        }
        return true;
    }

    /**
     * Proactive / assist targeting for femboys (not retaliation).
     * Respects thieves-guild necklace: don't pick fights with thieves while the owner is protected.
     */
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
