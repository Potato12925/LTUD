package com.example.ltud.feature.auth;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.ltud.R;

import java.util.regex.Pattern;

public final class AuthFormValidator {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[a-zA-Z0-9+._%\\-]{1,256}@[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}"
                    + "(\\.[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25})+");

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

    static boolean isValidNewPassword(String password) {
        return password != null && password.length() >= 8;
    }

    private static boolean isBlank(@Nullable String value) {
        return value == null || value.trim().isEmpty();
    }
}
