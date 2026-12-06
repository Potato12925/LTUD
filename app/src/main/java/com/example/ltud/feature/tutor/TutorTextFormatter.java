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

import java.util.ArrayList;
import java.util.Collections;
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
            for (TextRange range : findTokenRanges(text, token)) {
                builder.setSpan(new BackgroundColorSpan(bgColor), range.start, range.end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                builder.setSpan(new ForegroundColorSpan(fgColor), range.start, range.end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                builder.setSpan(new TypefaceSpan(FONT_MONOSPACE), range.start, range.end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return builder;
    }

    @NonNull
    static CharSequence formatBoldKeyword(
            @NonNull Context context,
            @NonNull String text,
            @Nullable String keyword) {
        List<TextRange> ranges = findTokenRanges(text, keyword);
        if (ranges.isEmpty()) {
            return text;
        }
        SpannableStringBuilder builder = new SpannableStringBuilder(text);
        int keywordColor = ContextCompat.getColor(context, R.color.text_primary);
        for (TextRange range : ranges) {
            builder.setSpan(new StyleSpan(Typeface.BOLD), range.start, range.end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new ForegroundColorSpan(keywordColor), range.start, range.end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return builder;
    }

    @NonNull
    static CharSequence formatCodeLines(@NonNull Context context, @NonNull List<String> lines) {
        if (lines.isEmpty()) {
            return "";
        }
        String fullCode = joinLines(lines);
        SpannableStringBuilder builder = new SpannableStringBuilder(fullCode);
        String firstLine = lines.get(0);
        int accentColor = ContextCompat.getColor(context, R.color.tutor_code_accent);
        int keywordColor = ContextCompat.getColor(context, R.color.tutor_code_keyword);
        builder.setSpan(new ForegroundColorSpan(accentColor), 0, firstLine.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        applyKeywordSpans(builder, firstLine, KEYWORD_FOR, keywordColor);
        applyKeywordSpans(builder, firstLine, KEYWORD_IN, keywordColor);
        return builder;
    }

    @NonNull
    static List<TextRange> findTokenRanges(@NonNull String text, @Nullable String token) {
        if (token == null || token.isEmpty() || text.isEmpty()) {
            return Collections.emptyList();
        }
        List<TextRange> ranges = new ArrayList<>();
        int index = 0;
        while (index <= text.length() - token.length()) {
            int start = text.indexOf(token, index);
            if (start < 0) {
                break;
            }
            int end = start + token.length();
            ranges.add(new TextRange(start, end));
            index = end;
        }
        return ranges;
    }

    @NonNull
    static List<TextRange> findKeywordRanges(@NonNull String text, @Nullable String keyword) {
        if (keyword == null || keyword.isEmpty() || text.isEmpty()) {
            return Collections.emptyList();
        }
        List<TextRange> ranges = new ArrayList<>();
        int index = 0;
        while (index <= text.length() - keyword.length()) {
            int start = text.indexOf(keyword, index);
            if (start < 0) {
                break;
            }
            int end = start + keyword.length();
            if (isWordBoundary(text, start - 1) && isWordBoundary(text, end)) {
                ranges.add(new TextRange(start, end));
            }
            index = end;
        }
        return ranges;
    }

    private static void applyKeywordSpans(
            @NonNull SpannableStringBuilder builder,
            @NonNull String text,
            @NonNull String keyword,
            int color) {
        for (TextRange range : findKeywordRanges(text, keyword)) {
            builder.setSpan(new ForegroundColorSpan(color), range.start, range.end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private static boolean isWordBoundary(@NonNull String text, int index) {
        if (index < 0 || index >= text.length()) {
            return true;
        }
        char ch = text.charAt(index);
        return !Character.isLetterOrDigit(ch) && ch != '_';
    }

    @NonNull
    private static String joinLines(@NonNull List<String> lines) {
        StringBuilder joined = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                joined.append('\n');
            }
            joined.append(lines.get(i));
        }
        return joined.toString();
    }

    static final class TextRange {
        final int start;
        final int end;

        TextRange(int start, int end) {
            this.start = start;
            this.end = end;
        }
    }
}
