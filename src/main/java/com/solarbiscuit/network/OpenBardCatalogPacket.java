package com.solarbiscuit.network;

import com.solarbiscuit.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record OpenBardCatalogPacket(int bardId, int cooldownTicks, int feeStacks, boolean hasPick) {
    public static void encode(OpenBardCatalogPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.bardId);
        buf.writeVarInt(packet.cooldownTicks);
        buf.writeVarInt(packet.feeStacks);
        buf.writeBoolean(packet.hasPick);
    }

    public static OpenBardCatalogPacket decode(FriendlyByteBuf buf) {
        return new OpenBardCatalogPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
    }

    public static void handle(OpenBardCatalogPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.openBardCatalog(
                        packet.bardId(), packet.cooldownTicks(), packet.feeStacks(), packet.hasPick())));
        ctx.get().setPacketHandled(true);
    }
}
