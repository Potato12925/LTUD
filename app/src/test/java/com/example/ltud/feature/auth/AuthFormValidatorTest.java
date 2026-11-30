package com.example.ltud.feature.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.ltud.R;

import org.junit.Test;

public class AuthFormValidatorTest {

    @Test
    public void validateEmail_checksRequiredAndFormat() {
        assertEquals(Integer.valueOf(R.string.auth_error_email_required),
                AuthFormValidator.validateEmail(null));
        assertEquals(Integer.valueOf(R.string.auth_error_email_required),
                AuthFormValidator.validateEmail("  "));
        assertEquals(Integer.valueOf(R.string.auth_error_email_invalid),
                AuthFormValidator.validateEmail("invalid-email"));
        assertEquals(Integer.valueOf(R.string.auth_error_email_invalid),
                AuthFormValidator.validateEmail("user@domain"));
        assertNull(AuthFormValidator.validateEmail("student@university.edu.vn"));
        assertNull(AuthFormValidator.validateEmail("  student@university.edu.vn  "));
    }

    @Test
    public void isValidEmail_matchesTrimmedEmailsConsistently() {
        assertFalse(AuthFormValidator.isValidEmail(null));
        assertFalse(AuthFormValidator.isValidEmail("   "));
        assertFalse(AuthFormValidator.isValidEmail("invalid@"));
        assertTrue(AuthFormValidator.isValidEmail("  user.name+1@example.com  "));
    }
}
