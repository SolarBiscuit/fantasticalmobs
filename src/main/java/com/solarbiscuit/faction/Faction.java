package com.solarbiscuit.faction;

/**
 * High-level stance toward players / other factions.
 * Future mobs should pick one of these and rely on {@link FactionRelations} for targeting.
 * When adding a constant: add a {@code FactionHudTheme} case, a GUI icon at
 * {@code textures/gui/reputation/<lowercase>.png}, and advancement JSON
 * {@code data/solarsmobs/advancements/reputation/true_ally_<lowercase>.json}.
 */
public enum Faction {
    /** Never initiates on players; never retaliates when hit by a player. */
    VIRTUE,
    /** Never initiates on players; retaliates when attacked first. */
    NEUTRAL,
    /** Hostile on sight (vanilla monster behavior). */
    EVIL,
    /** Neutral to players unless provoked; hostile to {@link #EVIL}, {@link #DEMONIC}, and {@link #MAGIC}. */
    HOLY,
    /** Opposed to {@link #HOLY}. */
    DEMONIC,
    /** Neutral until provoked; pack-aggros like zombified piglins. */
    ENDER,
    /** Neutral to players; fights {@link #EVIL} / {@link #DEMONIC} only. Vanilla monsters never attack. */
    NATURE,
    /** Neutral to players until provoked; fights {@link #EVIL}, {@link #DEMONIC}, and {@link #HOLY}. */
    MAGIC
}
