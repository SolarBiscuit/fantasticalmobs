package com.solarbiscuit.compat.fantasyarmor;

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

    public static void equipWanderingWizard(Mob mob, RandomSource random) {
        if (!isLoaded()) {
            return;
        }
        boolean fullSet = random.nextFloat() < 0.25F;
        equipSlot(mob, EquipmentSlot.HEAD, "wandering_wizard_helmet");
        if (fullSet) {
            equipSlot(mob, EquipmentSlot.CHEST, "wandering_wizard_chestplate");
            equipSlot(mob, EquipmentSlot.LEGS, "wandering_wizard_leggings");
            equipSlot(mob, EquipmentSlot.FEET, "wandering_wizard_boots");
        }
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
        return true;
    }

    @SuppressWarnings("removal")
    private static ItemStack lookup(String path) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(MOD_ID, path));
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }
}
