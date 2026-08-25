package com.solarbiscuit.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SolarsMobsClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue REPUTATION_POPUPS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("client");
        REPUTATION_POPUPS = builder
                .comment("Show the animated reputation bar when standing changes by 25 points.")
                .define("reputationPopups", true);
        builder.pop();
        SPEC = builder.build();
    }

    private SolarsMobsClientConfig() {}
}
