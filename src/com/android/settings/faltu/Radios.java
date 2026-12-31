/*
 * Copyright (C) 2026 FALTU OS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.faltu;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;
import android.os.UserManager;
import android.provider.Settings;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.util.Log;

import com.android.settings.R;

/** The switches on the network ticket. */
final class Radios {
    private static final String TAG = "FaltuRadios";
    private static final int WIFI = 0;
    private static final int DATA = 1;
    private static final int BLUETOOTH = 2;
    private static final int FLIGHT = 3;
    private static final int COUNT = 4;
    private static final int[] ICONS = {R.drawable.ic_settings_wireless_filled,
            R.drawable.ic_swap_horiz, R.drawable.ic_settings_bluetooth,
            R.drawable.ic_airplanemode_active};
    private static final int[] NAMES = {os.faltu.R.string.faltu_wifi,
            os.faltu.R.string.faltu_radio_data, os.faltu.R.string.faltu_radio_bluetooth,
            os.faltu.R.string.faltu_radio_flight};
    /** A switch that an admin doesn't allow opens the page instead, which explains it. */
    private static final String[][] RESTRICTIONS = {
            {UserManager.DISALLOW_CONFIG_WIFI, UserManager.DISALLOW_CHANGE_WIFI_STATE},
            {UserManager.DISALLOW_CONFIG_MOBILE_NETWORKS},
            {UserManager.DISALLOW_BLUETOOTH, UserManager.DISALLOW_CONFIG_BLUETOOTH},
            {UserManager.DISALLOW_AIRPLANE_MODE}};
    private static final long[] UPDATE_AFTER_MS = {300, 1500, 4000};

    private final Activity mActivity;
    private final TicketTiles.Radio[] mTiles = new TicketTiles.Radio[COUNT];
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            update();
        }
    };

    /** @param openPage opens the page with all of the network settings */
    Radios(FaltuHome home, int top, int background, int color, Runnable openPage) {
        mActivity = home.getActivity();
        for (int i = 0; i < COUNT; i++) {
            int radio = i;
            mTiles[i] = new TicketTiles.Radio(mActivity, ICONS[i], background, color);
            mTiles[i].setLabel(mActivity.getString(NAMES[i]), null);
            mTiles[i].setOnClickListener(v -> {
                if (!toggle(radio)) openPage.run();
            });
            home.getGrid().add(mTiles[i], 86 + i * 234, top, 206, 206);
        }
    }

    void setResumed(boolean resumed) {
        if (resumed) {
            IntentFilter filter = new IntentFilter(WifiManager.WIFI_STATE_CHANGED_ACTION);
            filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
            filter.addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED);
            // Only the system can send these, but Bluetooth isn't a part of the same user.
            mActivity.registerReceiver(mReceiver, filter, Context.RECEIVER_EXPORTED);
            update();
        } else {
            mActivity.unregisterReceiver(mReceiver);
            mHandler.removeCallbacksAndMessages(null);
        }
    }

    private BluetoothAdapter bluetooth() {
        BluetoothManager manager = mActivity.getSystemService(BluetoothManager.class);
        return manager == null ? null : manager.getAdapter();
    }

    /** Returns null if there is no SIM that can be used for it. */
    private TelephonyManager data() {
        int id = SubscriptionManager.getDefaultDataSubscriptionId();
        TelephonyManager telephony = mActivity.getSystemService(TelephonyManager.class);
        return telephony == null || !SubscriptionManager.isValidSubscriptionId(id)
                ? null : telephony.createForSubscriptionId(id);
    }

    private boolean isOn(int radio) {
        switch (radio) {
            case WIFI:
                return mActivity.getSystemService(WifiManager.class).isWifiEnabled();
            case DATA:
                TelephonyManager data = data();
                return data != null && data.isDataEnabled();
            case BLUETOOTH:
                BluetoothAdapter bluetooth = bluetooth();
                return bluetooth != null && bluetooth.isEnabled();
            default:
                return Settings.Global.getInt(mActivity.getContentResolver(),
                        Settings.Global.AIRPLANE_MODE_ON, 0) != 0;
        }
    }

    void update() {
        try {
            for (int i = 0; i < COUNT; i++) mTiles[i].setOn(isOn(i));
        } catch (RuntimeException e) {
            Log.w(TAG, "Can't read the switches", e);
        }
    }

    private boolean toggle(int radio) {
        UserManager users = mActivity.getSystemService(UserManager.class);
        for (String restriction : RESTRICTIONS[radio]) {
            if (users.hasUserRestriction(restriction)) return false;
        }
        boolean on = !isOn(radio);
        try {
            switch (radio) {
                case WIFI:
                    mActivity.getSystemService(WifiManager.class).setWifiEnabled(on);
                    break;
                case DATA:
                    TelephonyManager data = data();
                    if (data == null) return false;
                    data.setDataEnabled(on);
                    break;
                case BLUETOOTH:
                    BluetoothAdapter bluetooth = bluetooth();
                    if (bluetooth == null) return false;
                    if (on) {
                        bluetooth.enable();
                    } else {
                        bluetooth.disable();
                    }
                    break;
                default:
                    mActivity.getSystemService(ConnectivityManager.class).setAirplaneMode(on);
                    break;
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Can't change the switch", e);
            return false;
        }
        mTiles[radio].setOn(on);
        // Mobile data doesn't tell when it has changed.
        mHandler.removeCallbacksAndMessages(null);
        for (long delay : UPDATE_AFTER_MS) mHandler.postDelayed(this::update, delay);
        return true;
    }
}
