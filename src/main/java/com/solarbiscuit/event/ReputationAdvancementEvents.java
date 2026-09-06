package com.solarbiscuit.event;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.advancement.ModAdvancements;
import com.solarbiscuit.ratrep.event.ReputationChangedEvent;
import com.solarbiscuit.ratrep.reputation.ReputationThresholds;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ReputationAdvancementEvents {
    private ReputationAdvancementEvents() {}

    @SubscribeEvent
    public static void onReputationChanged(ReputationChangedEvent event) {
        if (event.getFaction() == null) {
            return;
        }
        if (ReputationThresholds.isMaxAlly(event.getFaction(), event.getNewValue())
                && !ReputationThresholds.isMaxAlly(event.getFaction(), event.getOldValue())) {
            ModAdvancements.award(event.getPlayer(), ModAdvancements.TRUE_ALLY, "max_reputation");
            ModAdvancements.award(event.getPlayer(), ModAdvancements.trueAlly(event.getFactionId()), "max_reputation");
        }
        if (ReputationThresholds.isMortalEnemy(event.getFaction(), event.getNewValue())
                && !ReputationThresholds.isMortalEnemy(event.getFaction(), event.getOldValue())) {
            ModAdvancements.award(event.getPlayer(), ModAdvancements.MORTAL_ENEMY, "min_reputation");
        }
    }
}
