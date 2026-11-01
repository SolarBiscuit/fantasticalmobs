package com.solarbiscuit.entity;

import com.solarbiscuit.SolarsMobs;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Server-side count of loaded Dragon Knights and Wasteland Scavengers. Goals that Solar's Mobs adds
 * to every vanilla monster check this first and skip their area scans while none are loaded, which
 * is nearly always (both mobs are very rare). Server thread only; all levels tick on it.
 */
@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SolarPresence {
    private static int dragonKnights;
    private static int scavengers;

    private SolarPresence() {}

    public static boolean anyDragonKnights() {
        return dragonKnights > 0;
    }

    public static boolean anyScavengers() {
        return scavengers > 0;
    }

    /** Call from onAddedToWorld (+1) / onRemovedFromWorld (-1). */
    public static void dragonKnight(Entity entity, int delta) {
        if (!entity.level().isClientSide) {
            dragonKnights = Math.max(0, dragonKnights + delta);
        }
    }

    public static void scavenger(Entity entity, int delta) {
        if (!entity.level().isClientSide) {
            scavengers = Math.max(0, scavengers + delta);
        }
    }

    // Levels closing on shutdown don't report every entity as removed; start each server at zero.
    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        dragonKnights = 0;
        scavengers = 0;
    }
}
