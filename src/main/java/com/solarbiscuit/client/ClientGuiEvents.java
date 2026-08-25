package com.solarbiscuit.client;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.reputation.ReputationThresholds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientGuiEvents {
    private ClientGuiEvents() {}

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof MerchantScreen) || !ClientReputation.hasTradeOverlay()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Component line = Component.translatable("solarsmobs.reputation.trade_label",
                ReputationThresholds.factionName(ClientReputation.tradeFaction()),
                ClientReputation.tradeReputation(),
                ClientReputation.tradeDiscount());
        event.getGuiGraphics().drawString(mc.font, line, 8, 6, 0xFFFFFF, true);
    }

    @SubscribeEvent
    public static void onScreenClose(ScreenEvent.Closing event) {
        if (event.getScreen() instanceof MerchantScreen) {
            ClientReputation.clearTradeOverlay();
        }
    }
}
