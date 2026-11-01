package com.solarbiscuit.item;

import com.solarbiscuit.compat.curios.CuriosCompat;
import com.solarbiscuit.compat.dragonmounts.DragonMountsCompat;
import com.solarbiscuit.ratlib.entity.PassiveRegen;
import com.solarbiscuit.entity.dragonknight.DragonKnightEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DragonClawItem extends Item {
    public static final double RANGE = 10.0D;

    public DragonClawItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.solarsmobs.dragon_claw.tooltip"));
    }

    public static boolean isWorn(Player player) {
        if (player == null) {
            return false;
        }
        if (player.getMainHandItem().getItem() instanceof DragonClawItem
                || player.getOffhandItem().getItem() instanceof DragonClawItem) {
            return true;
        }
        return CuriosCompat.isLoaded() && CuriosCompat.isEquipped(player, com.solarbiscuit.registry.ModItems.DRAGON_CLAW.get());
    }

    public static void tickAura(Player player) {
        if (player.level().isClientSide || !isWorn(player)) {
            return;
        }
        AABB box = player.getBoundingBox().inflate(RANGE);
        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, box, DragonClawItem::canHeal)) {
            healDragon(entity);
        }
    }

    private static boolean canHeal(LivingEntity entity) {
        return entity.isAlive() && (entity instanceof DragonKnightEntity || DragonMountsCompat.isDragon(entity));
    }

    private static void healDragon(LivingEntity entity) {
        if (entity.getHealth() >= entity.getMaxHealth()) {
            return;
        }
        long now = entity.level().getGameTime();
        var data = entity.getPersistentData();
        if (now - data.getLong("solarsmobs.clawHeal") < PassiveRegen.INTERVAL_TICKS) {
            return;
        }
        entity.heal(PassiveRegen.HEAL_AMOUNT);
        data.putLong("solarsmobs.clawHeal", now);
    }
}
