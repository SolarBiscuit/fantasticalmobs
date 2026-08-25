package com.solarbiscuit.client;

import com.solarbiscuit.faction.Faction;

import java.util.EnumMap;

public final class ClientReputation {
    private static final EnumMap<Faction, Integer> SCORES = new EnumMap<>(Faction.class);
    private static Faction tradeFaction;
    private static int tradeReputation;
    private static int tradeDiscount;

    private ClientReputation() {}

    public static void replace(EnumMap<Faction, Integer> scores) {
        SCORES.clear();
        SCORES.putAll(scores);
    }

    public static int get(Faction faction) {
        return SCORES.getOrDefault(faction, 0);
    }

    public static void setTradeOverlay(Faction faction, int reputation, int discountPercent) {
        tradeFaction = faction;
        tradeReputation = reputation;
        tradeDiscount = discountPercent;
    }

    public static void clearTradeOverlay() {
        tradeFaction = null;
        tradeReputation = 0;
        tradeDiscount = 0;
    }

    public static boolean hasTradeOverlay() {
        return tradeFaction != null;
    }

    public static Faction tradeFaction() {
        return tradeFaction;
    }

    public static int tradeReputation() {
        return tradeReputation;
    }

    public static int tradeDiscount() {
        return tradeDiscount;
    }
}
