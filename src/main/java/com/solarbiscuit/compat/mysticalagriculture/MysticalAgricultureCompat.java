package com.solarbiscuit.compat.mysticalagriculture;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Optional;

public final class MysticalAgricultureCompat {
    public static final String MOD_ID = "mysticalagriculture";

    // Reflected methods cached per class, so non-MA items don't throw NoSuchMethodException on every call.
    private static final ClassValue<Optional<Method>> GET_CROP = noArgMethod("getCrop");
    private static final ClassValue<Optional<Method>> GET_TIER = noArgMethod("getTier");
    private static final ClassValue<Optional<Method>> GET_VALUE = noArgMethod("getValue");

    private MysticalAgricultureCompat() {}

    private static ClassValue<Optional<Method>> noArgMethod(String name) {
        return new ClassValue<>() {
            @Override
            protected Optional<Method> computeValue(Class<?> type) {
                try {
                    return Optional.of(type.getMethod(name));
                } catch (NoSuchMethodException | SecurityException e) {
                    return Optional.empty();
                }
            }
        };
    }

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
        // Only MA (or an addon) can provide crop tiers; skip reflection entirely otherwise.
        // Addon crops may live in other namespaces, so the gate is per mod/class rather than per namespace.
        if (isLoaded()) {
            try {
                Method getCrop = GET_CROP.get(item.getClass()).orElse(null);
                Object crop = getCrop != null ? getCrop.invoke(item) : null;
                if (crop != null) {
                    Method getTier = GET_TIER.get(crop.getClass()).orElse(null);
                    Object tier = getTier != null ? getTier.invoke(crop) : null;
                    if (tier != null) {
                        Method getValue = GET_VALUE.get(tier.getClass()).orElse(null);
                        Object value = getValue != null ? getValue.invoke(tier) : null;
                        if (value instanceof Number number) {
                            return number.intValue();
                        }
                    }
                }
            } catch (ReflectiveOperationException ignored) {
            }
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
