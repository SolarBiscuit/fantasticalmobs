package com.solarbiscuit.reputation;

import com.solarbiscuit.faction.Faction;
import net.minecraft.network.chat.Component;

import java.util.OptionalInt;

public final class ReputationThresholds {
    public static final int MILESTONE = 25;
    public static final int[] BENEFIT_THRESHOLDS = {100, 250, 350, 500};
    public static final int[] PENALTY_THRESHOLDS = {-100, -250, -350, -500};

    private ReputationThresholds() {}

    public static int discountPercent(int reputation) {
        if (reputation >= PlayerReputation.MAX) {
            return 40;
        }
        if (reputation >= 350) {
            return 30;
        }
        if (reputation >= 250) {
            return 20;
        }
        if (reputation >= 100) {
            return 10;
        }
        return 0;
    }

    public static boolean refusesTrade(int reputation) {
        return reputation <= PlayerReputation.MIN;
    }

    public static boolean isMaxAlly(int reputation) {
        return reputation >= PlayerReputation.MAX;
    }

    public static boolean isMortalEnemy(int reputation) {
        return reputation <= PlayerReputation.MIN;
    }

    public static boolean crossedMilestone(int oldValue, int newValue) {
        if (oldValue == newValue) {
            return false;
        }
        int lo = Math.min(oldValue, newValue);
        int hi = Math.max(oldValue, newValue);
        int first = ((lo + MILESTONE - 1) / MILESTONE) * MILESTONE;
        if (first == lo) {
            first += MILESTONE;
        }
        for (int mark = first; mark <= hi; mark += MILESTONE) {
            if (mark != oldValue && ((oldValue < mark && newValue >= mark) || (oldValue > mark && newValue <= mark))) {
                return true;
            }
        }
        if (oldValue != 0 && newValue == 0) {
            return true;
        }
        return false;
    }

    /**
     * Newest benefit/penalty threshold landed on or passed, in the direction of the change.
     */
    public static OptionalInt newestBenefitThreshold(int oldValue, int newValue) {
        if (newValue > oldValue) {
            int found = Integer.MIN_VALUE;
            for (int threshold : BENEFIT_THRESHOLDS) {
                if (oldValue < threshold && newValue >= threshold) {
                    found = threshold;
                }
            }
            if (found != Integer.MIN_VALUE) {
                return OptionalInt.of(found);
            }
            int recovered = Integer.MAX_VALUE;
            for (int threshold : PENALTY_THRESHOLDS) {
                if (oldValue <= threshold && newValue > threshold) {
                    recovered = threshold;
                }
            }
            return recovered == Integer.MAX_VALUE ? OptionalInt.empty() : OptionalInt.of(recovered);
        }
        if (newValue < oldValue) {
            int found = Integer.MAX_VALUE;
            for (int threshold : PENALTY_THRESHOLDS) {
                if (oldValue > threshold && newValue <= threshold) {
                    found = threshold;
                }
            }
            if (found != Integer.MAX_VALUE) {
                return OptionalInt.of(found);
            }
            int lost = Integer.MIN_VALUE;
            for (int threshold : BENEFIT_THRESHOLDS) {
                if (oldValue >= threshold && newValue < threshold) {
                    lost = threshold;
                }
            }
            return lost == Integer.MIN_VALUE ? OptionalInt.empty() : OptionalInt.of(lost);
        }
        return OptionalInt.empty();
    }

    public static Component benefitLabel(int threshold) {
        if (threshold > 0) {
            return Component.literal("+ PlaceHolderBenefit");
        }
        if (threshold < 0) {
            return Component.literal("- PlaceHolderNegative");
        }
        return Component.empty();
    }

    public static Component factionName(Faction faction) {
        return Component.translatable("faction.solarsmobs." + faction.name().toLowerCase());
    }
}
