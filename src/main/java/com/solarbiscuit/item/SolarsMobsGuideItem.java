package com.solarbiscuit.item;

import com.solarbiscuit.compat.patchouli.PatchouliCompat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SolarsMobsGuideItem extends Item {
    public static final String BOOK_NBT = "patchouli:book";
    public static final String BOOK_ID = "solarsmobs:solars_mobs_guide";

    public SolarsMobsGuideItem(Properties properties) {
        super(properties);
    }

    public static ItemStack createStack() {
        ItemStack stack = new ItemStack(com.solarbiscuit.registry.ModItems.SOLARS_MOBS_GUIDE.get());
        applyBookTag(stack);
        return stack;
    }

    public static void applyBookTag(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(BOOK_NBT, BOOK_ID);
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        applyBookTag(stack);
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        applyBookTag(stack);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (PatchouliCompat.isLoaded()) {
                PatchouliCompat.openBook(serverPlayer);
            } else {
                serverPlayer.displayClientMessage(
                        Component.translatable("item.solarsmobs.solars_mobs_guide.missing_patchouli"), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!stack.getOrCreateTag().contains(BOOK_NBT)) {
            applyBookTag(stack);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.solarsmobs.solars_mobs_guide.tooltip"));
    }
}
