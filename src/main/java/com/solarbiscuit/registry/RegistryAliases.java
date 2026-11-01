package com.solarbiscuit.registry;

import com.solarbiscuit.SolarsMobs;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RegistryAliases {
    private RegistryAliases() {}

    @SubscribeEvent
    public static void onMissingMappings(MissingMappingsEvent event) {
        event.getMappings(ForgeRegistries.Keys.ENTITY_TYPES, SolarsMobs.MOD_ID).forEach(mapping -> {
            if ("botanist".equals(mapping.getKey().getPath())) {
                mapping.remap(ModEntities.GARDENER.get());
            }
        });
        event.getMappings(ForgeRegistries.Keys.ITEMS, SolarsMobs.MOD_ID).forEach(mapping -> {
            String path = mapping.getKey().getPath();
            if ("botanist_spawn_egg".equals(path)) {
                mapping.remap(ModItems.GARDENER_SPAWN_EGG.get());
            } else if (path.startsWith("dragon_knight_") && path.endsWith("_spawn_egg")) {
                // Pre-2.7 per-variant eggs (dragon_knight_<variant>_spawn_egg).
                mapping.remap(ModItems.DRAGON_KNIGHT_SPAWN_EGG.get());
            }
        });
    }
}
