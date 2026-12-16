package com.vtvgotv.kitkat.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

/**
 * 3x3 animated square grid loading indicator matching VTVgo TV.
 */
public class GridLoadingView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int step = 0;
    private boolean running = false;

    private static final int[] WAVE_ORDER = {0, 1, 3, 2, 4, 6, 5, 7, 8};

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            step = (step + 1) % 9;
            invalidate();
            handler.postDelayed(this, 110);
        }
    };

    public GridLoadingView(Context context) {
        super(context);
    }

    public GridLoadingView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public GridLoadingView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        running = true;
        handler.post(ticker);
    }

    @Override
    protected void onDetachedFromWindow() {
        running = false;
        handler.removeCallbacks(ticker);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = Math.min(getWidth(), getHeight());
        float gap = size * 0.10f;
        float cell = (size - gap * 2f) / 3f;
        float startX = (getWidth() - size) / 2f;
        float startY = (getHeight() - size) / 2f;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int idx = row * 3 + col;
                int dist = (WAVE_ORDER[idx] - step + 9) % 9;
                int alpha;
                if (dist == 0) alpha = 255;
                else if (dist == 1 || dist == 8) alpha = 190;
                else if (dist == 2 || dist == 7) alpha = 120;
                else alpha = 55;

                paint.setColor(Color.argb(alpha, 230, 234, 242));
                float left = startX + col * (cell + gap);
                float top = startY + row * (cell + gap);
                rect.set(left, top, left + cell, top + cell);
                canvas.drawRoundRect(rect, cell * 0.15f, cell * 0.15f, paint);
            }
        }
    }
}
