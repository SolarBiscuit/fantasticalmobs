package com.solarbiscuit.event;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.item.DragonClawItem;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DragonClawEvents {
    private DragonClawEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(LivingEvent.LivingTickEvent event) {
        // Staggered 10-tick cadence: the Curios check and 10-block scan don't need to run every tick,
        // and healing is already gated by PassiveRegen.INTERVAL_TICKS.
        if (event.getEntity() instanceof Player player && (player.tickCount + player.getId()) % 10 == 0) {
            DragonClawItem.tickAura(player);
        }
    }
}
