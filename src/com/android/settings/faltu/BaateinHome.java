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
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.android.settings.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** The phone says how it is doing, the pages are below. */
final class BaateinHome extends HomeLook implements FaltuRows.Layout {
    private static final int TOP = 220;
    private static final int COLUMNS = 4;

    private final FaltuHome mHome;
    private final Activity mActivity;
    private final FaltuPalette mPalette;
    private final FaltuGrid mGrid;
    private final Sentence.Floor mFloor;
    private final Card mCard;
    private final FaltuRows mRows;
    private final List<View> mSentence = new ArrayList<>();
    private String mSaid = "";
    private int mCount;

    private CharSequence mNetwork = "";
    private String mBattery = "";
    private boolean mCharging;
    private String mVolume = "";
    private String mFree = "";

    /** The Playground, which is wider than the other pages. */
    private static final class Card extends FaltuTile {
        private final Path mPath = new Path();

        Card(Activity activity, FaltuPalette palette) {
            super(activity, palette.pick(0xFFFFC36B, FaltuPalette.CREAM), FaltuPalette.ON_ORANGE,
                    FaltuPalette.ON_ORANGE_DIM);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            float x = isRtl() ? 160 : w() - 160;
            FaltuShapes.wheel(canvas, mPaint, mPath, x, 104, 74, .2f, FaltuPalette.INK);
            float left = isRtl() ? 300 : 48;
            float right = isRtl() ? w() - 48 : w() - 300;
            text(canvas, mTitle, FaltuFonts.display(getContext()), 66, mColor, left, right, 122,
                    -1);
            text(canvas, mSummary, FaltuFonts.regular(), 35, mColorDim, left, right, 188, -1);
        }
    }

    BaateinHome(FaltuHome home) {
        mHome = home;
        mActivity = home.getActivity();
        mPalette = home.getPalette();
        mGrid = home.getGrid();
        home.addHeader();
        mFloor = new Sentence.Floor(mActivity, mPalette);
        mGrid.setFloor(mFloor, TOP);
        mCard = new Card(mActivity, mPalette);
        mCard.setOnClickListener(v -> home.open(FaltuHome.PLAYGROUND));
        mRows = new FaltuRows(mGrid, this, home.getList(), TOP, FaltuHome.getAllIcons(),
                Set.of(FaltuHome.PLAYGROUND), null /* lastSection */, home::updateIfResumed);
    }

    @Override
    public FaltuTile create(Preference preference, Drawable icon, boolean plain, int index,
            boolean first, boolean last) {
        if (index == 0) mCount = 0;
        return new Sentence.Shortcut(mActivity, mPalette, icon, plain, index);
    }

    @Override
    public int add(FaltuGrid grid, FaltuTile row, int y, boolean lastOfSection, boolean last) {
        grid.add(row, 40 + mCount % COLUMNS * 254, y, 238, 220);
        mCount++;
        return mCount % COLUMNS == 0 ? y + 250 : y;
    }

    @Override
    public CharSequence getTitle(Preference preference) {
        return FaltuTexts.getName(mActivity, preference);
    }

    @Override
    FaltuRows getRows() {
        return mRows;
    }

    private Drawable icon(int id) {
        return mActivity.getDrawable(id).mutate();
    }

    private View.OnClickListener opens(String key) {
        return v -> mHome.open(key);
    }

    private void ask(Sentence sentence, String key, CharSequence value, int icon, int style) {
        Preference preference = mHome.find(key);
        if (preference == null || !preference.isVisible() || value.length() == 0) return;
        sentence.newLine().say(preference.getTitle())
                .chip(value, icon == 0 ? null : icon(icon), style, opens(key));
    }

    /** The whole sentences only exist in English. */
    private Sentence say() {
        Sentence sentence = new Sentence(mActivity, mPalette);
        int rate = mHome.getRefreshRate();
        String refresh = rate <= 0 ? ""
                : mActivity.getString(os.faltu.R.string.faltu_refresh_rate, rate);
        int bolt = mCharging ? R.drawable.ic_battery_charging : 0;
        if (!FaltuTexts.isEnglish(mActivity)) {
            ask(sentence, FaltuHome.NETWORK, mNetwork, 0, Sentence.PLAIN);
            ask(sentence, FaltuHome.BATTERY, mBattery, bolt, Sentence.DARK);
            ask(sentence, FaltuHome.DISPLAY, refresh, 0, Sentence.ACCENT);
            ask(sentence, FaltuHome.SOUND, mVolume, 0, Sentence.PLAIN);
            ask(sentence, FaltuHome.STORAGE, mFree, 0, Sentence.DARK);
            return sentence;
        }
        CharSequence offline = mActivity.getString(os.faltu.R.string.faltu_offline);
        boolean connected = mNetwork.length() > 0 && !mNetwork.equals(offline);
        sentence.say(connected ? "You are on" : "You are")
                .chip(connected ? mNetwork : "offline",
                        icon(R.drawable.ic_settings_wireless_filled), Sentence.PLAIN,
                        opens(FaltuHome.NETWORK));
        if (!mBattery.isEmpty()) {
            sentence.say("with").chip(mBattery, bolt == 0 ? null : icon(bolt), Sentence.DARK,
                    opens(FaltuHome.BATTERY)).say(mCharging ? "battery, charging." : "battery.");
        }
        if (!refresh.isEmpty()) {
            sentence.newLine().say("Screen runs at").chip(refresh, null, Sentence.ACCENT,
                    opens(FaltuHome.DISPLAY));
        }
        if (!mVolume.isEmpty()) {
            sentence.newLine().say("Sound is at").chip(mVolume,
                    icon(R.drawable.ic_volume_up_filled), Sentence.PLAIN, opens(FaltuHome.SOUND));
        }
        if (!mFree.isEmpty()) {
            sentence.say("and").chip(mFree, null, Sentence.DARK, opens(FaltuHome.STORAGE))
                    .say("is still free.");
        }
        return sentence;
    }

    private void updateSentence() {
        Sentence sentence = say();
        if (mSaid.equals(sentence.toString())) return;
        mSaid = sentence.toString();
        for (View view : mSentence) mGrid.removeView(view);
        mSentence.clear();
        int end = sentence.addTo(mGrid, TOP, mSentence) + 50;
        mGrid.setFloor(mFloor, end);
        if (mCard.getParent() != null) mGrid.removeView(mCard);
        mGrid.add(mCard, 40, end + 50, 1000, 236);
        mRows.setTop(end + 50 + 236 + 44);
    }

    @Override
    void update(PreferenceScreen screen) {
        updateSentence();
        Preference playground = mHome.find(FaltuHome.PLAYGROUND);
        if (playground != null) {
            mCard.setLabel(playground.getTitle(),
                    mActivity.getString(os.faltu.R.string.faltu_playground_tile_summary));
        }
        mRows.update(screen);
    }

    @Override
    void setBattery(int level, boolean charging) {
        mBattery = FaltuTexts.getPercent(level / 100f);
        mCharging = charging;
        mHome.updateIfResumed();
    }

    @Override
    void setVolume(float volume) {
        mVolume = FaltuTexts.getPercent(volume);
        mHome.updateIfResumed();
    }

    @Override
    void setNetwork(CharSequence name) {
        mNetwork = name;
        mHome.updateIfResumed();
    }

    @Override
    void setStorage(float used, String free) {
        mFree = free;
        mHome.updateIfResumed();
    }
}
