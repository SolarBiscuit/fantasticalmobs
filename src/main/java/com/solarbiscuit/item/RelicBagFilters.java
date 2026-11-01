package com.solarbiscuit.item;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.compat.curios.CuriosCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

public final class RelicBagFilters {
    private static final Set<String> NAMESPACES = Set.of(
            "relics", "artifacts", "darkutils", "botania", "curios", SolarsMobs.MOD_ID);
    private static final Set<String> SOLAR_CHARMS = Set.of(
            "holy_cross", "guitar_pick", "thieves_guild_necklace", "sacred_ender_ring", "dragon_claw");
    private static final String[] CURIOS_TAGS = {
            "charm", "necklace", "ring", "head", "back", "belt", "hands", "bracelet", "curio"
    };

    private RelicBagFilters() {}

    public static boolean allowed(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() instanceof RelicBagItem) {
            return false;
        }
        var id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) {
            return false;
        }
        if (SolarsMobs.MOD_ID.equals(id.getNamespace())) {
            return SOLAR_CHARMS.contains(id.getPath());
        }
        if (NAMESPACES.contains(id.getNamespace())) {
            if ("botania".equals(id.getNamespace())) {
                return isBotaniaTrinket(id.getPath());
            }
            if ("darkutils".equals(id.getNamespace())) {
                return id.getPath().contains("charm") || id.getPath().contains("ring") || id.getPath().contains("amulet");
            }
            return true;
        }
        return isCurioTagged(stack);
    }

    private static boolean isBotaniaTrinket(String path) {
        return path.contains("ring") || path.contains("charm") || path.contains("belt") || path.contains("pendant")
                || path.contains("circlet") || path.contains("amulet") || path.contains("cloak") || path.contains("tiara")
                || path.contains("band") || path.contains("bauble") || path.contains("relic") || path.contains("trinket");
    }

    @SuppressWarnings("removal")
    private static boolean isCurioTagged(ItemStack stack) {
        if (!CuriosCompat.isLoaded()) {
            return false;
        }
        Item item = stack.getItem();
        for (String slot : CURIOS_TAGS) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, new ResourceLocation("curios", slot));
            if (stack.is(tag) || item.builtInRegistryHolder().is(tag)) {
                return true;
            }
        }
        return false;
    }
}
