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
import android.view.View;
import android.view.ViewGroup;

/**
 * Places its children on a canvas that is always {@link #WIDTH} units wide, so that a page keeps
 * its proportions on every phone.
 */
class FaltuGrid extends ViewGroup {
    static final int WIDTH = 1080;
    private static final int MAX_WIDTH_DP = 600;
    private static final int BOTTOM = 60;

    static final class Spot extends LayoutParams {
        final int x;
        final int y;
        final int w;
        int h;

        Spot(int x, int y, int w, int h) {
            super(0, 0);
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }
    }

    private float mUnit = 1f;
    private int mLeft;
    private View mFloor;
    private int mFloorTop;

    FaltuGrid(Context context) {
        super(context);
        setClipChildren(false);
    }

    void add(View view, int x, int y, int w, int h) {
        addView(view, new Spot(x, y, w, h));
    }

    /** Adds a view that the ones before it are drawn on top of. */
    void addBehind(View view, int x, int y, int w, int h) {
        addView(view, 0, new Spot(x, y, w, h));
    }

    /** How many pixels a unit has. */
    float getUnit() {
        return mUnit;
    }

    /** Adds a view that is as wide as the page, and reaches from {@code top} to its end. */
    void setFloor(View view, int top) {
        if (mFloor == null) addView(view, new Spot(0, top, WIDTH, 0));
        mFloor = view;
        mFloorTop = top;
        requestLayout();
    }

    void resize(View view, int height) {
        ((Spot) view.getLayoutParams()).h = height;
        requestLayout();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        float density = getResources().getDisplayMetrics().density;
        int used = Math.min(width, Math.round(MAX_WIDTH_DP * density));
        mUnit = used / (float) WIDTH;
        mLeft = (width - used) / 2;
        int bottom = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            Spot spot = (Spot) child.getLayoutParams();
            if (child instanceof FaltuTile) ((FaltuTile) child).setUnit(mUnit);
            if (child == mFloor) continue;
            child.measure(MeasureSpec.makeMeasureSpec(px(spot.w), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(px(spot.h), MeasureSpec.EXACTLY));
            bottom = Math.max(bottom, spot.y + spot.h);
        }
        int height = px(bottom + BOTTOM);
        if (mFloor != null) {
            mFloor.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.max(0, height - px(mFloorTop)),
                            MeasureSpec.EXACTLY));
        }
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        boolean rtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            Spot spot = (Spot) child.getLayoutParams();
            if (child == mFloor) {
                child.layout(0, px(mFloorTop), child.getMeasuredWidth(),
                        px(mFloorTop) + child.getMeasuredHeight());
                continue;
            }
            int x = mLeft + px(rtl ? WIDTH - spot.x - spot.w : spot.x);
            int y = px(spot.y);
            child.layout(x, y, x + child.getMeasuredWidth(), y + child.getMeasuredHeight());
        }
    }

    private int px(int units) {
        return Math.round(units * mUnit);
    }
}
