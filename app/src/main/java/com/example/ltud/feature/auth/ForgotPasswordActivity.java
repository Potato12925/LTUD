package com.example.ltud.feature.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ltud.R;
import com.example.ltud.core.ui.FormValidator;
import com.example.ltud.core.ui.SystemBarInsets;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {
    public static final String EXTRA_PREFILL_EMAIL = "com.example.ltud.PREFILL_EMAIL";

    private View rootForgotPassword;
    private TextInputLayout layoutEmail;
    private TextInputEditText edtEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);
        initViews();
        prefillEmailIfProvided(savedInstanceState);
        setupListeners();
    }

    private void initViews() {
        rootForgotPassword = findViewById(R.id.rootForgotPassword);
        SystemBarInsets.applyToPadding(rootForgotPassword);
        layoutEmail = findViewById(R.id.layoutRecoveryEmail);
        edtEmail = findViewById(R.id.edtRecoveryEmail);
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

    private void setupListeners() {
        findViewById(R.id.btnAuthBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnBackToLogin).setOnClickListener(view -> finish());
        findViewById(R.id.btnSubmitRecovery).setOnClickListener(view -> submitRecovery());
        findViewById(R.id.btnRecoverySupport).setOnClickListener(view ->
                Snackbar.make(rootForgotPassword, R.string.auth_support_unavailable,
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
        Snackbar.make(rootForgotPassword, R.string.auth_service_unavailable,
                Snackbar.LENGTH_LONG).show();
    }
}
