package com.example.studyflow;

import android.animation.TimeAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** Transparent edge-glow overlay inspired by RobniSij's EdgeGlowView. */
public final class EdgeGlowView extends View {

    private static final int GLOW_COLOR = 0xFF9B8AFF;
    private static final float FADE_IN_MS = 150f;
    private static final float TRAVEL_MS = 2_400f;
    private static final float FADE_OUT_MS = 400f;
    private static final float ARRIVAL_MS = FADE_IN_MS + TRAVEL_MS;
    private static final float ACTIVE_MS = ARRIVAL_MS + FADE_OUT_MS;
    private static final float[] BLOOM_STOPS = { 0f, 0.20f, 0.45f, 0.72f, 1f };

    private final float density;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Path edgePath = new Path();
    private final PathMeasure route = new PathMeasure();
    private final float[] position = new float[2];
    private final float[] tangent = new float[2];
    private final TimeAnimator clock = new TimeAnimator();
    private final Shader outerBloom;
    private final Shader innerBloom;

    private float routeLength;
    private float elapsed = ACTIVE_MS;
    private boolean replayOnAttach;

    public EdgeGlowView(Context context) {
        this(context, null);
    }

    public EdgeGlowView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

        outerBloom = createBloom(GLOW_COLOR);
        innerBloom = createBloom(mixGlowWithWhite());
        clock.setTimeListener((animator, totalTime, deltaTime) -> advance(deltaTime));
    }

    /** Plays a single edge-glow sweep from both bottom corners toward the top center. */
    public void play() {
        clock.cancel();
        if (!isAttachedToWindow()) {
            replayOnAttach = true;
            return;
        }
        boolean animatorsEnabled = Build.VERSION.SDK_INT < Build.VERSION_CODES.O
                || ValueAnimator.areAnimatorsEnabled();
        if (animatorsEnabled) {
            elapsed = 0f;
            clock.start();
            if (getWindowVisibility() != VISIBLE) {
                clock.pause();
            }
        } else {
            elapsed = FADE_IN_MS + TRAVEL_MS * 0.4f;
        }
        invalidate();
    }

    public void stop() {
        clock.cancel();
        replayOnAttach = false;
        elapsed = ACTIVE_MS;
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (replayOnAttach) {
            replayOnAttach = false;
            play();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (!clock.isStarted()) {
            return;
        }
        if (visibility == VISIBLE) {
            clock.resume();
        } else {
            clock.pause();
        }
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        edgePath.reset();
        float inset = Math.min(dp(2f), Math.min(width, height) * 0.05f);
        float right = width - inset;
        float bottom = height - inset;
        float radius = Math.min(dp(28f), Math.min(right - inset, bottom - inset) * 0.5f);

        // Open path around left, top, and right edges (bottom edge skipped).
        edgePath.moveTo(inset + radius, bottom);
        edgePath.quadTo(inset, bottom, inset, bottom - radius);
        edgePath.lineTo(inset, inset + radius);
        edgePath.quadTo(inset, inset, inset + radius, inset);
        edgePath.lineTo(right - radius, inset);
        edgePath.quadTo(right, inset, right, inset + radius);
        edgePath.lineTo(right, bottom - radius);
        edgePath.quadTo(right, bottom, right - radius, bottom);

        route.setPath(edgePath, false);
        routeLength = route.getLength();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (routeLength == 0f || elapsed >= ACTIVE_MS) {
            return;
        }
        float progress = clamp01((elapsed - FADE_IN_MS) / TRAVEL_MS);
        float strength = smooth(elapsed / FADE_IN_MS)
                * (1f - smooth((elapsed - ARRIVAL_MS) / FADE_OUT_MS));

        float distance = routeLength * progress * 0.5f;
        drawLight(canvas, distance, 1, strength * 0.8f);
        drawLight(canvas, routeLength - distance, -1, strength * 0.8f);
    }

    private void advance(long deltaTime) {
        elapsed += Math.min(64L, Math.max(0L, deltaTime));
        if (elapsed >= ACTIVE_MS) {
            elapsed = ACTIVE_MS;
            clock.cancel();
        }
        invalidate();
    }

    private void drawLight(Canvas canvas, float head, int sign, float strength) {
        for (int step = 6; step >= 1; step--) {
            float fraction = step / 7f;
            float weight = 1f - fraction;
            drawBloom(canvas, head - dp(140f * fraction) * sign, 36f, 48f,
                    0.35f * weight * weight * strength, outerBloom);
        }
        drawBloom(canvas, head, 64f, 76f, 0.60f * strength, outerBloom);
        drawBloom(canvas, head, 48f, 38f, 0.70f * strength, innerBloom);
    }

    private void drawBloom(Canvas canvas, float distance, float along, float across,
                           float opacity, Shader shader) {
        if (distance < 0f || distance > routeLength || opacity <= 0f
                || !route.getPosTan(distance, position, tangent)) {
            return;
        }
        paint.setShader(shader);
        paint.setAlpha(Math.round(opacity * 255f));

        int checkpoint = canvas.save();
        canvas.translate(position[0], position[1]);
        canvas.rotate((float) Math.toDegrees(Math.atan2(tangent[1], tangent[0])));
        canvas.scale(dp(along), dp(across));
        canvas.drawCircle(0f, 0f, 1f, paint);
        canvas.restoreToCount(checkpoint);
    }

    private static Shader createBloom(int centerColor) {
        int rgb = GLOW_COLOR & 0x00FFFFFF;
        int[] stops = { centerColor, 0xBA000000 | rgb, 0x51000000 | rgb, 0x13000000 | rgb, rgb };
        return new RadialGradient(0f, 0f, 1f, stops, BLOOM_STOPS, Shader.TileMode.CLAMP);
    }

    private static int mixGlowWithWhite() {
        float amount = 0.25f;
        return Color.rgb(
                Math.round(Color.red(GLOW_COLOR) + (255 - Color.red(GLOW_COLOR)) * amount),
                Math.round(Color.green(GLOW_COLOR) + (255 - Color.green(GLOW_COLOR)) * amount),
                Math.round(Color.blue(GLOW_COLOR) + (255 - Color.blue(GLOW_COLOR)) * amount));
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private static float smooth(float value) {
        float t = clamp01(value);
        return t * t * (3f - 2f * t);
    }

    private float dp(float value) {
        return value * density;
    }
}
