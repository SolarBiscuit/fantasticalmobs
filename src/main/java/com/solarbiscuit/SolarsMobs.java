package com.solarbiscuit;

import com.solarbiscuit.config.ItemEnabledCondition;
import com.solarbiscuit.config.SolarsMobsCompatConfig;
import com.solarbiscuit.config.SolarsMobsEntityConfig;
import com.solarbiscuit.config.SolarsMobsItemConfig;
import com.solarbiscuit.loot.ItemEnabledLootCondition;
import com.solarbiscuit.network.ModNetwork;
import com.solarbiscuit.faction.FactionRelations;
import com.solarbiscuit.loot.ModLootHandler;
import com.solarbiscuit.ratlib.compat.BetterMobCombat;
import com.solarbiscuit.ratlib.config.MobConfigs;
import com.solarbiscuit.ratlib.economy.KillCoinDrops;
import com.solarbiscuit.ratlib.entity.PassiveRegen;
import com.solarbiscuit.ratlib.entity.TargetRules;
import com.solarbiscuit.ratlib.config.MobSettingsSpec;
import com.solarbiscuit.ratlib.config.SolConfigPaths;
import com.solarbiscuit.ratlib.registry.MobEntry;
import com.solarbiscuit.ratlib.spawn.SpawnConfigEvents;
import com.solarbiscuit.registry.MobCatalog;
import com.solarbiscuit.registry.ModCreativeTabs;
import com.solarbiscuit.registry.ModEntities;
import com.solarbiscuit.registry.ModItems;
import com.solarbiscuit.registry.ModMenuTypes;
import com.solarbiscuit.world.SolarSpawnPolicy;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SolarsMobs.MOD_ID)
public class SolarsMobs {
    public static final String MOD_ID = "solarsmobs";

    @SuppressWarnings("removal")
    public SolarsMobs() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModEntities.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        ModMenuTypes.MENUS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ItemEnabledLootCondition.register(modEventBus);
        ItemEnabledCondition.register(modEventBus);
        com.solarbiscuit.compat.ratrep.RatRepCompat.init();
        ModNetwork.register();
        SolConfigPaths.migrateDirectory("solarsmobs", SolConfigPaths.folder(MOD_ID));
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SolarsMobsEntityConfig.SPEC,
                SolConfigPaths.file(MOD_ID, "entities.toml"));
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SolarsMobsItemConfig.SPEC,
                SolConfigPaths.file(MOD_ID, "items.toml"));
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SolarsMobsCompatConfig.SPEC,
                SolConfigPaths.file(MOD_ID, "compatibility.toml"));

        for (MobSettingsSpec spec : SolarsMobsEntityConfig.MOBS.values()) {
            MobConfigs.register(spec);
        }
        MobConfigs.setRooftopRejectChance(MOD_ID, SolarsMobsEntityConfig.ROOFTOP_REJECT_CHANCE::get);
        SpawnConfigEvents.registerPolicy(MOD_ID, new SolarSpawnPolicy());
        SpawnConfigEvents.registerExclusion((mob, level, pos) -> SolarSpawnPolicy.bannedFromWasteland(mob.getType(), level, pos));
        PassiveRegen.register(MOD_ID);
        KillCoinDrops.register(MOD_ID, ModLootHandler::rollKillCoins);
        BetterMobCombat.register(MOD_ID, SolarsMobsCompatConfig::betterCombatEnabled);
        TargetRules.register(FactionRelations::thiefSparedFor);

        modEventBus.addListener(ModEntities::addCreative);
        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::registerSpawnPlacements);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        for (MobEntry<?> mob : MobCatalog.ALL) {
            mob.registerAttributes(event);
        }
    }

    private void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        for (MobEntry<?> mob : MobCatalog.ALL) {
            mob.registerSpawn(event);
        }
    }
}
