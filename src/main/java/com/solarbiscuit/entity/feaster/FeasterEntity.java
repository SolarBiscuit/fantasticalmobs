package com.solarbiscuit.entity.feaster;

import com.solarbiscuit.compat.fantasyarmor.FantasyArmorCompat;
import com.solarbiscuit.compat.fantasyweapons.FantasyWeaponsCompat;
import com.solarbiscuit.entity.NeutralHumanoidEntity;
import com.solarbiscuit.faction.FactionIds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Evil-faction brute of the wastelands and abandoned colonies. Like the Scavenger it only fights
 * players who hit it; it does hunt zombies and skeletons.
 */
public class FeasterEntity extends NeutralHumanoidEntity {
    public static final int MAX_SKINS = 8;

    public FeasterEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public ResourceLocation getFactionId() {
        return FactionIds.EVIL;
    }

    @Override
    protected int maxSkins() {
        return MAX_SKINS;
    }

    @Override
    protected boolean huntsUndead() {
        return true;
    }

    /** A player's 20 health plus 10 hearts. */
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void equip(RandomSource random) {
        FantasyArmorCompat.equipFeaster(this);
        ItemStack battleaxe = FantasyWeaponsCompat.weapon("weapon_golden_horns_battleaxe");
        if (!battleaxe.isEmpty()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, battleaxe);
            return;
        }
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_AXE));
        this.setItemSlot(EquipmentSlot.OFFHAND, createBannerShield());
    }

    /** Red shield with a gray gradient and straight cross. */
    public static ItemStack createBannerShield() {
        ItemStack shield = new ItemStack(Items.SHIELD);
        CompoundTag blockEntityTag = new CompoundTag();
        blockEntityTag.putString("id", "minecraft:banner");
        blockEntityTag.putInt("Base", 14);
        ListTag patterns = new ListTag();
        patterns.add(bannerPattern("gru", 7));
        patterns.add(bannerPattern("sc", 7));
        blockEntityTag.put("Patterns", patterns);
        shield.getOrCreateTag().put("BlockEntityTag", blockEntityTag);
        return shield;
    }

    private static CompoundTag bannerPattern(String pattern, int color) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Pattern", pattern);
        tag.putInt("Color", color);
        return tag;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            tickShieldBlock();
        }
    }

    /** Raises the shield against a swinging melee attacker. */
    private void tickShieldBlock() {
        if (!this.getOffhandItem().is(Items.SHIELD)) {
            return;
        }
        LivingEntity target = this.getTarget();
        boolean incomingMelee = target != null && target.swinging && this.distanceTo(target) < 4.0F;
        if (incomingMelee) {
            this.startUsingItem(InteractionHand.OFF_HAND);
        } else if (this.isUsingItem() && this.getUsedItemHand() == InteractionHand.OFF_HAND) {
            this.stopUsingItem();
        }
    }
}
