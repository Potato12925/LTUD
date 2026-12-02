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
    private static final long BURST_DURATION_MS = 2200L;
    private static final float GRAVITY_PX_PER_SEC_SQ = 720f;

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
        if (getWidth() > 0 && getHeight() > 0) {
            seedPieces(getWidth(), getHeight());
        } else {
            post(() -> {
                if (isAttachedToWindow()) {
                    seedPieces(getWidth(), getHeight());
                }
            });
        }
        progress = 0f;
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(BURST_DURATION_MS);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(anim -> {
            progress = (float) anim.getAnimatedValue();
            invalidate();
        });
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
        float elapsedSec = progress * (BURST_DURATION_MS / 1000f);
        int alpha = progress > 0.7f
                ? Math.max(0, Math.round(255f * (1f - (progress - 0.7f) / 0.3f)))
                : 255;

        for (ConfettiPiece piece : pieces) {
            float x = piece.startX + piece.vx * elapsedSec;
            float y = piece.startY + piece.vy * elapsedSec + 0.5f * GRAVITY_PX_PER_SEC_SQ * elapsedSec * elapsedSec;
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
                canvas.drawRoundRect(rect, 3f, 3f, paint);
            }
            canvas.restore();
        }
    }

    private void seedPieces(int width, int height) {
        pieces.clear();
        if (width <= 0 || height <= 0) {
            return;
        }
        Random random = new Random(42L);
        float density = getResources().getDisplayMetrics().density;
        float originX = width * 0.5f;
        float originY = height * 0.36f;

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            float angleRad = (float) (-Math.PI / 2.0 + (random.nextFloat() - 0.5f) * 2.2f);
            float speed = (220f + random.nextFloat() * 340f) * density;
            float vx = (float) Math.cos(angleRad) * speed;
            float vy = (float) Math.sin(angleRad) * speed;
            float halfW = (3.5f + random.nextFloat() * 3.5f) * density;
            float halfH = (5f + random.nextFloat() * 4.5f) * density;
            float startAngle = random.nextFloat() * 360f;
            float spin = (random.nextFloat() - 0.5f) * 420f;
            int color = palette[i % palette.length];
            boolean isCircle = (i % 4 == 0);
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
