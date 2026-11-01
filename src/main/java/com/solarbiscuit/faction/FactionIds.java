package com.solarbiscuit.faction;

import net.minecraft.resources.ResourceLocation;

/**
 * Solar's Mobs faction ids. These match RatRep datapack ids when that mod is present;
 * they are plain resource locations and do not require RatRep at runtime.
 */
public final class FactionIds {
    public static final String RATREP_ID = "ratrep";

    public static final ResourceLocation VIRTUE = id("virtue");
    public static final ResourceLocation AETHER = id("aether");
    public static final ResourceLocation NATURE = id("nature");
    public static final ResourceLocation NEUTRAL = id("neutral");
    public static final ResourceLocation MAGIC = id("magic");
    public static final ResourceLocation ENDER = id("ender");
    public static final ResourceLocation NETHER = id("nether");
    public static final ResourceLocation EVIL = id("evil");

    private FactionIds() {}

    @SuppressWarnings("removal")
    private static ResourceLocation id(String path) {
        return new ResourceLocation(RATREP_ID, path);
    }
}
