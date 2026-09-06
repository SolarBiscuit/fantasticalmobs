package com.solarbiscuit.world;

import net.minecraft.world.entity.AgeableMob;

/**
 * Shared pack metadata for milliner/templar natural spawns.
 * Extends {@link AgeableMob.AgeableMobGroupData} so villager-like mobs
 * (milliners) can still call {@code super.finalizeSpawn} without a ClassCastException.
 */
public final class SolarPackSpawnData extends AgeableMob.AgeableMobGroupData {
    public boolean leaderSpawned;

    public SolarPackSpawnData() {
        super(false);
    }
}
