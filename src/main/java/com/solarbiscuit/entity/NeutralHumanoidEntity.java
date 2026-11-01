package com.solarbiscuit.entity;

import com.solarbiscuit.faction.FactionRelations;
import com.solarbiscuit.ratlib.entity.DelegatingNeutralMob;
import com.solarbiscuit.ratlib.entity.EquipmentDrops;
import com.solarbiscuit.ratlib.entity.PersistentAngerStore;
import com.solarbiscuit.ratlib.entity.SkinIndex;
import com.solarbiscuit.ratlib.entity.crowd.CrowdAwareStrollGoal;
import com.solarbiscuit.ratlib.faction.Factioned;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/**
 * Melee humanoid that leaves players alone until hit, then holds a grudge (persistent anger) and
 * fights back. Shared by the Wasteland Scavenger, Feaster and Forgotten Knight: subclasses pick
 * the faction, skins, gear and whether they hunt undead.
 */
public abstract class NeutralHumanoidEntity extends PathfinderMob implements DelegatingNeutralMob, Factioned {
    private static final EntityDataAccessor<Integer> DATA_SKIN = SkinIndex.define(NeutralHumanoidEntity.class);

    private final PersistentAngerStore anger = new PersistentAngerStore();
    private int jumpCooldown;

    protected NeutralHumanoidEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    /** How many skins the random index spans; the renderer wraps it to the skins actually present. */
    protected abstract int maxSkins();

    /** Gear for a fresh spawn. Equipment never drops (see {@link EquipmentDrops}). */
    protected abstract void equip(RandomSource random);

    /** Whether it hunts zombies and skeletons on sight (players are still retaliation-only). */
    protected boolean huntsUndead() {
        return false;
    }

    private static boolean isHuntedUndead(LivingEntity living) {
        return (living instanceof Zombie && !(living instanceof ZombifiedPiglin)) || living instanceof AbstractSkeleton;
    }

    @Override
    public PersistentAngerStore ratlibAnger() {
        return this.anger;
    }

    public int getSkinIndex() {
        return SkinIndex.get(this.entityData, DATA_SKIN);
    }

    public void setSkinIndex(int index) {
        SkinIndex.set(this.entityData, DATA_SKIN, index, maxSkins());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        SkinIndex.register(this.entityData, DATA_SKIN);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new CrowdAwareStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        // Players: retaliation only.
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                LivingEntity attacker = NeutralHumanoidEntity.this.getLastHurtByMob();
                if (attacker instanceof Player player
                        && FactionRelations.cannotAttackPlayer(NeutralHumanoidEntity.this, player)) {
                    return false;
                }
                return super.canUse();
            }
        });
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                living -> living instanceof Player player && this.isAngryAt(player)));
        if (this.huntsUndead()) {
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                    NeutralHumanoidEntity::isHuntedUndead));
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        this.updatePersistentAnger((ServerLevel) this.level(), true);
        if (this.jumpCooldown > 0) {
            this.jumpCooldown--;
        }
        if (SolarNavigation.tickSprintJump(this, this.jumpCooldown)) {
            this.jumpCooldown = 15;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && source.getEntity() instanceof Player player && this.isAlive()
                && !FactionRelations.cannotAttackPlayer(this, player)) {
            this.setPersistentAngerTarget(player.getUUID());
            this.startPersistentAngerTimer();
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target.getType() == this.getType()) {
            return false;
        }
        if (FactionRelations.cannotAttackPlayer(this, target)) {
            return false;
        }
        return super.canAttack(target);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        setSkinIndex(this.random.nextInt(maxSkins()));
        equip(this.random);
        EquipmentDrops.disableAll(this);
        return data;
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
            setSkinIndex(SkinIndex.load(tag, maxSkins()));
        }
    }
}
