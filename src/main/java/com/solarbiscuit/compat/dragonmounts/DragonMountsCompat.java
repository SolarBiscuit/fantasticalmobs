package com.solarbiscuit.compat.dragonmounts;

import com.solarbiscuit.config.SolarsMobsCompatConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public final class DragonMountsCompat {
    public static final String MOD_ID = "dragonmounts";
    private static final String[] BREEDS = {"ice", "nether", "ender", "aether", "forest", "fire", "water"};

    private DragonMountsCompat() {}

    public static boolean enabled() {
        return ModList.get().isLoaded(MOD_ID) && SolarsMobsCompatConfig.dragonMountsLegacyEnabled();
    }

    public static boolean isDragon(LivingEntity entity) {
        if (!enabled() || entity == null) {
            return false;
        }
        var id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (id == null || !MOD_ID.equals(id.getNamespace())) {
            return false;
        }
        String path = id.getPath();
        return path.contains("dragon") && !path.contains("egg");
    }

    /** An egg of a random breed, or EMPTY when Dragon Mounts: Legacy is missing or disabled. */
    @SuppressWarnings("removal")
    public static ItemStack randomEgg(RandomSource random) {
        if (!enabled()) {
            return ItemStack.EMPTY;
        }
        String breed = BREEDS[random.nextInt(BREEDS.length)];
        String[] paths = {
                breed + "_dragon_egg",
                breed + "_egg",
                "dragon_egg_" + breed,
                breed + "_dragon_spawn_egg"
        };
        for (String path : paths) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(MOD_ID, path));
            if (item != null && item != Items.AIR) {
                return new ItemStack(item);
            }
        }
        ItemStack nbtEgg = nbtEgg(breed);
        return nbtEgg.isEmpty() ? ItemStack.EMPTY : nbtEgg;
    }

    @SuppressWarnings("removal")
    private static ItemStack nbtEgg(String breed) {
        String[] eggIds = {"dragon_egg", "egg", "dragon_spawn_egg"};
        for (String path : eggIds) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(MOD_ID, path));
            if (item == null || item == Items.AIR) {
                continue;
            }
            ItemStack stack = new ItemStack(item);
            CompoundTag tag = stack.getOrCreateTag();
            tag.putString("Breed", MOD_ID + ":" + breed);
            tag.putString("breed", breed);
            CompoundTag block = new CompoundTag();
            block.putString("Breed", MOD_ID + ":" + breed);
            tag.put("BlockEntityTag", block);
            return stack;
        }
        return ItemStack.EMPTY;
    }
}
