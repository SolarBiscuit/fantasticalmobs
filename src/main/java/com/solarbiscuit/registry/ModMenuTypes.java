package com.solarbiscuit.registry;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.inventory.relicbag.RelicBagMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, SolarsMobs.MOD_ID);

    public static final RegistryObject<MenuType<RelicBagMenu>> RELIC_BAG =
            MENUS.register("relic_bag", () -> IForgeMenuType.create(RelicBagMenu::fromBuffer));
}
