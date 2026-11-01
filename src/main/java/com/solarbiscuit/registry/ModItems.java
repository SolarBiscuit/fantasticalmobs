package com.solarbiscuit.registry;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.item.DragonClawItem;
import com.solarbiscuit.item.GuitarPickItem;
import com.solarbiscuit.item.RelicBagItem;
import com.solarbiscuit.item.HolyCrossItem;
import com.solarbiscuit.item.SacredEnderRingItem;
import com.solarbiscuit.item.SolarsMobsGuideItem;
import com.solarbiscuit.item.ThievesGuildNecklaceItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SolarsMobs.MOD_ID);

    public static final RegistryObject<Item> THIEF_SPAWN_EGG = ITEMS.register("thief_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THIEF, 0x5C4033, 0x1A1A1A, new Item.Properties()));

    public static final RegistryObject<Item> TEMPLAR_SPAWN_EGG = ITEMS.register("templar_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TEMPLAR, 0xF0F0F0, 0xB22222, new Item.Properties()));

    public static final RegistryObject<Item> END_WARRIOR_SPAWN_EGG = ITEMS.register("end_warrior_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.END_WARRIOR, 0x1B0A2A, 0xC084FC, new Item.Properties()));

    public static final RegistryObject<Item> ARCHER_SPAWN_EGG = ITEMS.register("archer_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ARCHER, 0x3D5A2A, 0xC4A574, new Item.Properties()));

    public static final RegistryObject<Item> ARBORIST_SPAWN_EGG = ITEMS.register("arborist_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ARBORIST, 0x2E7D32, 0x8D6E63, new Item.Properties()));

    public static final RegistryObject<Item> GARDENER_SPAWN_EGG = ITEMS.register("gardener_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GARDENER, 0x4CAF50, 0xFFF176, new Item.Properties()));

    public static final RegistryObject<Item> TRAVELING_WIZARD_SPAWN_EGG = ITEMS.register("traveling_wizard_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TRAVELING_WIZARD, 0x4A148C, 0xFFD54F, new Item.Properties()));

    public static final RegistryObject<Item> MILLINER_SPAWN_EGG = ITEMS.register("milliner_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MILLINER, 0x6D4C41, 0xF5E6C8, new Item.Properties()));

    public static final RegistryObject<Item> WASTELAND_SCAVENGER_SPAWN_EGG = ITEMS.register("wasteland_scavenger_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.WASTELAND_SCAVENGER, 0x8B7355, 0x4A3220, new Item.Properties()));

    public static final RegistryObject<Item> FEASTER_SPAWN_EGG = ITEMS.register("feaster_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FEASTER, 0x5A1414, 0x9E9E9E, new Item.Properties()));

    public static final RegistryObject<Item> FORGOTTEN_KNIGHT_SPAWN_EGG = ITEMS.register("forgotten_knight_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FORGOTTEN_KNIGHT, 0x1C1C1C, 0xE8E8E8, new Item.Properties()));

    public static final RegistryObject<Item> BARD_SPAWN_EGG = ITEMS.register("bard_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.BARD, 0x5D4037, 0xFFD54F, new Item.Properties()));

    public static final RegistryObject<Item> DRAGON_KNIGHT_SPAWN_EGG = ITEMS.register("dragon_knight_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.DRAGON_KNIGHT, 0x2B2B33, 0xB71C1C, new Item.Properties()));

    public static final RegistryObject<Item> THIEVES_GUILD_NECKLACE = ITEMS.register("thieves_guild_necklace",
            () -> new ThievesGuildNecklaceItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> HOLY_CROSS = ITEMS.register("holy_cross",
            () -> new HolyCrossItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> SACRED_ENDER_RING = ITEMS.register("sacred_ender_ring",
            () -> new SacredEnderRingItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> GUITAR_PICK = ITEMS.register("guitar_pick",
            () -> new GuitarPickItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> DRAGON_CLAW = ITEMS.register("dragon_claw",
            () -> new DragonClawItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> RELIC_BAG = ITEMS.register("relic_bag",
            () -> new RelicBagItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> SOLARS_MOBS_GUIDE = ITEMS.register("solars_mobs_guide",
            () -> new SolarsMobsGuideItem(new Item.Properties().stacksTo(1)));
}
