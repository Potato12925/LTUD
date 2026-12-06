package com.example.ltud.core.security;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.ltud.core.security.AuthSessionStore.KeyValueStore;
import com.example.ltud.core.security.AuthSessionStore.ProtectedPayload;
import com.example.ltud.core.security.AuthSessionStore.SessionInfo;
import com.example.ltud.core.security.AuthSessionStore.TokenProtector;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class AuthSessionStoreTest {

    @Test
    public void biometricLoginRequiresBoundCredential() {
        InMemoryStore store = new InMemoryStore();
        AuthSessionStore sessionStore = new AuthSessionStore(store, new ReversingTestProtector());

        assertFalse(sessionStore.hasBoundCredential());
        assertNull(sessionStore.getActiveSession());

        // Even if biometric flag is flipped, no session is unlocked without a bound token.
        sessionStore.setBiometricLoginEnabled(true);
        assertFalse(sessionStore.hasBoundCredential());
        assertNull(sessionStore.getActiveSession());
    }

    @Test
    public void saveAndClearSession_roundTripsAndWipesCredentials() {
        InMemoryStore store = new InMemoryStore();
        AuthSessionStore sessionStore = new AuthSessionStore(store, new ReversingTestProtector());

        assertTrue(sessionStore.saveAuthenticatedSession(
                "user-123", "tri@hust.edu.vn", "Minh Tri", "GOOGLE_EDU", "secret-token-xyz"));
        assertTrue(sessionStore.hasBoundCredential());

        SessionInfo active = sessionStore.getActiveSession();
        assertNotNull(active);
        assertEquals("user-123", active.userId);
        assertEquals("tri@hust.edu.vn", active.email);
        assertEquals("Minh Tri", active.displayName);

        sessionStore.clearSession();
        assertFalse(sessionStore.hasBoundCredential());
        assertNull(sessionStore.getActiveSession());
    }

    private static final class InMemoryStore implements KeyValueStore {
        private final Map<String, String> strings = new HashMap<>();
        private final Map<String, Boolean> booleans = new HashMap<>();

        @Nullable
        @Override
        public String getString(@NonNull String key) {
            return strings.get(key);
        }

        @Override
        public boolean getBoolean(@NonNull String key, boolean defaultValue) {
            Boolean v = booleans.get(key);
            return v != null ? v : defaultValue;
        }

        @Override
        public void putString(@NonNull String key, @Nullable String value) {
            strings.put(key, value);
        }

        @Override
        public void putBoolean(@NonNull String key, boolean value) {
            booleans.put(key, value);
        }

        @Override
        public void removeAll() {
            strings.clear();
            booleans.clear();
        }
    }

    private static final class ReversingTestProtector implements TokenProtector {
        @NonNull
        @Override
        public ProtectedPayload protect(@NonNull String rawToken) {
            return new ProtectedPayload("test-iv", new StringBuilder(rawToken).reverse().toString());
        }

        @Nullable
        @Override
        public String unprotect(@NonNull ProtectedPayload payload) {
            return new StringBuilder(payload.cipherBase64).reverse().toString();
        }
    }
}
