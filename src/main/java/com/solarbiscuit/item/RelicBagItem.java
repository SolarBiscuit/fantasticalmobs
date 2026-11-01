package com.solarbiscuit.item;

import com.solarbiscuit.inventory.relicbag.RelicBagMenu;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RelicBagItem extends Item {
    public static final int SIZE = 18;
    public static final int SLOT_CURIOS_RELIC_BAG = -1;
    public static final int SLOT_CURIOS_BACK = -2;
    public static final int SLOT_CURIOS_BELT = -3;
    public static final int[] CURIOS_SLOTS = {SLOT_CURIOS_RELIC_BAG, SLOT_CURIOS_BACK, SLOT_CURIOS_BELT};

    public static boolean isCuriosSlot(int slot) {
        return slot == SLOT_CURIOS_RELIC_BAG || slot == SLOT_CURIOS_BACK || slot == SLOT_CURIOS_BELT;
    }

    public static String curiosIdentifier(int slot) {
        if (slot == SLOT_CURIOS_BACK) {
            return "back";
        }
        if (slot == SLOT_CURIOS_BELT) {
            return "belt";
        }
        return "relic_bag";
    }

    public RelicBagItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.solarsmobs.relic_bag.tooltip"));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            open(serverPlayer, hand == InteractionHand.OFF_HAND ? 40 : player.getInventory().selected);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void open(ServerPlayer player, int slot) {
        NetworkHooks.openScreen(player, new RelicBagMenu.Provider(slot), buf -> buf.writeVarInt(slot));
    }

    public static SimpleContainer containerFrom(ItemStack stack) {
        SimpleContainer container = new SimpleContainer(SIZE) {
            @Override
            public boolean canPlaceItem(int index, ItemStack placed) {
                return RelicBagFilters.allowed(placed);
            }
        };
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("Items", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag entry = list.getCompound(i);
                int slotIndex = entry.getByte("Slot") & 255;
                if (slotIndex < SIZE) {
                    container.setItem(slotIndex, ItemStack.of(entry));
                }
            }
        }
        return container;
    }

    public static void save(ItemStack stack, SimpleContainer container) {
        ListTag list = new ListTag();
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack inSlot = container.getItem(i);
            if (inSlot.isEmpty()) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.putByte("Slot", (byte) i);
            inSlot.save(entry);
            list.add(entry);
        }
        stack.getOrCreateTag().put("Items", list);
    }
}
