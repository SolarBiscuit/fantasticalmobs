package com.solarbiscuit.compat.mysticalagriculture;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

public final class MysticalAgricultureCompat {
    public static final String MOD_ID = "mysticalagriculture";

    private MysticalAgricultureCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID) || ModList.get().isLoaded("mysticalagradditions");
    }

    public static boolean isSeedPouch(Item item) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id == null) {
            return false;
        }
        String path = id.getPath().toLowerCase(Locale.ROOT);
        return path.contains("seed_pouch") || path.contains("seed_bag");
    }

    public static int cropTier(Item item) {
        try {
            Object crop = item.getClass().getMethod("getCrop").invoke(item);
            if (crop != null) {
                Object tier = crop.getClass().getMethod("getTier").invoke(crop);
                if (tier != null) {
                    Object value = tier.getClass().getMethod("getValue").invoke(tier);
                    if (value instanceof Number number) {
                        return number.intValue();
                    }
                }
            }
        } catch (ReflectiveOperationException ignored) {
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id == null) {
            return 0;
        }
        String path = id.getPath().toLowerCase(Locale.ROOT);
        if (!path.contains("seed")) {
            return 0;
        }
        if (path.contains("gaia") || path.contains("nether_star") || path.contains("dragon_egg")
                || path.contains("awakened") || path.contains("neutronium") || path.contains("nitro")) {
            return 6;
        }
        if (path.contains("supremium") || path.contains("insanium")) {
            return path.contains("insanium") ? 6 : 5;
        }
        if ("mysticalagriculture".equals(id.getNamespace()) || "mysticalagradditions".equals(id.getNamespace())) {
            return 1;
        }
        return 0;
    }
}
