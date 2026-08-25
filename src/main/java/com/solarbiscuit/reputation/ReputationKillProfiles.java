package com.solarbiscuit.reputation;

import com.solarbiscuit.entity.arborist.ArboristEntity;
import com.solarbiscuit.faction.Faction;
import com.solarbiscuit.faction.FactionRelations;
import com.solarbiscuit.faction.Factioned;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Kill reputation deltas. Register a special case here only when a mob is not the default
 * (-2 with its own faction, +2 with each enemy faction). Virtue kills always grant Evil +10
 * instead of +2. Arborists also lower Nature by 10.
 */
public final class ReputationKillProfiles {
    private ReputationKillProfiles() {}

    public static void apply(Player killer, LivingEntity victim) {
        if (!(victim instanceof Factioned factioned)) {
            return;
        }
        Faction faction = factioned.getFaction();
        if (victim instanceof ArboristEntity) {
            ReputationService.adjust(killer, Faction.VIRTUE, -2);
            ReputationService.adjust(killer, Faction.NATURE, -10);
            ReputationService.adjust(killer, Faction.EVIL, +10);
            return;
        }
        if (faction == Faction.VIRTUE) {
            ReputationService.adjust(killer, Faction.VIRTUE, -2);
            ReputationService.adjust(killer, Faction.EVIL, +10);
            return;
        }
        ReputationService.adjust(killer, faction, -2);
        for (Faction enemy : FactionRelations.enemiesOf(faction)) {
            ReputationService.adjust(killer, enemy, +2);
        }
    }
}
