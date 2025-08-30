/*
 * Copyright (C) 2025 Neoteric-OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display;

import android.content.SharedPreferences;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import androidx.preference.PreferenceManager;
import org.lineageos.settings.utils.FileUtils;

public class OnePulseModeTileService extends TileService implements
        SharedPreferences.OnSharedPreferenceChangeListener {

    private static final String OPM_ENABLE_KEY = "one_pulse_mode_enable";
    private static final String PEAK_REFRESH_RATE_KEY = "peak_refresh_rate";
    private static final String OPM_NODE = "/sys/kernel/oplus_display/pwm_onepulse";
    private SharedPreferences sharedPrefs;

    @Override
    public void onCreate() {
        super.onCreate();
        sharedPrefs = PreferenceManager.getDefaultSharedPreferences(this);
    }

    private void updateUI(boolean enabled) {
        final Tile tile = getQsTile();
        if (tile != null) {
            tile.setState(enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            tile.updateTile();
        }
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        sharedPrefs.registerOnSharedPreferenceChangeListener(this);
        boolean enabled = sharedPrefs.getBoolean(OPM_ENABLE_KEY, false);
        updateUI(enabled);
    }

    @Override
    public void onStopListening() {
        super.onStopListening();
        sharedPrefs.unregisterOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onClick() {
        super.onClick();
        boolean currentlyEnabled = sharedPrefs.getBoolean(OPM_ENABLE_KEY, false);
        boolean newEnabledState = !currentlyEnabled;

        if (newEnabledState) {
            Settings.System.putFloat(getContentResolver(), PEAK_REFRESH_RATE_KEY, 120.0f);
            FileUtils.writeLine(OPM_NODE, "1");
        } else {
            FileUtils.writeLine(OPM_NODE, "0");
            Settings.System.putFloat(getContentResolver(), PEAK_REFRESH_RATE_KEY, 144.0f);
        }

        sharedPrefs.edit().putBoolean(OPM_ENABLE_KEY, newEnabledState).commit();
        updateUI(newEnabledState);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        if (OPM_ENABLE_KEY.equals(key)) {
            boolean enabled = sharedPreferences.getBoolean(key, false);
            updateUI(enabled);
        }
    }
}