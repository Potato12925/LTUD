package com.example.ltud.feature.tutor;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.ltud.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lightweight deterministic confetti burst overlay for Micro-Session completion.
 */
public class ConfettiCelebrationView extends View {

    private static final int PARTICLE_COUNT = 44;
    private static final int CIRCLE_PARTICLE_INTERVAL = 4;
    private static final int MAX_ALPHA = 255;
    private static final long DETERMINISTIC_SEED = 42L;
    private static final long BURST_DURATION_MS = 2200L;
    private static final float MS_PER_SECOND = 1000f;
    private static final float GRAVITY_PX_PER_SEC_SQ = 720f;
    private static final float FADE_START_PROGRESS = 0.7f;
    private static final float FADE_SPAN_PROGRESS = 0.3f;
    private static final float RECT_CORNER_RADIUS_PX = 3f;
    private static final float ORIGIN_X_RATIO = 0.5f;
    private static final float ORIGIN_Y_RATIO = 0.36f;
    private static final float BURST_ARC_RAD = 2.2f;
    private static final float MIN_SPEED_DP = 220f;
    private static final float SPEED_RANGE_DP = 340f;
    private static final float MIN_HALF_WIDTH_DP = 3.5f;
    private static final float HALF_WIDTH_RANGE_DP = 3.5f;
    private static final float MIN_HALF_HEIGHT_DP = 5f;
    private static final float HALF_HEIGHT_RANGE_DP = 4.5f;
    private static final float FULL_CIRCLE_DEGREES = 360f;
    private static final float SPIN_RANGE_DEG_PER_SEC = 420f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final List<ConfettiPiece> pieces = new ArrayList<>(PARTICLE_COUNT);
    private final int[] palette;

    @Nullable
    private ValueAnimator animator;
    private float progress = 0f;

    public ConfettiCelebrationView(@NonNull Context context) {
        this(context, null);
    }

    public ConfettiCelebrationView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        palette = new int[]{
                ContextCompat.getColor(context, R.color.welcome_primary),
                ContextCompat.getColor(context, R.color.welcome_mint),
                ContextCompat.getColor(context, R.color.welcome_cyan),
                ContextCompat.getColor(context, R.color.welcome_amber),
                ContextCompat.getColor(context, R.color.welcome_rose)
        };
    }

    public void startBurst() {
        cancelBurst();
        progress = 0f;
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(BURST_DURATION_MS);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(anim -> {
            progress = (float) anim.getAnimatedValue();
            invalidate();
        });
        if (getWidth() > 0 && getHeight() > 0) {
            seedPieces(getWidth(), getHeight());
        } else {
            post(() -> {
                if (animator != null && isAttachedToWindow()) {
                    seedPieces(getWidth(), getHeight());
                }
            });
        }
        animator.start();
    }

    public void cancelBurst() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelBurst();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (pieces.isEmpty() || progress >= 1f) {
            return;
        }
        float elapsedSec = progress * (BURST_DURATION_MS / MS_PER_SECOND);
        int alpha = computeFadeAlpha(progress);
        for (ConfettiPiece piece : pieces) {
            drawPiece(canvas, piece, elapsedSec, alpha);
        }
    }

    private int computeFadeAlpha(float currentProgress) {
        if (currentProgress <= FADE_START_PROGRESS) {
            return MAX_ALPHA;
        }
        float remaining = 1f - (currentProgress - FADE_START_PROGRESS) / FADE_SPAN_PROGRESS;
        return Math.max(0, Math.round(MAX_ALPHA * remaining));
    }

    private void drawPiece(@NonNull Canvas canvas, @NonNull ConfettiPiece piece, float elapsedSec, int alpha) {
        float x = piece.startX + piece.vx * elapsedSec;
        float y = piece.startY + piece.vy * elapsedSec
                + 0.5f * GRAVITY_PX_PER_SEC_SQ * elapsedSec * elapsedSec;
        float angle = piece.startAngle + piece.spinDegPerSec * elapsedSec;

        paint.setColor(piece.color);
        paint.setAlpha(alpha);

        canvas.save();
        canvas.translate(x, y);
        canvas.rotate(angle);
        if (piece.isCircle) {
            canvas.drawCircle(0f, 0f, piece.halfWidth, paint);
        } else {
            rect.set(-piece.halfWidth, -piece.halfHeight, piece.halfWidth, piece.halfHeight);
            canvas.drawRoundRect(rect, RECT_CORNER_RADIUS_PX, RECT_CORNER_RADIUS_PX, paint);
        }
        canvas.restore();
    }

    private void seedPieces(int width, int height) {
        pieces.clear();
        if (width <= 0 || height <= 0) {
            return;
        }
        Random random = new Random(DETERMINISTIC_SEED);
        float density = getResources().getDisplayMetrics().density;
        float originX = width * ORIGIN_X_RATIO;
        float originY = height * ORIGIN_Y_RATIO;

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            float angleRad = (float) (-Math.PI / 2.0 + (random.nextFloat() - 0.5f) * BURST_ARC_RAD);
            float speed = (MIN_SPEED_DP + random.nextFloat() * SPEED_RANGE_DP) * density;
            float vx = (float) Math.cos(angleRad) * speed;
            float vy = (float) Math.sin(angleRad) * speed;
            float halfW = (MIN_HALF_WIDTH_DP + random.nextFloat() * HALF_WIDTH_RANGE_DP) * density;
            float halfH = (MIN_HALF_HEIGHT_DP + random.nextFloat() * HALF_HEIGHT_RANGE_DP) * density;
            float startAngle = random.nextFloat() * FULL_CIRCLE_DEGREES;
            float spin = (random.nextFloat() - 0.5f) * SPIN_RANGE_DEG_PER_SEC;
            int color = palette[i % palette.length];
            boolean isCircle = (i % CIRCLE_PARTICLE_INTERVAL == 0);
            pieces.add(new ConfettiPiece(originX, originY, vx, vy, halfW, halfH, startAngle, spin, color, isCircle));
        }
    }

    private static final class ConfettiPiece {
        final float startX;
        final float startY;
        final float vx;
        final float vy;
        final float halfWidth;
        final float halfHeight;
        final float startAngle;
        final float spinDegPerSec;
        final int color;
        final boolean isCircle;

        ConfettiPiece(
                float startX,
                float startY,
                float vx,
                float vy,
                float halfWidth,
                float halfHeight,
                float startAngle,
                float spinDegPerSec,
                int color,
                boolean isCircle) {
            this.startX = startX;
            this.startY = startY;
            this.vx = vx;
            this.vy = vy;
            this.halfWidth = halfWidth;
            this.halfHeight = halfHeight;
            this.startAngle = startAngle;
            this.spinDegPerSec = spinDegPerSec;
            this.color = color;
            this.isCircle = isCircle;
        }
    }
}
