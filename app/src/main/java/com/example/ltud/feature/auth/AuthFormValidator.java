package com.example.ltud.feature.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.ltud.R;

import java.util.regex.Pattern;

public final class AuthFormValidator {
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int STRENGTH_SEGMENT_COUNT = 4;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[a-zA-Z0-9+._%\\-]{1,256}@[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}"
                    + "(\\.[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25})+");
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile(".*[A-Z].*");
    private static final Pattern DIGIT_PATTERN = Pattern.compile(".*[0-9].*");
    private static final Pattern SYMBOL_PATTERN = Pattern.compile(".*[^A-Za-z0-9].*");

    public enum PasswordStrength {
        EMPTY(0, R.string.auth_strength_default, false),
        WEAK(1, R.string.auth_strength_weak, false),
        MEDIUM(2, R.string.auth_strength_medium, true),
        READY(3, R.string.auth_strength_ready, true),
        STRONG(4, R.string.auth_strength_strong, true);

        private final int defaultScore;
        @StringRes
        private final int labelResId;
        private final boolean acceptable;

        PasswordStrength(int defaultScore, @StringRes int labelResId, boolean acceptable) {
            this.defaultScore = defaultScore;
            this.labelResId = labelResId;
            this.acceptable = acceptable;
        }

        public int getDefaultScore() {
            return defaultScore;
        }

        @StringRes
        public int getLabelResId() {
            return labelResId;
        }

        public boolean isAcceptable() {
            return acceptable;
        }
    }

    public static final class PasswordEvaluation {
        private final int score;
        @NonNull
        private final PasswordStrength strength;

        PasswordEvaluation(int score, @NonNull PasswordStrength strength) {
            this.score = score;
            this.strength = strength;
        }

        public int getScore() {
            return score;
        }

        @NonNull
        public PasswordStrength getStrength() {
            return strength;
        }
    }

    private AuthFormValidator() {
    }

    @Nullable
    @StringRes
    public static Integer validateEmail(@Nullable String email) {
        if (isBlank(email)) {
            return R.string.auth_error_email_required;
        }
        if (!isValidEmail(email)) {
            return R.string.auth_error_email_invalid;
        }
        return null;
    }

    static boolean isValidEmail(@Nullable String email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    static boolean isValidNewPassword(@Nullable String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH;
    }

    static boolean passwordsMatch(@Nullable String password, @Nullable String confirmation) {
        return isValidNewPassword(password) && password.equals(confirmation);
    }

    @NonNull
    static PasswordEvaluation evaluatePasswordStrength(@Nullable String password) {
        if (password == null || password.isEmpty()) {
            return new PasswordEvaluation(0, PasswordStrength.EMPTY);
        }
        int score = 0;
        if (password.length() >= MIN_PASSWORD_LENGTH) {
            score++;
        }
        if (UPPERCASE_PATTERN.matcher(password).matches()) {
            score++;
        }
        if (DIGIT_PATTERN.matcher(password).matches()) {
            score++;
        }
        if (SYMBOL_PATTERN.matcher(password).matches()) {
            score++;
        }

        if (score == STRENGTH_SEGMENT_COUNT) {
            return new PasswordEvaluation(score, PasswordStrength.STRONG);
        }
        if (isValidNewPassword(password) && score >= 2) {
            return new PasswordEvaluation(
                    score,
                    score == 3 ? PasswordStrength.READY : PasswordStrength.MEDIUM
            );
        }
        return new PasswordEvaluation(score, PasswordStrength.WEAK);
    }

    private static boolean isBlank(@Nullable String value) {
        return value == null || value.trim().isEmpty();
    }
}
