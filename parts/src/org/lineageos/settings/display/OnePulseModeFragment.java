/*
 * Copyright (C) 2025 Neoteric-OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.preference.Preference;
import com.android.settingslib.widget.SettingsBasePreferenceFragment;
import androidx.preference.SwitchPreferenceCompat;
import android.provider.Settings;
import androidx.preference.PreferenceManager;

import org.lineageos.settings.utils.FileUtils;
import org.lineageos.settings.R;

public class OnePulseModeFragment extends SettingsBasePreferenceFragment implements
        SharedPreferences.OnSharedPreferenceChangeListener {

    private SwitchPreferenceCompat mOnePulseModePreference;
    private static final String OPM_ENABLE_KEY = "one_pulse_mode_enable";
    private static final String OPM_NODE = "/sys/kernel/oplus_display/pwm_onepulse";
    private static final String PEAK_REFRESH_RATE_KEY = "peak_refresh_rate";

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.one_pulse_mode_settings, rootKey);
        mOnePulseModePreference = (SwitchPreferenceCompat) findPreference(OPM_ENABLE_KEY);
        if (FileUtils.fileExists(OPM_NODE)) {
            mOnePulseModePreference.setEnabled(true);
        } else {
            mOnePulseModePreference.setEnabled(false);
            mOnePulseModePreference.setSummary(R.string.one_pulse_mode_not_support_summary);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        getPreferenceManager().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
        updatePreferenceUI();
    }

    @Override
    public void onPause() {
        super.onPause();
        getPreferenceManager().getSharedPreferences().unregisterOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        if (OPM_ENABLE_KEY.equals(key)) {
            boolean enabled = sharedPreferences.getBoolean(key, false);
            updatePreferenceUI();
            
            float currentRate = Settings.System.getFloat(
                getContext().getContentResolver(),
                PEAK_REFRESH_RATE_KEY,
                144.0f
            );

            float targetRate = enabled ? 120.0f : 144.0f;
            if (Math.abs(currentRate - targetRate) >= 0.01f) {
                boolean success = Settings.System.putFloat(
                        getContext().getContentResolver(),
                        PEAK_REFRESH_RATE_KEY,
                        targetRate
                );
                if (success) {
                    FileUtils.writeLine(OPM_NODE, enabled ? "1" : "0");
                }
            } else {
                FileUtils.writeLine(OPM_NODE, enabled ? "1" : "0");
            }
        }
    }

    private void updatePreferenceUI() {
        SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(getContext());
        boolean isEnabled = sharedPrefs.getBoolean(OPM_ENABLE_KEY, false);
        mOnePulseModePreference.setChecked(isEnabled);
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        return super.onPreferenceTreeClick(preference);
    }
}
