/*
 * Copyright (C) 2025 Neoteric-OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display;

import android.os.Bundle;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;
import com.android.settingslib.collapsingtoolbar.R;

import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class OnePulseModeActivity extends CollapsingToolbarBaseActivity {

    private static final String TAG_OPM = "onepulsemode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.content_frame, new OnePulseModeFragment(), TAG_OPM);
        transaction.commit();
    }
}