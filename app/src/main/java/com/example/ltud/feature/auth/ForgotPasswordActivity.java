package com.example.ltud.feature.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ltud.R;
import com.example.ltud.core.ui.SystemBarInsets;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {
    private View rootForgotPassword;
    private TextInputLayout layoutEmail;
    private TextInputEditText edtEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);
        initViews();
        setupListeners();
    }

    private void initViews() {
        rootForgotPassword = findViewById(R.id.rootForgotPassword);
        SystemBarInsets.applyToPadding(rootForgotPassword);
        layoutEmail = findViewById(R.id.layoutRecoveryEmail);
        edtEmail = findViewById(R.id.edtRecoveryEmail);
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
        String email = edtEmail.getText() == null ? "" : edtEmail.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            layoutEmail.setError(getString(R.string.auth_error_email_required));
            edtEmail.requestFocus();
            return;
        }
        if (!AuthFormValidator.isValidEmail(email)) {
            layoutEmail.setError(getString(R.string.auth_error_email_invalid));
            edtEmail.requestFocus();
            return;
        }
        Snackbar.make(rootForgotPassword, R.string.auth_service_unavailable,
                Snackbar.LENGTH_LONG).show();
    }
}
