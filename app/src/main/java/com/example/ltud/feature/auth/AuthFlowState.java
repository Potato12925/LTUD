package com.example.ltud.feature.auth;

import android.os.SystemClock;

import androidx.annotation.Nullable;

import com.example.ltud.data.repository.AuthRepository;

/** Process-local OTP/reset state. Passwords and OTPs never enter saved UI state. */
public final class AuthFlowState {
    public enum Purpose { REGISTER, RECOVERY }
    private static final AuthFlowState INSTANCE = new AuthFlowState();
    private Purpose purpose;
    private String challengeId;
    private long expiresAt;
    private long resendAt;
    private String resetToken;
    private long resetExpiresAt;
    private long generation;

    private AuthFlowState() { }

    public static AuthFlowState get() { return INSTANCE; }

    public synchronized long begin(Purpose flow, AuthRepository.Challenge challenge) {
        generation++;
        purpose = flow;
        replaceChallenge(challenge);
        resetToken = null;
        resetExpiresAt = 0;
        return generation;
    }

    public synchronized void replaceChallenge(AuthRepository.Challenge challenge) {
        challengeId = challenge.id;
        long now = SystemClock.elapsedRealtime();
        expiresAt = now + challenge.expiresIn * 1000L;
        resendAt = now + challenge.resendAfter * 1000L;
        generation++;
    }

    public synchronized long generation() { return generation; }
    public synchronized boolean isPurpose(Purpose flow) { return purpose == flow && challengeId != null; }
    @Nullable public synchronized String challengeId() { return challengeId; }
    public synchronized long secondsUntilExpiry() {
        return Math.max(0, (expiresAt - SystemClock.elapsedRealtime() + 999) / 1000);
    }
    public synchronized long secondsUntilResend() {
        return Math.max(0, (resendAt - SystemClock.elapsedRealtime() + 999) / 1000);
    }
    public synchronized void deferResend(int seconds) {
        resendAt = Math.max(resendAt, SystemClock.elapsedRealtime() + seconds * 1000L);
    }
    public synchronized void setResetGrant(AuthRepository.ResetGrant grant) {
        resetToken = grant.token;
        resetExpiresAt = SystemClock.elapsedRealtime() + grant.expiresIn * 1000L;
        challengeId = null;
        generation++;
    }
    @Nullable public synchronized String resetToken() {
        if (resetToken == null || SystemClock.elapsedRealtime() >= resetExpiresAt) return null;
        return resetToken;
    }
    public synchronized void clear() {
        generation++;
        purpose = null;
        challengeId = null;
        resetToken = null;
        expiresAt = resendAt = resetExpiresAt = 0;
    }
}
