package com.example.ltud.feature.tutor;

import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.ltud.R;

import java.util.List;

/**
 * Shared text-formatting helper for inline code chips, bold keywords, and code snippets in tutor UI.
 */
final class TutorTextFormatter {

    private static final String FONT_MONOSPACE = "monospace";
    private static final String KEYWORD_FOR = "for";
    private static final String KEYWORD_IN = "in";

    private TutorTextFormatter() {
    }

    @NonNull
    static CharSequence formatInlineCode(
            @NonNull Context context,
            @NonNull String text,
            @NonNull List<String> tokens,
            @ColorRes int backgroundColorRes,
            @ColorRes int foregroundColorRes) {
        if (tokens.isEmpty()) {
            return text;
        }
        SpannableStringBuilder builder = new SpannableStringBuilder(text);
        int bgColor = ContextCompat.getColor(context, backgroundColorRes);
        int fgColor = ContextCompat.getColor(context, foregroundColorRes);
        for (String token : tokens) {
            if (token == null || token.isEmpty()) {
                continue;
            }
            int start = text.indexOf(token);
            if (start >= 0) {
                int end = start + token.length();
                builder.setSpan(new BackgroundColorSpan(bgColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                builder.setSpan(new ForegroundColorSpan(fgColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                builder.setSpan(new TypefaceSpan(FONT_MONOSPACE), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return builder;
    }

    @NonNull
    static CharSequence formatBoldKeyword(
            @NonNull Context context,
            @NonNull String text,
            @Nullable String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return text;
        }
        int start = text.indexOf(keyword);
        if (start < 0) {
            return text;
        }
        int end = start + keyword.length();
        SpannableStringBuilder builder = new SpannableStringBuilder(text);
        builder.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        builder.setSpan(new ForegroundColorSpan(ContextCompat.getColor(context, R.color.welcome_text)),
                start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return builder;
    }

    @NonNull
    static CharSequence formatCodeLines(@NonNull Context context, @NonNull List<String> lines) {
        StringBuilder joined = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                joined.append('\n');
            }
            joined.append(lines.get(i));
        }
        String fullCode = joined.toString();
        if (lines.isEmpty()) {
            return fullCode;
        }
        SpannableStringBuilder builder = new SpannableStringBuilder(fullCode);
        String firstLine = lines.get(0);
        int accentColor = ContextCompat.getColor(context, R.color.tutor_code_accent);
        int keywordColor = ContextCompat.getColor(context, R.color.tutor_code_keyword);
        builder.setSpan(new ForegroundColorSpan(accentColor), 0, firstLine.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        applyKeywordSpan(builder, firstLine, KEYWORD_FOR, 0, keywordColor);
        int inStart = firstLine.indexOf(KEYWORD_IN);
        if (inStart >= 0) {
            applyKeywordSpan(builder, firstLine, KEYWORD_IN, inStart, keywordColor);
        }
        return builder;
    }

    private static void applyKeywordSpan(
            @NonNull SpannableStringBuilder builder,
            @NonNull String text,
            @NonNull String keyword,
            int startFrom,
            int color) {
        int start = text.indexOf(keyword, startFrom);
        if (start >= 0) {
            builder.setSpan(new ForegroundColorSpan(color), start, start + keyword.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }
}
