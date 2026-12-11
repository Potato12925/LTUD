package com.example.ltud.feature.auth;

import androidx.annotation.StringRes;

import com.example.ltud.R;
import com.example.ltud.data.repository.AuthRepository;

/** Maps machine-readable errors to localized, non-sensitive feedback. */
public final class AuthErrorText {
    private AuthErrorText() { }

    @StringRes
    public static int forResult(AuthRepository.Result<?> result) {
        if (result.code == null) return R.string.auth_error_generic;
        if (result.status == 429) return R.string.auth_error_rate_limited;
        if (result.status == 409 && "EMAIL_ALREADY_EXISTS".equals(result.code))
            return R.string.auth_error_email_exists;
        if (result.status == 422 && "VALIDATION_ERROR".equals(result.code))
            return R.string.auth_error_validation;
        switch (result.code) {
            case "INVALID_CREDENTIALS": return R.string.auth_error_credentials;
            case "OTP_INVALID": return R.string.auth_error_otp_invalid;
            case "OTP_EXPIRED": case "OTP_ALREADY_USED": return R.string.auth_error_otp_expired;
            case "OTP_ATTEMPTS_EXCEEDED": return R.string.auth_error_otp_attempts;
            case "RATE_LIMITED": return R.string.auth_error_rate_limited;
            case "TOKEN_EXPIRED": case "TOKEN_REVOKED": case "UNAUTHORIZED":
                return R.string.auth_error_session_expired;
            case "FORBIDDEN":
                return R.string.auth_error_forbidden;
            case "NOT_FOUND": case "SUBJECT_NOT_FOUND": case "FLASHCARD_NOT_FOUND":
                return R.string.auth_error_not_found;
            case "DUPLICATE_CODE":
                return R.string.auth_error_duplicate_code;
            case "NETWORK_ERROR": case "MALFORMED_RESPONSE":
                return R.string.auth_error_network;
            default: return R.string.auth_error_generic;
        }
    }
}
