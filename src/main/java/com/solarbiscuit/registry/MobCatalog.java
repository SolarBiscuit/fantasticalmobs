package com.solarbiscuit.registry;

import com.solarbiscuit.entity.archer.ArcherEntity;
import com.solarbiscuit.entity.arborist.ArboristEntity;
import com.solarbiscuit.entity.bard.BardEntity;
import com.solarbiscuit.entity.dragonknight.DragonKnightEntity;
import com.solarbiscuit.entity.gardener.GardenerEntity;
import com.solarbiscuit.entity.endwarrior.EndWarriorEntity;
import com.solarbiscuit.entity.milliner.MillinerEntity;
import com.solarbiscuit.entity.templar.TemplarEntity;
import com.solarbiscuit.entity.thief.ThiefEntity;
import com.solarbiscuit.entity.travelingwizard.TravelingWizardEntity;
import com.solarbiscuit.entity.feaster.FeasterEntity;
import com.solarbiscuit.entity.forgottenknight.ForgottenKnightEntity;
import com.solarbiscuit.entity.wastelandscavenger.WastelandScavengerEntity;
import net.minecraft.world.Difficulty;
import com.solarbiscuit.world.SolarSpawnPolicy;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;

import com.solarbiscuit.ratlib.registry.MobEntry;
import com.solarbiscuit.ratlib.spawn.VillageNearby;

import java.util.List;

public final class MobCatalog {
    public static final MobEntry<ThiefEntity> THIEF = new MobEntry<>(
            ModEntities.THIEF,
            () -> ThiefEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Monster::checkMonsterSpawnRules,
            () -> ModItems.THIEF_SPAWN_EGG
    );

    public static final MobEntry<TemplarEntity> TEMPLAR = new MobEntry<>(
            ModEntities.TEMPLAR,
            () -> TemplarEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Mob::checkMobSpawnRules,
            () -> ModItems.TEMPLAR_SPAWN_EGG
    );

    public static final MobEntry<EndWarriorEntity> END_WARRIOR = new MobEntry<>(
            ModEntities.END_WARRIOR,
            () -> EndWarriorEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            (type, level, spawnType, pos, random) ->
                    level.getDifficulty() != Difficulty.PEACEFUL
                            && Mob.checkMobSpawnRules(type, level, spawnType, pos, random),
            () -> ModItems.END_WARRIOR_SPAWN_EGG
    );

    public static final MobEntry<ArcherEntity> ARCHER = new MobEntry<>(
            ModEntities.ARCHER,
            () -> ArcherEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Mob::checkMobSpawnRules,
            () -> ModItems.ARCHER_SPAWN_EGG
    );

    public static final MobEntry<ArboristEntity> ARBORIST = new MobEntry<>(
            ModEntities.ARBORIST,
            () -> ArboristEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Mob::checkMobSpawnRules,
            () -> ModItems.ARBORIST_SPAWN_EGG
    );

    public static final MobEntry<GardenerEntity> GARDENER = new MobEntry<>(
            ModEntities.GARDENER,
            () -> GardenerEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Mob::checkMobSpawnRules,
            () -> ModItems.GARDENER_SPAWN_EGG
    );

    public static final MobEntry<TravelingWizardEntity> TRAVELING_WIZARD = new MobEntry<>(
            ModEntities.TRAVELING_WIZARD,
            () -> TravelingWizardEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Mob::checkMobSpawnRules,
            () -> ModItems.TRAVELING_WIZARD_SPAWN_EGG
    );

    public static final MobEntry<MillinerEntity> MILLINER = new MobEntry<>(
            ModEntities.MILLINER,
            () -> MillinerEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            VillageNearby::checkVillageSpawn,
            () -> ModItems.MILLINER_SPAWN_EGG
    );

    public static final MobEntry<BardEntity> BARD = new MobEntry<>(
            ModEntities.BARD,
            () -> BardEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Mob::checkMobSpawnRules,
            () -> ModItems.BARD_SPAWN_EGG
    );

    public static final MobEntry<DragonKnightEntity> DRAGON_KNIGHT = new MobEntry<>(
            ModEntities.DRAGON_KNIGHT,
            () -> DragonKnightEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            // Never in Wastelands (also stripped from those biomes' spawn lists; this covers any other source).
            (type, level, spawnType, pos, random) -> Mob.checkMobSpawnRules(type, level, spawnType, pos, random)
                    && !(isNatural(spawnType) && level.getBiome(pos).is(SolarSpawnPolicy.WASTELAND)),
            () -> ModItems.DRAGON_KNIGHT_SPAWN_EGG
    );

    public static final MobEntry<WastelandScavengerEntity> WASTELAND_SCAVENGER = new MobEntry<>(
            ModEntities.WASTELAND_SCAVENGER,
            () -> WastelandScavengerEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Mob::checkMobSpawnRules,
            () -> ModItems.WASTELAND_SCAVENGER_SPAWN_EGG
    );

    public static final MobEntry<FeasterEntity> FEASTER = new MobEntry<>(
            ModEntities.FEASTER,
            () -> FeasterEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Mob::checkMobSpawnRules,
            () -> ModItems.FEASTER_SPAWN_EGG
    );

    public static final MobEntry<ForgottenKnightEntity> FORGOTTEN_KNIGHT = new MobEntry<>(
            ModEntities.FORGOTTEN_KNIGHT,
            () -> ForgottenKnightEntity.createAttributes().build(),
            SpawnPlacements.Type.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Mob::checkMobSpawnRules,
            () -> ModItems.FORGOTTEN_KNIGHT_SPAWN_EGG
    );

    public static final List<MobEntry<?>> ALL = List.of(
            THIEF, TEMPLAR, END_WARRIOR, ARCHER, ARBORIST, GARDENER, TRAVELING_WIZARD, MILLINER, BARD, DRAGON_KNIGHT,
            WASTELAND_SCAVENGER, FEASTER, FORGOTTEN_KNIGHT);

    private MobCatalog() {}

    private static boolean isNatural(MobSpawnType type) {
        return type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION;
    }
}
