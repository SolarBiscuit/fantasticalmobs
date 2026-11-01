package com.solarbiscuit.config;

import com.google.gson.JsonObject;
import com.solarbiscuit.SolarsMobs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

public class ItemEnabledCondition implements ICondition {
    private static final ResourceLocation ID = new ResourceLocation(SolarsMobs.MOD_ID, "item_enabled");
    private final String item;

    public ItemEnabledCondition(String item) {
        this.item = item;
    }

    /**
     * Registered during RegisterEvent rather than from the mod constructor: constructors run in
     * parallel across mods and CraftingHelper's condition map isn't thread-safe.
     */
    public static void register(IEventBus modBus) {
        modBus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(ForgeRegistries.Keys.RECIPE_SERIALIZERS)) {
                CraftingHelper.register(SERIALIZER);
            }
        });
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(IContext context) {
        String path = this.item;
        int colon = path.indexOf(':');
        if (colon >= 0) {
            path = path.substring(colon + 1);
        }
        return SolarsMobsItemConfig.isEnabled(path);
    }

    public static final IConditionSerializer<ItemEnabledCondition> SERIALIZER = new IConditionSerializer<>() {
        @Override
        public void write(JsonObject json, ItemEnabledCondition value) {
            json.addProperty("item", value.item);
        }

        @Override
        public ItemEnabledCondition read(JsonObject json) {
            return new ItemEnabledCondition(GsonHelper.getAsString(json, "item"));
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    };
}
