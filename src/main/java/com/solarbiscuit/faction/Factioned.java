package com.solarbiscuit.faction;

/**
 * Marks a Solar's Mobs entity as belonging to a {@link Faction}.
 * New mobs should implement this and rely on {@link FactionRelations} for targeting.
 * Kill reputation uses this automatically (default -2 / +2). Register a unique profile in
 * {@code ReputationKillProfiles} only when that default is wrong.
 */
public interface Factioned {
    Faction getFaction();
}
