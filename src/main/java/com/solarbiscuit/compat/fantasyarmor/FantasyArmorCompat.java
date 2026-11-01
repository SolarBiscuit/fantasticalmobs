package com.solarbiscuit.compat.fantasyarmor;

import com.solarbiscuit.entity.SpawnHealth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public final class FantasyArmorCompat {
    public static final String MOD_ID = "fantasy_armor";

    private FantasyArmorCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static boolean tryEquipThiefSet(Mob mob, RandomSource random) {
        if (!isLoaded() || random.nextFloat() >= 0.05F) {
            return false;
        }
        return equipSlots(mob,
                EquipmentSlot.HEAD, "thief_helmet",
                EquipmentSlot.CHEST, "thief_chestplate",
                EquipmentSlot.LEGS, "thief_leggings",
                EquipmentSlot.FEET, "thief_boots");
    }

    /** Full Wandering Wizard set for Traveling Wizards; false when Fantasy Armor is missing. */
    public static boolean equipWanderingWizard(Mob mob) {
        if (!isLoaded()) {
            return false;
        }
        return equipSlots(mob,
                EquipmentSlot.HEAD, "wandering_wizard_helmet",
                EquipmentSlot.CHEST, "wandering_wizard_chestplate",
                EquipmentSlot.LEGS, "wandering_wizard_leggings",
                EquipmentSlot.FEET, "wandering_wizard_boots");
    }

    /** Full Sunset Wings set for Dragon Knights; false when Fantasy Armor is missing. */
    public static boolean equipSunsetWings(Mob mob) {
        if (!isLoaded()) {
            return false;
        }
        return equipSlots(mob,
                EquipmentSlot.HEAD, "sunset_wings_helmet",
                EquipmentSlot.CHEST, "sunset_wings_chestplate",
                EquipmentSlot.LEGS, "sunset_wings_leggings",
                EquipmentSlot.FEET, "sunset_wings_boots");
    }

    /** Full Flesh of the Feaster set for Feasters; false when Fantasy Armor is missing. */
    public static boolean equipFeaster(Mob mob) {
        if (!isLoaded()) {
            return false;
        }
        return equipSlots(mob,
                EquipmentSlot.HEAD, "flesh_of_the_feaster_helmet",
                EquipmentSlot.CHEST, "flesh_of_the_feaster_chestplate",
                EquipmentSlot.LEGS, "flesh_of_the_feaster_leggings",
                EquipmentSlot.FEET, "flesh_of_the_feaster_boots");
    }

    /** Full Chess Board Knight set for Forgotten Knights; false when Fantasy Armor is missing. */
    public static boolean equipChessKnight(Mob mob) {
        if (!isLoaded()) {
            return false;
        }
        return equipSlots(mob,
                EquipmentSlot.HEAD, "chess_board_knight_helmet",
                EquipmentSlot.CHEST, "chess_board_knight_chestplate",
                EquipmentSlot.LEGS, "chess_board_knight_leggings",
                EquipmentSlot.FEET, "chess_board_knight_boots");
    }

    private static boolean equipSlots(Mob mob, Object... slotAndPath) {
        boolean any = false;
        for (int i = 0; i + 1 < slotAndPath.length; i += 2) {
            any |= equipSlot(mob, (EquipmentSlot) slotAndPath[i], (String) slotAndPath[i + 1]);
        }
        return any;
    }

    private static boolean equipSlot(Mob mob, EquipmentSlot slot, String path) {
        ItemStack stack = lookup(path);
        if (stack.isEmpty()) {
            return false;
        }
        mob.setItemSlot(slot, stack);
        // Some sets add max health, which only applies on the first tick.
        SpawnHealth.mark(mob);
        return true;
    }

    @SuppressWarnings("removal")
    private static ItemStack lookup(String path) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(MOD_ID, path));
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }
}
