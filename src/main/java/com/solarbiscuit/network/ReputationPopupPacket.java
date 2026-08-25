package com.solarbiscuit.network;

import com.solarbiscuit.client.ClientPacketHandlers;
import com.solarbiscuit.faction.Faction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ReputationPopupPacket(Faction faction, int oldValue, int newValue, int benefitThreshold) {
    public static void encode(ReputationPopupPacket packet, FriendlyByteBuf buf) {
        buf.writeEnum(packet.faction);
        buf.writeVarInt(packet.oldValue);
        buf.writeVarInt(packet.newValue);
        buf.writeVarInt(packet.benefitThreshold);
    }

    public static ReputationPopupPacket decode(FriendlyByteBuf buf) {
        return new ReputationPopupPacket(buf.readEnum(Faction.class), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(ReputationPopupPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.handleReputationPopup(
                        packet.faction(), packet.oldValue(), packet.newValue(), packet.benefitThreshold())));
        ctx.get().setPacketHandled(true);
    }
}
