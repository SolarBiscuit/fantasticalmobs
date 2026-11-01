package com.solarbiscuit.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SolarsMobsCompatConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue CURIOS;
    public static final ForgeConfigSpec.BooleanValue RAT_CURRENCY;
    public static final ForgeConfigSpec.BooleanValue BETTER_COMBAT;
    public static final ForgeConfigSpec.BooleanValue DRAGON_MOUNTS_LEGACY;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Optional mod compatibility toggles. Lives in config/SolConfig/solarsmobs/compatibility.toml.")
                .push("compatibility");
        // Curios slots for trinkets when Curios is installed. Default true.
        CURIOS = builder.comment("When enabled and Curios is installed, Solar's Mobs trinkets use Curios. Default true.")
                .define("curios", true);
        // Rat Currency coins on trades when that mod is installed. Default true.
        RAT_CURRENCY = builder.comment("When enabled and Rat Currency is installed, traders use coins. When disabled, ingot and emerald fallbacks are used instead. Default true.")
                .define("ratCurrency", true);
        // Better Combat attack animations on Solar's Mobs via Better Mob Combat (and Better Mob Combat Fix / bmcfix, used with Better Combat 1.9.0). Default true.
        BETTER_COMBAT = builder.comment("When enabled, Better Combat attack animations apply to Solar's Mobs through Better Mob Combat (and Better Mob Combat Fix / bmcfix with Better Combat 1.9.0). When disabled, every solarsmobs entity is blacklisted in Better Mob Combat so they keep vanilla humanoid poses. Default true.")
                .define("betterCombat", true);
        DRAGON_MOUNTS_LEGACY = builder.comment("When enabled and Dragon Mounts: Legacy is installed, Dragon Knights may drop a dragon egg and Dragon Claws can heal nearby DML dragons. Default true.")
                .define("dragonMountsLegacy", true);
        builder.pop();
        SPEC = builder.build();
    }

    private SolarsMobsCompatConfig() {}

    public static boolean curiosEnabled() {
        return CURIOS.get();
    }

    public static boolean ratCurrencyEnabled() {
        return RAT_CURRENCY.get();
    }

    public static boolean betterCombatEnabled() {
        try {
            return BETTER_COMBAT.get();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static boolean dragonMountsLegacyEnabled() {
        try {
            return DRAGON_MOUNTS_LEGACY.get();
        } catch (Throwable ignored) {
            return true;
        }
    }
}
