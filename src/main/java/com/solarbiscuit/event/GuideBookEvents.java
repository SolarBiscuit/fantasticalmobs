package com.solarbiscuit.event;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.item.SolarsMobsGuideItem;
import com.solarbiscuit.config.SolarsMobsItemConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GuideBookEvents {
    private static final String GOT_GUIDE = "solarsmobs_got_guide";

    private GuideBookEvents() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (persisted.getBoolean(GOT_GUIDE)) {
            return;
        }
        if (!SolarsMobsItemConfig.isEnabled(SolarsMobsGuideItem.createStack())) {
            return;
        }
        persisted.putBoolean(GOT_GUIDE, true);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        ItemStack guide = SolarsMobsGuideItem.createStack();
        if (!player.addItem(guide)) {
            player.drop(guide, false);
        }
    }
}
