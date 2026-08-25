package com.solarbiscuit.client;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.faction.Faction;
import net.minecraft.resources.ResourceLocation;

/**
 * Visual theme for the reputation meter. When adding a {@link Faction}, add a case here
 * and a {@code textures/gui/reputation/<id>.png} icon.
 */
public record FactionHudTheme(int pale, int deep, int negativePale, int negativeDeep, int border, ResourceLocation icon) {
    @SuppressWarnings("removal")
    private static ResourceLocation icon(String name) {
        return new ResourceLocation(SolarsMobs.MOD_ID, "textures/gui/reputation/" + name + ".png");
    }

    public static FactionHudTheme of(Faction faction) {
        return switch (faction) {
            case HOLY -> new FactionHudTheme(0xFFF3C4, 0xD4AF37, 0x8A7A40, 0x5C4A12, 0xE8D48A, icon("holy"));
            case NATURE -> new FactionHudTheme(0xC8F0C0, 0x2E7D32, 0x4E6B48, 0x1B3D1C, 0x81C784, icon("nature"));
            case ENDER -> new FactionHudTheme(0xE0C0F8, 0x9C27B0, 0x5E3A78, 0x2A1040, 0xCE93D8, icon("ender"));
            case DEMONIC -> new FactionHudTheme(0xFFCDD2, 0xC62828, 0x7A2020, 0x3E0A0A, 0xEF9A9A, icon("demonic"));
            case EVIL -> new FactionHudTheme(0x9E9E9E, 0x212121, 0x424242, 0x000000, 0x616161, icon("evil"));
            case VIRTUE -> new FactionHudTheme(0xFFFDE7, 0xF5F0DC, 0xB0A990, 0x6D6758, 0xFFF8E1, icon("virtue"));
            case MAGIC -> new FactionHudTheme(0xBBDEFB, 0x1565C0, 0x3A4A7A, 0x0D1B3A, 0x90CAF9, icon("magic"));
            case NEUTRAL -> defaultTheme();
        };
    }

    public static FactionHudTheme defaultTheme() {
        return new FactionHudTheme(0xE0E0E0, 0x757575, 0x616161, 0x212121, 0xBDBDBD, icon("neutral"));
    }

    public int fillFor(int reputation) {
        int abs = Math.abs(reputation);
        int steps = Math.min(20, abs / 25);
        float t = steps / 20.0F;
        if (reputation >= 0) {
            return lerpColor(pale, deep, t);
        }
        return lerpColor(negativePale, negativeDeep, t);
    }

    private static int lerpColor(int a, int b, float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        int ar = (a >> 16) & 0xFF;
        int ag = (a >> 8) & 0xFF;
        int ab = a & 0xFF;
        int br = (b >> 16) & 0xFF;
        int bg = (b >> 8) & 0xFF;
        int bb = b & 0xFF;
        int r = Math.round(ar + (br - ar) * t);
        int g = Math.round(ag + (bg - ag) * t);
        int bl = Math.round(ab + (bb - ab) * t);
        return (r << 16) | (g << 8) | bl;
    }
}
