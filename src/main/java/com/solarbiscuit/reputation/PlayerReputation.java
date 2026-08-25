package com.solarbiscuit.reputation;

import com.solarbiscuit.faction.Faction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

import java.util.EnumMap;
import java.util.Map;

/**
 * Per-player standings with each {@link Faction}. Starts at 0; clamped to [{@link #MIN}, {@link #MAX}].
 */
public class PlayerReputation {
    public static final int MIN = -500;
    public static final int MAX = 500;

    private final EnumMap<Faction, Integer> scores = new EnumMap<>(Faction.class);

    public int get(Faction faction) {
        return scores.getOrDefault(faction, 0);
    }

    public int set(Faction faction, int value) {
        int clamped = Mth.clamp(value, MIN, MAX);
        scores.put(faction, clamped);
        return clamped;
    }

    public void copyFrom(PlayerReputation other) {
        scores.clear();
        scores.putAll(other.scores);
    }

    public Map<Faction, Integer> snapshot() {
        EnumMap<Faction, Integer> copy = new EnumMap<>(Faction.class);
        for (Faction faction : Faction.values()) {
            copy.put(faction, get(faction));
        }
        return copy;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        for (Faction faction : Faction.values()) {
            int value = get(faction);
            if (value != 0) {
                tag.putInt(faction.name(), value);
            }
        }
        return tag;
    }

    public void load(CompoundTag tag) {
        scores.clear();
        for (Faction faction : Faction.values()) {
            if (tag.contains(faction.name())) {
                set(faction, tag.getInt(faction.name()));
            }
        }
    }
}
