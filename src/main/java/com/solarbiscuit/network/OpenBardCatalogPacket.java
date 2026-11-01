package com.solarbiscuit.network;

import com.solarbiscuit.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** {@code songNames} parallels {@code songIds}: clients don't have the server's bard_songs data. */
public record OpenBardCatalogPacket(int bardId, int cooldownTicks, int feeStacks, boolean hasPick, List<String> songIds,
                                    List<String> songNames) {
    public static void encode(OpenBardCatalogPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.bardId);
        buf.writeVarInt(packet.cooldownTicks);
        buf.writeVarInt(packet.feeStacks);
        buf.writeBoolean(packet.hasPick);
        buf.writeVarInt(packet.songIds.size());
        for (int i = 0; i < packet.songIds.size(); i++) {
            buf.writeUtf(packet.songIds.get(i));
            buf.writeUtf(packet.songNames.get(i));
        }
    }

    public static OpenBardCatalogPacket decode(FriendlyByteBuf buf) {
        int bardId = buf.readVarInt();
        int cooldown = buf.readVarInt();
        int stacks = buf.readVarInt();
        boolean pick = buf.readBoolean();
        int count = buf.readVarInt();
        List<String> ids = new ArrayList<>(count);
        List<String> names = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            ids.add(buf.readUtf());
            names.add(buf.readUtf());
        }
        return new OpenBardCatalogPacket(bardId, cooldown, stacks, pick, ids, names);
    }

    public static void handle(OpenBardCatalogPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.openBardCatalog(
                        packet.bardId(), packet.cooldownTicks(), packet.feeStacks(), packet.hasPick(), packet.songIds(), packet.songNames())));
        ctx.get().setPacketHandled(true);
    }
}
