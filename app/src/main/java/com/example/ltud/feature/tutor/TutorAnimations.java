package com.example.ltud.feature.tutor;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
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
    private static final long LIKE_SETTLE_DURATION_MS = 180L;
    private static final long UNLIKE_PRESS_DURATION_MS = 90L;
    private static final long CELEBRATION_FADE_IN_MS = 200L;
    private static final long CELEBRATION_FADE_OUT_MS = 180L;
    private static final long CELEBRATION_CARD_DURATION_MS = 320L;

    private static final float ENTRANCE_TRANSLATION_DP = 14f;
    private static final float PILE_TRANSLATION_DP = 10f;
    private static final float PILE_INITIAL_SCALE = 0.92f;
    private static final float PILE_OVERSHOOT_TENSION = 1.1f;
    private static final float POP_SCALE = 1.18f;
    private static final float OVERSHOOT_TENSION = 1.8f;
    private static final float LIKE_PEAK_SCALE = 1.35f;
    private static final float LIKE_TILT_DEGREES = -15f;
    private static final float LIKE_OVERSHOOT_TENSION = 2.2f;
    private static final float UNLIKE_MIN_SCALE = 0.85f;
    private static final float CELEBRATION_INITIAL_SCALE = 0.82f;
    private static final float CELEBRATION_OVERSHOOT_TENSION = 1.3f;
    private static final float CHEVRON_EXPANDED_DEGREES = 180f;

    private TutorAnimations() {
    }

    static int dpToPx(@NonNull Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    private static float dpToPx(@NonNull View view, float dp) {
        return dp * view.getResources().getDisplayMetrics().density;
    }

    static void animateEntrance(@NonNull View view, int staggerIndex) {
        view.animate().cancel();
        view.setAlpha(0f);
        view.setTranslationY(dpToPx(view, ENTRANCE_TRANSLATION_DP));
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
        view.setAlpha(0f);
        view.setScaleX(PILE_INITIAL_SCALE);
        view.setScaleY(PILE_INITIAL_SCALE);
        view.setTranslationY(dpToPx(view, PILE_TRANSLATION_DP));
        view.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setStartDelay(Math.max(0, index) * ENTRANCE_STAGGER_MS)
                .setDuration(ENTRANCE_DURATION_MS)
                .setInterpolator(new OvershootInterpolator(PILE_OVERSHOOT_TENSION))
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

    static void animateLike(
            @NonNull ImageView button,
            boolean liked,
            @ColorInt int activeColor,
            @ColorInt int inactiveColor) {
        button.animate().cancel();
        animateLikeColor(button, liked ? inactiveColor : activeColor, liked ? activeColor : inactiveColor);
        animateLikeBounce(button, liked);
    }

    private static void animateLikeColor(
            @NonNull ImageView button,
            @ColorInt int startColor,
            @ColorInt int endColor) {
        cancelLikeColorAnimator(button);
        ValueAnimator colorAnimator = ValueAnimator.ofObject(new ArgbEvaluator(), startColor, endColor);
        colorAnimator.setDuration(CHEVRON_DURATION_MS);
        colorAnimator.addUpdateListener(animator -> {
            if (button.isAttachedToWindow()) {
                button.setColorFilter((int) animator.getAnimatedValue());
            }
        });
        button.setTag(colorAnimator);
        colorAnimator.start();
    }

    private static void animateLikeBounce(@NonNull ImageView button, boolean liked) {
        if (liked) {
            button.animate()
                    .scaleX(LIKE_PEAK_SCALE)
                    .scaleY(LIKE_PEAK_SCALE)
                    .rotation(LIKE_TILT_DEGREES)
                    .setDuration(POP_UP_DURATION_MS)
                    .setInterpolator(new FastOutSlowInInterpolator())
                    .withEndAction(() -> button.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .rotation(0f)
                            .setDuration(LIKE_SETTLE_DURATION_MS)
                            .setInterpolator(new OvershootInterpolator(LIKE_OVERSHOOT_TENSION))
                            .start())
                    .start();
            return;
        }
        button.animate()
                .scaleX(UNLIKE_MIN_SCALE)
                .scaleY(UNLIKE_MIN_SCALE)
                .rotation(0f)
                .setDuration(UNLIKE_PRESS_DURATION_MS)
                .setInterpolator(new FastOutSlowInInterpolator())
                .withEndAction(() -> button.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(POP_DOWN_DURATION_MS)
                        .setInterpolator(new FastOutSlowInInterpolator())
                        .start())
                .start();
    }

    static void cancelLikeColorAnimator(@NonNull ImageView button) {
        Object tag = button.getTag();
        if (tag instanceof ValueAnimator) {
            ((ValueAnimator) tag).cancel();
            button.setTag(null);
        }
    }

    static void animateChevron(@NonNull View chevron, boolean expanded) {
        float targetRotation = expanded ? CHEVRON_EXPANDED_DEGREES : 0f;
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
                .setDuration(CELEBRATION_FADE_IN_MS)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();

        card.setAlpha(0f);
        card.setScaleX(CELEBRATION_INITIAL_SCALE);
        card.setScaleY(CELEBRATION_INITIAL_SCALE);
        card.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(CELEBRATION_CARD_DURATION_MS)
                .setInterpolator(new OvershootInterpolator(CELEBRATION_OVERSHOOT_TENSION))
                .withEndAction(() -> {
                    animatePop(icon);
                    animatePop(xpBadge);
                })
                .start();
    }

    static void hideCelebration(@NonNull View overlay) {
        overlay.animate().cancel();
        overlay.animate()
                .alpha(0f)
                .setDuration(CELEBRATION_FADE_OUT_MS)
                .setInterpolator(new FastOutSlowInInterpolator())
                .withEndAction(() -> overlay.setVisibility(View.GONE))
                .start();
    }
}
