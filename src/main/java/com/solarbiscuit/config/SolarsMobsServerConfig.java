package com.solarbiscuit.config;

import com.solarbiscuit.ratlib.config.MobSettingsSpec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.common.ForgeConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;

/** @deprecated Use {@link SolarsMobsEntityConfig}. Kept so older references compile. */
@Deprecated
public final class SolarsMobsServerConfig {
    public static final ForgeConfigSpec SPEC = SolarsMobsEntityConfig.SPEC;
    public static final EnumMap<MobId, MobSettingsSpec> MOBS = SolarsMobsEntityConfig.MOBS;
    public static final ForgeConfigSpec.DoubleValue ROOFTOP_REJECT_CHANCE = SolarsMobsEntityConfig.ROOFTOP_REJECT_CHANCE;
    public static final ForgeConfigSpec.DoubleValue HATBAG_EPIC = SolarsMobsEntityConfig.HATBAG_EPIC;
    public static final ForgeConfigSpec.DoubleValue HATBAG_RARE = SolarsMobsEntityConfig.HATBAG_RARE;
    public static final ForgeConfigSpec.DoubleValue HATBAG_UNCOMMON = SolarsMobsEntityConfig.HATBAG_UNCOMMON;
    public static final ForgeConfigSpec.DoubleValue HATBAG_COMMON = SolarsMobsEntityConfig.HATBAG_COMMON;
    public static final ForgeConfigSpec.DoubleValue DUNGEON_NECKLACE = SolarsMobsEntityConfig.DUNGEON_NECKLACE;
    public static final ForgeConfigSpec.DoubleValue QUIVER = SolarsMobsEntityConfig.QUIVER;

    private SolarsMobsServerConfig() {}

    public static boolean isEnabled(EntityType<?> type) {
        return SolarsMobsEntityConfig.isEnabled(type);
    }

    public static boolean isDimensionBanned(EntityType<?> type, LevelAccessor level) {
        return SolarsMobsEntityConfig.isDimensionBanned(type, level);
    }

    public static boolean isBiomeBanned(EntityType<?> type, LevelAccessor level, BlockPos pos) {
        return SolarsMobsEntityConfig.isBiomeBanned(type, level, pos);
    }

    public static float dropMultiplier(@Nullable Entity entity) {
        return SolarsMobsEntityConfig.dropMultiplier(entity);
    }
}
