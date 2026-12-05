package com.example.ltud.feature.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ltud.R;
import com.example.ltud.core.preferences.AppPreferences;
import com.example.ltud.core.ui.FormValidator;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.feature.home.MainActivity;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {
    private View rootLogin;
    private TextInputLayout layoutEmail;
    private TextInputLayout layoutPassword;
    private TextInputEditText edtEmail;
    private TextInputEditText edtPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        initViews();
        setupListeners();
    }

    private void initViews() {
        rootLogin = findViewById(R.id.rootLogin);
        SystemBarInsets.applyToPadding(rootLogin);
        layoutEmail = findViewById(R.id.layoutLoginEmail);
        layoutPassword = findViewById(R.id.layoutLoginPassword);
        edtEmail = findViewById(R.id.edtLoginEmail);
        edtPassword = findViewById(R.id.edtLoginPassword);
    }

    private void setupListeners() {
        findViewById(R.id.btnForgotPassword).setOnClickListener(view -> openForgotPassword());
        findViewById(R.id.btnOpenRegister).setOnClickListener(view ->
                startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.btnSubmitLogin).setOnClickListener(view -> submitLogin());
        findViewById(R.id.btnBiometricAuth).setOnClickListener(view ->
                Snackbar.make(rootLogin, R.string.auth_biometric_unavailable,
                        Snackbar.LENGTH_LONG).show());
        findViewById(R.id.btnContinueGuest).setOnClickListener(view -> continueAsGuest());

        View.OnClickListener unavailableProvider = view ->
                Snackbar.make(rootLogin, R.string.auth_provider_unavailable,
                        Snackbar.LENGTH_LONG).show();
        findViewById(R.id.cardLoginGoogle).setOnClickListener(unavailableProvider);
        findViewById(R.id.cardLoginGithub).setOnClickListener(unavailableProvider);
        findViewById(R.id.cardLoginApple).setOnClickListener(unavailableProvider);
    }

    private void openForgotPassword() {
        Intent intent = new Intent(this, ForgotPasswordActivity.class);
        String email = FormValidator.getTrimmedText(edtEmail);
        if (!TextUtils.isEmpty(email)) {
            intent.putExtra(ForgotPasswordActivity.EXTRA_PREFILL_EMAIL, email);
        }
        startActivity(intent);
    }

    private void continueAsGuest() {
        new AppPreferences(getApplicationContext()).selectGuest();
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void submitLogin() {
        layoutEmail.setError(null);
        layoutPassword.setError(null);
        String email = FormValidator.getTrimmedText(edtEmail);
        String password = FormValidator.getRawText(edtPassword);

        Integer emailError = AuthFormValidator.validateEmail(email);
        if (emailError != null) {
            layoutEmail.setError(getString(emailError));
            edtEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            layoutPassword.setError(getString(R.string.auth_error_password_required));
            edtPassword.requestFocus();
            return;
        }

        Snackbar.make(rootLogin, R.string.auth_service_unavailable, Snackbar.LENGTH_LONG).show();
    }
}
