package com.solarbiscuit.loot;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.ratlib.economy.CoinServices;
import com.solarbiscuit.ratlib.loot.ConfigDropChanceCondition;
import com.solarbiscuit.config.SolarsMobsServerConfig;
import com.solarbiscuit.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModLootHandler {
    private static final String SIMPLE_HATS_ID = "simplehats";
    private static final ResourceLocation SHARED_MOB_LOOT =
            new ResourceLocation(SolarsMobs.MOD_ID, "entities/shared");
    private static final ResourceLocation SIMPLE_DUNGEON =
            new ResourceLocation("minecraft", "chests/simple_dungeon");
    private static final ResourceLocation ARCHER_LOOT =
            new ResourceLocation(SolarsMobs.MOD_ID, "entities/archer");
    private static final String SUPPLEMENTARIES_ID = "supplementaries";
    private static final ResourceLocation QUIVER =
            new ResourceLocation(SUPPLEMENTARIES_ID, "quiver");

    private static final Set<ResourceLocation> HATBAG_SKIP = Set.of();
    private static final List<HatbagDrop> HATBAGS = List.of(
            new HatbagDrop(new ResourceLocation(SIMPLE_HATS_ID, "hatbag_epic"), SolarsMobsServerConfig.HATBAG_EPIC, "solarsmobs_hatbag_epic"),
            new HatbagDrop(new ResourceLocation(SIMPLE_HATS_ID, "hatbag_rare"), SolarsMobsServerConfig.HATBAG_RARE, "solarsmobs_hatbag_rare"),
            new HatbagDrop(new ResourceLocation(SIMPLE_HATS_ID, "hatbag_uncommon"), SolarsMobsServerConfig.HATBAG_UNCOMMON, "solarsmobs_hatbag_uncommon"),
            new HatbagDrop(new ResourceLocation(SIMPLE_HATS_ID, "hatbag_common"), SolarsMobsServerConfig.HATBAG_COMMON, "solarsmobs_hatbag_common")
    );

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation id = event.getName();

        if (SIMPLE_DUNGEON.equals(id)) {
            event.getTable().addPool(LootPool.lootPool()
                    .name("solarsmobs_thieves_guild_necklace")
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(LootItem.lootTableItem(ModItems.THIEVES_GUILD_NECKLACE.get())
                            .when(LootItemRandomChanceCondition.randomChance(
                                    SolarsMobsServerConfig.DUNGEON_NECKLACE.get().floatValue())))
                    .build());
        }

        if (isSolarMobLoot(id) && !HATBAG_SKIP.contains(id)) {
            addHatbagPools(event);
            addCoinPools(event, id);
        }
        if (ARCHER_LOOT.equals(id) && ModList.get().isLoaded(SUPPLEMENTARIES_ID)) {
            Item quiver = ForgeRegistries.ITEMS.getValue(QUIVER);
            if (quiver != null && quiver != Items.AIR) {
                event.getTable().addPool(LootPool.lootPool()
                        .name("solarsmobs_supplementaries_quiver")
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(quiver)
                                .when(LootItemRandomChanceCondition.randomChance(
                                        SolarsMobsServerConfig.QUIVER.get().floatValue()))
                                .when(ConfigDropChanceCondition.builder()))
                        .build());
            }
        }
    }

    private static boolean isSolarMobLoot(ResourceLocation id) {
        return SolarsMobs.MOD_ID.equals(id.getNamespace())
                && id.getPath().startsWith("entities/")
                && !SHARED_MOB_LOOT.equals(id);
    }

    private static void addHatbagPools(LootTableLoadEvent event) {
        if (!ModList.get().isLoaded(SIMPLE_HATS_ID)) {
            return;
        }
        for (HatbagDrop drop : HATBAGS) {
            addSimplyHatsPool(event, drop.itemId(), drop.chance().get().floatValue(), drop.poolName());
        }
    }

    private static void addSimplyHatsPool(LootTableLoadEvent event, ResourceLocation itemId, float chance, String poolName) {
        Item hatbag = ForgeRegistries.ITEMS.getValue(itemId);
        if (hatbag == null || hatbag == Items.AIR) {
            return;
        }
        event.getTable().addPool(LootPool.lootPool()
                .name(poolName)
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(hatbag)
                        .when(LootItemRandomChanceCondition.randomChance(chance))
                        .when(ConfigDropChanceCondition.builder()))
                .build());
    }

    private static void addCoinPools(LootTableLoadEvent event, ResourceLocation id) {
        if (!CoinServices.isLoaded()) {
            return;
        }
        Item copper = CoinServices.get().coin("copper_coin");
        Item silver = CoinServices.get().coin("silver_coin");
        if (copper == Items.AIR) {
            return;
        }
        String path = id.getPath();
        if (path.contains("bard")) {
            return;
        }
        float min;
        float max;
        boolean silverChance = false;
        if (path.contains("thief") || path.contains("end_warrior")) {
            min = 6.0F;
            max = 24.0F;
        } else if (path.contains("archer") || path.contains("templar") || path.contains("traveling_wizard")) {
            min = 4.0F;
            max = 20.0F;
            silverChance = silver != Items.AIR;
        } else {
            min = 1.0F;
            max = 8.0F;
        }
        event.getTable().addPool(LootPool.lootPool()
                .name("solarsmobs_ratcurrency_copper")
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(copper)
                        .when(ConfigDropChanceCondition.builder())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max))))
                .build());
        if (silverChance) {
            event.getTable().addPool(LootPool.lootPool()
                    .name("solarsmobs_ratcurrency_silver")
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(LootItem.lootTableItem(silver)
                            .when(LootItemRandomChanceCondition.randomChance(
                                    SolarsMobsServerConfig.SILVER_COIN.get().floatValue()))
                            .when(ConfigDropChanceCondition.builder()))
                    .build());
        }
    }

    private record HatbagDrop(ResourceLocation itemId, net.minecraftforge.common.ForgeConfigSpec.DoubleValue chance, String poolName) {}
}
