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
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;

import os.faltu.R;

import java.util.Locale;

/** The tiles of the page about the phone. */
final class AboutTiles {
    static final float TILT = -1.6f;
    static final int BILL_WIDTH = 1000;
    static final int BILL_HEIGHT = 1230;
    /** The part of the bill with the barcode, which can be tapped. */
    static final int BARCODE_TOP = 900;
    static final int BARCODE_HEIGHT = 260;

    private AboutTiles() {}

    /** The phone as a bill, lying in the light of the wallpaper. */
    static final class Bill extends FaltuTile {
        private static final float LEFT = 70;
        private static final float RIGHT = 930;
        private static final float PAPER_TOP = 72;
        private static final float PAPER_BOTTOM = 1146;
        private static final float TEXT_LEFT = LEFT + 40;
        private static final float TEXT_RIGHT = RIGHT - 40;
        private static final int TEETH = 30;

        private final int mDark;
        private final int mMiddle;
        private final int mShadow;
        private final Path mPaper = new Path();
        private String[] mLines = {};
        private String mBuild = "";

        Bill(Context context, FaltuPalette palette) {
            super(context, palette.pick(FaltuPalette.ORANGE, 0xFF4A1BB8), FaltuPalette.INK,
                    FaltuPalette.INK_DIM);
            mDark = palette.pick(FaltuPalette.ORANGE_DEEP, 0xFF1D0F86);
            mMiddle = palette.pick(0xFFE2561F, 0xFF33149C);
            mShadow = palette.pick(0x558A2804, 0x880C063C);
            setFocusable(false);
        }

        /** Each line is a name followed by its value. */
        void setLines(String build, String... lines) {
            mLines = lines;
            mBuild = build;
            StringBuilder description = new StringBuilder("FALTU OS");
            for (int i = 0; i + 1 < lines.length; i += 2) {
                description.append(", ").append(lines[i]).append(' ').append(lines[i + 1]);
            }
            setLabel(description, "");
            invalidate();
        }

        private void stripe(Canvas canvas, float x, float width, int color) {
            fill((color & 0x00FFFFFF) | 0x30000000);
            canvas.drawRect(x - 6, 0, x + width + 6, h(), mPaint);
            fill(color);
            canvas.drawRect(x, 0, x + width, h(), mPaint);
        }

        private void buildPaper() {
            float tooth = (RIGHT - LEFT) / TEETH;
            mPaper.reset();
            mPaper.moveTo(LEFT, PAPER_TOP);
            for (int i = 0; i < TEETH; i++) {
                mPaper.lineTo(LEFT + (i + .5f) * tooth, PAPER_TOP - 26);
                mPaper.lineTo(LEFT + (i + 1) * tooth, PAPER_TOP);
            }
            mPaper.lineTo(RIGHT, PAPER_BOTTOM);
            for (int i = TEETH - 1; i >= 0; i--) {
                mPaper.lineTo(LEFT + (i + .5f) * tooth, PAPER_BOTTOM + 26);
                mPaper.lineTo(LEFT + i * tooth, PAPER_BOTTOM);
            }
            mPaper.close();
        }

        private void dashes(Canvas canvas, float y) {
            fill(0x55221E20);
            for (float x = TEXT_LEFT; x < TEXT_RIGHT; x += 17) {
                canvas.drawRect(x, y, Math.min(x + 10, TEXT_RIGHT), y + 5, mPaint);
            }
        }

        /** The names stay at the start, also where the page is mirrored. */
        private void line(Canvas canvas, String name, String value, float size, int nameColor,
                float y) {
            Typeface mono = FaltuFonts.mono(getContext());
            int start = isRtl() ? 1 : -1;
            text(canvas, name, mono, size, nameColor, TEXT_LEFT, TEXT_LEFT + 330, y, start);
            text(canvas, value, mono, size, mColor, TEXT_LEFT + 340, TEXT_RIGHT, y, -start);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            stripe(canvas, 80, 34, mMiddle);
            stripe(canvas, 455, 110, mDark);
            stripe(canvas, 655, 56, mMiddle);

            canvas.save();
            canvas.rotate(TILT, w() / 2, h() / 2);
            buildPaper();
            canvas.save();
            canvas.translate(18, 24);
            fill(mShadow);
            canvas.drawPath(mPaper, mPaint);
            canvas.restore();
            fill(FaltuPalette.CREAM);
            canvas.drawPath(mPaper, mPaint);

            Typeface mono = FaltuFonts.mono(getContext());
            text(canvas, "FALTU OS", FaltuFonts.display(getContext()), 84, mColor, TEXT_LEFT,
                    TEXT_RIGHT, 178, 0);
            text(canvas, "Naam Faltu, kaam nahi.", mono, 32, mColor, TEXT_LEFT, TEXT_RIGHT, 238,
                    0);
            dashes(canvas, 274);
            float y = 344;
            // There is room for seven lines. If there are more, they are closer together.
            float step = Math.min(67, 402 / Math.max(1, mLines.length / 2f - 1));
            for (int i = 0; i + 1 < mLines.length; i += 2) {
                line(canvas, mLines[i], mLines[i + 1], 36, mColorDim, y);
                y += step;
            }
            dashes(canvas, 780);
            line(canvas, "TOTAL", "CHALU HAI", 46, mColor, 854);
            bars(canvas, mPaint, mBuild, mColor, TEXT_LEFT, TEXT_RIGHT, 906, 1020);
            text(canvas, mBuild, mono, 27, mColorDim, TEXT_LEFT, TEXT_RIGHT, 1064, 0);
            text(canvas, getContext().getString(R.string.faltu_about_tap), mono, 27, mColorDim,
                    TEXT_LEFT, TEXT_RIGHT, 1104, 0);
            canvas.restore();
        }
    }

    /** The phone as a ticket to the next version of Android. */
    static final class Pass extends FaltuTile {
        static final int HEIGHT = 1230;
        static final int BARCODE_TOP = 890;
        private static final float FOLD = 700;
        private static final float LEFT = 56;

        private final int mStub;
        private final int mStubText;
        private String mBuild = "";
        private String[] mDetails = {};
        private String mModel = "";
        private String mVersion = "";
        private String mAndroid = "";
        private final Path mPath = new Path();

        Pass(Context context, FaltuPalette palette) {
            super(context, palette.pick(FaltuPalette.ORANGE, FaltuPalette.PURPLE),
                    palette.pick(FaltuPalette.ON_ORANGE, FaltuPalette.WHITE), 0);
            mStub = palette.pick(0xFFFFF8EC, FaltuPalette.LILAC);
            mStubText = palette.pick(FaltuPalette.INK, 0xFF1C0D49);
            setFocusable(false);
        }

        /** The details are names followed by their values, three on each half. */
        void setDetails(String build, String version, String android, String model,
                String... details) {
            mBuild = build;
            mVersion = version;
            mAndroid = android;
            mModel = model;
            mDetails = details;
            StringBuilder description = new StringBuilder("FALTU OS " + version + ", " + model
                    + ", Android " + android);
            for (int i = 0; i + 1 < details.length; i += 2) {
                description.append(", ").append(details[i]).append(' ').append(details[i + 1]);
            }
            setLabel(description, "");
            invalidate();
        }

        @Override
        protected void buildShape(Path path) {
            float r = 60;
            float hole = 40;
            path.moveTo(r, 0);
            path.lineTo(w() - r, 0);
            arc(path, w() - 2 * r, 0, w(), 2 * r, -90, 90);
            path.lineTo(w(), FOLD - hole);
            arc(path, w() - hole, FOLD - hole, w() + hole, FOLD + hole, -90, -180);
            path.lineTo(w(), h() - r);
            arc(path, w() - 2 * r, h() - 2 * r, w(), h(), 0, 90);
            path.lineTo(r, h());
            arc(path, 0, h() - 2 * r, 2 * r, h(), 90, 90);
            path.lineTo(0, FOLD + hole);
            arc(path, -hole, FOLD - hole, hole, FOLD + hole, 90, -180);
            path.lineTo(0, r);
            arc(path, 0, 0, 2 * r, 2 * r, 180, 90);
            path.close();
        }

        private void arc(Path path, float left, float top, float right, float bottom, float start,
                float sweep) {
            mRect.set(left, top, right, bottom);
            path.arcTo(mRect, start, sweep);
        }

        private void details(Canvas canvas, int first, int color, float y) {
            Typeface mono = FaltuFonts.mono(getContext());
            float width = (w() - 2 * LEFT) / 3;
            for (int i = 0; i < 3 && (first + i) * 2 + 1 < mDetails.length; i++) {
                float left = LEFT + i * width;
                // The first one is at the start, the last one at the end.
                int align = i - 1;
                float x = isRtl() ? w() - left - width : left;
                int index = (first + i) * 2;
                text(canvas, mDetails[index], mono, 27, (color & 0x00FFFFFF) | 0xB0000000, x,
                        x + width, y, align);
                text(canvas, mDetails[index + 1], mono, 40, color, x, x + width, y + 54, align);
            }
        }

        @Override
        protected void drawContent(Canvas canvas) {
            fill(mStub);
            canvas.drawRect(0, FOLD, w(), h(), mPaint);
            fill((mColor & 0x00FFFFFF) | 0x70000000);
            for (float x = 60; x < w() - 60; x += 24) {
                canvas.drawRect(x, FOLD - 6, Math.min(x + 14, w() - 60), FOLD - 1, mPaint);
            }
            Typeface display = FaltuFonts.display(getContext());
            Typeface mono = FaltuFonts.mono(getContext());
            float right = w() - LEFT;
            text(canvas, "FALTU OS", display, 82, mColor, LEFT, right, 128, -1);
            text(canvas, "Version " + mVersion + ", one way", mono, 32, mColor, LEFT, right, 186,
                    -1);
            // From the phone to the version of Android.
            text(canvas, getCode(mModel), display, 150, mColor, isRtl() ? 560 : LEFT,
                    isRtl() ? right : w() - 560, 392, -1);
            text(canvas, mAndroid.split(" ")[0], display, 150, mColor, isRtl() ? LEFT : 640,
                    isRtl() ? w() - 640 : right, 392, 1);
            FaltuShapes.wheel(canvas, mPaint, mPath, w() / 2 + (isRtl() ? -74 : 74), 330, 54, .2f,
                    mColor);
            text(canvas, mModel, FaltuFonts.regular(), 34, mColor, LEFT, w() / 2, 456, -1);
            text(canvas, "Android " + mAndroid, FaltuFonts.regular(), 34, mColor,
                    isRtl() ? LEFT : w() / 2, isRtl() ? w() / 2 : right, 456, 1);
            details(canvas, 0, mColor, 572);
            details(canvas, 3, mStubText, 782);
            bars(canvas, mPaint, mBuild, mStubText, LEFT, right, 900, 1090);
            text(canvas, mBuild + "  |  " + getContext().getString(R.string.faltu_about_tap), mono,
                    29, mStubText, LEFT, right, 1150, 0);
        }

        /** The part of the name with a number in it, such as G82. */
        private static String getCode(String model) {
            for (String word : model.split("[\\s()_-]+")) {
                if (word.matches("[A-Za-z]*\\d+[A-Za-z]*") && !word.matches("\\d[gG]")) {
                    return word.toUpperCase(Locale.ROOT);
                }
            }
            return model.split(" ")[0].toUpperCase(Locale.ROOT);
        }
    }

    /** Doesn't mean anything, but every build gets its own. */
    static void bars(Canvas canvas, Paint paint, String build, int color, float left, float right,
            float top, float bottom) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        long seed = build.hashCode() & 0xFFFFFFFFL;
        float x = left;
        while (true) {
            seed = (seed * 1103515245L + 12345) & 0x7FFFFFFFL;
            float width = 4 + (seed >> 16) % 3 * 3;
            if (x + width > right) break;
            canvas.drawRect(x, top, x + width, bottom, paint);
            x += width + 5 + (seed >> 20) % 3 * 3;
        }
    }

    /** The build number below the text that the phone says. */
    static final class Build extends FaltuTile {
        Build(Context context, FaltuPalette palette) {
            super(context, palette.card, palette.text, palette.textDim);
            mRadius = 44;
        }

        @Override
        protected void drawContent(Canvas canvas) {
            text(canvas, mTitle, FaltuFonts.mono(getContext()), 36, mColor, 44, w() - 44, 68, -1);
            text(canvas, mSummary, FaltuFonts.regular(), 33, mColorDim, 44, w() - 44, 118, -1);
        }
    }

    /** Makes the barcode below it work like the build number. */
    static final class Barcode extends FaltuTile {
        Barcode(Context context) {
            super(context, 0, FaltuPalette.INK, FaltuPalette.INK_DIM);
            mRadius = 20;
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }

        @Override
        protected void drawContent(Canvas canvas) {
            if (isPressed()) canvas.drawColor(0x18221E20);
        }
    }

    /** The name of the ROM on top of the classic list. */
    static final class Card extends FaltuTile {
        private final Path mPath = new Path();

        Card(Context context, FaltuPalette palette) {
            super(context, palette.pick(FaltuPalette.ORANGE, FaltuPalette.PURPLE),
                    palette.pick(FaltuPalette.ON_ORANGE, FaltuPalette.WHITE),
                    palette.pick(FaltuPalette.ON_ORANGE_DIM, FaltuPalette.ON_PURPLE_DIM));
            setFocusable(false);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            float x = isRtl() ? 170 : w() - 170;
            fill(FaltuPalette.CREAM);
            canvas.drawCircle(x, 145, 122, mPaint);
            FaltuShapes.wheel(canvas, mPaint, mPath, x, 132, 76, .2f, FaltuPalette.INK);
            float left = isRtl() ? 330 : 48;
            float right = isRtl() ? w() - 48 : w() - 330;
            text(canvas, mTitle, FaltuFonts.display(getContext()), 80, mColor, left, right, 132,
                    -1);
            text(canvas, mSummary, FaltuFonts.regular(), 38, mColorDim, left, right, h() - 56, -1);
        }
    }
}
