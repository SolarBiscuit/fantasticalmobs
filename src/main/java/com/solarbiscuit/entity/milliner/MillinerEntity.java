package com.solarbiscuit.entity.milliner;

import com.solarbiscuit.compat.simplehats.SimpleHatsCompat;
import com.solarbiscuit.ratlib.entity.HitAndFleeGoal;
import com.solarbiscuit.ratlib.entity.SkinIndex;
import com.solarbiscuit.ratlib.entity.TraderMob;
import com.solarbiscuit.ratlib.entity.crowd.CrowdAwareStrollGoal;
import com.solarbiscuit.ratlib.faction.Factioned;
import com.solarbiscuit.faction.FactionIds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MillinerEntity extends TraderMob implements Factioned {
    public static final int MAX_SKINS = 3;
    private static final EntityDataAccessor<Integer> DATA_SKIN = SkinIndex.define(MillinerEntity.class);

    public MillinerEntity(EntityType<? extends AbstractVillager> type, Level level) {
        super(type, level);
    }

    @Override
    public ResourceLocation getFactionId() {
        return FactionIds.VIRTUE;
    }

    public int getSkinIndex() {
        return SkinIndex.get(this.entityData, DATA_SKIN);
    }

    public void setSkinIndex(int index) {
        SkinIndex.set(this.entityData, DATA_SKIN, index, MAX_SKINS);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        SkinIndex.register(this.entityData, DATA_SKIN);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new HitAndFleeGoal(this));
        this.goalSelector.addGoal(2, new TradeWithPlayerGoal(this));
        this.goalSelector.addGoal(2, new LookAtTradingPlayerGoal(this));
        this.goalSelector.addGoal(5, new CrowdAwareStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected void afterFinalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                      @Nullable SpawnGroupData spawnData) {
        setSkinIndex(this.random.nextInt(MAX_SKINS));
        wearRandomHat();
    }

    /** Shows off a hat from its own stock. It never drops (hat loot is rolled separately). */
    private void wearRandomHat() {
        this.setItemSlot(EquipmentSlot.HEAD, MillinerTrades.randomWornHat(this.random));
        this.setDropChance(EquipmentSlot.HEAD, 0.0F);
    }

    @Override
    protected void updateTrades() {
        this.getOffers().addAll(MillinerTrades.createOffers(this.random));
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (this.random.nextFloat() > com.solarbiscuit.config.SolarsMobsServerConfig.dropMultiplier(this)) {
            return;
        }
        if (SimpleHatsCompat.isLoaded()) {
            List<Item> bags = MillinerTrades.simpleHatBags();
            List<Item> hats = MillinerTrades.simpleHats();
            for (int i = 0; i < 2 && !bags.isEmpty(); i++) {
                this.spawnAtLocation(new ItemStack(bags.get(this.random.nextInt(bags.size()))));
            }
            if (!hats.isEmpty()) {
                this.spawnAtLocation(new ItemStack(hats.get(this.random.nextInt(hats.size()))));
            }
        } else {
            this.spawnAtLocation(new ItemStack(Items.TURTLE_HELMET));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        SkinIndex.save(tag, getSkinIndex());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(SkinIndex.TAG)) {
            setSkinIndex(SkinIndex.load(tag, MAX_SKINS));
        }
        // Milliners used to spawn with a golden shovel; they are empty-handed now.
        if (this.getMainHandItem().is(Items.GOLDEN_SHOVEL)) {
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        // Milliners from before 2.8.0 spawned bare-headed.
        if (!this.level().isClientSide && this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            wearRandomHat();
        }
    }
}
