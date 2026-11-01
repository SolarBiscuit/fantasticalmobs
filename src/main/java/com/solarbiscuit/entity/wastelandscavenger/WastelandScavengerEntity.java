package com.solarbiscuit.entity.wastelandscavenger;

import com.solarbiscuit.entity.NeutralHumanoidEntity;
import com.solarbiscuit.entity.SolarPresence;
import com.solarbiscuit.faction.FactionIds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Neutral wasteland survivor. Never starts a fight with players; once hit it fights back and may
 * lob a single splash potion of Slowness at its attacker. Hostile monsters (except creepers) hunt it,
 * see {@link com.solarbiscuit.event.SolarEntityEvents}.
 */
public class WastelandScavengerEntity extends NeutralHumanoidEntity {
    public static final int MAX_SKINS = 3;
    private static final float POTION_MIN_RANGE = 3.0F;
    private static final float POTION_MAX_RANGE = 10.0F;

    private boolean thrownSlowness;

    public WastelandScavengerEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public ResourceLocation getFactionId() {
        return FactionIds.NEUTRAL;
    }

    @Override
    protected int maxSkins() {
        return MAX_SKINS;
    }

    /** Player-like: 20 health, 4 armor. Weapon damage comes from the held item. */
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void equip(RandomSource random) {
        this.setItemSlot(EquipmentSlot.MAINHAND, ScavengerWeapons.pick(random));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            tryThrowSlowness();
        }
    }

    /** One splash potion of Slowness I per life, aimed at a player who has hit it. */
    private void tryThrowSlowness() {
        if (this.thrownSlowness || !(this.getTarget() instanceof Player target) || !target.isAlive()
                || (this.getLastHurtByMob() != target && !this.isAngryAt(target))
                || target.getAbilities().invulnerable) {
            return;
        }
        float distance = this.distanceTo(target);
        if (distance < POTION_MIN_RANGE || distance > POTION_MAX_RANGE || !this.hasLineOfSight(target)) {
            return;
        }
        this.thrownSlowness = true;
        ThrownPotion thrown = new ThrownPotion(this.level(), this);
        thrown.setItem(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), Potions.SLOWNESS));
        Vec3 delta = target.getDeltaMovement();
        double dx = target.getX() + delta.x - this.getX();
        double dy = target.getEyeY() - 1.1D - this.getY();
        double dz = target.getZ() + delta.z - this.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        thrown.shoot(dx, dy + horizontal * 0.2D, dz, 0.75F, 8.0F);
        this.level().addFreshEntity(thrown);
        this.playSound(SoundEvents.WITCH_THROW, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
        this.swing(InteractionHand.MAIN_HAND);
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        SolarPresence.scavenger(this, 1);
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        SolarPresence.scavenger(this, -1);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        // Immune to Slowness, including splash from its own potion.
        return effect.getEffect() != MobEffects.MOVEMENT_SLOWDOWN && super.canBeAffected(effect);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("ThrownSlowness", this.thrownSlowness);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.thrownSlowness = tag.getBoolean("ThrownSlowness");
    }
}
