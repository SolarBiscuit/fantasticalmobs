package com.solarbiscuit.item;

import com.solarbiscuit.compat.curios.CuriosCompat;
import com.solarbiscuit.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GuitarPickItem extends Item {
    public GuitarPickItem(Properties properties) {
        super(properties);
    }

    public static boolean hasForDiscount(Player player) {
        return hasInInventory(player) || isCuriosEquipped(player);
    }

    public static boolean hasInInventory(Player player) {
        Item pick = ModItems.GUITAR_PICK.get();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(pick)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isCuriosEquipped(Player player) {
        return CuriosCompat.isEquipped(player, ModItems.GUITAR_PICK.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.solarsmobs.guitar_pick.tooltip"));
    }
}
