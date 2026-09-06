package com.solarbiscuit.client;

import com.solarbiscuit.client.bard.BardCatalogScreen;
import net.minecraft.client.Minecraft;

public final class ClientPacketHandlers {
    private ClientPacketHandlers() {}

    public static void openBardCatalog(int bardId, int cooldownTicks, int feeStacks, boolean hasPick) {
        Minecraft.getInstance().setScreen(new BardCatalogScreen(bardId, cooldownTicks, feeStacks, hasPick));
    }
}
