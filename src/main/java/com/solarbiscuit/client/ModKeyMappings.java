package com.solarbiscuit.client;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.network.ModNetwork;
import com.solarbiscuit.network.OpenRelicBagPacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModKeyMappings {
    public static KeyMapping OPEN_RELIC_BAG;

    private ModKeyMappings() {}

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        OPEN_RELIC_BAG = new KeyMapping("key.solarsmobs.open_relic_bag", KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, "key.categories.solarsmobs");
        event.register(OPEN_RELIC_BAG);
    }

    @Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, value = Dist.CLIENT)
    public static final class ForgeEvents {
        private ForgeEvents() {}

        @SubscribeEvent
        public static void onKey(InputEvent.Key event) {
            if (OPEN_RELIC_BAG != null && OPEN_RELIC_BAG.consumeClick()) {
                ModNetwork.sendToServer(new OpenRelicBagPacket());
            }
        }
    }
}
