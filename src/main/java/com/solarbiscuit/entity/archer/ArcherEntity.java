package com.solarbiscuit.entity.archer;

import com.solarbiscuit.ratlib.entity.DelegatingNeutralMob;
import com.solarbiscuit.ratlib.entity.PersistentAngerStore;
import com.solarbiscuit.ratlib.entity.SkinIndex;
import com.solarbiscuit.ratlib.entity.EquipmentDrops;
import com.solarbiscuit.ratlib.faction.Factioned;
import com.solarbiscuit.faction.FactionIds;
import com.solarbiscuit.faction.FactionRelations;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import com.solarbiscuit.ratlib.entity.crowd.CrowdAwareStrollGoal;
import com.solarbiscuit.ratlib.entity.crowd.CrowdAwareTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

public class ArcherEntity extends Monster implements DelegatingNeutralMob, Factioned, RangedAttackMob, CrossbowAttackMob {
    public static final int MAX_SKINS = 4;
    public static final float SHOT_RANGE = 12.0F;
    public static final float REPOSITION_RANGE = 1.0F;
    public static final int REPOSITION_COOLDOWN_TICKS = 200;

    private static final EntityDataAccessor<Integer> DATA_SKIN = SkinIndex.define(ArcherEntity.class);
    private static final EntityDataAccessor<Boolean> DATA_CHARGING_CROSSBOW =
            SynchedEntityData.defineId(ArcherEntity.class, EntityDataSerializers.BOOLEAN);

    private final PersistentAngerStore anger = new PersistentAngerStore();
    private int repositionCooldown;
    private boolean backpedaling;

    public ArcherEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public PersistentAngerStore ratlibAnger() {
        return this.anger;
    }

    @Override
    public ResourceLocation getFactionId() {
        return FactionIds.NEUTRAL;
    }

    public int getSkinIndex() {
        return SkinIndex.get(this.entityData, DATA_SKIN);
    }

    public void setSkinIndex(int index) {
        SkinIndex.set(this.entityData, DATA_SKIN, index, MAX_SKINS);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ARMOR, 0.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        SkinIndex.register(this.entityData, DATA_SKIN);
        this.entityData.define(DATA_CHARGING_CROSSBOW, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RepositionGoal(this));
        this.goalSelector.addGoal(3, new RangedBowAttackGoal<>(this, 1.0D, 10, SHOT_RANGE));
        this.goalSelector.addGoal(3, new RangedCrossbowAttackGoal<>(this, 1.0D, SHOT_RANGE));
        this.goalSelector.addGoal(5, new CrowdAwareStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                living -> living instanceof Player player
                        && (this.isAngryAt(player) || FactionRelations.shouldHuntPlayer(this, player))));
        this.targetSelector.addGoal(3, new CrowdAwareTargetGoal<>(this, LivingEntity.class, 10, true, false,
                FactionRelations::isMonsterFoe));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            if (this.repositionCooldown > 0) {
                this.repositionCooldown--;
            }
            if (this.level() instanceof ServerLevel serverLevel) {
                this.updatePersistentAnger(serverLevel, true);
            }
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        setSkinIndex(this.random.nextInt(MAX_SKINS));
        ItemStack weapon = this.random.nextBoolean() ? new ItemStack(Items.BOW) : new ItemStack(Items.CROSSBOW);
        this.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        EquipmentDrops.disableAll(this);
        return data;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && source.getEntity() instanceof Player player && this.isAlive()) {
            this.setPersistentAngerTarget(player.getUUID());
            this.startPersistentAngerTimer();
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canFireProjectileWeapon(ProjectileWeaponItem weapon) {
        return weapon instanceof BowItem || weapon instanceof CrossbowItem;
    }

    @Override
    public ItemStack getProjectile(ItemStack weapon) {
        if (this.random.nextFloat() < 0.05F) {
            ItemStack tipped = new ItemStack(Items.TIPPED_ARROW);
            net.minecraft.world.item.alchemy.Potion potion = switch (this.random.nextInt(3)) {
                case 0 -> net.minecraft.world.item.alchemy.Potions.POISON;
                case 1 -> net.minecraft.world.item.alchemy.Potions.SLOWNESS;
                default -> net.minecraft.world.item.alchemy.Potions.WEAKNESS;
            };
            return net.minecraft.world.item.alchemy.PotionUtils.setPotion(tipped, potion);
        }
        return new ItemStack(Items.ARROW);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (this.isHolding(stack -> stack.getItem() instanceof CrossbowItem)) {
            ItemStack crossbow = this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, item -> item instanceof CrossbowItem));
            if (!CrossbowItem.isCharged(crossbow)) {
                CrossbowItem.setCharged(crossbow, true);
            }
            this.performCrossbowAttack(this, 1.6F);
            return;
        }
        ItemStack bow = this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, item -> item instanceof BowItem));
        float power = Math.max(velocity, 1.0F);
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, this.getProjectile(bow), power);
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.3333333333333333D) - arrow.getY();
        double dz = target.getZ() - this.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        arrow.shoot(dx, dy + dist * 0.2D, dz, 1.6F, 14 - this.level().getDifficulty().getId() * 4);
        arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(arrow);
    }

    @Override
    public void shootCrossbowProjectile(LivingEntity target, ItemStack crossbow, Projectile projectile, float angle) {
        this.shootCrossbowProjectile(this, target, projectile, angle, 1.6F);
    }

    @Override
    public void onCrossbowAttackPerformed() {
        this.noActionTime = 0;
    }

    @Override
    public void setChargingCrossbow(boolean charging) {
        this.entityData.set(DATA_CHARGING_CROSSBOW, charging);
    }

    public boolean isChargingCrossbow() {
        return this.entityData.get(DATA_CHARGING_CROSSBOW);
    }

    public boolean isChargingShot() {
        return this.isUsingItem() || this.isChargingCrossbow();
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof ArcherEntity) {
            return false;
        }
        if (FactionRelations.cannotAttackPlayer(this, target)) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.addPersistentAngerSaveData(tag);
        SkinIndex.save(tag, getSkinIndex());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.readPersistentAngerSaveData(this.level(), tag);
        if (tag.contains(SkinIndex.TAG)) {
            setSkinIndex(SkinIndex.load(tag, MAX_SKINS));
        }
    }

    private static class RepositionGoal extends Goal {
        private static final double SPEED = 1.15D;
        private final ArcherEntity archer;
        private double destX;
        private double destY;
        private double destZ;
        private int ticks;
        private int bowTicks;

        RepositionGoal(ArcherEntity archer) {
            this.archer = archer;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.archer.repositionCooldown > 0) {
                return false;
            }
            LivingEntity target = this.archer.getTarget();
            return target != null && target.isAlive() && this.archer.distanceTo(target) <= REPOSITION_RANGE;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.archer.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            if (this.ticks > 80) {
                return false;
            }
            double remaining = this.archer.distanceToSqr(this.destX, this.destY, this.destZ);
            return remaining > 1.0D;
        }

        @Override
        public void start() {
            LivingEntity target = this.archer.getTarget();
            this.ticks = 0;
            this.bowTicks = 0;
            int extra = this.archer.getRandom().nextInt(6);
            double distance = 4.0D + extra;
            this.archer.backpedaling = extra <= 2 && this.archer.getRandom().nextBoolean();
            double dx = this.archer.getX() - (target != null ? target.getX() : this.archer.getX());
            double dz = this.archer.getZ() - (target != null ? target.getZ() : this.archer.getZ());
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < 0.001D) {
                dx = this.archer.getRandom().nextGaussian();
                dz = this.archer.getRandom().nextGaussian();
                dist = Math.sqrt(dx * dx + dz * dz);
            }
            this.destX = this.archer.getX() + dx / dist * distance;
            this.destY = this.archer.getY();
            this.destZ = this.archer.getZ() + dz / dist * distance;
            this.archer.setSprinting(!this.archer.backpedaling);
        }

        @Override
        public void stop() {
            this.archer.setSprinting(false);
            this.archer.backpedaling = false;
            this.archer.getNavigation().stop();
            this.archer.stopUsingItem();
            this.archer.repositionCooldown = REPOSITION_COOLDOWN_TICKS;
        }

        @Override
        public void tick() {
            LivingEntity target = this.archer.getTarget();
            if (target == null) {
                return;
            }
            this.ticks++;
            this.archer.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.archer.backpedaling) {
                this.archer.getNavigation().stop();
                this.archer.getMoveControl().strafe(-0.7F, 0.0F);
            } else if (this.ticks % 5 == 0) {
                this.archer.getNavigation().moveTo(this.destX, this.destY, this.destZ, SPEED);
            }
            tryShoot(target);
        }

        private void tryShoot(LivingEntity target) {
            if (this.archer.isHolding(stack -> stack.getItem() instanceof CrossbowItem)) {
                InteractionHand hand = ProjectileUtil.getWeaponHoldingHand(this.archer, item -> item instanceof CrossbowItem);
                ItemStack crossbow = this.archer.getItemInHand(hand);
                if (CrossbowItem.isCharged(crossbow)) {
                    this.archer.performRangedAttack(target, 1.0F);
                    this.archer.stopUsingItem();
                    return;
                }
                if (!this.archer.isUsingItem()) {
                    this.archer.startUsingItem(hand);
                    this.archer.setChargingCrossbow(true);
                }
                if (this.archer.getTicksUsingItem() >= CrossbowItem.getChargeDuration(crossbow)) {
                    this.archer.releaseUsingItem();
                    CrossbowItem.setCharged(crossbow, true);
                    this.archer.setChargingCrossbow(false);
                    this.archer.performRangedAttack(target, 1.0F);
                    this.archer.stopUsingItem();
                }
                return;
            }
            if (this.archer.backpedaling && this.archer.isHolding(stack -> stack.getItem() instanceof BowItem)) {
                InteractionHand hand = ProjectileUtil.getWeaponHoldingHand(this.archer, item -> item instanceof BowItem);
                if (!this.archer.isUsingItem()) {
                    this.archer.startUsingItem(hand);
                    this.bowTicks = 0;
                }
                this.bowTicks++;
                if (this.bowTicks >= 20) {
                    this.archer.performRangedAttack(target, BowItem.getPowerForTime(this.archer.getTicksUsingItem()));
                    this.archer.stopUsingItem();
                    this.bowTicks = 0;
                }
            }
        }
    }
}
