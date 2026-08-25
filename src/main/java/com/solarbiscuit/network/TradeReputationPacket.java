package com.solarbiscuit.network;

import com.solarbiscuit.client.ClientPacketHandlers;
import com.solarbiscuit.faction.Faction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record TradeReputationPacket(Faction faction, int reputation, int discountPercent) {
    public static void encode(TradeReputationPacket packet, FriendlyByteBuf buf) {
        buf.writeEnum(packet.faction);
        buf.writeVarInt(packet.reputation);
        buf.writeVarInt(packet.discountPercent);
    }

    public static TradeReputationPacket decode(FriendlyByteBuf buf) {
        return new TradeReputationPacket(buf.readEnum(Faction.class), buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(TradeReputationPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.handleTradeReputation(
                        packet.faction(), packet.reputation(), packet.discountPercent())));
        ctx.get().setPacketHandled(true);
    }
}
