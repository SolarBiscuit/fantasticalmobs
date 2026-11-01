package com.solarbiscuit.world;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.config.MobId;
import com.solarbiscuit.config.SolarsMobsEntityConfig;
import com.solarbiscuit.config.SolarsMobsServerConfig;
import com.solarbiscuit.ratlib.spawn.ConfiguredAttributes;
import com.solarbiscuit.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Spawns Solar's Mobs near specific structures or inside specific biomes, around players, instead of
 * through biome spawn lists. Each entry rolls once per player every {@link #INTERVAL_TICKS}; the odds
 * are scaled by the mob's spawnChance in entities.toml, and at most one of each mob spawns near a player.
 */
@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NearbySpawner {
    private static final int INTERVAL_TICKS = 80;
    /** Chunks searched around the player for a structure start. */
    private static final int SEARCH_CHUNKS = 3;
    /** Biome entries spawn within this many blocks of the player (and at least {@link #MIN_DISTANCE}). */
    private static final int BIOME_RADIUS = 40;
    private static final int MIN_DISTANCE = 16;
    private static final double SAME_MOB_RADIUS = 64.0D;

    @SuppressWarnings("removal")
    private static final List<Entry> ENTRIES = List.of(
            // About one Arborist per ~13 minutes by a garden at the default spawnChance (0.5).
            new Entry(MobId.ARBORIST, ModEntities.ARBORIST::get, structures(
                    new ResourceLocation("mvs", "lecturn_garden"),
                    new ResourceLocation("atmospheric", "arid_garden")), 100, 6),
            // Feasters: about one per ~20 minutes near an abandoned MineColonies colony or in a Wasteland.
            new Entry(MobId.FEASTER, ModEntities.FEASTER::get, structures(
                    new ResourceLocation("minecolonies", "medieval_birch_colony"),
                    new ResourceLocation("minecolonies", "medieval_dark_oak_colony"),
                    new ResourceLocation("minecolonies", "medieval_oak_colony"),
                    new ResourceLocation("minecolonies", "medieval_spruce_colony"),
                    new ResourceLocation("minecolonies", "shire_colony")), 150, 8),
            new Entry(MobId.FEASTER, ModEntities.FEASTER::get, biome(SolarSpawnPolicy.WASTELAND), 150, 0),
            // Forgotten Knights only appear around castle ruins: about one per ~5 minutes there.
            new Entry(MobId.FORGOTTEN_KNIGHT, ModEntities.FORGOTTEN_KNIGHT::get, structures(
                    new ResourceLocation("mvs", "castle_ruins")), 40, 6)
    );

    private NearbySpawner() {}

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % INTERVAL_TICKS != 0) {
            return;
        }
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (player.isSpectator() || !(player.level() instanceof ServerLevel level)) {
                continue;
            }
            for (Entry entry : ENTRIES) {
                trySpawn(entry, level, player);
            }
        }
    }

    private static void trySpawn(Entry entry, ServerLevel level, ServerPlayer player) {
        RandomSource random = level.random;
        // Cheap rolls first; the area lookup only runs when one passes.
        if (random.nextInt(entry.odds()) != 0 || !SolarsMobsServerConfig.MOBS.get(entry.id()).enabled.get()) {
            return;
        }
        EntityType<? extends Mob> type = entry.type().get();
        if (SolarsMobsServerConfig.isDimensionBanned(type, level)
                || random.nextDouble() >= SolarsMobsEntityConfig.spawnChance(type)) {
            return;
        }
        BoundingBox area = entry.locator().find(level, player);
        if (area == null) {
            return;
        }
        if (!level.getEntities(type, player.getBoundingBox().inflate(SAME_MOB_RADIUS), Mob::isAlive).isEmpty()) {
            return;
        }
        int margin = entry.margin();
        int x = area.minX() - margin + random.nextInt(area.getXSpan() + margin * 2);
        int z = area.minZ() - margin + random.nextInt(area.getZSpan() + margin * 2);
        BlockPos xz = new BlockPos(x, 0, z);
        // The area can reach into chunks that aren't loaded; never load one from a tick.
        if (!level.isPositionEntityTicking(xz)) {
            return;
        }
        BlockPos spawn = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, xz);
        if (spawn.distSqr(player.blockPosition()) < MIN_DISTANCE * MIN_DISTANCE
                || !entry.locator().allows(level, spawn)
                || !level.getFluidState(spawn).isEmpty()
                || !level.getBlockState(spawn.below()).isSolid()
                || SolarsMobsServerConfig.isBiomeBanned(type, level, spawn)
                || SolarSpawnPolicy.bannedFromWasteland(type, level, spawn)) {
            return;
        }
        Mob mob = type.create(level);
        if (mob == null) {
            return;
        }
        mob.moveTo(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
        if (!level.noCollision(mob) || !ConfiguredAttributes.allowNatural(mob, MobSpawnType.NATURAL, level, spawn, random)) {
            mob.discard();
            return;
        }
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spawn), MobSpawnType.NATURAL, null, null);
        level.addFreshEntity(mob);
    }

    private static Locator structures(ResourceLocation... ids) {
        Set<ResourceLocation> wanted = Set.of(ids);
        return new Locator() {
            @Nullable
            @Override
            public BoundingBox find(ServerLevel level, ServerPlayer player) {
                return findStructure(level, player.blockPosition(), wanted);
            }
        };
    }

    private static Locator biome(TagKey<Biome> biomes) {
        return new Locator() {
            @Nullable
            @Override
            public BoundingBox find(ServerLevel level, ServerPlayer player) {
                BlockPos pos = player.blockPosition();
                if (!level.getBiome(pos).is(biomes)) {
                    return null;
                }
                return new BoundingBox(pos.getX() - BIOME_RADIUS, pos.getY(), pos.getZ() - BIOME_RADIUS,
                        pos.getX() + BIOME_RADIUS, pos.getY(), pos.getZ() + BIOME_RADIUS);
            }

            @Override
            public boolean allows(ServerLevel level, BlockPos spawn) {
                return level.getBiome(spawn).is(biomes);
            }
        };
    }

    @Nullable
    private static BoundingBox findStructure(ServerLevel level, BlockPos pos, Set<ResourceLocation> wanted) {
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        ChunkPos center = new ChunkPos(pos);
        for (int dx = -SEARCH_CHUNKS; dx <= SEARCH_CHUNKS; dx++) {
            for (int dz = -SEARCH_CHUNKS; dz <= SEARCH_CHUNKS; dz++) {
                if (!level.hasChunk(center.x + dx, center.z + dz)) {
                    continue;
                }
                ChunkAccess chunk = level.getChunk(center.x + dx, center.z + dz, ChunkStatus.STRUCTURE_STARTS, false);
                if (chunk == null) {
                    continue;
                }
                for (Map.Entry<Structure, StructureStart> entry : chunk.getAllStarts().entrySet()) {
                    StructureStart start = entry.getValue();
                    if (start != null && start.isValid() && wanted.contains(registry.getKey(entry.getKey()))) {
                        return start.getBoundingBox();
                    }
                }
            }
        }
        return null;
    }

    /** Finds the area to spawn in around a player, or null when the player isn't near one. */
    private interface Locator {
        @Nullable
        BoundingBox find(ServerLevel level, ServerPlayer player);

        /** Extra check on the final spawn position. */
        default boolean allows(ServerLevel level, BlockPos spawn) {
            return true;
        }
    }

    private record Entry(MobId id, Supplier<? extends EntityType<? extends Mob>> type, Locator locator,
                         int odds, int margin) {}
}
