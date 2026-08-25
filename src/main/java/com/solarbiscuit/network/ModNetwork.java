package com.solarbiscuit.network;

import com.solarbiscuit.SolarsMobs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    @SuppressWarnings("removal")
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(SolarsMobs.MOD_ID, "main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals)
            .serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();

    private static int id;

    private ModNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(SyncReputationPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncReputationPacket::encode)
                .decoder(SyncReputationPacket::decode)
                .consumerMainThread(SyncReputationPacket::handle)
                .add();
        CHANNEL.messageBuilder(ReputationPopupPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ReputationPopupPacket::encode)
                .decoder(ReputationPopupPacket::decode)
                .consumerMainThread(ReputationPopupPacket::handle)
                .add();
        CHANNEL.messageBuilder(TradeReputationPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(TradeReputationPacket::encode)
                .decoder(TradeReputationPacket::decode)
                .consumerMainThread(TradeReputationPacket::handle)
                .add();
        CHANNEL.messageBuilder(TogglePopupsPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(TogglePopupsPacket::encode)
                .decoder(TogglePopupsPacket::decode)
                .consumerMainThread(TogglePopupsPacket::handle)
                .add();
    }

    public static void sendTo(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
