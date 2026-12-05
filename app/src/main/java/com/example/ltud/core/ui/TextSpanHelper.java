package com.example.ltud.core.ui;

import android.graphics.Typeface;
import android.text.Spannable;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;

/**
 * Shared helpers for applying bold, color, and underline spans to matching substrings or ranges.
 */
public final class TextSpanHelper {

    private TextSpanHelper() {
    }

    public static void applyBold(
            @NonNull Spannable target,
            @NonNull String fullText,
            @NonNull String token
    ) {
        int start = fullText.indexOf(token);
        if (start >= 0 && !token.isEmpty()) {
            setRangeSpans(target, start, start + token.length(), new StyleSpan(Typeface.BOLD));
        }
    }

    public static void applyBoldColor(
            @NonNull Spannable target,
            @NonNull String fullText,
            @NonNull String token,
            @ColorInt int color
    ) {
        int start = fullText.indexOf(token);
        if (start >= 0 && !token.isEmpty()) {
            setRangeSpans(
                    target,
                    start,
                    start + token.length(),
                    new StyleSpan(Typeface.BOLD),
                    new ForegroundColorSpan(color)
            );
        }
    }

    public static void applyBoldUnderlineColor(
            @NonNull Spannable target,
            @NonNull String fullText,
            @NonNull String token,
            @ColorInt int color
    ) {
        int start = fullText.indexOf(token);
        if (start >= 0 && !token.isEmpty()) {
            setRangeSpans(
                    target,
                    start,
                    start + token.length(),
                    new StyleSpan(Typeface.BOLD),
                    new UnderlineSpan(),
                    new ForegroundColorSpan(color)
            );
        }
    }

    public static void setRangeSpans(
            @NonNull Spannable target,
            int start,
            int end,
            @NonNull Object... spans
    ) {
        if (start < 0 || end <= start || end > target.length()) {
            return;
        }
        for (Object span : spans) {
            target.setSpan(span, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }
}
