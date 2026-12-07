package com.example.ltud.feature.review;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.example.ltud.R;
import com.example.ltud.data.remote.dto.FlashcardDto;
import com.example.ltud.data.repository.FlashcardRepository;
import com.example.ltud.feature.auth.AuthErrorText;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** Interactive SM-2 flashcard review dialog submitting POST /reviews/{id}/submit. */
public final class SpacedReviewSessionDialog {
    private SpacedReviewSessionDialog() {
    }

    public static void show(@NonNull Context context,
                            @NonNull List<FlashcardDto> dueCards,
                            @NonNull FlashcardRepository repository,
                            @NonNull Runnable onFinished) {
        if (dueCards.isEmpty()) {
            Toast.makeText(context, R.string.spaced_due_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        int pad = dp(context, 20);
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, dp(context, 12), pad, pad);

        TextView tvFront = new TextView(context);
        tvFront.setTextSize(18f);
        tvFront.setTextColor(context.getColor(R.color.text_primary));
        root.addView(tvFront);

        TextView tvHint = new TextView(context);
        tvHint.setText(R.string.spaced_tap_to_reveal);
        tvHint.setTextSize(13f);
        tvHint.setTextColor(context.getColor(R.color.lg_text_muted));
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = dp(context, 10);
        root.addView(tvHint, hintLp);

        TextView tvBack = new TextView(context);
        tvBack.setTextSize(15f);
        tvBack.setTextColor(context.getColor(R.color.lg_text_secondary));
        tvBack.setVisibility(View.GONE);
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        backLp.topMargin = dp(context, 12);
        root.addView(tvBack, backLp);

        MaterialButton btnReveal = new MaterialButton(context);
        btnReveal.setText(R.string.spaced_show_answer);
        LinearLayout.LayoutParams revealLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        revealLp.topMargin = dp(context, 14);
        root.addView(btnReveal, revealLp);

        LinearLayout ratingsContainer = new LinearLayout(context);
        ratingsContainer.setOrientation(LinearLayout.VERTICAL);
        ratingsContainer.setVisibility(View.GONE);
        LinearLayout.LayoutParams ratingsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ratingsLp.topMargin = dp(context, 12);
        root.addView(ratingsContainer, ratingsLp);

        MaterialButton btnAgain = createRatingButton(context, R.string.spaced_rate_again);
        MaterialButton btnHard = createRatingButton(context, R.string.spaced_rate_hard);
        MaterialButton btnGood = createRatingButton(context, R.string.spaced_rate_good);
        MaterialButton btnEasy = createRatingButton(context, R.string.spaced_rate_easy);
        ratingsContainer.addView(btnAgain);
        ratingsContainer.addView(btnHard);
        ratingsContainer.addView(btnGood);
        ratingsContainer.addView(btnEasy);

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(context.getString(R.string.spaced_session_title, 1, dueCards.size()))
                .setView(root)
                .setNegativeButton(android.R.string.cancel, (d, w) -> onFinished.run())
                .setCancelable(false)
                .create();

        final int[] index = new int[]{0};
        final int[] reviewedCount = new int[]{0};

        Runnable bindCard = () -> {
            FlashcardDto card = dueCards.get(index[0]);
            dialog.setTitle(context.getString(
                    R.string.spaced_session_title, index[0] + 1, dueCards.size()));
            tvFront.setText(card.front);
            tvBack.setText(card.back);
            tvBack.setVisibility(View.GONE);
            tvHint.setVisibility(View.VISIBLE);
            btnReveal.setVisibility(View.VISIBLE);
            ratingsContainer.setVisibility(View.GONE);
            setRatingEnabled(true, btnAgain, btnHard, btnGood, btnEasy);
        };

        btnReveal.setOnClickListener(v -> {
            tvHint.setVisibility(View.GONE);
            btnReveal.setVisibility(View.GONE);
            tvBack.setVisibility(View.VISIBLE);
            ratingsContainer.setVisibility(View.VISIBLE);
        });

        RatingSubmitter submitter = quality -> {
            FlashcardDto card = dueCards.get(index[0]);
            setRatingEnabled(false, btnAgain, btnHard, btnGood, btnEasy);
            repository.submitReview(card.id, quality, result -> {
                if (!dialog.isShowing()) {
                    return;
                }
                if (!result.isSuccess()) {
                    setRatingEnabled(true, btnAgain, btnHard, btnGood, btnEasy);
                    Toast.makeText(context, AuthErrorText.forResult(result), Toast.LENGTH_SHORT)
                            .show();
                    return;
                }
                reviewedCount[0]++;
                if (index[0] + 1 < dueCards.size()) {
                    index[0]++;
                    bindCard.run();
                } else {
                    dialog.dismiss();
                    Toast.makeText(
                            context,
                            context.getString(R.string.spaced_session_complete, reviewedCount[0]),
                            Toast.LENGTH_SHORT
                    ).show();
                    onFinished.run();
                }
            });
        };

        btnAgain.setOnClickListener(v -> submitter.submit(1));
        btnHard.setOnClickListener(v -> submitter.submit(3));
        btnGood.setOnClickListener(v -> submitter.submit(4));
        btnEasy.setOnClickListener(v -> submitter.submit(5));

        bindCard.run();
        dialog.show();
    }

    private interface RatingSubmitter {
        void submit(int quality);
    }

    @NonNull
    private static MaterialButton createRatingButton(@NonNull Context context, int labelRes) {
        MaterialButton button = new MaterialButton(context);
        button.setText(labelRes);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(context, 6);
        button.setLayoutParams(lp);
        return button;
    }

    private static void setRatingEnabled(boolean enabled, MaterialButton... buttons) {
        for (MaterialButton button : buttons) {
            button.setEnabled(enabled);
        }
    }

    private static int dp(@NonNull Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
