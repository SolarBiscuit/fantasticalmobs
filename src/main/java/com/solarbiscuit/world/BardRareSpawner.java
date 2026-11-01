package com.solarbiscuit.world;

import com.solarbiscuit.ratlib.util.Dimensions;
import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.compat.minecolonies.MineColoniesCompat;
import com.solarbiscuit.config.MobId;
import com.solarbiscuit.config.SolarsMobsEntityConfig;
import com.solarbiscuit.config.SolarsMobsServerConfig;
import com.solarbiscuit.ratlib.config.MobSettingsSpec;
import com.solarbiscuit.ratlib.spawn.ConfiguredAttributes;
import com.solarbiscuit.ratlib.spawn.StructureRooftop;
import com.solarbiscuit.ratlib.spawn.VillageNearby;
import com.solarbiscuit.entity.bard.BardEntity;
import com.solarbiscuit.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BardRareSpawner {
    private BardRareSpawner() {}

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        var server = event.getServer();
        if (server.getTickCount() % 80 != 0) {
            return;
        }
        MobSettingsSpec settings = SolarsMobsServerConfig.MOBS.get(MobId.BARD);
        if (!settings.enabled.get()) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            trySpawnNear(player);
        }
    }

    private static void trySpawnNear(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level) || player.isSpectator()) {
            return;
        }
        var type = ModEntities.BARD.get();
        if (SolarsMobsServerConfig.isDimensionBanned(type, level)) {
            return;
        }
        RandomSource random = level.random;
        boolean aether = Dimensions.isAether(level);
        boolean overworld = level.dimension() == ServerLevel.OVERWORLD;
        if (!aether && !overworld) {
            return;
        }
        BlockPos origin = player.blockPosition();
        if (aether) {
            if (random.nextInt(13333) != 0) {
                return;
            }
        } else {
            if (random.nextInt(667) != 0) {
                return;
            }
            boolean nearSettlement = VillageNearby.nearVillageStructure(level, origin)
                    || MineColoniesCompat.nearColony(level, origin);
            if (!nearSettlement && random.nextInt(27) != 0) {
                return;
            }
        }
        if (random.nextDouble() >= SolarsMobsEntityConfig.spawnChance(type)) {
            return;
        }
        if (!level.getEntitiesOfClass(BardEntity.class, player.getBoundingBox().inflate(48.0D)).isEmpty()) {
            return;
        }
        int dx = 16 + random.nextInt(24);
        int dz = 16 + random.nextInt(24);
        if (random.nextBoolean()) {
            dx = -dx;
        }
        if (random.nextBoolean()) {
            dz = -dz;
        }
        BlockPos xz = origin.offset(dx, 0, dz);
        // getHeightmapPos would load (or generate) the chunk on the server thread; only use ticking ones.
        if (!level.isPositionEntityTicking(xz)) {
            return;
        }
        BlockPos spawn = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, xz);
        if (SolarsMobsServerConfig.isBiomeBanned(type, level, spawn)
                || SolarSpawnPolicy.bannedFromWasteland(type, level, spawn)) {
            return;
        }
        if (StructureRooftop.shouldReject(level, spawn, random)) {
            return;
        }
        BardEntity bard = ModEntities.BARD.get().create(level);
        if (bard == null) {
            return;
        }
        bard.moveTo(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
        if (!ConfiguredAttributes.allowNatural(bard, MobSpawnType.NATURAL, level, spawn, random)) {
            bard.discard();
            return;
        }
        bard.finalizeSpawn(level, level.getCurrentDifficultyAt(spawn), MobSpawnType.NATURAL, null, null);
        level.addFreshEntity(bard);
    }
}
