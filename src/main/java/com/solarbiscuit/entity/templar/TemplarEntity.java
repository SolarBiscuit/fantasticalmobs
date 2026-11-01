package com.solarbiscuit.entity.templar;

import com.solarbiscuit.advancement.ModAdvancements;
import com.solarbiscuit.compat.EconomyCompat;
import com.solarbiscuit.ratlib.economy.CoinServices;
import com.solarbiscuit.compat.simplyswords.SimplySwordsCompat;
import com.solarbiscuit.ratlib.entity.DelegatingNeutralMob;
import com.solarbiscuit.ratlib.entity.PersistentAngerStore;
import com.solarbiscuit.ratlib.entity.EquipmentDrops;
import com.solarbiscuit.ratlib.faction.Factioned;
import com.solarbiscuit.faction.FactionIds;
import com.solarbiscuit.faction.FactionRelations;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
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
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

public class TemplarEntity extends PathfinderMob implements DelegatingNeutralMob, Factioned {
    public static final int HIRE_TICKS_PER_INGOT = 1800;
    public static final int HIRE_TICKS_PER_GOLD_COIN = 1200;

    private final PersistentAngerStore anger = new PersistentAngerStore();
    private int remainingHireTicks;
    @Nullable
    private UUID recruiterUUID;
    private int recruiterGoldGiven;
    private int jumpCooldown;
    private boolean arrowThreat;

    public TemplarEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public PersistentAngerStore ratlibAnger() {
        return this.anger;
    }

    @Override
    public ResourceLocation getFactionId() {
        return FactionIds.AETHER;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ARMOR, 12.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.addGoal(3, new FollowRecruiterGoal(this));
        this.goalSelector.addGoal(5, new CrowdAwareStrollGoal(this, 0.8D) {
            @Override
            public boolean canUse() {
                return !TemplarEntity.this.isHired() && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                LivingEntity attacker = TemplarEntity.this.getLastHurtByMob();
                if (attacker instanceof Player player && FactionRelations.cannotAttackPlayer(TemplarEntity.this, player)) {
                    return false;
                }
                return !TemplarEntity.this.isRecruiter(attacker) && super.canUse();
            }
        });
        this.targetSelector.addGoal(2, new ProtectRecruiterGoal(this));
        this.targetSelector.addGoal(3, new CrowdAwareTargetGoal<>(this, LivingEntity.class, 10, true, false,
                FactionRelations::isAetherFoe));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                living -> living instanceof Player player
                        && (this.isAngryAt(player) || FactionRelations.shouldHuntPlayer(this, player))));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            this.updatePersistentAnger((ServerLevel) this.level(), true);
            if (this.jumpCooldown > 0) {
                this.jumpCooldown--;
            }
            tickShieldBlock();
            if (com.solarbiscuit.entity.SolarNavigation.tickSprintJump(this, this.jumpCooldown)) {
                this.jumpCooldown = 15;
            }
            if (this.remainingHireTicks > 0) {
                this.remainingHireTicks--;
                if (this.remainingHireTicks <= 0) {
                    this.setTarget(null);
                }
            }
        }
    }

    public boolean isHired() {
        return this.remainingHireTicks > 0 && this.recruiterUUID != null;
    }

    public boolean isRecruiter(@Nullable LivingEntity entity) {
        return entity != null && this.recruiterUUID != null && this.recruiterUUID.equals(entity.getUUID());
    }

    @Nullable
    public Player getRecruiter() {
        if (this.recruiterUUID == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        return serverLevel.getPlayerByUUID(this.recruiterUUID);
    }

    public int getRemainingHireTicks() {
        return this.remainingHireTicks;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean goldIngot = stack.is(Items.GOLD_INGOT);
        boolean goldCoinHeld = EconomyCompat.coinsEnabled() && CoinServices.get().isGoldCoin(stack);
        boolean goldFromPurse = !goldIngot && !goldCoinHeld
                && EconomyCompat.coinsEnabled()
                && CoinServices.get().count(player, "gold_coin") >= 1;
        int hireTicks = 0;
        if (goldIngot) {
            hireTicks = HIRE_TICKS_PER_INGOT;
        } else if (goldCoinHeld || goldFromPurse) {
            hireTicks = HIRE_TICKS_PER_GOLD_COIN;
        }
        if (hireTicks > 0 && FactionRelations.hasHolyCross(player)) {
            if (!this.level().isClientSide) {
                if (!player.getAbilities().instabuild) {
                    if (goldIngot || goldCoinHeld) {
                        stack.shrink(1);
                    } else if (!CoinServices.get().tryTake(player, "gold_coin", 1)) {
                        return InteractionResult.FAIL;
                    }
                }
                if (this.recruiterUUID != null && !this.recruiterUUID.equals(player.getUUID())) {
                    this.remainingHireTicks = 0;
                    this.recruiterGoldGiven = 0;
                }
                if (this.recruiterUUID != null && this.recruiterUUID.equals(player.getUUID())) {
                    this.recruiterGoldGiven++;
                } else {
                    this.recruiterGoldGiven = 1;
                }
                this.recruiterUUID = player.getUUID();
                this.remainingHireTicks += hireTicks;
                this.setPersistenceRequired();
                this.playSound(SoundEvents.PLAYER_LEVELUP, 0.6F, 1.2F);
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            this.getX(), this.getY() + 1.2D, this.getZ(),
                            8, 0.3D, 0.3D, 0.3D, 0.02D);
                }
                if (player instanceof ServerPlayer serverPlayer && this.recruiterGoldGiven >= 20) {
                    ModAdvancements.award(serverPlayer, ModAdvancements.TITHE, "gave_gold");
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    private void tickShieldBlock() {
        if (this.getOffhandItem().isEmpty() || !this.getOffhandItem().is(Items.SHIELD)) {
            return;
        }
        LivingEntity target = this.getTarget();
        boolean incomingMelee = target != null && target.swinging && this.distanceTo(target) < 4.0F;
        // The arrow scan is the costly part; refresh it every 4 ticks. Arrows stuck in the ground
        // don't move between ticks, so they no longer keep the shield up near old fights.
        if ((this.tickCount + this.getId()) % 4 == 0) {
            this.arrowThreat = !this.level().getEntitiesOfClass(AbstractArrow.class, this.getBoundingBox().inflate(6.0D),
                    arrow -> arrow.isAlive()
                            && (arrow.getX() != arrow.xo || arrow.getY() != arrow.yo || arrow.getZ() != arrow.zo)
                            && arrow.getOwner() != this).isEmpty();
        }
        if (incomingMelee || this.arrowThreat) {
            this.startUsingItem(InteractionHand.OFF_HAND);
        } else if (this.isUsingItem() && this.getUsedItemHand() == InteractionHand.OFF_HAND) {
            this.stopUsingItem();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (com.solarbiscuit.entity.SolarCombat.bounceArrow(this, source, 0.25F)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        this.setItemSlot(EquipmentSlot.MAINHAND, SimplySwordsCompat.randomIronWeapon(this.getRandom()));
        this.setItemSlot(EquipmentSlot.OFFHAND, createBannerShield());
        EquipmentDrops.disableAll(this);
        return data;
    }

    public static ItemStack createBannerShield() {
        ItemStack shield = new ItemStack(Items.SHIELD);
        CompoundTag blockEntityTag = new CompoundTag();
        blockEntityTag.putString("id", "minecraft:banner");
        blockEntityTag.putInt("Base", 0);
        ListTag patterns = new ListTag();
        patterns.add(bannerPattern("cs", 14));
        patterns.add(bannerPattern("hh", 14));
        patterns.add(bannerPattern("tr", 0));
        patterns.add(bannerPattern("tl", 0));
        patterns.add(bannerPattern("cs", 14));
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
    public boolean canAttack(LivingEntity target) {
        if (isRecruiter(target)) {
            return false;
        }
        if (FactionRelations.cannotAttackPlayer(this, target)) {
            return false;
        }
        if (target instanceof TemplarEntity || (target instanceof Factioned factioned && FactionIds.AETHER.equals(factioned.getFactionId()))) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isHired();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.addPersistentAngerSaveData(tag);
        tag.putInt("HireTicks", this.remainingHireTicks);
        tag.putInt("RecruiterGold", this.recruiterGoldGiven);
        if (this.recruiterUUID != null) {
            tag.putUUID("Recruiter", this.recruiterUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.readPersistentAngerSaveData(this.level(), tag);
        this.remainingHireTicks = tag.getInt("HireTicks");
        this.recruiterGoldGiven = tag.getInt("RecruiterGold");
        if (tag.hasUUID("Recruiter")) {
            this.recruiterUUID = tag.getUUID("Recruiter");
        }
    }

    private static class FollowRecruiterGoal extends Goal {
        private final TemplarEntity templar;
        private Player recruiter;
        private int timeToRecalcPath;

        FollowRecruiterGoal(TemplarEntity templar) {
            this.templar = templar;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.templar.isHired()) {
                return false;
            }
            Player owner = this.templar.getRecruiter();
            if (owner == null || owner.isSpectator() || this.templar.distanceToSqr(owner) < 16.0D) {
                return false;
            }
            this.recruiter = owner;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            // The cached player object survives a dimension change, so also require the same level.
            return this.templar.isHired()
                    && this.recruiter != null
                    && this.recruiter.isAlive()
                    && !this.recruiter.isRemoved()
                    && this.recruiter.level() == this.templar.level()
                    && this.templar.isRecruiter(this.recruiter)
                    && !this.templar.getNavigation().isDone()
                    && this.templar.distanceToSqr(this.recruiter) > 9.0D;
        }

        @Override
        public void start() {
            this.timeToRecalcPath = 0;
        }

        @Override
        public void stop() {
            this.recruiter = null;
            this.templar.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (this.recruiter == null) {
                return;
            }
            this.templar.getLookControl().setLookAt(this.recruiter, 10.0F, this.templar.getMaxHeadXRot());
            if (--this.timeToRecalcPath <= 0) {
                this.timeToRecalcPath = com.solarbiscuit.ratlib.entity.crowd.CrowdPathing.recastInterval(this.templar);
                if (this.templar.distanceToSqr(this.recruiter) >= 1024.0D && this.templar.level() instanceof ServerLevel
                        && this.recruiter.level() == this.templar.level()
                        && this.templar.level().hasChunkAt(this.recruiter.blockPosition())) {
                    this.templar.teleportTo(this.recruiter.getX(), this.recruiter.getY(), this.recruiter.getZ());
                } else {
                    this.templar.getNavigation().moveTo(this.recruiter, 1.1D);
                }
            }
        }
    }

    private static class ProtectRecruiterGoal extends TargetGoal {
        private final TemplarEntity templar;
        private LivingEntity candidate;

        ProtectRecruiterGoal(TemplarEntity templar) {
            super(templar, false);
            this.templar = templar;
        }

        @Override
        public boolean canUse() {
            if (!this.templar.isHired()) {
                return false;
            }
            Player recruiter = this.templar.getRecruiter();
            if (recruiter == null || !recruiter.isAlive()) {
                return false;
            }
            LivingEntity attacker = recruiter.getLastHurtByMob();
            LivingEntity victim = recruiter.getLastHurtMob();
            if (attacker != null && attacker.isAlive() && this.templar.canAttack(attacker) && !this.templar.isRecruiter(attacker)) {
                this.candidate = attacker;
                return true;
            }
            if (victim != null && victim.isAlive() && this.templar.canAttack(victim) && !this.templar.isRecruiter(victim)) {
                this.candidate = victim;
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            this.templar.setTarget(this.candidate);
            // Don't keep the last attacker (possibly a logged-out player) for the Templar's lifetime.
            this.candidate = null;
            super.start();
        }
    }
}
