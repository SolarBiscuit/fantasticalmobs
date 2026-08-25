package com.solarbiscuit.network;

import com.solarbiscuit.client.ClientPacketHandlers;
import com.solarbiscuit.faction.Faction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public record SyncReputationPacket(EnumMap<Faction, Integer> scores) {
    public static SyncReputationPacket of(Map<Faction, Integer> scores) {
        return new SyncReputationPacket(new EnumMap<>(scores));
    }

    public static void encode(SyncReputationPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.scores.size());
        packet.scores.forEach((faction, value) -> {
            buf.writeEnum(faction);
            buf.writeVarInt(value);
        });
    }

    public static SyncReputationPacket decode(FriendlyByteBuf buf) {
        EnumMap<Faction, Integer> scores = new EnumMap<>(Faction.class);
        int size = buf.readVarInt();
        for (int i = 0; i < size; i++) {
            scores.put(buf.readEnum(Faction.class), buf.readVarInt());
        }
        return new SyncReputationPacket(scores);
    }

    public static void handle(SyncReputationPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.handleSyncReputation(packet.scores())));
        ctx.get().setPacketHandled(true);
    }
}
