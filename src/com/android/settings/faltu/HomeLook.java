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

import android.graphics.Bitmap;

import androidx.preference.PreferenceScreen;

/** A way to show the home page. {@link FaltuHome} tells it about everything that changes. */
abstract class HomeLook {
    /** Called when the preferences have changed, which have the names and handle the clicks. */
    abstract void update(PreferenceScreen screen);

    /** The rows of the page, they also find out about changes. */
    abstract FaltuRows getRows();

    void setBattery(int level, boolean charging) {}

    void setVolume(float volume) {}

    void setBrightness(float brightness, boolean adjustable) {}

    void setNetwork(CharSequence name) {}

    void setStorage(float used, String free) {}

    void setWallpaper(Bitmap wallpaper) {}

    /** Called when the page is shown and when it is hidden again. */
    void setResumed(boolean resumed) {}
}
