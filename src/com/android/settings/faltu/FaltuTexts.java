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

import android.content.Context;
import android.text.TextUtils;

import androidx.preference.Preference;

import os.faltu.R;

import java.util.Map;

/** Names that are short enough for a tile. */
final class FaltuTexts {
    /** They only exist in English, everyone else gets the translated names of the list. */
    private static final Map<String, Integer> NAMES = Map.ofEntries(
            Map.entry(FaltuHome.NETWORK, R.string.faltu_tile_internet),
            Map.entry(FaltuHome.BATTERY, R.string.faltu_tile_battery),
            Map.entry(FaltuHome.SOUND, R.string.faltu_tile_sound),
            Map.entry(FaltuHome.DISPLAY, R.string.faltu_tile_display),
            Map.entry(FaltuHome.WALLPAPER, R.string.faltu_tile_wallpaper),
            Map.entry(FaltuHome.STORAGE, R.string.faltu_name_storage),
            Map.entry(FaltuHome.APPS, R.string.faltu_tile_apps),
            Map.entry(FaltuHome.ALERTS, R.string.faltu_tile_alerts),
            Map.entry("top_level_connected_devices", R.string.faltu_name_devices),
            Map.entry("top_level_about_device", R.string.faltu_name_phone),
            Map.entry("top_level_safety_center", R.string.faltu_name_security),
            Map.entry("top_level_accounts", R.string.faltu_name_passwords),
            Map.entry("top_level_accounts_and_backup", R.string.faltu_name_accounts),
            Map.entry("top_level_emergency", R.string.faltu_name_safety));

    private FaltuTexts() {}

    static boolean isEnglish(Context context) {
        return "en".equals(context.getResources().getConfiguration().getLocales().get(0)
                .getLanguage());
    }

    static CharSequence getName(Context context, Preference preference) {
        Integer name = preference.getKey() == null ? null : NAMES.get(preference.getKey());
        if (name != null && (isEnglish(context) || TextUtils.isEmpty(preference.getTitle()))) {
            return context.getString(name);
        }
        return preference.getTitle();
    }

    static String getPercent(float value) {
        return ZindaTiles.percent(value);
    }
}
