package com.privacymask.xposed;

import android.content.SharedPreferences;

import java.util.Random;

/**
 * Read/write helper around the config, operating on whatever SharedPreferences instance the
 * caller hands it. In this app that instance always comes from
 * {@code XposedService.getRemotePreferences(ConfigKeys.GROUP)} (see MainActivity) — never
 * from {@code Context.getSharedPreferences()} — so nothing is written into PrivacyMask's own
 * app-data folder. The framework stores it and hands hooked apps a read-only view of the
 * same group; that's the only copy that exists.
 */
public final class ConfigStore {

    private ConfigStore() {}

    /** Picks a random identity and saves it if no config has been written yet (first run of the UI). */
    public static void ensureDefaultRandomConfig(SharedPreferences prefs) {
        if (prefs.contains(ConfigKeys.COUNTRY)) return;
        randomize(prefs);
    }

    /** Picks a brand-new random identity (used by the "Generate a new random identity" button). */
    public static void randomize(SharedPreferences prefs) {
        Random r = new Random();
        double latitude = -60.0 + r.nextDouble() * 120.0;
        double longitude = -180.0 + r.nextDouble() * 360.0;
        StringBuilder phone = new StringBuilder("+");
        for (int i = 0; i < 11; i++) phone.append(r.nextInt(10));

        // Randomize only generic values. Country, carrier, MCC/MNC, timezone and locale
        // remain entirely user-controlled and are never populated from bundled profiles.
        prefs.edit()
                .putString(ConfigKeys.PHONE, phone.toString())
                .putString(ConfigKeys.SIM_STATE, "READY")
                .putFloat(ConfigKeys.LAT, (float) latitude)
                .putFloat(ConfigKeys.LNG, (float) longitude)
                .apply();
        bumpVersion(prefs);
    }

    public static void bumpVersion(SharedPreferences prefs) {
        int v = prefs.getInt(ConfigKeys.VERSION, 0);
        prefs.edit().putInt(ConfigKeys.VERSION, v + 1).apply();
    }
}
