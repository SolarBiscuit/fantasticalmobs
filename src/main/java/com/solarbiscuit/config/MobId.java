package com.solarbiscuit.config;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.ratlib.config.MobDefaults;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public enum MobId {
    FEMBOY("femboy", 20.0D, 2.0D, 0.2D, 1, 1, 3),
    THIEF("thief", 20.0D, 3.0D, 0.23D, 33, 1, 4),
    TEMPLAR("templar", 28.0D, 4.0D, 0.23D, 4, 1, 2),
    END_WARRIOR("end_warrior", 40.0D, 8.0D, 0.28D, 5, 1, 2),
    ARCHER("archer", 20.0D, 2.0D, 0.25D, 8, 1, 2),
    ARBORIST("arborist", 20.0D, 0.0D, 0.3D, 3, 1, 1),
    BOTANIST("botanist", 20.0D, 3.0D, 0.3D, 3, 1, 1),
    TRAVELING_WIZARD("traveling_wizard", 24.0D, 4.0D, 0.28D, 5, 1, 1),
    MILLINER("milliner", 20.0D, 3.0D, 0.3D, 2, 1, 1),
    BARD("bard", 20.0D, 2.0D, 0.3D, 1, 1, 1);

    private final String path;
    private final double health;
    private final double damage;
    private final double speed;
    private final int spawnWeight;
    private final int minGroup;
    private final int maxGroup;

    MobId(String path, double health, double damage, double speed, int spawnWeight, int minGroup, int maxGroup) {
        this.path = path;
        this.health = health;
        this.damage = damage;
        this.speed = speed;
        this.spawnWeight = spawnWeight;
        this.minGroup = minGroup;
        this.maxGroup = maxGroup;
    }

    public String path() {
        return path;
    }

    public double health() {
        return health;
    }

    public double damage() {
        return damage;
    }

    public double speed() {
        return speed;
    }

    public int spawnWeight() {
        return spawnWeight;
    }

    public int minGroup() {
        return minGroup;
    }

    public int maxGroup() {
        return maxGroup;
    }

    @SuppressWarnings("removal")
    public ResourceLocation id() {
        return new ResourceLocation(SolarsMobs.MOD_ID, path);
    }

    public MobDefaults toDefaults() {
        return new MobDefaults(id(), path, health, damage, speed, spawnWeight, minGroup, maxGroup);
    }

    @Nullable
    public static MobId of(EntityType<?> type) {
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(type);
        if (key == null || !SolarsMobs.MOD_ID.equals(key.getNamespace())) {
            return null;
        }
        String path = key.getPath().toLowerCase(Locale.ROOT);
        for (MobId id : values()) {
            if (id.path.equals(path)) {
                return id;
            }
        }
        return null;
    }
}
