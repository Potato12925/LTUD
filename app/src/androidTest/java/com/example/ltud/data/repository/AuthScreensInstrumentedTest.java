package com.example.ltud.data.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Intent;
import android.widget.TextView;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.ltud.R;
import com.example.ltud.feature.auth.AuthFlowState;
import com.example.ltud.feature.auth.OtpActivity;
import com.example.ltud.feature.auth.ResetPasswordActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AuthScreensInstrumentedTest {
    @Test public void otpScreenUsesPendingRegistrationChallenge() {
        AuthFlowState flow = AuthFlowState.get();
        flow.clear();
        flow.begin(AuthFlowState.Purpose.REGISTER,
                new AuthRepository.Challenge("challenge", 60, 10));
        Intent intent = OtpActivity.intent(
                InstrumentationRegistry.getInstrumentation().getTargetContext(),
                AuthFlowState.Purpose.REGISTER);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Activity activity = InstrumentationRegistry.getInstrumentation().startActivitySync(intent);
        try {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                assertEquals(activity.getString(R.string.auth_otp_register_description),
                        ((TextView) activity.findViewById(R.id.tvOtpDescription)).getText().toString());
                assertTrue(activity.findViewById(R.id.btnVerifyOtp).isEnabled());
                assertNotNull(activity.findViewById(R.id.edtOtp));
            });
        } finally {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(activity::finish);
            flow.clear();
        }
    }

    @Test public void resetScreenRequiresMemoryOnlyGrant() {
        AuthFlowState flow = AuthFlowState.get();
        flow.clear();
        flow.begin(AuthFlowState.Purpose.RECOVERY,
                new AuthRepository.Challenge("challenge", 60, 0));
        flow.setResetGrant(new AuthRepository.ResetGrant("grant", 60));
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(),
                ResetPasswordActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Activity activity = InstrumentationRegistry.getInstrumentation().startActivitySync(intent);
        try {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                assertNotNull(activity.findViewById(R.id.edtResetPassword));
                assertNotNull(activity.findViewById(R.id.edtResetConfirm));
                assertTrue(activity.findViewById(R.id.btnResetPassword).isEnabled());
            });
        } finally {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(activity::finish);
            flow.clear();
        }
    }
}
