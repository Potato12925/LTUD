package com.example.ltud.feature.auth;

import android.util.Patterns;

final class AuthFormValidator {
    private AuthFormValidator() {
    }

    static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    static boolean isValidNewPassword(String password) {
        return password != null && password.length() >= 8;
    }
}
