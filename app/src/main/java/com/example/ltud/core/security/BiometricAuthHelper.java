package com.example.ltud.core.security;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;

/**
 * Device-capability-aware biometric authentication helper using Android Framework BiometricPrompt.
 * <p>
 * Never accesses raw biometric data and requires a valid bound credential in {@link AuthSessionStore}
 * before permitting biometric login.
 */
public final class BiometricAuthHelper {

    public enum Capability {
        AVAILABLE,
        NOT_ENROLLED,
        HARDWARE_UNAVAILABLE,
        NO_HARDWARE,
        UNSUPPORTED_API
    }

    public enum BiometricType {
        FINGERPRINT,
        FACE,
        MULTIPLE,
        NONE
    }

    public static final class PromptSpec {
        @NonNull
        public final String title;
        @NonNull
        public final String subtitle;
        @NonNull
        public final String negativeButtonText;

        public PromptSpec(
                @NonNull String title,
                @NonNull String subtitle,
                @NonNull String negativeButtonText
        ) {
            this.title = title;
            this.subtitle = subtitle;
            this.negativeButtonText = negativeButtonText;
        }
    }

    public interface Callback {
        void onSuccess(@NonNull AuthSessionStore.SessionInfo session);
        void onNotEnrolled();
        void onUnavailable(@NonNull Capability capability);
        void onNoBoundCredential();
        void onLockout(@NonNull CharSequence message);
        void onCancelledOrFallback();
        void onError(@NonNull CharSequence message);
    }

    private BiometricAuthHelper() {
    }

    @NonNull
    public static Capability checkCapability(@NonNull Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return Capability.UNSUPPORTED_API;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            BiometricManager manager = context.getSystemService(BiometricManager.class);
            if (manager == null) {
                return Capability.NO_HARDWARE;
            }
            int status = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG
                    | BiometricManager.Authenticators.BIOMETRIC_WEAK)
                    : manager.canAuthenticate();
            return mapManagerStatus(status);
        }
        PackageManager pm = context.getPackageManager();
        boolean hasFingerprint = pm != null && pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT);
        return hasFingerprint ? Capability.AVAILABLE : Capability.NO_HARDWARE;
    }

    @NonNull
    public static BiometricType detectBiometricType(@NonNull Context context) {
        PackageManager pm = context.getPackageManager();
        if (pm == null) {
            return BiometricType.NONE;
        }
        boolean hasFingerprint = pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT);
        boolean hasFace = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                && pm.hasSystemFeature(PackageManager.FEATURE_FACE);
        if (hasFingerprint && hasFace) {
            return BiometricType.MULTIPLE;
        }
        if (hasFace) {
            return BiometricType.FACE;
        }
        if (hasFingerprint) {
            return BiometricType.FINGERPRINT;
        }
        return BiometricType.NONE;
    }

    @Nullable
    public static CancellationSignal authenticate(
            @NonNull Activity activity,
            @NonNull AuthSessionStore sessionStore,
            @NonNull PromptSpec promptSpec,
            @NonNull Callback callback
    ) {
        if (!passesPreflightChecks(activity, sessionStore, callback)) {
            return null;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            callback.onUnavailable(Capability.UNSUPPORTED_API);
            return null;
        }
        return launchBiometricPrompt(activity, sessionStore, promptSpec, callback);
    }

    private static boolean passesPreflightChecks(
            @NonNull Context context,
            @NonNull AuthSessionStore sessionStore,
            @NonNull Callback callback
    ) {
        Capability capability = checkCapability(context);
        if (capability == Capability.NOT_ENROLLED) {
            callback.onNotEnrolled();
            return false;
        }
        if (capability != Capability.AVAILABLE) {
            callback.onUnavailable(capability);
            return false;
        }
        if (!sessionStore.isBiometricLoginEnabled() || !sessionStore.hasBoundCredential()) {
            callback.onNoBoundCredential();
            return false;
        }
        return true;
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @NonNull
    private static CancellationSignal launchBiometricPrompt(
            @NonNull Activity activity,
            @NonNull AuthSessionStore sessionStore,
            @NonNull PromptSpec promptSpec,
            @NonNull Callback callback
    ) {
        CancellationSignal cancellationSignal = new CancellationSignal();
        BiometricPrompt prompt = new BiometricPrompt.Builder(activity)
                .setTitle(promptSpec.title)
                .setSubtitle(promptSpec.subtitle)
                .setNegativeButton(
                        promptSpec.negativeButtonText,
                        ContextCompat.getMainExecutor(activity),
                        (dialog, which) -> callback.onCancelledOrFallback()
                )
                .build();

        prompt.authenticate(
                cancellationSignal,
                ContextCompat.getMainExecutor(activity),
                createAuthCallback(sessionStore, callback)
        );
        return cancellationSignal;
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @NonNull
    private static BiometricPrompt.AuthenticationCallback createAuthCallback(
            @NonNull AuthSessionStore sessionStore,
            @NonNull Callback callback
    ) {
        return new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                AuthSessionStore.SessionInfo session = sessionStore.getActiveSession();
                if (session == null) {
                    callback.onNoBoundCredential();
                } else {
                    callback.onSuccess(session);
                }
            }

            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                CharSequence safeMessage = errString != null ? errString : "";
                if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT
                        || errorCode == BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT_PERMANENT) {
                    callback.onLockout(safeMessage);
                } else if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS) {
                    callback.onNotEnrolled();
                } else if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                        || errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED) {
                    callback.onCancelledOrFallback();
                } else {
                    callback.onError(safeMessage);
                }
            }

            @Override
            public void onAuthenticationFailed() {
                // System prompt stays open until user retries, cancels, or hits lockout.
            }
        };
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    static Capability mapManagerStatus(int status) {
        switch (status) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                return Capability.AVAILABLE;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                return Capability.NOT_ENROLLED;
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                return Capability.HARDWARE_UNAVAILABLE;
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
            default:
                return Capability.NO_HARDWARE;
        }
    }
}
