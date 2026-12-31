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
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.accessibility.AccessibilityNodeInfo;

/** A stack of tickets, each one covers the end of the one before it. */
final class TicketTiles {
    /** How much of a ticket stays visible, and how much of it is covered. */
    static final int VISIBLE = 176;
    static final int COVERED = 90;
    static final int NETWORK_VISIBLE = 470;

    private TicketTiles() {}

    static class Ticket extends FaltuTile {
        private static final float TOP = 170;
        private static final float ROUND = 54;

        private final Drawable mIcon;
        private final boolean mPlain;
        private boolean mLast;
        private String mValue = "";

        /** @param plain whether the icon gets the color of the text */
        Ticket(Context context, int background, int color, Drawable icon, boolean plain,
                boolean last) {
            super(context, background, color, color);
            mIcon = icon;
            mPlain = plain;
            mLast = last;
        }

        void setLast(boolean last) {
            mLast = last;
            invalidate();
        }

        void setValue(String value) {
            if (mValue.equals(value)) return;
            mValue = value;
            updateDescription();
            invalidate();
        }

        @Override
        protected void updateDescription() {
            setContentDescription(mValue.isEmpty() ? mTitle : mTitle + ", " + mValue);
        }

        @Override
        protected void buildShape(Path path) {
            float r = ROUND;
            float b = mLast ? ROUND : 0;
            mRect.set(0, 0, w(), h());
            path.addRoundRect(mRect, new float[] {r, r, r, r, b, b, b, b}, Path.Direction.CW);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            boolean rtl = isRtl();
            float size = mPlain ? 66 : 84;
            icon(canvas, mIcon, mPlain ? mColor : 0, (rtl ? w() - 79 : 79) - size / 2,
                    TOP / 2 - size / 2, size);
            Typeface mono = FaltuFonts.mono(getContext());
            float space = mValue.isEmpty() ? 46 : 400;
            text(canvas, mTitle, FaltuFonts.display(getContext()), 58, mColor, rtl ? space : 144,
                    rtl ? w() - 144 : w() - space, TOP / 2 + 21, -1);
            text(canvas, mValue, mono, 36, mColor, rtl ? 46 : w() - 390, rtl ? 390 : w() - 46,
                    TOP / 2 + 13, 1);
            if (mLast) return;
            // The shadow of the ticket on top of this one.
            float end = h() - COVERED;
            mPaint.setStyle(Paint.Style.FILL);
            mPaint.setShader(new LinearGradient(0, end - 34, 0, end + 54, 0x00000000, 0x66000000,
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0, end - 34, w(), h(), mPaint);
            mPaint.setShader(null);
        }
    }

    /** The first ticket, with space for the switches. */
    static final class Network extends Ticket {
        Network(Context context, int background, int color, Drawable icon) {
            super(context, background, color, icon, true /* plain */, false /* last */);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            super.drawContent(canvas);
            fill((mColor & 0x00FFFFFF) | 0x80000000);
            for (float x = 46; x < w() - 46; x += 22) {
                canvas.drawRect(x, 166, Math.min(x + 13, w() - 46), 171, mPaint);
            }
        }
    }

    /** A switch for one of the radios. */
    static final class Radio extends FaltuTile {
        private final Drawable mIcon;
        private final int mOn;
        private final int mOff;

        Radio(Context context, int icon, int on, int color) {
            super(context, 0, color, color);
            mIcon = drawable(icon);
            mOn = on;
            mOff = 0x33FFFFFF;
            mBackground = mOff;
            mRadius = 56;
        }

        void setOn(boolean on) {
            if (isSelected() == on) return;
            setSelected(on);
            mBackground = on ? mColor : mOff;
            mRadius = on ? 103 : 56;
            invalidate();
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName("android.widget.Switch");
            info.setCheckable(true);
            info.setChecked(isSelected());
        }

        @Override
        protected void drawContent(Canvas canvas) {
            int color = isSelected() ? mOn : mColor;
            icon(canvas, mIcon, color, (w() - 72) / 2, 46, 72);
            text(canvas, mTitle, FaltuFonts.bold(), 29, color, 20, w() - 20, 160, 0);
        }
    }
}
