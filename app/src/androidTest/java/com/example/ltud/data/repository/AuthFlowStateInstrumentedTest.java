package com.example.ltud.data.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.ltud.feature.auth.AuthFlowState;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AuthFlowStateInstrumentedTest {
    @Test public void resendReplacesChallengeAndRecoveryStateIsSeparate() {
        AuthFlowState flow = AuthFlowState.get();
        flow.clear();
        flow.begin(AuthFlowState.Purpose.REGISTER,
                new AuthRepository.Challenge("old", 60, 0));
        assertTrue(flow.isPurpose(AuthFlowState.Purpose.REGISTER));
        assertFalse(flow.isPurpose(AuthFlowState.Purpose.RECOVERY));
        flow.replaceChallenge(new AuthRepository.Challenge("new", 30, 10));
        assertEquals("new", flow.challengeId());
        assertTrue(flow.secondsUntilResend() > 0);
        flow.begin(AuthFlowState.Purpose.RECOVERY,
                new AuthRepository.Challenge("recovery", 60, 0));
        assertEquals("recovery", flow.challengeId());
        flow.setResetGrant(new AuthRepository.ResetGrant("reset-secret", 60));
        assertNull(flow.challengeId());
        assertEquals("reset-secret", flow.resetToken());
        flow.setResetGrant(new AuthRepository.ResetGrant("expired", 0));
        assertNull(flow.resetToken());
        flow.clear();
        assertNull(flow.resetToken());
    }
}
