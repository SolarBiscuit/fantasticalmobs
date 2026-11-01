package com.solarbiscuit.entity.thief;

import com.solarbiscuit.compat.fantasyarmor.FantasyArmorCompat;
import com.solarbiscuit.ratlib.entity.SkinIndex;
import com.solarbiscuit.ratlib.entity.EquipmentDrops;
import com.solarbiscuit.ratlib.faction.Factioned;
import com.solarbiscuit.faction.FactionIds;
import com.solarbiscuit.faction.FactionRelations;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import com.solarbiscuit.ratlib.entity.crowd.CrowdAwareStrollGoal;
import com.solarbiscuit.ratlib.entity.crowd.CrowdAwareTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class ThiefEntity extends Monster implements Factioned {
    public static final int MAX_SKINS = 9;
    public static final double STALK_RANGE = 8.0D;
    public static final int SEEN_COOLDOWN_TICKS = 1200;

    private static final EntityDataAccessor<Integer> DATA_SKIN = SkinIndex.define(ThiefEntity.class);
    private int seenCooldown;
    @Nullable
    private java.util.UUID firstStrikeTarget;

    public ThiefEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public ResourceLocation getFactionId() {
        return FactionIds.EVIL;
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
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.ARMOR, 0.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        SkinIndex.register(this.entityData, DATA_SKIN);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new StalkPlayerGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.addGoal(5, new CrowdAwareStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                living -> living instanceof Player player && FactionRelations.thiefShouldHuntPlayer(player)));
        this.targetSelector.addGoal(3, new CrowdAwareTargetGoal<>(this, LivingEntity.class, 10, true, false,
                FactionRelations::isEvilFoe));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            if (this.seenCooldown > 0) {
                this.seenCooldown--;
            }
            LivingEntity target = this.getTarget();
            if (target instanceof Player && this.distanceTo(target) > this.getAttributeValue(Attributes.FOLLOW_RANGE) - 4.0D) {
                this.setTarget(null);
            }
        }
        boolean sneaking = shouldSneak();
        this.setShiftKeyDown(sneaking);
        this.setPose(sneaking ? Pose.CROUCHING : Pose.STANDING);
    }

    private boolean shouldSneak() {
        if (this.seenCooldown > 0) {
            return false;
        }
        LivingEntity target = this.getTarget();
        if (target instanceof Player player && isPlayerFacing(player, this) && this.distanceTo(player) <= STALK_RANGE) {
            return false;
        }
        return true;
    }

    public void startSeenCooldown() {
        this.seenCooldown = SEEN_COOLDOWN_TICKS;
    }

    public static boolean isPlayerFacing(Player player, LivingEntity target) {
        Vec3 look = player.getViewVector(1.0F);
        Vec3 toTarget = target.position().add(0.0D, target.getEyeHeight() * 0.5D, 0.0D).subtract(player.getEyePosition()).normalize();
        return look.dot(toTarget) > 0.35D;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        RandomSource random = this.getRandom();
        setSkinIndex(random.nextInt(MAX_SKINS));
        if (!FantasyArmorCompat.tryEquipThiefSet(this, random)) {
            equipRandomArmor(random);
        }
        equipRandomWeapon(random);
        EquipmentDrops.disableAll(this);
        return data;
    }

    private void equipRandomArmor(RandomSource random) {
        maybeEquipArmor(EquipmentSlot.HEAD, Items.IRON_HELMET, Items.CHAINMAIL_HELMET, random);
        maybeEquipArmor(EquipmentSlot.CHEST, Items.IRON_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE, random);
        maybeEquipArmor(EquipmentSlot.LEGS, Items.IRON_LEGGINGS, Items.CHAINMAIL_LEGGINGS, random);
        maybeEquipArmor(EquipmentSlot.FEET, Items.IRON_BOOTS, Items.CHAINMAIL_BOOTS, random);
    }

    private void maybeEquipArmor(EquipmentSlot slot, Item iron, Item chain, RandomSource random) {
        if (random.nextFloat() < 0.08F) {
            this.setItemSlot(slot, new ItemStack(iron));
        } else if (random.nextBoolean()) {
            this.setItemSlot(slot, new ItemStack(chain));
        }
    }

    private void equipRandomWeapon(RandomSource random) {
        Item weapon;
        if (random.nextFloat() < 0.08F) {
            weapon = Items.IRON_SWORD;
        } else {
            weapon = switch (random.nextInt(3)) {
                case 0 -> Items.WOODEN_SWORD;
                case 1 -> Items.STONE_SWORD;
                default -> Items.STONE_AXE;
            };
        }
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SkinIndex", getSkinIndex());
        tag.putInt("SeenCooldown", this.seenCooldown);
        if (this.firstStrikeTarget != null) {
            tag.putUUID("FirstStrikeTarget", this.firstStrikeTarget);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SkinIndex")) {
            setSkinIndex(tag.getInt("SkinIndex"));
        }
        this.seenCooldown = tag.getInt("SeenCooldown");
        if (tag.hasUUID("FirstStrikeTarget")) {
            this.firstStrikeTarget = tag.getUUID("FirstStrikeTarget");
        }
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof Player player) {
            if (FactionRelations.cannotAttackPlayer(this, player)) {
                return false;
            }
            // Cheap revenge check first; the faction lookup consults reputation/Curios.
            if (this.getLastHurtByMob() != player && !FactionRelations.thiefShouldHuntPlayer(player)) {
                return false;
            }
        }
        return super.canAttack(target);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (target instanceof LivingEntity living) {
            java.util.UUID id = living.getUUID();
            if (!id.equals(this.firstStrikeTarget)) {
                this.firstStrikeTarget = id;
                float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F;
                boolean hit = target.hurt(this.damageSources().mobAttack(this), damage);
                if (hit) {
                    this.doEnchantDamageEffects(this, target);
                }
                return hit;
            }
        }
        return super.doHurtTarget(target);
    }

    private static class StalkPlayerGoal extends Goal {
        private final ThiefEntity thief;
        private Player prey;
        private int recalcPath;

        StalkPlayerGoal(ThiefEntity thief) {
            this.thief = thief;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.thief.seenCooldown > 0) {
                return false;
            }
            Player closest = this.thief.level().getNearestPlayer(this.thief, STALK_RANGE);
            if (closest == null || !closest.isAlive() || closest.isSpectator() || closest.isCreative()) {
                return false;
            }
            if (this.thief.getLastHurtByMob() != closest && !FactionRelations.thiefShouldHuntPlayer(closest)) {
                return false;
            }
            if (ThiefEntity.isPlayerFacing(closest, this.thief)) {
                return false;
            }
            this.prey = closest;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.prey != null
                    && this.prey.isAlive()
                    && this.thief.distanceTo(this.prey) <= STALK_RANGE + 2.0D
                    && !ThiefEntity.isPlayerFacing(this.prey, this.thief);
        }

        @Override
        public void start() {
            this.recalcPath = 0;
            this.thief.setTarget(this.prey);
            this.thief.setShiftKeyDown(true);
        }

        @Override
        public void stop() {
            if (this.prey != null && this.prey.isAlive() && ThiefEntity.isPlayerFacing(this.prey, this.thief)) {
                this.thief.startSeenCooldown();
            }
            this.prey = null;
            this.thief.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (this.prey == null) {
                return;
            }
            this.thief.getLookControl().setLookAt(this.prey, 30.0F, 30.0F);
            if (--this.recalcPath <= 0) {
                this.recalcPath = com.solarbiscuit.ratlib.entity.crowd.CrowdPathing.recastInterval(this.thief);
                this.thief.getNavigation().moveTo(this.prey, 0.85D);
            }
        }
    }
}
