package com.example.ltud.feature.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;

import com.example.ltud.R;
import com.example.ltud.core.base.BaseActivity;
import com.example.ltud.core.ui.FormValidator;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.databinding.ActivityForgotPasswordBinding;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends BaseActivity<ActivityForgotPasswordBinding> {
    public static final String EXTRA_PREFILL_EMAIL = "com.example.ltud.PREFILL_EMAIL";

    private TextInputLayout layoutEmail;
    private TextInputEditText edtEmail;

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
        layoutEmail.setError(null);
        String email = FormValidator.getTrimmedText(edtEmail);
        Integer emailError = AuthFormValidator.validateEmail(email);
        if (emailError != null) {
            layoutEmail.setError(getString(emailError));
            edtEmail.requestFocus();
            return;
        }
        Snackbar.make(getBinding().rootForgotPassword, R.string.auth_service_unavailable,
                Snackbar.LENGTH_LONG).show();
    }
}
