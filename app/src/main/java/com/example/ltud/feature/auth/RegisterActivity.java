package com.example.ltud.feature.auth;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.example.ltud.R;
import com.example.ltud.core.ui.SystemBarInsets;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {
    private View rootRegister;
    private TextInputLayout layoutName;
    private TextInputLayout layoutEmail;
    private TextInputLayout layoutPassword;
    private TextInputLayout layoutConfirm;
    private TextInputEditText edtName;
    private TextInputEditText edtEmail;
    private TextInputEditText edtPassword;
    private TextInputEditText edtConfirm;
    private MaterialCheckBox checkTerms;
    private TextView tvTermsError;
    private TextView tvPasswordStrength;
    private View[] strengthSegments;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        initViews();
        setupListeners();
        updatePasswordStrength();
    }

    private void initViews() {
        rootRegister = findViewById(R.id.rootRegister);
        SystemBarInsets.applyToPadding(rootRegister);
        layoutName = findViewById(R.id.layoutRegisterName);
        layoutEmail = findViewById(R.id.layoutRegisterEmail);
        layoutPassword = findViewById(R.id.layoutRegisterPassword);
        layoutConfirm = findViewById(R.id.layoutRegisterConfirm);
        edtName = findViewById(R.id.edtRegisterName);
        edtEmail = findViewById(R.id.edtRegisterEmail);
        edtPassword = findViewById(R.id.edtRegisterPassword);
        edtConfirm = findViewById(R.id.edtRegisterConfirm);
        checkTerms = findViewById(R.id.checkRegisterTerms);
        tvTermsError = findViewById(R.id.tvRegisterTermsError);
        tvPasswordStrength = findViewById(R.id.tvPasswordStrength);
        strengthSegments = new View[] {
                findViewById(R.id.strengthOne), findViewById(R.id.strengthTwo),
                findViewById(R.id.strengthThree), findViewById(R.id.strengthFour)
        };
        findViewById(R.id.ivAuthBrandIcon).setVisibility(View.GONE);
        ((TextView) findViewById(R.id.tvAuthBrand)).setText(R.string.welcome_brand);
    }

    private void setupListeners() {
        findViewById(R.id.btnAuthBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnRegisterToLogin).setOnClickListener(view -> finish());
        findViewById(R.id.btnSubmitRegister).setOnClickListener(view -> submitRegistration());
        View.OnClickListener unavailableProvider = view ->
                Snackbar.make(rootRegister, R.string.auth_provider_unavailable,
                        Snackbar.LENGTH_LONG).show();
        findViewById(R.id.btnRegisterGoogle).setOnClickListener(unavailableProvider);
        findViewById(R.id.btnRegisterGithub).setOnClickListener(unavailableProvider);
        findViewById(R.id.btnRegisterM365).setOnClickListener(unavailableProvider);
        checkTerms.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                tvTermsError.setVisibility(View.GONE);
            }
        });
        edtPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePasswordStrength();
            }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    private void updatePasswordStrength() {
        String password = textOf(edtPassword);
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[^A-Za-z0-9].*")) score++;
        int activeColor = ContextCompat.getColor(this, R.color.auth_success);
        int inactiveColor = ContextCompat.getColor(this, R.color.auth_blue_tint);
        for (int index = 0; index < strengthSegments.length; index++) {
            ViewCompat.setBackgroundTintList(strengthSegments[index],
                    ColorStateList.valueOf(index < score ? activeColor : inactiveColor));
        }
        tvPasswordStrength.setText(password.isEmpty() ? R.string.auth_password_requirement
                : AuthFormValidator.isValidNewPassword(password)
                        ? R.string.auth_strength_ready : R.string.auth_strength_weak);
    }

    private void submitRegistration() {
        layoutName.setError(null);
        layoutEmail.setError(null);
        layoutPassword.setError(null);
        layoutConfirm.setError(null);
        tvTermsError.setVisibility(View.GONE);
        String name = textOf(edtName).trim();
        String email = textOf(edtEmail).trim();
        String password = textOf(edtPassword);
        String confirmation = textOf(edtConfirm);

        if (TextUtils.isEmpty(name)) {
            layoutName.setError(getString(R.string.auth_error_name_required));
            edtName.requestFocus();
            return;
        }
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
        if (TextUtils.isEmpty(password)) {
            layoutPassword.setError(getString(R.string.auth_error_password_required));
            edtPassword.requestFocus();
            return;
        }
        if (!AuthFormValidator.isValidNewPassword(password)) {
            layoutPassword.setError(getString(R.string.auth_error_password_short));
            edtPassword.requestFocus();
            return;
        }
        if (!password.equals(confirmation)) {
            layoutConfirm.setError(getString(R.string.auth_error_password_mismatch));
            edtConfirm.requestFocus();
            return;
        }
        if (!checkTerms.isChecked()) {
            tvTermsError.setVisibility(View.VISIBLE);
            checkTerms.requestFocus();
            return;
        }
        Snackbar.make(rootRegister, R.string.auth_service_unavailable,
                Snackbar.LENGTH_LONG).show();
    }

    private String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }
}
