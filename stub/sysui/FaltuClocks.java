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
package com.android.systemui.faltu;

import android.content.Context;

import com.android.systemui.plugins.keyguard.ui.clocks.ClockProvider;

/** Stands in for a clock whose source isn't public. */
public final class FaltuClocks {
    private FaltuClocks() {}

    /** Adds the clocks of FALTU OS to the ones that the system has. */
    public static ClockProvider wrap(Context context, ClockProvider provider) {
        return provider;
    }
}
