package com.solarbiscuit.event;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.entity.SolarPresence;
import com.solarbiscuit.entity.SpawnHealth;
import com.solarbiscuit.entity.dragonknight.DragonKnightEntity;
import com.solarbiscuit.entity.wastelandscavenger.WastelandScavengerEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.raid.Raider;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Predicate;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SolarEntityEvents {
    private SolarEntityEvents() {}

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        SpawnHealth.tick(entity);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof Monster monster)) {
            return;
        }
        monster.goalSelector.addGoal(3, new AvoidEntityGoal<>(monster, DragonKnightEntity.class, 16.0F, 1.2D, 1.4D) {
            @Override
            public boolean canUse() {
                // Every idle monster evaluates this; skip the area scan while no knights are loaded.
                return SolarPresence.anyDragonKnights() && super.canUse();
            }
        });
        addScavengerHunting(monster);
    }

    /**
     * Monsters that hunt players also hunt Wasteland Scavengers, at the same priority vanilla gives
     * villagers. Creepers are left out; spiders only hunt in the dark, like they do with players.
     */
    private static void addScavengerHunting(Monster monster) {
        boolean hostile = (monster instanceof Zombie && !(monster instanceof ZombifiedPiglin))
                || monster instanceof AbstractSkeleton
                || monster instanceof Spider
                || monster instanceof Raider;
        if (!hostile) {
            return;
        }
        Predicate<LivingEntity> condition = monster instanceof Spider
                ? scavenger -> monster.getLightLevelDependentMagicValue() < 0.5F
                : scavenger -> true;
        monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(monster, WastelandScavengerEntity.class,
                10, true, false, condition) {
            @Override
            public boolean canUse() {
                return SolarPresence.anyScavengers() && super.canUse();
            }
        });
    }
}
