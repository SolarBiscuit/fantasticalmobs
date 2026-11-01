package com.solarbiscuit.entity.dragonknight;

import com.solarbiscuit.compat.EconomyCompat;
import com.solarbiscuit.compat.curios.CuriosCompat;
import com.solarbiscuit.compat.dragonmounts.DragonMountsCompat;
import com.solarbiscuit.compat.fantasyarmor.FantasyArmorCompat;
import com.solarbiscuit.compat.fantasyweapons.FantasyWeaponsCompat;
import com.solarbiscuit.compat.feurwings.FeurElytraWingsCompat;
import com.solarbiscuit.compat.swordblocking.SwordBlockingCompat;
import com.solarbiscuit.entity.SolarCombat;
import com.solarbiscuit.entity.SolarNavigation;
import com.solarbiscuit.entity.SolarPresence;
import com.solarbiscuit.faction.FactionIds;
import com.solarbiscuit.faction.FactionRelations;
import com.solarbiscuit.loot.ModLootHandler;
import com.solarbiscuit.ratlib.economy.CoinServices;
import com.solarbiscuit.ratlib.entity.DelegatingNeutralMob;
import com.solarbiscuit.ratlib.entity.EquipmentDrops;
import com.solarbiscuit.ratlib.entity.PersistentAngerStore;
import com.solarbiscuit.ratlib.entity.SkinIndex;
import com.solarbiscuit.ratlib.entity.crowd.CrowdAwareTargetGoal;
import com.solarbiscuit.ratlib.faction.Factioned;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import org.jetbrains.annotations.Nullable;


public class DragonKnightEntity extends PathfinderMob implements DelegatingNeutralMob, Factioned, RangedAttackMob {
    private static final EntityDataAccessor<Integer> DATA_SKIN = SkinIndex.define(DragonKnightEntity.class);
    /** Bumped when the spawn loadout changes so knights saved with an older one are re-equipped on load. */
    private static final int LOADOUT_VERSION = 3;
    /** Set when wings still need to go on; Curios slots may not exist yet while the knight is equipped. */
    private static final String PENDING_WINGS = "solarsmobs.dk_pending_wings";
    /** Ticks to wait for a Curios back slot before falling back to the chest slot. */
    private static final int WINGS_SLOT_WAIT = 40;
    private static final String LOADOUT_TAG = "LoadoutVersion";
    private static final float BOW_ACCURATE_RANGE = 14.0F;
    private static final float MELEE_RANGE = 10.0F;
    public static final int MAX_SKINS = 3;
    /** Walks at roughly player pace (mob ground speed grows with the square of this value). */
    public static final double BASE_SPEED = 0.26D;
    /** With the sprint bonus (x1.3) this chases at about player sprint speed. */
    private static final double MELEE_SPEED = 0.92D;

    private final PersistentAngerStore anger = new PersistentAngerStore();
    private int jumpCooldown;
    private boolean usedHealPotion;
    private boolean usedBattleBuff;
    private boolean usingBow;

    public DragonKnightEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    @Override
    public PersistentAngerStore ratlibAnger() {
        return this.anger;
    }

    @Override
    public ResourceLocation getFactionId() {
        return FactionIds.NATURE;
    }

    public int getSkinIndex() {
        return SkinIndex.get(this.entityData, DATA_SKIN);
    }

    public void setSkinIndex(int index) {
        SkinIndex.set(this.entityData, DATA_SKIN, index, MAX_SKINS);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ARMOR, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D)
                .add(ForgeMod.SWIM_SPEED.get(), 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        SkinIndex.register(this.entityData, DATA_SKIN);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new DragonKnightMeleeGoal(this));
        this.goalSelector.addGoal(3, new DragonKnightBowGoal(this));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0D, 20) {
            @Nullable
            @Override
            protected Vec3 getPosition() {
                return DefaultRandomPos.getPos(this.mob, 24, 8);
            }
        });
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                LivingEntity attacker = DragonKnightEntity.this.getLastHurtByMob();
                if (attacker instanceof Player player && FactionRelations.cannotAttackPlayer(DragonKnightEntity.this, player)) {
                    return false;
                }
                return super.canUse();
            }
        });
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                living -> living instanceof Player player
                        && (this.isAngryAt(player) || FactionRelations.shouldHuntPlayer(this, player))));
        this.targetSelector.addGoal(3, new CrowdAwareTargetGoal<>(this, Mob.class, 10, true, false,
                living -> living instanceof Enemy && !(living instanceof DragonKnightEntity)
                        && DragonKnightEntity.this.canAttack(living)));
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
        if (!this.usingBow) {
            tryJumpCrit(this.getTarget());
        }
        tickBattleBuff();
        tickPotionUse();
        tickSwordBlock();
        tickPendingWings();
    }

    /**
     * Crystal Claw Wings go in the Curios back slot, on top of the armor, like a player wearing both.
     * Without a back slot they take the chest slot instead, unless Fantasy Armor's chestplate is there.
     */
    private void tickPendingWings() {
        if (this.tickCount % 10 != 0 || !this.getPersistentData().getBoolean(PENDING_WINGS)) {
            return;
        }
        ItemStack wings = FeurElytraWingsCompat.crystalClawWings();
        if (wings.isEmpty()) {
            this.getPersistentData().remove(PENDING_WINGS);
            return;
        }
        if (CuriosCompat.hasSlot(this, CuriosCompat.BACK_SLOT)) {
            CuriosCompat.setStack(this, CuriosCompat.BACK_SLOT, 0, wings);
            this.getPersistentData().remove(PENDING_WINGS);
        } else if (this.tickCount >= WINGS_SLOT_WAIT) {
            if (!FantasyArmorCompat.isLoaded()) {
                this.setItemSlot(EquipmentSlot.CHEST, wings);
            }
            this.getPersistentData().remove(PENDING_WINGS);
        }
    }

    @Override
    protected void dropEquipment() {
        // Gear never drops; clear the wings before Curios' drop handling would add them.
        if (CuriosCompat.hasSlot(this, CuriosCompat.BACK_SLOT)) {
            CuriosCompat.setStack(this, CuriosCompat.BACK_SLOT, 0, ItemStack.EMPTY);
        }
        super.dropEquipment();
    }

    private void tickBattleBuff() {
        if (!this.usedBattleBuff && this.getHealth() < this.getMaxHealth() * 0.50F) {
            this.usedBattleBuff = true;
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 0));
            this.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 1200, 0));
        }
    }

    private void tickPotionUse() {
        if (this.usedHealPotion || this.getHealth() >= this.getMaxHealth() * 0.5F) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target != null && this.distanceTo(target) < 4.0F) {
            return;
        }
        this.usedHealPotion = true;
        this.heal(4.0F);
        this.playSound(SoundEvents.GENERIC_DRINK, 1.0F, 1.0F);
        this.swing(InteractionHand.OFF_HAND, true);
    }

    private void tickSwordBlock() {
        if (!SwordBlockingCompat.isLoaded() || this.usingBow) {
            if (this.isUsingItem() && this.getUsedItemHand() == InteractionHand.MAIN_HAND && !this.getMainHandItem().is(Items.BOW)) {
                this.stopUsingItem();
            }
            return;
        }
        LivingEntity target = this.getTarget();
        boolean incoming = target instanceof Player player
                && player.swinging
                && this.distanceTo(player) < 3.5F
                // Any sword, so the Sunset Wings Claymore blocks too (Sword Blocking works on swords).
                && this.getMainHandItem().getItem() instanceof SwordItem;
        if (incoming) {
            this.startUsingItem(InteractionHand.MAIN_HAND);
        } else if (this.isUsingItem() && this.getUsedItemHand() == InteractionHand.MAIN_HAND) {
            this.stopUsingItem();
        }
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, getProjectile(this.getMainHandItem()), distanceFactor);
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.33333333D) - arrow.getY();
        double dz = target.getZ() - this.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        float inaccuracy = this.distanceTo(target) <= BOW_ACCURATE_RANGE ? 2.0F : 16.0F;
        arrow.shoot(dx, dy + dist * 0.20000000298023224D, dz, 1.6F, inaccuracy);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(arrow);
    }

    @Override
    public boolean canFireProjectileWeapon(ProjectileWeaponItem weapon) {
        return weapon instanceof BowItem;
    }

    @Override
    public ItemStack getProjectile(ItemStack weapon) {
        return new ItemStack(Items.ARROW);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (SolarCombat.bounceArrow(this, source, 0.5F)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof DragonKnightEntity) {
            return false;
        }
        if (FactionRelations.cannotAttackPlayer(this, target)) {
            return false;
        }
        if (target instanceof Factioned factioned && getFactionId().equals(factioned.getFactionId())) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        SolarPresence.dragonKnight(this, 1);
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        SolarPresence.dragonKnight(this, -1);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        setSkinIndex(this.random.nextInt(MAX_SKINS));
        equipLoadout();
        EquipmentDrops.disableAll(this);
        return data;
    }

    /**
     * Fantasy Armor's Sunset Wings set (or full netherite without it), Fantasy Weapons' Sunset Wings
     * Claymore (or a Sharpness III diamond sword), and Feur Elytra Wings' Crystal Claw Wings when
     * installed. The Power IV bow is always kept for ranged fights.
     */
    private void equipLoadout() {
        if (!FantasyArmorCompat.equipSunsetWings(this)) {
            this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
            this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
            this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
            this.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
        }
        if (FeurElytraWingsCompat.isLoaded()) {
            this.getPersistentData().putBoolean(PENDING_WINGS, true);
        }
        ItemStack melee = FantasyWeaponsCompat.weapon("weapon_sunset_wings_claymore");
        if (melee.isEmpty()) {
            melee = new ItemStack(Items.DIAMOND_SWORD);
            melee.enchant(Enchantments.SHARPNESS, 3);
        }
        this.setItemSlot(EquipmentSlot.MAINHAND, melee);

        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(Enchantments.POWER_ARROWS, 4);
        this.getPersistentData().put("solarsmobs.dk_bow", bow.save(new CompoundTag()));
        this.getPersistentData().put("solarsmobs.dk_sword", melee.save(new CompoundTag()));
    }

    ItemStack storedSword() {
        return ItemStack.of(this.getPersistentData().getCompound("solarsmobs.dk_sword"));
    }

    ItemStack storedBow() {
        return ItemStack.of(this.getPersistentData().getCompound("solarsmobs.dk_bow"));
    }

    void setUsingBow(boolean bow) {
        this.usingBow = bow;
        ItemStack desired = bow ? storedBow() : storedSword();
        if (!desired.isEmpty() && !ItemStack.isSameItemSameTags(this.getMainHandItem(), desired)) {
            this.setItemSlot(EquipmentSlot.MAINHAND, desired.copy());
        }
    }

    void tryJumpCrit(LivingEntity target) {
        if (this.jumpCooldown > 0 || !this.onGround() || target == null) {
            return;
        }
        if (this.distanceTo(target) > 3.2F) {
            return;
        }
        this.setSprinting(true);
        this.fallDistance = 1.25F;
        this.jumpFromGround();
        this.jumpCooldown = 30;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (EconomyCompat.coinsEnabled()) {
            var coins = CoinServices.get();
            long copper = coins.unitValue("sapphire_coin") * 50L;
            if (copper > 0) {
                for (ItemStack stack : coins.mix(copper, ModLootHandler.MAX_COIN_STACKS)) {
                    this.spawnAtLocation(stack);
                }
            } else {
                this.spawnAtLocation(new ItemStack(Items.DIAMOND));
            }
        } else {
            this.spawnAtLocation(new ItemStack(Items.DIAMOND));
        }
        if (this.random.nextFloat() < 0.50F) {
            ItemStack egg = DragonMountsCompat.randomEgg(this.random);
            if (!egg.isEmpty()) {
                this.spawnAtLocation(egg);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.addPersistentAngerSaveData(tag);
        tag.putBoolean("UsedHealPotion", this.usedHealPotion);
        tag.putBoolean("UsedBattleBuff", this.usedBattleBuff);
        tag.putInt(LOADOUT_TAG, LOADOUT_VERSION);
        SkinIndex.save(tag, getSkinIndex());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.readPersistentAngerSaveData(this.level(), tag);
        this.usedHealPotion = tag.getBoolean("UsedHealPotion");
        this.usedBattleBuff = tag.getBoolean("UsedBattleBuff");
        if (tag.contains(SkinIndex.TAG)) {
            setSkinIndex(SkinIndex.load(tag, MAX_SKINS));
        }
        // Knights saved with an older loadout (elemental variants, Dragonslayer gear) get the current gear.
        if (tag.getInt(LOADOUT_TAG) < LOADOUT_VERSION && !this.level().isClientSide) {
            equipLoadout();
            EquipmentDrops.disableAll(this);
        }
    }

    private static class DragonKnightMeleeGoal extends MeleeAttackGoal {
        private final DragonKnightEntity knight;

        DragonKnightMeleeGoal(DragonKnightEntity knight) {
            super(knight, MELEE_SPEED, true);
            this.knight = knight;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.knight.getTarget();
            return target != null && this.knight.distanceTo(target) <= MELEE_RANGE && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.knight.getTarget();
            return target != null && this.knight.distanceTo(target) <= MELEE_RANGE + 1.0F && super.canContinueToUse();
        }
    }

    private static class DragonKnightBowGoal extends RangedBowAttackGoal<DragonKnightEntity> {
        private final DragonKnightEntity knight;

        DragonKnightBowGoal(DragonKnightEntity knight) {
            super(knight, 0.8D, 20, 24.0F);
            this.knight = knight;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.knight.getTarget();
            if (target == null || !target.isAlive() || this.knight.distanceTo(target) <= MELEE_RANGE) {
                return false;
            }
            this.knight.setUsingBow(true);
            return this.knight.getMainHandItem().getItem() instanceof BowItem && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.knight.getTarget();
            if (target == null || !target.isAlive() || this.knight.distanceTo(target) <= MELEE_RANGE) {
                return false;
            }
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            this.knight.setUsingBow(true);
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
            this.knight.setUsingBow(false);
        }
    }
}
