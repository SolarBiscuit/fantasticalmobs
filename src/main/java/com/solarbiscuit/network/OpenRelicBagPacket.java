package com.solarbiscuit.network;

import com.solarbiscuit.compat.curios.CuriosCompat;
import com.solarbiscuit.item.RelicBagItem;
import com.solarbiscuit.registry.ModItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record OpenRelicBagPacket() {
    public static void encode(OpenRelicBagPacket packet, FriendlyByteBuf buf) {
    }

    public static OpenRelicBagPacket decode(FriendlyByteBuf buf) {
        return new OpenRelicBagPacket();
    }

    public static void handle(OpenRelicBagPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) {
                return;
            }
            int slot = findSlot(player);
            if (slot != Integer.MIN_VALUE) {
                RelicBagItem.open(player, slot);
            }
        });
        ctx.get().setPacketHandled(true);
    }

    private static int findSlot(ServerPlayer player) {
        if (CuriosCompat.isLoaded()) {
            for (int curiosSlot : RelicBagItem.CURIOS_SLOTS) {
                ItemStack curios = CuriosCompat.getStack(player, RelicBagItem.curiosIdentifier(curiosSlot));
                if (!curios.isEmpty() && curios.is(ModItems.RELIC_BAG.get())) {
                    return curiosSlot;
                }
            }
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.RELIC_BAG.get())) {
                return i;
            }
        }
        return Integer.MIN_VALUE;
    }
}
