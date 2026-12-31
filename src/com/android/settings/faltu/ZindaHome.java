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
import android.graphics.Bitmap;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import os.faltu.R;

import java.util.HashMap;
import java.util.Map;

/** Every tile shows what is going on behind it. */
final class ZindaHome extends HomeLook {
    private static final int ROWS_TOP = 1882;

    private final FaltuHome mHome;
    private final Activity mActivity;
    private final FaltuGrid mGrid;
    private final Map<String, FaltuTile> mTiles = new HashMap<>();
    private final ZindaTiles.Battery mBattery;
    private final ZindaTiles.Network mNetwork;
    private final ZindaTiles.Sound mSound;
    private final ZindaTiles.Display mDisplay;
    private final ZindaTiles.Wallpaper mWallpaper;
    private final ZindaTiles.Storage mStorage;
    private final FaltuRows mRows;
    private CharSequence mNetworkName = "";

    ZindaHome(FaltuHome home) {
        mHome = home;
        mActivity = home.getActivity();
        mGrid = home.getGrid();
        FaltuPalette palette = home.getPalette();
        home.addHeader();
        mBattery = add(FaltuHome.BATTERY, new ZindaTiles.Battery(mActivity, palette),
                40, 208, 488, 620);
        mNetwork = add(FaltuHome.NETWORK, new ZindaTiles.Network(mActivity, palette),
                552, 208, 488, 298);
        mSound = add(FaltuHome.SOUND, new ZindaTiles.Sound(mActivity, palette),
                552, 530, 488, 298);
        mDisplay = add(FaltuHome.DISPLAY,
                new ZindaTiles.Display(mActivity, palette, home::setBrightness),
                40, 852, 1000, 170);
        mWallpaper = add(FaltuHome.WALLPAPER, new ZindaTiles.Wallpaper(mActivity),
                40, 1046, 326, 470);
        add(FaltuHome.PLAYGROUND, new ZindaTiles.Playground(mActivity, palette),
                390, 1046, 650, 470);
        mStorage = add(FaltuHome.STORAGE, new ZindaTiles.Storage(mActivity, palette),
                40, 1540, 318, 318);
        add(FaltuHome.APPS, new ZindaTiles.Apps(mActivity, palette), 381, 1540, 318, 318);
        add(FaltuHome.ALERTS, new ZindaTiles.Alerts(mActivity, palette), 722, 1540, 318, 318);
        mRows = new FaltuRows(mGrid, new FaltuRows.Sections(mActivity, palette), home.getList(),
                ROWS_TOP, FaltuHome.ICONS, mTiles.keySet(), null /* lastSection */,
                home::updateIfResumed);
    }

    private <T extends FaltuTile> T add(String key, T tile, int x, int y, int w, int h) {
        tile.setOnClickListener(v -> mHome.open(key));
        mTiles.put(key, tile);
        mGrid.add(tile, x, y, w, h);
        return tile;
    }

    @Override
    FaltuRows getRows() {
        return mRows;
    }

    @Override
    void update(PreferenceScreen screen) {
        for (Map.Entry<String, FaltuTile> entry : mTiles.entrySet()) {
            Preference preference = mHome.find(entry.getKey());
            boolean visible = preference != null && preference.isVisible();
            // A preference that was disabled by an admin explains why when it is clicked.
            entry.getValue().setClickable(visible);
            entry.getValue().setAlpha(visible && preference.isEnabled() ? 1f : .45f);
            if (preference != null) {
                entry.getValue().setLabel(FaltuTexts.getName(mActivity, preference),
                        getSummary(entry.getKey(), preference));
            }
        }
        if (FaltuTexts.isEnglish(mActivity)) {
            mStorage.setLabel(mActivity.getString(R.string.faltu_tile_storage), null);
        }
        mRows.update(screen);
    }

    private CharSequence getSummary(String key, Preference preference) {
        if (FaltuHome.NETWORK.equals(key)) return mNetworkName;
        if (FaltuHome.PLAYGROUND.equals(key)) {
            return mActivity.getString(R.string.faltu_playground_tile_summary);
        }
        if (!FaltuHome.BATTERY.equals(key)) return null;
        CharSequence summary = preference.getSummary();
        // The number is on the tile already.
        return summary != null && summary.toString().matches("[\\s\\d\\p{Cf}%\u066a]*")
                ? null : summary;
    }

    @Override
    void setBattery(int level, boolean charging) {
        mBattery.setBattery(level, charging);
    }

    @Override
    void setVolume(float volume) {
        mSound.setVolume(volume);
    }

    @Override
    void setBrightness(float brightness, boolean adjustable) {
        mDisplay.setAdjustable(adjustable);
        if (!mDisplay.isDragging()) mDisplay.setBrightness(brightness);
    }

    @Override
    void setNetwork(CharSequence name) {
        mNetworkName = name;
        mNetwork.setLabel(mNetwork.mTitle, name);
    }

    @Override
    void setStorage(float used, String free) {
        mStorage.setStorage(used, free);
    }

    @Override
    void setWallpaper(Bitmap wallpaper) {
        mWallpaper.setBitmap(wallpaper);
    }
}
