package com.solarbiscuit.world;

import com.solarbiscuit.config.SolarsMobsEntityConfig;
import com.solarbiscuit.entity.milliner.MillinerEntity;
import com.solarbiscuit.entity.templar.TemplarEntity;
import com.solarbiscuit.ratlib.spawn.ConfiguredAttributes;
import com.solarbiscuit.ratlib.spawn.PackSpawnData;
import com.solarbiscuit.ratlib.spawn.SpawnPolicy;
import com.solarbiscuit.SolarsMobs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.entity.living.MobSpawnEvent;

public final class SolarSpawnPolicy implements SpawnPolicy {
    @SuppressWarnings("removal")
    public static final TagKey<Biome> WASTELAND =
            TagKey.create(Registries.BIOME, new ResourceLocation(SolarsMobs.MOD_ID, "wasteland"));
    /** Every Solar's Mob except the Wasteland Scavenger. */
    @SuppressWarnings("removal")
    public static final TagKey<EntityType<?>> WASTELAND_EXCLUDED =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(SolarsMobs.MOD_ID, "wasteland_excluded"));

    /**
     * Wasteland biomes belong to the Wasteland Scavenger. The datapack already strips the other mobs
     * from those biomes' spawn lists; this also catches config biome whitelists and custom spawners.
     * Registered as a RatLib spawn exclusion, so it covers other mods' mobs in the tag too.
     */
    public static boolean bannedFromWasteland(EntityType<?> type, LevelAccessor level, BlockPos pos) {
        return type.is(WASTELAND_EXCLUDED) && level.getBiome(pos).is(WASTELAND);
    }
    @Override
    public boolean skipWhitelist(ResourceLocation typeId) {
        return typeId != null && "bard".equals(typeId.getPath());
    }

    @Override
    public boolean forceSoloGroup(ResourceLocation typeId) {
        return typeId != null && ("milliner".equals(typeId.getPath()) || "dragon_knight".equals(typeId.getPath()));
    }

    @Override
    public boolean extraDenyPosition(Mob mob, MobSpawnEvent.PositionCheck event) {
        if (!ConfiguredAttributes.isForcedSpawn(event.getSpawnType()) && !SolarsMobsEntityConfig.isEnabled(mob.getType())) {
            return true;
        }
        return false;
    }

    @Override
    public boolean extraCancelFinalize(MobSpawnEvent.FinalizeSpawn event) {
        Mob mob = event.getEntity();
        boolean natural = isNatural(event.getSpawnType());
        boolean legacyPack = mob instanceof MillinerEntity || mob instanceof TemplarEntity;
        if (!natural && !legacyPack) {
            return false;
        }
        PackSpawnData pack = PackSpawnData.of(event);
        if (pack.rejected) {
            return true;
        }
        RandomSource random = event.getLevel().getRandom();
        if (!pack.leaderSpawned) {
            // Gate here rather than in PositionCheck: chunk-gen spawning retries denied positions.
            if (natural && random.nextDouble() >= SolarsMobsEntityConfig.spawnChance(mob.getType())) {
                pack.rejected = true;
                return true;
            }
            pack.leaderSpawned = true;
            return false;
        }
        if (mob instanceof MillinerEntity) {
            return true;
        }
        if (mob instanceof TemplarEntity) {
            return random.nextFloat() < 0.95F;
        }
        return random.nextDouble() >= SolarsMobsEntityConfig.packFollowerChance();
    }

    private static boolean isNatural(MobSpawnType type) {
        return type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION;
    }
}
