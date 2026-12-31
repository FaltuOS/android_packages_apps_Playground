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
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/** The light that falls on the page through a window, like on the wallpaper. */
final class SunlightDrawable extends Drawable {
    /** The start and the width of each stripe, on a page that is 1080 wide. */
    private static final int[] STRIPES = {60, 50, 430, 210, 700, 70, 930, 150};
    private static final int SOFTNESS = 14;

    private final Paint mPaint = new Paint(Paint.DITHER_FLAG);
    private final int mPage;
    private final int mTop;
    private final int mLight;
    private final boolean mStrong;

    /** @param strong for pages that have their text on it, instead of on tiles */
    SunlightDrawable(Context context, boolean strong) {
        FaltuPalette palette = FaltuPalette.of(context);
        mStrong = strong;
        mPage = palette.page;
        mTop = strong ? getStrongColor(palette) : mPage;
        mLight = strong ? palette.pick(0xFFE86432, 0xFF371599)
                : palette.pick(0x8CFF9A4A, 0x62432AC8);
    }

    static int getStrongColor(FaltuPalette palette) {
        return palette.pick(0xFFFF7A45, 0xFF4A1BB8);
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawColor(mPage);
        float unit = Math.min(getBounds().width(), getBounds().height()) / 1080f;
        if (unit <= 0) return;
        // The end of a page always has the plain color, a strong one is covered up to there.
        float bottom = mStrong ? getBounds().height() * .7f : 1000 * unit;
        if (mStrong) {
            mPaint.setShader(null);
            mPaint.setColor(mTop);
            canvas.drawRect(0, 0, getBounds().width(), bottom, mPaint);
        }
        mPaint.setColor(0xFF000000);
        Shader light = new LinearGradient(0, 200 * unit, 0, bottom, mLight,
                mStrong ? mLight : mLight & 0x00FFFFFF, Shader.TileMode.CLAMP);
        for (int i = 0; i < STRIPES.length; i += 2) {
            float start = (STRIPES[i] - SOFTNESS) * unit;
            float end = (STRIPES[i] + STRIPES[i + 1] + SOFTNESS) * unit;
            float edge = 2 * SOFTNESS * unit / (end - start);
            Shader edges = new LinearGradient(start, 0, end, 0,
                    new int[] {0, 0xFF000000, 0xFF000000, 0}, new float[] {0, edge, 1 - edge, 1},
                    Shader.TileMode.CLAMP);
            mPaint.setShader(new ComposeShader(edges, light, PorterDuff.Mode.SRC_IN));
            canvas.drawRect(start, 0, end, bottom, mPaint);
        }
    }

    @Override
    public void setAlpha(int alpha) {}

    @Override
    public void setColorFilter(ColorFilter colorFilter) {}

    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
