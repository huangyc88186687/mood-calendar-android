package com.huangyc.moodcalendar;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.view.animation.LinearInterpolator;

/**
 * 流动背景：柔和渐变底 + 数个缓慢漂移的柔光斑。
 *
 * 玻璃之所以像玻璃，前提是背后有东西可透。纯色背景上的半透明白块只会显得脏，
 * 所以这里先铺一层带色的流体质感，卡片浮在它上面才有通透感。
 *
 * 性能：柔光斑每帧需重建 RadialGradient，用相位阈值节流，实际绘制约 25~30fps。
 */
public class GlassBackdrop extends Drawable implements Animatable {

    /** 底色：淡紫 → 淡蓝 → 近白，对角过渡。底色必须比玻璃更有色，玻璃才透得出来 */
    private static final int[] BASE_COLORS = {
            0xFFF0E8FF, 0xFFE2EEFD, 0xFFF8F5FF
    };

    /** 柔光斑：紫、青、粉、薄荷，透明度足够让色块显现又不至于花 */
    private static final int[] BLOB_COLORS = {
            0x74B9A6FF, 0x70A8D8F5, 0x5CFFC9DE, 0x509FE6C9
    };

    /**
     * 每个光斑：中心 x（相对宽）、中心 y（相对高）、半径（相对宽）、
     * 漂移速度倍率、初相位、x 振幅、y 振幅
     */
    private static final float[][] BLOBS = {
            {0.16f, 0.08f, 0.66f, 1.00f, 0.0f, 0.055f, 0.040f},
            {0.94f, 0.30f, 0.72f, 0.78f, 1.70f, 0.045f, 0.055f},
            {0.44f, 0.94f, 0.80f, 1.24f, 3.10f, 0.060f, 0.035f},
            {0.72f, 0.62f, 0.46f, 0.62f, 4.40f, 0.040f, 0.050f}
    };

    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint blobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;

    private ValueAnimator animator;
    private float phase;
    private float lastDrawnPhase = -99f;
    private boolean running;

    public GlassBackdrop(android.content.Context c) {
        density = c.getResources().getDisplayMetrics().density;
        blobPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;

        // 底色对角渐变
        basePaint.setShader(new LinearGradient(
                b.left, b.top, b.right * 0.6f + b.left * 0.4f, b.bottom,
                BASE_COLORS, null, Shader.TileMode.CLAMP));
        canvas.drawRect(b, basePaint);

        int w = b.width();
        int h = b.height();
        // 每个光斑由三层偏移椭圆叠加：边界不再是规整圆形，接近液体的有机轮廓
        final float[][] LOBES = {
                {1.00f, 0.00f, 0.00f, 1.00f},
                {0.82f, 0.22f, -0.16f, 0.72f},
                {1.16f, -0.18f, 0.20f, 0.48f}
        };
        for (int i = 0; i < BLOBS.length; i++) {
            float[] s = BLOBS[i];
            float cx = b.left + w * (s[0] + s[5] * (float) Math.sin(phase * s[3] + s[4]));
            float cy = b.top + h * (s[1] + s[6] * (float) Math.cos(phase * s[3] * 0.8f + s[4]));
            float radius = w * s[2] * (1f + 0.05f * (float) Math.sin(phase * s[3] * 0.6f + s[4]));
            int color = BLOB_COLORS[i % BLOB_COLORS.length];

            for (int k = 0; k < LOBES.length; k++) {
                float rr = radius * LOBES[k][0];
                float lx = cx + radius * LOBES[k][1];
                float ly = cy + radius * LOBES[k][2];
                int a = (int) (Color.alpha(color) * LOBES[k][3]);
                int mid = withAlpha(color, (int) (a * 0.42f));
                blobPaint.setShader(new RadialGradient(
                        lx, ly, rr, new int[]{withAlpha(color, a), mid, withAlpha(color, 0)},
                        new float[]{0f, 0.48f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawOval(lx - rr, ly - rr * 0.82f, lx + rr, ly + rr * 0.82f, blobPaint);
            }
        }
        lastDrawnPhase = phase;
    }

    @Override
    public void setAlpha(int alpha) {
        basePaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(android.graphics.ColorFilter colorFilter) {
        basePaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return android.graphics.PixelFormat.OPAQUE;
    }

    private static int withAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    // ---- Animatable ----

    @Override
    public void start() {
        if (running) return;
        animator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2));
        animator.setDuration(18000L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                phase = (float) a.getAnimatedValue();
                // 相位变化超过阈值才重绘，避免每帧重建 shader
                if (Math.abs(phase - lastDrawnPhase) > 0.045f) {
                    invalidateSelf();
                }
            }
        });
        animator.start();
        running = true;
    }

    @Override
    public void stop() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    /** 供 Activity 在退到后台时统一释放 */
    public boolean isStarted() {
        return running;
    }
}
