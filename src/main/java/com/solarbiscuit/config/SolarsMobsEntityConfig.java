package com.solarbiscuit.config;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.entity.dragonknight.DragonKnightEntity;
import com.solarbiscuit.ratlib.config.MobConfigs;
import com.solarbiscuit.ratlib.config.MobSettingsSpec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;

public final class SolarsMobsEntityConfig {
    public static final ForgeConfigSpec SPEC;
    public static final EnumMap<MobId, MobSettingsSpec> MOBS = new EnumMap<>(MobId.class);
    public static final EnumMap<MobId, ForgeConfigSpec.DoubleValue> SPAWN_CHANCE = new EnumMap<>(MobId.class);

    public static final ForgeConfigSpec.DoubleValue ROOFTOP_REJECT_CHANCE;
    public static final ForgeConfigSpec.DoubleValue PACK_FOLLOWER_CHANCE;
    public static final ForgeConfigSpec.DoubleValue HATBAG_EPIC;
    public static final ForgeConfigSpec.DoubleValue HATBAG_RARE;
    public static final ForgeConfigSpec.DoubleValue HATBAG_UNCOMMON;
    public static final ForgeConfigSpec.DoubleValue HATBAG_COMMON;
    public static final ForgeConfigSpec.DoubleValue DUNGEON_NECKLACE;
    public static final ForgeConfigSpec.DoubleValue QUIVER;
    public static final ForgeConfigSpec.LongValue COIN_DROP_MIN;
    public static final ForgeConfigSpec.LongValue COIN_DROP_MAX;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Entity spawning, stats, and drop chances. Lives in config/SolConfig/solarsmobs/entities.toml.")
                .push("spawning");
        ROOFTOP_REJECT_CHANCE = builder
                .comment("Chance to reject a natural spawn when the position is on top of a structure.")
                .defineInRange("rooftopRejectChance", 0.7D, 0.0D, 1.0D);
        PACK_FOLLOWER_CHANCE = builder
                .comment("Chance that each extra member of a natural spawn group joins the first one.",
                        "Lower values mean fewer pairs/packs. Aetherial Templars and Milliners keep their own pack rules.")
                .defineInRange("packFollowerChance", 0.3D, 0.0D, 1.0D);
        builder.comment("Chance (0-1) that a natural spawn group of each mob is allowed at all.",
                        "Applied on top of spawn weight, so 0.5 halves how often the mob appears.")
                .push("spawnChance");
        for (MobId id : MobId.values()) {
            SPAWN_CHANCE.put(id, builder.defineInRange(id.path(), id.spawnChance(), 0.0D, 1.0D));
        }
        builder.pop();
        builder.pop();

        builder.push("drops");
        HATBAG_EPIC = builder.defineInRange("hatbagEpic", 0.01D, 0.0D, 1.0D);
        HATBAG_RARE = builder.defineInRange("hatbagRare", 0.03D, 0.0D, 1.0D);
        HATBAG_UNCOMMON = builder.defineInRange("hatbagUncommon", 0.07D, 0.0D, 1.0D);
        HATBAG_COMMON = builder.defineInRange("hatbagCommon", 0.175D, 0.0D, 1.0D);
        DUNGEON_NECKLACE = builder.defineInRange("dungeonNecklace", 0.001D, 0.0D, 1.0D);
        QUIVER = builder.defineInRange("quiver", 0.05D, 0.0D, 1.0D);
        COIN_DROP_MIN = builder.comment("Smallest Rat Currency drop from a Solar's Mobs kill, in copper (100 = 1 silver).",
                        "Drops are rolled evenly across each order of magnitude, so silver, gold and platinum are all common.",
                        "Dragon Knights and Bards use their own drops.")
                .defineInRange("coinDropMinCopper", 100L, 1L, 1_000_000_000_000L);
        COIN_DROP_MAX = builder.comment("Largest Rat Currency drop from a Solar's Mobs kill, in copper (1000000 = 1 platinum).")
                .defineInRange("coinDropMaxCopper", 1_000_000L, 1L, 1_000_000_000_000L);
        builder.pop();

        builder.comment("Per-entity overworld/natural spawn toggles and attributes. Set enabled=false to disable natural spawning.")
                .push("mobs");
        for (MobId id : MobId.values()) {
            MOBS.put(id, new MobSettingsSpec(builder, id.toDefaults()));
        }
        builder.pop();
        SPEC = builder.build();
    }

    private SolarsMobsEntityConfig() {}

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

    public static double spawnChance(EntityType<?> type) {
        MobId id = MobId.of(type);
        if (id == null) {
            return 1.0D;
        }
        try {
            return SPAWN_CHANCE.get(id).get();
        } catch (Throwable ignored) {
            return id.spawnChance();
        }
    }

    public static double packFollowerChance() {
        try {
            return PACK_FOLLOWER_CHANCE.get();
        } catch (Throwable ignored) {
            return 0.3D;
        }
    }

    public static float dropMultiplier(@Nullable Entity entity) {
        return MobConfigs.dropMultiplier(entity);
    }

    public static float scaledChance(ForgeConfigSpec.DoubleValue base, @Nullable Entity entity) {
        return (float) Math.max(0.0D, Math.min(1.0D, base.get() * dropMultiplier(entity)));
    }

    /**
     * Forge keeps whatever is already in entities.toml, so changed defaults never reach existing
     * configs. Values still sitting on an old default are moved to the new one; anything a player
     * set by hand is left alone.
     */
    private static void migrateLegacyDefaults() {
        // Dragon Knights shipped at 0.1, then 0.175 speed, and crawled.
        migrate(MOBS.get(MobId.DRAGON_KNIGHT).movementSpeed, DragonKnightEntity.BASE_SPEED, 0.1D, 0.175D);
        // 2.4.1: Dragon Knights 95% rarer, Templars 50% rarer.
        migrate(SPAWN_CHANCE.get(MobId.DRAGON_KNIGHT), MobId.DRAGON_KNIGHT.spawnChance(), 0.1D);
        migrate(SPAWN_CHANCE.get(MobId.TEMPLAR), MobId.TEMPLAR.spawnChance(), 0.5D);
        // 2.6.0: Wasteland Scavengers twice as common.
        migrate(SPAWN_CHANCE.get(MobId.WASTELAND_SCAVENGER), MobId.WASTELAND_SCAVENGER.spawnChance(), 0.1D);
    }

    private static void migrate(ForgeConfigSpec.DoubleValue value, double current, double... legacyDefaults) {
        for (double legacy : legacyDefaults) {
            if (Math.abs(value.get() - legacy) < 1.0E-6D) {
                value.set(current);
                value.save();
                return;
            }
        }
    }

    @Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        private ModEvents() {}

        @SubscribeEvent
        public static void onConfigLoading(ModConfigEvent.Loading event) {
            if (event.getConfig().getSpec() == SPEC) {
                migrateLegacyDefaults();
            }
        }
    }
}
