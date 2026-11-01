package com.solarbiscuit.entity.wastelandscavenger;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * Scavenged weapons, tried in priority order: Knaves' Needs > Simply More > Pickle Tweaks > stone sword.
 * Each installed tier is taken with {@link #TIER_CHANCE}; a miss falls through to the next tier,
 * so with every mod present most carry Knaves' Needs gear and a few end up with the lesser picks.
 */
final class ScavengerWeapons {
    static final float TIER_CHANCE = 0.6F;

    /** Knaves' Needs only registers its Cloggrum weapons when The Undergarden is installed. */
    private static final List<ResourceLocation> KNAVES_NEEDS = List.of(
            id("knavesneeds", "undergarden/cloggrum/longsword"),
            id("knavesneeds", "undergarden/cloggrum/sai"),
            id("knavesneeds", "undergarden/cloggrum/cutlass"));
    private static final List<ResourceLocation> SIMPLY_MORE = List.of(id("simplymore", "iron_dagger"));
    private static final List<ResourceLocation> PICKLE_TWEAKS = List.of(id("pickletweaks", "flint_sword"));
    private static final List<List<ResourceLocation>> TIERS = List.of(KNAVES_NEEDS, SIMPLY_MORE, PICKLE_TWEAKS);

    private ScavengerWeapons() {}

    static ItemStack pick(RandomSource random) {
        for (List<ResourceLocation> tier : TIERS) {
            List<Item> available = resolve(tier);
            if (!available.isEmpty() && random.nextFloat() < TIER_CHANCE) {
                return new ItemStack(available.get(random.nextInt(available.size())));
            }
        }
        return new ItemStack(Items.STONE_SWORD);
    }

    private static List<Item> resolve(List<ResourceLocation> ids) {
        List<Item> items = new ArrayList<>(ids.size());
        for (ResourceLocation id : ids) {
            Item item = ForgeRegistries.ITEMS.getValue(id);
            if (item != null && item != Items.AIR) {
                items.add(item);
            }
        }
        return items;
    }

    @SuppressWarnings("removal")
    private static ResourceLocation id(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }
}
