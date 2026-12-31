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
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Text with colored words in it, that can be tapped. */
final class Sentence {
    static final int PLAIN = 0;
    static final int DARK = 1;
    static final int ACCENT = 2;

    private static final int LEFT = 60;
    private static final int RIGHT = 1040;
    private static final int LINE = 138;
    private static final int CHIP_HEIGHT = 108;
    private static final float SIZE = 78;
    private static final float SPACE = 20;
    private static final float ICON = 60;
    private static final float ICON_SPACE = 16;
    private static final float PADDING = 28;

    private final Context mContext;
    private final FaltuPalette mPalette;
    private final TextPaint mPaint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
    private final List<Object> mParts = new ArrayList<>();
    private final StringBuilder mText = new StringBuilder();

    private static final class Word {
        final String text;
        float x;
        float y;

        Word(String text) {
            this.text = text;
        }
    }

    private static final Object NEW_LINE = new Object();

    Sentence(Context context, FaltuPalette palette) {
        mContext = context;
        mPalette = palette;
        mPaint.setTypeface(FaltuFonts.bold());
        mPaint.setTextSize(SIZE);
    }

    Sentence say(CharSequence text) {
        for (String word : text.toString().trim().split("\\s+")) {
            if (!word.isEmpty()) mParts.add(new Word(word));
        }
        mText.append(text).append(' ');
        return this;
    }

    Sentence chip(CharSequence text, Drawable icon, int style, View.OnClickListener listener) {
        Chip chip = new Chip(mContext, mPalette, icon, style);
        chip.setLabel(text, null);
        if (listener != null) {
            chip.setOnClickListener(listener);
        } else {
            chip.setFocusable(false);
        }
        mParts.add(chip);
        mText.append(text).append(' ');
        return this;
    }

    Sentence newLine() {
        mParts.add(NEW_LINE);
        return this;
    }

    @Override
    public String toString() {
        return mText.toString().trim();
    }

    /** Adds the text to the page, and returns where it ends. */
    int addTo(FaltuGrid grid, int top, List<View> added) {
        List<Word> words = new ArrayList<>();
        Words background = new Words(mContext, mPalette, words);
        background.setLabel(toString(), null);
        grid.add(background, 0, top, FaltuGrid.WIDTH, LINE);
        added.add(background);
        float x = LEFT;
        int y = 0;
        for (Object part : mParts) {
            if (part == NEW_LINE) {
                if (x > LEFT) {
                    x = LEFT;
                    y += LINE;
                }
                continue;
            }
            Chip chip = part instanceof Chip ? (Chip) part : null;
            float width = chip != null ? chip.measure(mPaint)
                    : mPaint.measureText(((Word) part).text);
            width = Math.min(width, RIGHT - LEFT);
            if (x > LEFT && x + width > RIGHT) {
                x = LEFT;
                y += LINE;
            }
            if (chip != null) {
                grid.add(chip, Math.round(x), top + y + (LINE - CHIP_HEIGHT) / 2,
                        (int) Math.ceil(width), CHIP_HEIGHT);
                added.add(chip);
            } else {
                ((Word) part).x = x;
                ((Word) part).y = y + LINE / 2f + SIZE * .36f;
                words.add((Word) part);
            }
            x += width + SPACE;
        }
        grid.resize(background, y + LINE);
        return top + y + LINE;
    }

    /** All words that aren't on a chip. */
    private static final class Words extends FaltuTile {
        private final List<Word> mWords;

        Words(Context context, FaltuPalette palette, List<Word> words) {
            super(context, 0, palette.pick(FaltuPalette.ON_ORANGE, FaltuPalette.WHITE), 0);
            mWords = words;
            mRadius = 0;
            setFocusable(false);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            for (Word word : mWords) {
                text(canvas, word.text, FaltuFonts.bold(), SIZE, mColor,
                        isRtl() ? 0 : word.x, isRtl() ? w() - word.x : w(), word.y, -1);
            }
        }
    }

    private static final class Chip extends FaltuTile {
        private final Drawable mIcon;

        Chip(Context context, FaltuPalette palette, Drawable icon, int style) {
            super(context,
                    style == PLAIN ? palette.pick(0xFFFFF8EC, FaltuPalette.CREAM)
                            : style == DARK ? palette.pick(FaltuPalette.ON_ORANGE, palette.page)
                            : palette.pick(FaltuPalette.PURPLE, FaltuPalette.ORANGE),
                    style == PLAIN ? FaltuPalette.INK
                            : style == DARK ? palette.pick(0xFFFF9A6B, FaltuPalette.LILAC)
                            : palette.pick(FaltuPalette.WHITE, FaltuPalette.ON_ORANGE), 0);
            mIcon = icon;
            mRadius = style == PLAIN ? 28 : CHIP_HEIGHT / 2f;
        }

        float measure(TextPaint paint) {
            return paint.measureText(mTitle.toString()) + 2 * PADDING + 4
                    + (mIcon == null ? 0 : ICON + ICON_SPACE);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            float used = PADDING;
            if (mIcon != null) {
                icon(canvas, mIcon, mColor, isRtl() ? w() - PADDING - ICON : PADDING,
                        (h() - ICON) / 2, ICON);
                used += ICON + ICON_SPACE;
            }
            text(canvas, mTitle, FaltuFonts.bold(), SIZE, mColor, isRtl() ? PADDING : used,
                    w() - (isRtl() ? used : PADDING), h() / 2 + SIZE * .36f, -1);
        }
    }

    /** The part of the page below the text. */
    static final class Floor extends FaltuTile {
        Floor(Context context, FaltuPalette palette) {
            super(context, palette.page, palette.text, palette.textDim);
            setFocusable(false);
        }

        @Override
        protected void buildShape(Path path) {
            mRect.set(0, 0, w(), h());
            path.addRoundRect(mRect, new float[] {80, 80, 80, 80, 0, 0, 0, 0}, Path.Direction.CW);
        }

        @Override
        protected void drawContent(Canvas canvas) {}
    }

    /** An icon with its name below it. */
    static final class Shortcut extends FaltuTile {
        private final Drawable mIcon;
        private final boolean mPlain;
        private final int mCircle;
        private final int mTint;
        private final boolean mRound;

        Shortcut(Context context, FaltuPalette palette, Drawable icon, boolean plain, int index) {
            super(context, 0, palette.text, palette.textDim);
            mIcon = icon;
            mPlain = plain;
            mCircle = palette.card;
            int[] tints = palette.isNight()
                    ? new int[] {FaltuPalette.ORANGE, FaltuPalette.LILAC, FaltuPalette.CREAM}
                    : new int[] {FaltuPalette.ORANGE_DEEP, FaltuPalette.PURPLE,
                            FaltuPalette.ON_ORANGE};
            mTint = tints[index % tints.length];
            mRound = (index + index / 4) % 2 == 0;
            mRadius = 40;
        }

        @Override
        protected void drawContent(Canvas canvas) {
            float left = (w() - 160) / 2;
            fill(mCircle);
            mRect.set(left, 0, left + 160, 160);
            canvas.drawRoundRect(mRect, mRound ? 80 : 60, mRound ? 80 : 60, mPaint);
            float size = mPlain ? 76 : 100;
            icon(canvas, mIcon, mPlain ? mTint : 0, (w() - size) / 2, 80 - size / 2, size);
            text(canvas, mTitle, FaltuFonts.bold(), 31, mColor, 4, w() - 4, 206, 0);
        }
    }
}
