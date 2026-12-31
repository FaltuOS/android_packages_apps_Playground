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
import android.graphics.drawable.Drawable;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.android.settings.R;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** A ticket for every page, with the switches of the network on the first one. */
final class TicketHome extends HomeLook implements FaltuRows.Layout {
    private static final int TOP = 208;
    /** The background and the text of the tickets, they are used one after the other. */
    private static final int[] DAY = {
            0xFFFFF8EC, FaltuPalette.ON_ORANGE,
            FaltuPalette.ORANGE, FaltuPalette.ON_ORANGE,
            0xFFFFC36B, FaltuPalette.ON_ORANGE,
            FaltuPalette.PURPLE, FaltuPalette.WHITE,
            FaltuPalette.LILAC, 0xFF1C0D49};
    private static final int[] NIGHT = {
            0xFF241848, 0xFFF1ECFF,
            FaltuPalette.PURPLE, FaltuPalette.WHITE,
            FaltuPalette.LILAC, 0xFF1C0D49,
            0xFFFFC36B, FaltuPalette.ON_ORANGE,
            FaltuPalette.ORANGE, FaltuPalette.ON_ORANGE};

    private final FaltuHome mHome;
    private final Activity mActivity;
    private final int[] mColors;
    private final TicketTiles.Network mNetwork;
    private final Radios mRadios;
    private final FaltuRows mRows;
    private final Map<String, String> mValues = new HashMap<>();

    TicketHome(FaltuHome home) {
        mHome = home;
        mActivity = home.getActivity();
        FaltuPalette palette = home.getPalette();
        mColors = palette.isNight() ? NIGHT : DAY;
        home.addHeader();
        int background = palette.pick(FaltuPalette.PURPLE, FaltuPalette.ORANGE);
        int color = palette.pick(FaltuPalette.WHITE, FaltuPalette.ON_ORANGE);
        mNetwork = new TicketTiles.Network(mActivity, background, color,
                mActivity.getDrawable(R.drawable.ic_settings_wireless_filled).mutate());
        mNetwork.setOnClickListener(v -> home.open(FaltuHome.NETWORK));
        home.getGrid().add(mNetwork, 40, TOP, 1000,
                TicketTiles.NETWORK_VISIBLE + TicketTiles.COVERED);
        mRadios = new Radios(home, TOP + 206, background, color,
                () -> home.open(FaltuHome.NETWORK));
        mRows = new FaltuRows(home.getGrid(), this, home.getList(),
                TOP + TicketTiles.NETWORK_VISIBLE, FaltuHome.getAllIcons(),
                Set.of(FaltuHome.NETWORK), null /* lastSection */, home::updateIfResumed);
        mValues.put("top_level_about_device", FaltuVersion.faltu());
        if (FaltuTexts.isEnglish(mActivity)) {
            mValues.put(FaltuHome.PLAYGROUND,
                    mActivity.getString(os.faltu.R.string.faltu_ticket_playground));
        }
    }

    @Override
    public FaltuTile create(Preference preference, Drawable icon, boolean plain, int index,
            boolean first, boolean last) {
        int color = index * 2 % mColors.length;
        // The Playground always looks the same.
        boolean playground = FaltuHome.PLAYGROUND.equals(preference.getKey());
        return new TicketTiles.Ticket(mActivity, playground ? 0xFF17131C : mColors[color],
                playground ? FaltuPalette.ORANGE : mColors[color + 1], icon, plain,
                false /* last */);
    }

    @Override
    public int add(FaltuGrid grid, FaltuTile row, int y, boolean lastOfSection, boolean last) {
        grid.add(row, 40, y, 1000, TicketTiles.VISIBLE + (last ? 40 : TicketTiles.COVERED));
        ((TicketTiles.Ticket) row).setLast(last);
        return y + TicketTiles.VISIBLE;
    }

    @Override
    public CharSequence getTitle(Preference preference) {
        return FaltuTexts.getName(mActivity, preference);
    }

    @Override
    FaltuRows getRows() {
        return mRows;
    }

    @Override
    void update(PreferenceScreen screen) {
        Preference network = mHome.find(FaltuHome.NETWORK);
        if (network != null) mNetwork.setLabel(FaltuTexts.getName(mActivity, network), null);
        mRows.update(screen);
        int rate = mHome.getRefreshRate();
        if (rate > 0) {
            mValues.put(FaltuHome.DISPLAY,
                    mActivity.getString(os.faltu.R.string.faltu_refresh_rate, rate));
        }
        for (String key : mValues.keySet()) showValue(key);
    }

    private void setValue(String key, String value) {
        mValues.put(key, value);
        showValue(key);
    }

    private void showValue(String key) {
        Preference preference = mHome.find(key);
        FaltuTile row = preference == null ? null : mRows.getRow(preference);
        if (row != null) ((TicketTiles.Ticket) row).setValue(mValues.get(key));
    }

    @Override
    void setBattery(int level, boolean charging) {
        setValue(FaltuHome.BATTERY, FaltuTexts.getPercent(level / 100f));
    }

    @Override
    void setVolume(float volume) {
        setValue(FaltuHome.SOUND, FaltuTexts.getPercent(volume));
    }

    @Override
    void setNetwork(CharSequence name) {
        mNetwork.setValue(name.toString());
        mRadios.update();
    }

    @Override
    void setStorage(float used, String free) {
        setValue(FaltuHome.STORAGE, free);
    }

    @Override
    void setResumed(boolean resumed) {
        mRadios.setResumed(resumed);
    }
}
