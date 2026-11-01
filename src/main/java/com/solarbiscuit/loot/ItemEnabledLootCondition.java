package com.solarbiscuit.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.config.SolarsMobsItemConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public record ItemEnabledLootCondition(String item) implements LootItemCondition {
    public static final DeferredRegister<LootItemConditionType> TYPES =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, SolarsMobs.MOD_ID);
    public static final RegistryObject<LootItemConditionType> TYPE =
            TYPES.register("item_enabled", () -> new LootItemConditionType(new Serializer()));

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }

    @Override
    public LootItemConditionType getType() {
        return TYPE.get();
    }

    @Override
    public boolean test(LootContext context) {
        String path = this.item;
        int colon = path.indexOf(':');
        if (colon >= 0) {
            path = path.substring(colon + 1);
        }
        return SolarsMobsItemConfig.isEnabled(path);
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<ItemEnabledLootCondition> {
        @Override
        public void serialize(JsonObject json, ItemEnabledLootCondition value, JsonSerializationContext context) {
            json.addProperty("item", value.item());
        }

        @Override
        public ItemEnabledLootCondition deserialize(JsonObject json, JsonDeserializationContext context) {
            return new ItemEnabledLootCondition(GsonHelper.getAsString(json, "item"));
        }
    }
}
