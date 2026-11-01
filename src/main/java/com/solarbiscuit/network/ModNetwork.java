package com.solarbiscuit.network;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.ratlib.network.NetworkChannel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;

public final class ModNetwork {
    public static final NetworkChannel CHANNEL = new NetworkChannel(SolarsMobs.MOD_ID, "1");

    private ModNetwork() {}

    public static void register() {
        CHANNEL.register(OpenBardCatalogPacket.class, NetworkDirection.PLAY_TO_CLIENT,
                OpenBardCatalogPacket::encode, OpenBardCatalogPacket::decode, OpenBardCatalogPacket::handle);
        CHANNEL.register(RequestBardSongPacket.class, NetworkDirection.PLAY_TO_SERVER,
                RequestBardSongPacket::encode, RequestBardSongPacket::decode, RequestBardSongPacket::handle);
        CHANNEL.register(OpenRelicBagPacket.class, NetworkDirection.PLAY_TO_SERVER,
                OpenRelicBagPacket::encode, OpenRelicBagPacket::decode, OpenRelicBagPacket::handle);
    }

    public static void sendTo(ServerPlayer player, Object packet) {
        CHANNEL.sendTo(player, packet);
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }
}
