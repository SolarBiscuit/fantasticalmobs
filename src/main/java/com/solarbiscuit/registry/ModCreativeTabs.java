package com.solarbiscuit.registry;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.config.SolarsMobsItemConfig;
import com.solarbiscuit.ratlib.registry.MobEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SolarsMobs.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.solarsmobs"))
            .icon(() -> new ItemStack(ModItems.HOLY_CROSS.get()))
            .displayItems((params, output) -> {
                for (MobEntry<?> mob : MobCatalog.ALL) {
                    if (SolarsMobsItemConfig.isEnabled(mob.spawnEgg().get())) {
                        output.accept(mob.spawnEgg().get());
                    }
                }
                accept(output, ModItems.THIEVES_GUILD_NECKLACE.get());
                accept(output, ModItems.HOLY_CROSS.get());
                accept(output, ModItems.SACRED_ENDER_RING.get());
                accept(output, ModItems.GUITAR_PICK.get());
                accept(output, ModItems.DRAGON_CLAW.get());
                accept(output, ModItems.RELIC_BAG.get());
                if (SolarsMobsItemConfig.isEnabled(ModItems.SOLARS_MOBS_GUIDE.get())) {
                    output.accept(ModItems.SOLARS_MOBS_GUIDE.get().getDefaultInstance());
                }
            })
            .build());

    private static void accept(CreativeModeTab.Output output, net.minecraft.world.item.Item item) {
        if (SolarsMobsItemConfig.isEnabled(item)) {
            output.accept(item);
        }
    }
}
