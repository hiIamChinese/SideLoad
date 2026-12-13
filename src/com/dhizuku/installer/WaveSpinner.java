package com.dhizuku.installer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.view.View;


final class WaveSpinner extends View {


    private static final int LOBES = 11;

    private static final int STEPS = 288;

    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Path wave = new Path();
    private final Matrix mat = new Matrix();
    private final RectF iconBox = new RectF();

    private float angle = 0f;
    private float ease = 0f;
    private boolean running = false;
    private int color = 0xFF1B4FD8;
    private float stroke;
    private float amp;
    private Bitmap icon;
    private SweepGradient grad;
    private int gradW, gradH;

    WaveSpinner(Context c) {
        super(c);
        float d = c.getResources().getDisplayMetrics().density;
        stroke = Math.max(2f, d * 2.6f);
        amp = Math.max(1.5f, d * 2.4f);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(stroke);
        ring.setStrokeCap(Paint.Cap.ROUND);
        ring.setStrokeJoin(Paint.Join.ROUND);
    }

    void setColor(int c) {
        color = c;
        grad = null;
        invalidate();
    }


    void setIcon(Bitmap b) {
        icon = b;
        invalidate();
    }

    private final Runnable tick = new Runnable() {
        public void run() {
            if (!running) return;
            ease += 0.075f;
            if (ease > 6.2831855f) ease -= 6.2831855f;

            angle += 2.6f + 1.1f * (float) Math.sin(ease);
            if (angle >= 360f) angle -= 360f;
            if (angle < 0f) angle += 360f;
            invalidate();
            postDelayed(this, 16);
        }
    };

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        running = true;
        post(tick);
    }

    @Override
    protected void onDetachedFromWindow() {
        running = false;
        removeCallbacks(tick);
        super.onDetachedFromWindow();
    }

    private void buildGrad(float cx, float cy) {
        int w = getWidth(), h = getHeight();
        if (grad != null && gradW == w && gradH == h) return;
        int solid = color;
        int clear = color & 0x00FFFFFF;


        grad = new SweepGradient(cx, cy,
                new int[]{ clear, solid, solid, clear },
                new float[]{ 0f, 0.10f, 0.78f, 1f });
        gradW = w;
        gradH = h;
    }

    @Override
    protected void onDraw(Canvas cv) {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float cx = w / 2f, cy = h / 2f;

        float r = Math.min(w, h) / 2f - stroke / 2f - amp;
        if (r <= 0) return;


        if (icon != null && !icon.isRecycled()) {
            float s = Math.min(w, h) * 0.58f;
            iconBox.set(cx - s / 2f, cy - s / 2f, cx + s / 2f, cy + s / 2f);
            cv.drawBitmap(icon, null, iconBox, iconPaint);
        }


        wave.reset();
        for (int i = 0; i <= STEPS; i++) {
            double th = i * 2.0 * Math.PI / STEPS;
            float rr = r + amp * (float) Math.sin(LOBES * th);
            float x = cx + rr * (float) Math.cos(th);
            float y = cy + rr * (float) Math.sin(th);
            if (i == 0) wave.moveTo(x, y);
            else wave.lineTo(x, y);
        }
        wave.close();


        buildGrad(cx, cy);
        mat.setRotate(angle, cx, cy);
        grad.setLocalMatrix(mat);
        ring.setShader(grad);
        cv.drawPath(wave, ring);
        ring.setShader(null);
    }
}
