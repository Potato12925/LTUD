package com.example.ltud.feature.tutor;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

/**
 * Shared UI animation helpers for AI Tutor Chat and Micro-Session screens.
 */
final class TutorAnimations {

    private static final long ENTRANCE_DURATION_MS = 280L;
    private static final long ENTRANCE_STAGGER_MS = 55L;
    private static final long POP_UP_DURATION_MS = 110L;
    private static final long POP_DOWN_DURATION_MS = 140L;
    private static final long CHEVRON_DURATION_MS = 220L;
    private static final long TRANSITION_DURATION_MS = 240L;
    private static final float ENTRANCE_TRANSLATION_DP = 14f;
    private static final float POP_SCALE = 1.18f;
    private static final float OVERSHOOT_TENSION = 1.8f;

    private TutorAnimations() {
    }

    static void animateEntrance(@NonNull View view, int staggerIndex) {
        view.animate().cancel();
        float translationPx = ENTRANCE_TRANSLATION_DP * view.getResources().getDisplayMetrics().density;
        view.setAlpha(0f);
        view.setTranslationY(translationPx);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(Math.max(0, staggerIndex) * ENTRANCE_STAGGER_MS)
                .setDuration(ENTRANCE_DURATION_MS)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();
    }

    static void animatePileCardIn(@NonNull View view, int index) {
        view.animate().cancel();
        float translationPx = 10f * view.getResources().getDisplayMetrics().density;
        view.setAlpha(0f);
        view.setScaleX(0.92f);
        view.setScaleY(0.92f);
        view.setTranslationY(translationPx);
        view.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setStartDelay(Math.max(0, index) * ENTRANCE_STAGGER_MS)
                .setDuration(ENTRANCE_DURATION_MS)
                .setInterpolator(new OvershootInterpolator(1.1f))
                .start();
    }

    static void animatePop(@NonNull View view) {
        view.animate().cancel();
        view.animate()
                .scaleX(POP_SCALE)
                .scaleY(POP_SCALE)
                .setDuration(POP_UP_DURATION_MS)
                .setInterpolator(new FastOutSlowInInterpolator())
                .withEndAction(() -> view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(POP_DOWN_DURATION_MS)
                        .setInterpolator(new OvershootInterpolator(OVERSHOOT_TENSION))
                        .start())
                .start();
    }

    static void animateLike(@NonNull ImageView button, boolean liked, @ColorInt int activeColor, @ColorInt int inactiveColor) {
        button.animate().cancel();
        cancelLikeColorAnimator(button);
        int startColor = liked ? inactiveColor : activeColor;
        int endColor = liked ? activeColor : inactiveColor;
        ValueAnimator colorAnimator = ValueAnimator.ofObject(new ArgbEvaluator(), startColor, endColor);
        colorAnimator.setDuration(CHEVRON_DURATION_MS);
        colorAnimator.addUpdateListener(animator -> {
            if (button.isAttachedToWindow()) {
                button.setColorFilter((int) animator.getAnimatedValue());
            }
        });
        button.setTag(colorAnimator);
        colorAnimator.start();

        if (liked) {
            button.animate()
                    .scaleX(1.35f)
                    .scaleY(1.35f)
                    .rotation(-15f)
                    .setDuration(POP_UP_DURATION_MS)
                    .setInterpolator(new FastOutSlowInInterpolator())
                    .withEndAction(() -> button.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .rotation(0f)
                            .setDuration(180L)
                            .setInterpolator(new OvershootInterpolator(2.2f))
                            .start())
                    .start();
        } else {
            button.animate()
                    .scaleX(0.85f)
                    .scaleY(0.85f)
                    .rotation(0f)
                    .setDuration(90L)
                    .setInterpolator(new FastOutSlowInInterpolator())
                    .withEndAction(() -> button.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(POP_DOWN_DURATION_MS)
                            .setInterpolator(new FastOutSlowInInterpolator())
                            .start())
                    .start();
        }
    }

    static void cancelLikeColorAnimator(@NonNull ImageView button) {
        Object tag = button.getTag();
        if (tag instanceof ValueAnimator) {
            ((ValueAnimator) tag).cancel();
            button.setTag(null);
        }
    }

    static void animateChevron(@NonNull View chevron, boolean expanded) {
        float targetRotation = expanded ? 180f : 0f;
        if (Float.compare(chevron.getRotation(), targetRotation) == 0) {
            return;
        }
        chevron.animate()
                .rotation(targetRotation)
                .setDuration(CHEVRON_DURATION_MS)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();
    }

    static void beginSmoothTransition(@NonNull ViewGroup container) {
        AutoTransition transition = new AutoTransition();
        transition.setDuration(TRANSITION_DURATION_MS);
        transition.setInterpolator(new FastOutSlowInInterpolator());
        TransitionManager.beginDelayedTransition(container, transition);
    }

    static void showCelebration(
            @NonNull View overlay,
            @NonNull View card,
            @NonNull View icon,
            @NonNull View xpBadge) {
        overlay.animate().cancel();
        card.animate().cancel();
        overlay.setAlpha(0f);
        overlay.setVisibility(View.VISIBLE);
        overlay.animate()
                .alpha(1f)
                .setDuration(200L)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();

        card.setAlpha(0f);
        card.setScaleX(0.82f);
        card.setScaleY(0.82f);
        card.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(320L)
                .setInterpolator(new OvershootInterpolator(1.3f))
                .withEndAction(() -> {
                    animatePop(icon);
                    animatePop(xpBadge);
                })
                .start();
    }

    static void hideCelebration(@NonNull View overlay, @NonNull Runnable onHidden) {
        overlay.animate().cancel();
        overlay.animate()
                .alpha(0f)
                .setDuration(180L)
                .setInterpolator(new FastOutSlowInInterpolator())
                .withEndAction(() -> {
                    overlay.setVisibility(View.GONE);
                    onHidden.run();
                })
                .start();
    }
}
