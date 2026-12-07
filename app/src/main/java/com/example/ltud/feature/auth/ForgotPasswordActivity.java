package com.example.ltud.feature.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.example.ltud.R;
import com.example.ltud.core.base.BaseActivity;
import com.example.ltud.core.ui.FormValidator;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.data.repository.AuthRepository;
import com.example.ltud.databinding.ActivityForgotPasswordBinding;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends BaseActivity<ActivityForgotPasswordBinding> {
    public static final String EXTRA_PREFILL_EMAIL = "com.example.ltud.PREFILL_EMAIL";

    private TextInputLayout layoutEmail;
    private TextInputEditText edtEmail;
    private boolean isSubmitting;
    private AuthActionViewModel authViewModel;

    @NonNull
    @Override
    protected ActivityForgotPasswordBinding createBinding(@NonNull LayoutInflater inflater) {
        return ActivityForgotPasswordBinding.inflate(inflater);
    }

    @Override
    protected void initViews() {
        SystemBarInsets.applyToPadding(getBinding().rootForgotPassword);
        layoutEmail = getBinding().layoutRecoveryEmail;
        edtEmail = getBinding().edtRecoveryEmail;
        authViewModel = new ViewModelProvider(this).get(AuthActionViewModel.class);
    }

    @Override protected void observeData() {
        authViewModel.state().observe(this, state -> {
            if (state.phase == AuthActionViewModel.Phase.LOADING
                    && state.action == AuthActionViewModel.Action.FORGOT) setSubmitting(true);
            if (state.phase == AuthActionViewModel.Phase.COOLDOWN
                    && state.action == AuthActionViewModel.Action.FORGOT) setSubmitting(true);
            if (state.phase == AuthActionViewModel.Phase.IDLE) setSubmitting(false);
            if (state.phase != AuthActionViewModel.Phase.FINISHED
                    || state.action != AuthActionViewModel.Action.FORGOT || state.result == null) return;
            AuthRepository.Result<?> result = state.result;
            setSubmitting(false);
            authViewModel.acknowledge();
            if (result.isSuccess() && result.value instanceof AuthRepository.Challenge) {
                AuthFlowState.get().begin(AuthFlowState.Purpose.RECOVERY,
                        (AuthRepository.Challenge) result.value);
                startActivity(OtpActivity.intent(this, AuthFlowState.Purpose.RECOVERY));
            } else {
                if (result.hasFieldError("email"))
                    layoutEmail.setError(getString(R.string.auth_error_validation));
                Snackbar.make(getBinding().rootForgotPassword,
                        AuthErrorText.forResult(result), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void loadData() {
        prefillEmailIfProvided(getInitialSavedInstanceState());
    }

    private void prefillEmailIfProvided(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            return;
        }
        String prefill = getIntent().getStringExtra(EXTRA_PREFILL_EMAIL);
        if (!TextUtils.isEmpty(prefill)) {
            edtEmail.setText(prefill);
            edtEmail.setSelection(prefill.length());
        }
    }

    @Override
    protected void initListeners() {
        AuthFormValidator.bindEmailValidation(layoutEmail, edtEmail);
        getBinding().getRoot().findViewById(R.id.btnAuthBack).setOnClickListener(view -> finish());
        getBinding().btnBackToLogin.setOnClickListener(view -> finish());
        getBinding().btnSubmitRecovery.setOnClickListener(view -> submitRecovery());
        getBinding().btnRecoverySupport.setOnClickListener(view ->
                Snackbar.make(getBinding().rootForgotPassword, R.string.auth_support_unavailable,
                        Snackbar.LENGTH_LONG).show());
    }

    private void submitRecovery() {
        if (isSubmitting) return;
        layoutEmail.setError(null);
        String email = FormValidator.getTrimmedText(edtEmail);
        Integer emailError = AuthFormValidator.validateEmail(email);
        if (emailError != null) {
            layoutEmail.setError(getString(emailError));
            edtEmail.requestFocus();
            return;
        }
        authViewModel.forgot(email);
    }

    private void setSubmitting(boolean submitting) {
        isSubmitting = submitting;
        getBinding().btnSubmitRecovery.setEnabled(!submitting);
    }
}
