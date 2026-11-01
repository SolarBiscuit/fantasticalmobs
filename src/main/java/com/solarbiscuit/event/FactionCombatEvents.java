package com.solarbiscuit.event;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.entity.archer.ArcherEntity;
import com.solarbiscuit.faction.FactionIds;
import com.solarbiscuit.faction.FactionRelations;
import com.solarbiscuit.ratlib.faction.Factioned;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class FactionCombatEvents {
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof ArcherEntity archer) || archer.level().isClientSide()) {
            return;
        }
        // Cheap tick gate first; isCrowded does a map lookup and periodic neighbour sampling.
        if ((archer.tickCount + archer.getId()) % 20 != 0) {
            return;
        }
        if (com.solarbiscuit.ratlib.entity.crowd.CrowdPathing.isCrowded(archer)) {
            return;
        }
        double range = archer.getAttributeValue(Attributes.FOLLOW_RANGE);
        AABB box = archer.getBoundingBox().inflate(range);
        for (Monster monster : archer.level().getEntitiesOfClass(Monster.class, box,
                candidate -> !(candidate instanceof ArcherEntity))) {
            if (monster.getTarget() != null) {
                continue;
            }
            if (monster.getSensing().hasLineOfSight(archer) && monster.canAttack(archer)) {
                monster.setTarget(archer);
            }
        }
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity attacker = event.getEntity();
        LivingEntity target = event.getNewTarget();
        if (target == null || attacker.level().isClientSide()) {
            return;
        }
        if (attacker instanceof Factioned factioned && target instanceof Player player
                && FactionRelations.cannotAttackPlayer(factioned, player)) {
            event.setCanceled(true);
            return;
        }
        if (!(attacker instanceof Enemy) || attacker instanceof Factioned) {
            return;
        }
        if (!(target instanceof Factioned factioned)) {
            return;
        }
        ResourceLocation faction = factioned.getFactionId();
        if (FactionIds.NATURE.equals(faction)) {
            event.setCanceled(true);
            return;
        }
        if (FactionIds.MAGIC.equals(faction) && target.getLastHurtByMob() != attacker) {
            event.setCanceled(true);
        }
    }
}
