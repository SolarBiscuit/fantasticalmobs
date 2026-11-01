package com.solarbiscuit.config;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.ratlib.config.MobDefaults;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public enum MobId {
    THIEF("thief", 20.0D, 3.0D, 0.23D, 25, 1, 4, 0.5D),
    TEMPLAR("templar", 40.0D, 4.0D, 0.23D, 2, 1, 1, 0.25D),
    END_WARRIOR("end_warrior", 40.0D, 8.0D, 0.28D, 4, 1, 2, 0.5D),
    ARCHER("archer", 20.0D, 2.0D, 0.22D, 6, 1, 2, 0.5D),
    ARBORIST("arborist", 20.0D, 0.0D, 0.3D, 2, 1, 1, 0.5D),
    GARDENER("gardener", 20.0D, 3.0D, 0.3D, 2, 1, 1, 0.5D),
    TRAVELING_WIZARD("traveling_wizard", 24.0D, 4.0D, 0.28D, 4, 1, 1, 0.5D),
    MILLINER("milliner", 20.0D, 3.0D, 0.3D, 2, 1, 1, 0.5D),
    BARD("bard", 20.0D, 2.0D, 0.3D, 1, 1, 1, 0.5D),
    // Meant to be an incredibly rare encounter.
    DRAGON_KNIGHT("dragon_knight", 60.0D, 8.0D, 0.3D, 1, 1, 1, 0.005D),
    // Only creature in its biomes, so the spawn weight barely matters; spawnChance keeps it rare.
    WASTELAND_SCAVENGER("wasteland_scavenger", 20.0D, 1.0D, 0.28D, 1, 1, 1, 0.2D),
    // These two spawn only through NearbySpawner (structures / Wasteland); spawnChance scales its odds.
    FEASTER("feaster", 40.0D, 1.0D, 0.28D, 1, 1, 1, 0.5D),
    FORGOTTEN_KNIGHT("forgotten_knight", 20.0D, 1.0D, 0.28D, 1, 1, 1, 0.5D);

    private final String path;
    private final double health;
    private final double damage;
    private final double speed;
    private final int spawnWeight;
    private final int minGroup;
    private final int maxGroup;
    private final double spawnChance;

    MobId(String path, double health, double damage, double speed, int spawnWeight, int minGroup, int maxGroup,
          double spawnChance) {
        this.path = path;
        this.health = health;
        this.damage = damage;
        this.speed = speed;
        this.spawnWeight = spawnWeight;
        this.minGroup = minGroup;
        this.maxGroup = maxGroup;
        this.spawnChance = spawnChance;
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

    public double spawnChance() {
        return spawnChance;
    }

    @SuppressWarnings("removal")
    public ResourceLocation id() {
        return new ResourceLocation(SolarsMobs.MOD_ID, path);
    }

    public MobDefaults toDefaults() {
        return new MobDefaults(id(), path, health, damage, speed, spawnWeight, minGroup, maxGroup);
    }

    private static final MobId[] VALUES = values();
    /** Per-type result; hit for every living entity each tick (regen) and every death (coins). */
    private static final Map<EntityType<?>, Optional<MobId>> BY_TYPE = new ConcurrentHashMap<>();

    @Nullable
    public static MobId of(EntityType<?> type) {
        Optional<MobId> cached = BY_TYPE.get(type);
        if (cached != null) {
            return cached.orElse(null);
        }
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(type);
        if (key == null) {
            // Not registered yet; don't cache a miss that may become a hit.
            return null;
        }
        MobId id = lookup(key);
        BY_TYPE.put(type, Optional.ofNullable(id));
        return id;
    }

    @Nullable
    private static MobId lookup(ResourceLocation key) {
        if (!SolarsMobs.MOD_ID.equals(key.getNamespace())) {
            return null;
        }
        String path = key.getPath().toLowerCase(Locale.ROOT);
        if ("botanist".equals(path)) {
            path = "gardener";
        }
        for (MobId id : VALUES) {
            if (id.path.equals(path)) {
                return id;
            }
        }
        return null;
    }
}
