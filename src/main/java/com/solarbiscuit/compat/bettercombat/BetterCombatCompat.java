package com.solarbiscuit.compat.bettercombat;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.config.SolarsMobsCompatConfig;
import com.solarbiscuit.ratlib.compat.BetterMobCombat;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * Re-applies RatLib's Better Mob Combat blacklist when compatibility.betterCombat changes.
 * The toggle itself is registered in {@link SolarsMobs}.
 */
@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class BetterCombatCompat {
    private BetterCombatCompat() {}

    @SubscribeEvent
    public static void onConfigLoading(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == SolarsMobsCompatConfig.SPEC) {
            BetterMobCombat.applyOnServerThread();
        }
    }

    @SubscribeEvent
    public static void onConfigReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == SolarsMobsCompatConfig.SPEC) {
            BetterMobCombat.applyOnServerThread();
        }
    }
}
