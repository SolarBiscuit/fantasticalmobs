package com.solarbiscuit.config;

import com.solarbiscuit.ratlib.config.MobConfigs;
import com.solarbiscuit.ratlib.config.MobSettingsSpec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.common.ForgeConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;

public final class SolarsMobsServerConfig {
    public static final ForgeConfigSpec SPEC;
    public static final EnumMap<MobId, MobSettingsSpec> MOBS = new EnumMap<>(MobId.class);

    public static final ForgeConfigSpec.DoubleValue ROOFTOP_REJECT_CHANCE;
    public static final ForgeConfigSpec.DoubleValue HATBAG_EPIC;
    public static final ForgeConfigSpec.DoubleValue HATBAG_RARE;
    public static final ForgeConfigSpec.DoubleValue HATBAG_UNCOMMON;
    public static final ForgeConfigSpec.DoubleValue HATBAG_COMMON;
    public static final ForgeConfigSpec.DoubleValue DUNGEON_NECKLACE;
    public static final ForgeConfigSpec.DoubleValue QUIVER;
    public static final ForgeConfigSpec.DoubleValue SILVER_COIN;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Gameplay settings. On dedicated servers this file is the only source of truth.")
                .push("spawning");
        ROOFTOP_REJECT_CHANCE = builder
                .comment("Chance to reject a natural spawn when the position is on top of a structure.")
                .defineInRange("rooftopRejectChance", 0.7D, 0.0D, 1.0D);
        builder.pop();

        builder.push("drops");
        HATBAG_EPIC = builder.defineInRange("hatbagEpic", 0.01D, 0.0D, 1.0D);
        HATBAG_RARE = builder.defineInRange("hatbagRare", 0.03D, 0.0D, 1.0D);
        HATBAG_UNCOMMON = builder.defineInRange("hatbagUncommon", 0.07D, 0.0D, 1.0D);
        HATBAG_COMMON = builder.defineInRange("hatbagCommon", 0.175D, 0.0D, 1.0D);
        DUNGEON_NECKLACE = builder.defineInRange("dungeonNecklace", 0.001D, 0.0D, 1.0D);
        QUIVER = builder.defineInRange("quiver", 0.05D, 0.0D, 1.0D);
        SILVER_COIN = builder.defineInRange("silverCoin", 0.08D, 0.0D, 1.0D);
        builder.pop();

        builder.push("mobs");
        for (MobId id : MobId.values()) {
            MOBS.put(id, new MobSettingsSpec(builder, id.toDefaults()));
        }
        builder.pop();
        SPEC = builder.build();
    }

    private SolarsMobsServerConfig() {}

    @Nullable
    public static MobSettingsSpec settings(EntityType<?> type) {
        return MobConfigs.get(type);
    }

    public static boolean isEnabled(EntityType<?> type) {
        return MobConfigs.isEnabled(type);
    }

    public static boolean isDimensionBanned(EntityType<?> type, LevelAccessor level) {
        return MobConfigs.isDimensionBanned(type, level);
    }

    public static boolean isBiomeBanned(EntityType<?> type, LevelAccessor level, BlockPos pos) {
        return MobConfigs.isBiomeBanned(type, level, pos);
    }

    public static float dropMultiplier(@Nullable Entity entity) {
        return MobConfigs.dropMultiplier(entity);
    }

    public static float scaledChance(ForgeConfigSpec.DoubleValue base, @Nullable Entity entity) {
        return (float) Math.max(0.0D, Math.min(1.0D, base.get() * dropMultiplier(entity)));
    }
}
