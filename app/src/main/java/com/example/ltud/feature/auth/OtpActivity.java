package com.example.ltud.feature.auth;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.example.ltud.R;
import com.example.ltud.core.base.BaseActivity;
import com.example.ltud.core.ui.FormValidator;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.data.repository.AuthRepository;
import com.example.ltud.databinding.ActivityAuthOtpBinding;
import com.google.android.material.snackbar.Snackbar;

/** Registration and recovery share OTP behavior while AuthFlowState separates their purpose. */
public final class OtpActivity extends BaseActivity<ActivityAuthOtpBinding> {
    private static final String EXTRA_PURPOSE = "com.example.ltud.OTP_PURPOSE";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable timer = new Runnable() {
        @Override public void run() { renderTimer(); handler.postDelayed(this, 1000); }
    };
    private AuthFlowState.Purpose purpose;
    private AuthFlowState flow;
    private AuthActionViewModel authViewModel;
    private boolean busy;

    public static Intent intent(Context context, AuthFlowState.Purpose purpose) {
        return new Intent(context, OtpActivity.class).putExtra(EXTRA_PURPOSE, purpose.name());
    }

    @NonNull @Override protected ActivityAuthOtpBinding createBinding(@NonNull LayoutInflater inflater) {
        return ActivityAuthOtpBinding.inflate(inflater);
    }

    @Override protected void initViews() {
        SystemBarInsets.applyToPadding(getBinding().rootAuthOtp);
        flow = AuthFlowState.get();
        authViewModel = new ViewModelProvider(this).get(AuthActionViewModel.class);
        try { purpose = AuthFlowState.Purpose.valueOf(getIntent().getStringExtra(EXTRA_PURPOSE)); }
        catch (RuntimeException error) { finish(); return; }
        if (!flow.isPurpose(purpose)) { finish(); return; }
        getBinding().tvOtpDescription.setText(purpose == AuthFlowState.Purpose.REGISTER
                ? R.string.auth_otp_register_description : R.string.auth_otp_recovery_description);
    }

    @Override protected void initListeners() {
        getBinding().getRoot().findViewById(R.id.btnAuthBack).setOnClickListener(v -> finish());
        getBinding().btnVerifyOtp.setOnClickListener(v -> verify());
        getBinding().btnResendOtp.setOnClickListener(v -> resend());
    }

    @Override protected void observeData() {
        authViewModel.state().observe(this, state -> {
            if (state.phase == AuthActionViewModel.Phase.LOADING) setBusy(true);
            if (state.phase != AuthActionViewModel.Phase.FINISHED || state.result == null) return;
            AuthRepository.Result<?> result = state.result;
            AuthActionViewModel.Action action = state.action;
            authViewModel.acknowledge();
            setBusy(false);
            if (result.isSuccess()) {
                if (action == AuthActionViewModel.Action.RESEND
                        && result.value instanceof AuthRepository.Challenge) {
                    flow.replaceChallenge((AuthRepository.Challenge) result.value);
                    getBinding().edtOtp.setText(null);
                    getBinding().layoutOtp.setError(null);
                } else if (action == AuthActionViewModel.Action.VERIFY_REGISTRATION) {
                    flow.clear();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else if (action == AuthActionViewModel.Action.VERIFY_RECOVERY
                        && result.value instanceof AuthRepository.ResetGrant) {
                    flow.setResetGrant((AuthRepository.ResetGrant) result.value);
                    startActivity(new Intent(this, ResetPasswordActivity.class));
                    finish();
                }
            } else showFailure(result);
            renderTimer();
        });
    }

    @Override protected void onStart() {
        super.onStart();
        handler.post(timer);
    }

    @Override protected void onStop() {
        handler.removeCallbacks(timer);
        super.onStop();
    }

    private void renderTimer() {
        if (purpose == null) return;
        long remaining = flow.secondsUntilExpiry();
        getBinding().tvOtpTimer.setText(remaining == 0
                ? getString(R.string.auth_otp_expired)
                : getString(R.string.auth_otp_remaining, remaining / 60, remaining % 60));
        getBinding().btnVerifyOtp.setEnabled(!busy && remaining > 0);
        long resend = flow.secondsUntilResend();
        getBinding().btnResendOtp.setEnabled(!busy && resend == 0);
        getBinding().btnResendOtp.setText(resend > 0
                ? getResources().getQuantityString(R.plurals.auth_otp_resend_after,
                        (int) resend, resend)
                : getString(R.string.auth_otp_resend));
    }

    private void setBusy(boolean value) { busy = value; renderTimer(); }

    private void verify() {
        if (busy || flow.secondsUntilExpiry() == 0) return;
        String otp = FormValidator.getRawText(getBinding().edtOtp);
        if (!otp.matches("[0-9]{6}")) {
            getBinding().layoutOtp.setError(getString(R.string.auth_error_otp_format));
            return;
        }
        String challenge = flow.challengeId();
        if (challenge == null) { finish(); return; }
        getBinding().layoutOtp.setError(null);
        if (purpose == AuthFlowState.Purpose.REGISTER) {
            authViewModel.verifyRegistration(challenge, otp);
        } else {
            authViewModel.verifyRecovery(challenge, otp);
        }
    }

    private void resend() {
        if (busy || flow.secondsUntilResend() > 0) return;
        String challenge = flow.challengeId();
        if (challenge == null) { finish(); return; }
        authViewModel.resend(challenge);
    }

    private void showFailure(AuthRepository.Result<?> result) {
        if ("OTP_ATTEMPTS_EXCEEDED".equals(result.code)) {
            flow.clear();
            Toast.makeText(this, AuthErrorText.forResult(result), Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        if (result.retryAfterSeconds > 0) flow.deferResend(result.retryAfterSeconds);
        if (result.hasFieldError("otp"))
            getBinding().layoutOtp.setError(getString(R.string.auth_error_validation));
        Snackbar.make(getBinding().rootAuthOtp, AuthErrorText.forResult(result),
                Snackbar.LENGTH_LONG).show();
    }
}
