package com.solarbiscuit.world;

import com.solarbiscuit.entity.milliner.MillinerEntity;
import com.solarbiscuit.entity.templar.TemplarEntity;
import com.solarbiscuit.ratlib.spawn.ConfiguredAttributes;
import com.solarbiscuit.ratlib.spawn.SpawnPolicy;
import com.solarbiscuit.registry.ModEntities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.MobSpawnEvent;

public final class SolarSpawnPolicy implements SpawnPolicy {
    @Override
    public boolean skipWhitelist(ResourceLocation typeId) {
        return typeId != null && "bard".equals(typeId.getPath());
    }

    @Override
    public boolean forceSoloGroup(ResourceLocation typeId) {
        return typeId != null && "milliner".equals(typeId.getPath());
    }

    @Override
    public boolean extraDenyPosition(Mob mob, MobSpawnEvent.PositionCheck event) {
        if (mob.getType() != ModEntities.FEMBOY.get()) {
            return false;
        }
        if (ConfiguredAttributes.isForcedSpawn(event.getSpawnType())) {
            return false;
        }
        return DimensionIds.isAether(event.getLevel()) && event.getLevel().getRandom().nextInt(200) != 0;
    }

    @Override
    public boolean extraCancelFinalize(MobSpawnEvent.FinalizeSpawn event) {
        Mob mob = event.getEntity();
        if (!(mob instanceof MillinerEntity || mob instanceof TemplarEntity)) {
            return false;
        }
        SolarPackSpawnData pack = event.getSpawnData() instanceof SolarPackSpawnData existing
                ? existing
                : new SolarPackSpawnData();
        event.setSpawnData(pack);
        if (!pack.leaderSpawned) {
            pack.leaderSpawned = true;
            return false;
        }
        return mob instanceof MillinerEntity || event.getLevel().getRandom().nextFloat() < 0.75F;
    }
}
