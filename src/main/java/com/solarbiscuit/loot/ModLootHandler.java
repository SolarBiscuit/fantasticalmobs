package com.solarbiscuit.loot;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.compat.EconomyCompat;
import com.solarbiscuit.config.MobId;
import com.solarbiscuit.config.SolarsMobsEntityConfig;
import com.solarbiscuit.config.SolarsMobsItemConfig;
import com.solarbiscuit.ratlib.economy.KillCoinDrops;
import com.solarbiscuit.ratlib.loot.ConfigDropChanceCondition;
import com.solarbiscuit.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModLootHandler {
    /** Coin drops from Solar's Mobs are re-mixed into at most this many stacks. */
    public static final int MAX_COIN_STACKS = KillCoinDrops.MAX_COIN_STACKS;
    private static final String SIMPLE_HATS_ID = "simplehats";
    private static final ResourceLocation SHARED_MOB_LOOT =
            new ResourceLocation(SolarsMobs.MOD_ID, "entities/shared");
    private static final ResourceLocation SIMPLE_DUNGEON =
            new ResourceLocation("minecraft", "chests/simple_dungeon");
    private static final List<ResourceLocation> RELIC_CHESTS = List.of(
            SIMPLE_DUNGEON,
            new ResourceLocation("minecraft", "chests/abandoned_mineshaft"),
            new ResourceLocation("minecraft", "chests/desert_pyramid"),
            new ResourceLocation("minecraft", "chests/jungle_temple"),
            new ResourceLocation("minecraft", "chests/woodland_mansion"),
            new ResourceLocation("minecraft", "chests/nether_bridge"),
            new ResourceLocation("minecraft", "chests/stronghold_corridor"),
            new ResourceLocation("minecraft", "chests/ancient_city"),
            new ResourceLocation("minecraft", "chests/buried_treasure"),
            new ResourceLocation("minecraft", "chests/ruined_portal"),
            new ResourceLocation("minecraft", "chests/shipwreck_treasure"),
            new ResourceLocation("minecraft", "chests/simple_dungeon"),
            new ResourceLocation("minecraft", "chests/underwater_ruin_big"),
            new ResourceLocation("minecraft", "chests/pillager_outpost")
    );
    private static final ResourceLocation ARCHER_LOOT =
            new ResourceLocation(SolarsMobs.MOD_ID, "entities/archer");
    private static final String SUPPLEMENTARIES_ID = "supplementaries";
    private static final ResourceLocation QUIVER =
            new ResourceLocation(SUPPLEMENTARIES_ID, "quiver");

    private static final Set<ResourceLocation> HATBAG_SKIP = Set.of();
    private static final List<HatbagDrop> HATBAGS = List.of(
            new HatbagDrop(new ResourceLocation(SIMPLE_HATS_ID, "hatbag_epic"), SolarsMobsEntityConfig.HATBAG_EPIC, "solarsmobs_hatbag_epic"),
            new HatbagDrop(new ResourceLocation(SIMPLE_HATS_ID, "hatbag_rare"), SolarsMobsEntityConfig.HATBAG_RARE, "solarsmobs_hatbag_rare"),
            new HatbagDrop(new ResourceLocation(SIMPLE_HATS_ID, "hatbag_uncommon"), SolarsMobsEntityConfig.HATBAG_UNCOMMON, "solarsmobs_hatbag_uncommon"),
            new HatbagDrop(new ResourceLocation(SIMPLE_HATS_ID, "hatbag_common"), SolarsMobsEntityConfig.HATBAG_COMMON, "solarsmobs_hatbag_common")
    );

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation id = event.getName();

        if (SIMPLE_DUNGEON.equals(id) && SolarsMobsItemConfig.isEnabled(ModItems.THIEVES_GUILD_NECKLACE.get())) {
            event.getTable().addPool(LootPool.lootPool()
                    .name("solarsmobs_thieves_guild_necklace")
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(LootItem.lootTableItem(ModItems.THIEVES_GUILD_NECKLACE.get())
                            .when(LootItemRandomChanceCondition.randomChance(
                                    SolarsMobsEntityConfig.DUNGEON_NECKLACE.get().floatValue())))
                    .build());
        }

        if (RELIC_CHESTS.contains(id)) {
            if (SolarsMobsItemConfig.isEnabled(ModItems.DRAGON_CLAW.get())) {
                event.getTable().addPool(LootPool.lootPool()
                        .name("solarsmobs_dragon_claw")
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ModItems.DRAGON_CLAW.get())
                                .when(LootItemRandomChanceCondition.randomChance(0.06F)))
                        .build());
            }
            if (SolarsMobsItemConfig.isEnabled(ModItems.RELIC_BAG.get())) {
                event.getTable().addPool(LootPool.lootPool()
                        .name("solarsmobs_relic_bag")
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ModItems.RELIC_BAG.get())
                                .when(LootItemRandomChanceCondition.randomChance(0.04F)))
                        .build());
            }
        }

        if (isSolarMobLoot(id) && !HATBAG_SKIP.contains(id)) {
            addHatbagPools(event);
        }
        if (ARCHER_LOOT.equals(id) && ModList.get().isLoaded(SUPPLEMENTARIES_ID)) {
            Item quiver = ForgeRegistries.ITEMS.getValue(QUIVER);
            if (quiver != null && quiver != Items.AIR) {
                event.getTable().addPool(LootPool.lootPool()
                        .name("solarsmobs_supplementaries_quiver")
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(quiver)
                                .when(LootItemRandomChanceCondition.randomChance(
                                        SolarsMobsEntityConfig.QUIVER.get().floatValue()))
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

    /**
     * Copper value a kill adds to the pile. Rolled log-uniformly between the configured min and max
     * (1 silver to 1 platinum by default), so silver-, gold- and platinum-sized piles are about equally likely.
     */
    /** Registered with RatLib's KillCoinDrops, which mixes the result into the death drops. */
    public static long rollKillCoins(LivingEntity entity) {
        MobId mob = MobId.of(entity.getType());
        // Dragon Knights and Bards use their own drops.
        if (!EconomyCompat.coinsEnabled() || mob == null || mob == MobId.DRAGON_KNIGHT || mob == MobId.BARD) {
            return 0L;
        }
        RandomSource random = entity.getRandom();
        if (random.nextFloat() >= SolarsMobsEntityConfig.dropMultiplier(entity)) {
            return 0L;
        }
        return KillCoinDrops.rollLogUniform(random, SolarsMobsEntityConfig.COIN_DROP_MIN.get(),
                SolarsMobsEntityConfig.COIN_DROP_MAX.get());
    }

    private record HatbagDrop(ResourceLocation itemId, net.minecraftforge.common.ForgeConfigSpec.DoubleValue chance, String poolName) {}
}
