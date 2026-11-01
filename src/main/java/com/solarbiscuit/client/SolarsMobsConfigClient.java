package com.solarbiscuit.client;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.config.MobId;
import com.solarbiscuit.config.SolarsMobsCompatConfig;
import com.solarbiscuit.config.SolarsMobsEntityConfig;
import com.solarbiscuit.ratlib.client.config.SolConfigScreen;
import com.solarbiscuit.ratlib.client.config.SolConfigTabs;
import com.solarbiscuit.ratlib.config.MobSettingsSpec;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SolarsMobsConfigClient {
    private SolarsMobsConfigClient() {}

    @SubscribeEvent
    @SuppressWarnings("removal")
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Client setup runs mods in parallel; register on the main thread.
        event.enqueueWork(() -> SolConfigTabs.register(SolarsMobs.MOD_ID, Component.translatable("screen.solconfig.tab.solarsmobs"), 1, entries -> {
            entries.hint(Component.translatable("screen.solconfig.common_hint"));
            entries.header(Component.translatable("options.solarsmobs.spawns"));
            for (MobId id : MobId.values()) {
                MobSettingsSpec spec = SolarsMobsEntityConfig.MOBS.get(id);
                entries.toggle(Component.translatable("options.solarsmobs.spawn",
                                Component.translatable("entity.solarsmobs." + id.path())),
                        spec.enabled, SolarsMobsEntityConfig.SPEC);
            }
            entries.percentSlider(Component.translatable("options.solarsmobs.rooftop"),
                    SolarsMobsEntityConfig.ROOFTOP_REJECT_CHANCE, SolarsMobsEntityConfig.SPEC);
            entries.header(Component.translatable("options.solarsmobs.compat"));
            entries.toggle(Component.translatable("options.solarsmobs.compat.curios"),
                    SolarsMobsCompatConfig.CURIOS, SolarsMobsCompatConfig.SPEC);
            entries.toggle(Component.translatable("options.solarsmobs.compat.rat_currency"),
                    SolarsMobsCompatConfig.RAT_CURRENCY, SolarsMobsCompatConfig.SPEC);
            entries.toggle(Component.translatable("options.solarsmobs.compat.better_combat"),
                    SolarsMobsCompatConfig.BETTER_COMBAT, SolarsMobsCompatConfig.SPEC);
            entries.toggle(Component.translatable("options.solarsmobs.compat.dragon_mounts_legacy"),
                    SolarsMobsCompatConfig.DRAGON_MOUNTS_LEGACY, SolarsMobsCompatConfig.SPEC);
        }));
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(
                        (mc, parent) -> SolConfigScreen.open(parent, SolarsMobs.MOD_ID)));
    }
}
