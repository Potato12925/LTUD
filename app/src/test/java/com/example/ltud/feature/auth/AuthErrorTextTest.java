package com.example.ltud.feature.auth;

import static org.junit.Assert.assertEquals;

import com.example.ltud.R;
import com.example.ltud.data.repository.AuthRepository;

import org.junit.Test;

/** Unit tests for domain and HTTP error mapping in AuthErrorText. */
public class AuthErrorTextTest {

    @Test
    public void forResult_mapsCrudAndAuthErrorCodes() {
        assertEquals(R.string.auth_error_forbidden,
                AuthErrorText.forResult(AuthRepository.Result.fail("FORBIDDEN", 403, 0)));
        assertEquals(R.string.auth_error_not_found,
                AuthErrorText.forResult(AuthRepository.Result.fail("SUBJECT_NOT_FOUND", 404, 0)));
        assertEquals(R.string.auth_error_not_found,
                AuthErrorText.forResult(AuthRepository.Result.fail("FLASHCARD_NOT_FOUND", 404, 0)));
        assertEquals(R.string.auth_error_duplicate_code,
                AuthErrorText.forResult(AuthRepository.Result.fail("DUPLICATE_CODE", 409, 0)));
        assertEquals(R.string.auth_error_session_expired,
                AuthErrorText.forResult(AuthRepository.Result.fail("TOKEN_EXPIRED", 401, 0)));
    }
}
