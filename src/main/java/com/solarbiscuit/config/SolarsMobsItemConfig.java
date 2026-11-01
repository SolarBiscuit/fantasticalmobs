package com.solarbiscuit.config;

import com.solarbiscuit.SolarsMobs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public final class SolarsMobsItemConfig {
    public static final ForgeConfigSpec SPEC;
    private static final Map<String, ForgeConfigSpec.BooleanValue> FLAGS = new LinkedHashMap<>();

    private static final String[] ITEM_PATHS = {
            "thief_spawn_egg",
            "templar_spawn_egg",
            "end_warrior_spawn_egg",
            "archer_spawn_egg",
            "arborist_spawn_egg",
            "gardener_spawn_egg",
            "traveling_wizard_spawn_egg",
            "milliner_spawn_egg",
            "bard_spawn_egg",
            "wasteland_scavenger_spawn_egg",
            "feaster_spawn_egg",
            "forgotten_knight_spawn_egg",
            "dragon_knight_spawn_egg",
            "thieves_guild_necklace",
            "holy_cross",
            "sacred_ender_ring",
            "guitar_pick",
            "dragon_claw",
            "relic_bag",
            "solars_mobs_guide"
    };

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Enable or disable each Solar's Mobs item. Disabled items stay registered but are omitted from creative tabs, loot, trades, and recipes.")
                .push("items");
        for (String path : ITEM_PATHS) {
            FLAGS.put(path, builder.define(path, true));
        }
        builder.pop();
        SPEC = builder.build();
    }

    private SolarsMobsItemConfig() {}

    public static boolean isEnabled(@Nullable Item item) {
        if (item == null) {
            return true;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id == null || !SolarsMobs.MOD_ID.equals(id.getNamespace())) {
            return true;
        }
        return isEnabled(id.getPath());
    }

    public static boolean isEnabled(@Nullable ItemStack stack) {
        return stack == null || stack.isEmpty() || isEnabled(stack.getItem());
    }

    public static boolean isEnabled(String path) {
        if (path == null) {
            return true;
        }
        if ("botanist_spawn_egg".equals(path)) {
            path = "gardener_spawn_egg";
        }
        ForgeConfigSpec.BooleanValue flag = FLAGS.get(path);
        return flag == null || flag.get();
    }
}
