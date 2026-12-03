package com.example.ltud.feature.profile;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pure formatting helpers for Profile & Settings display text. */
public final class ProfileDisplayHelper {
    private static final String DELIMITER = " - ";
    private static final Pattern PARENTHETICAL_CODE = Pattern.compile("\\(([^)]+)\\)");

    private ProfileDisplayHelper() {
    }

    /**
     * Converts a combined "School (CODE) - Major" string into a compact "Major • CODE" subtitle.
     * Falls back cleanly when no delimiter or acronym is present.
     */
    @NonNull
    public static String formatCompactAffiliation(
            @Nullable String schoolMajor,
            @NonNull String fallback
    ) {
        if (schoolMajor == null || schoolMajor.trim().isEmpty()) {
            return fallback;
        }
        String trimmed = schoolMajor.trim();
        int dashIndex = trimmed.lastIndexOf(DELIMITER);
        if (dashIndex <= 0 || dashIndex + DELIMITER.length() >= trimmed.length()) {
            return trimmed;
        }
        String schoolPart = trimmed.substring(0, dashIndex).trim();
        String majorPart = trimmed.substring(dashIndex + DELIMITER.length()).trim();
        if (schoolPart.isEmpty() || majorPart.isEmpty()) {
            return trimmed;
        }
        String compactSchool = extractParentheticalCode(schoolPart);
        if (compactSchool == null) {
            compactSchool = schoolPart;
        }
        return majorPart + " • " + compactSchool;
    }

    @Nullable
    private static String extractParentheticalCode(@NonNull String text) {
        Matcher matcher = PARENTHETICAL_CODE.matcher(text);
        if (matcher.find()) {
            String code = matcher.group(1);
            if (code != null && !code.trim().isEmpty()) {
                return code.trim();
            }
        }
        return null;
    }
}
