package com.solarbiscuit.compat;

import com.solarbiscuit.config.SolarsMobsCompatConfig;
import com.solarbiscuit.ratlib.economy.CoinServices;

public final class EconomyCompat {
    private EconomyCompat() {}

    public static boolean coinsEnabled() {
        return CoinServices.isLoaded() && SolarsMobsCompatConfig.ratCurrencyEnabled();
    }
}
