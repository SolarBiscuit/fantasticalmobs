package com.solarbiscuit.network;

import com.solarbiscuit.entity.bard.BardEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record RequestBardSongPacket(int bardId, String songId) {
    public static void encode(RequestBardSongPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.bardId);
        buf.writeUtf(packet.songId);
    }

    public static RequestBardSongPacket decode(FriendlyByteBuf buf) {
        return new RequestBardSongPacket(buf.readVarInt(), buf.readUtf());
    }

    public static void handle(RequestBardSongPacket packet, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            Entity entity = player.level().getEntity(packet.bardId);
            if (entity instanceof BardEntity bard) {
                bard.tryPlayCatalogSong(player, packet.songId);
            }
        });
        context.setPacketHandled(true);
    }
}
