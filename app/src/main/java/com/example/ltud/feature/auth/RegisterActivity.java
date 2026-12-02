package com.example.ltud.feature.auth;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.ViewCompat;

import com.example.ltud.R;
import com.example.ltud.core.ui.SystemBarInsets;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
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
    private MaterialAutoCompleteTextView actvUniversityMajor;
    private TextInputEditText edtPassword;
    private TextInputEditText edtConfirm;
    private MaterialCheckBox checkTerms;
    private TextView tvTermsError;
    private ImageView ivPasswordStrengthIcon;
    private TextView tvPasswordStrength;
    private ImageView ivConfirmMatchCheck;
    private View[] strengthSegments;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        initViews();
        setupUniversityDropdown();
        setupListeners();
        updatePasswordStrength();
        updateConfirmMatchIndicator();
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
        actvUniversityMajor = findViewById(R.id.actvRegisterUniversityMajor);
        edtPassword = findViewById(R.id.edtRegisterPassword);
        edtConfirm = findViewById(R.id.edtRegisterConfirm);
        checkTerms = findViewById(R.id.checkRegisterTerms);
        tvTermsError = findViewById(R.id.tvRegisterTermsError);
        ivPasswordStrengthIcon = findViewById(R.id.ivPasswordStrengthIcon);
        tvPasswordStrength = findViewById(R.id.tvPasswordStrength);
        ivConfirmMatchCheck = findViewById(R.id.ivConfirmMatchCheck);
        strengthSegments = new View[]{
                findViewById(R.id.strengthOne), findViewById(R.id.strengthTwo),
                findViewById(R.id.strengthThree), findViewById(R.id.strengthFour)
        };

        configureTopBar();
        styleTermsText();
    }

    private void configureTopBar() {
        View brandPill = findViewById(R.id.layoutAuthBrandPill);
        brandPill.setBackgroundResource(R.drawable.bg_auth_brand_pill_register);
        findViewById(R.id.vAuthBrandBox).setVisibility(View.GONE);
        findViewById(R.id.ivAuthBrandIcon).setVisibility(View.VISIBLE);
        findViewById(R.id.ivAuthTopRightIcon).setVisibility(View.VISIBLE);
        TextView tvBrand = findViewById(R.id.tvAuthBrand);
        tvBrand.setText(R.string.welcome_brand);
        tvBrand.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvBrand.setTypeface(ResourcesCompat.getFont(this, R.font.inter_semibold));
    }

    private void styleTermsText() {
        String fullText = getString(R.string.auth_terms_full);
        String tos = getString(R.string.auth_terms_highlight_tos);
        String privacy = getString(R.string.auth_terms_highlight_privacy);
        SpannableString spannable = new SpannableString(fullText);
        int linkColor = ContextCompat.getColor(this, R.color.auth_link);
        highlightTermSpan(spannable, fullText, tos, linkColor);
        highlightTermSpan(spannable, fullText, privacy, linkColor);
        checkTerms.setText(spannable);
    }

    private void highlightTermSpan(SpannableString spannable, String fullText,
                                   String phrase, int color) {
        int start = fullText.indexOf(phrase);
        if (start >= 0) {
            int end = start + phrase.length();
            spannable.setSpan(new ForegroundColorSpan(color),
                    start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannable.setSpan(new StyleSpan(Typeface.BOLD),
                    start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private void setupUniversityDropdown() {
        String[] options = getResources().getStringArray(R.array.auth_university_major_options);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, options);
        actvUniversityMajor.setAdapter(adapter);
        actvUniversityMajor.setOnItemClickListener((parent, view, position, id) -> {
            if (position == options.length - 1) {
                actvUniversityMajor.setText("", false);
                actvUniversityMajor.requestFocus();
            }
        });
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

        TextWatcher passwordWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePasswordStrength();
                updateConfirmMatchIndicator();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        edtPassword.addTextChangedListener(passwordWatcher);
        edtConfirm.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateConfirmMatchIndicator();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void updatePasswordStrength() {
        String password = textOf(edtPassword);
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[^A-Za-z0-9].*")) score++;

        int activeColor = ContextCompat.getColor(this,
                score >= 3 ? R.color.auth_success : R.color.auth_strength_weak);
        int fourthColor = ContextCompat.getColor(this, R.color.auth_strength_strong);
        int inactiveColor = ContextCompat.getColor(this, R.color.auth_blue_tint);
        for (int index = 0; index < strengthSegments.length; index++) {
            int segmentColor = inactiveColor;
            if (index < score) {
                segmentColor = (score == 4 && index == 3) ? fourthColor : activeColor;
            }
            ViewCompat.setBackgroundTintList(strengthSegments[index],
                    ColorStateList.valueOf(segmentColor));
        }

        if (password.isEmpty()) {
            ivPasswordStrengthIcon.setVisibility(View.GONE);
            tvPasswordStrength.setText(R.string.auth_strength_default);
            tvPasswordStrength.setTextColor(ContextCompat.getColor(this, R.color.auth_muted));
        } else if (score == 4) {
            ivPasswordStrengthIcon.setVisibility(View.VISIBLE);
            tvPasswordStrength.setText(R.string.auth_strength_strong);
            tvPasswordStrength.setTextColor(ContextCompat.getColor(this, R.color.auth_success));
        } else if (AuthFormValidator.isValidNewPassword(password) && score >= 2) {
            ivPasswordStrengthIcon.setVisibility(View.VISIBLE);
            tvPasswordStrength.setText(score == 3
                    ? R.string.auth_strength_ready : R.string.auth_strength_medium);
            tvPasswordStrength.setTextColor(ContextCompat.getColor(this, R.color.auth_success));
        } else {
            ivPasswordStrengthIcon.setVisibility(View.GONE);
            tvPasswordStrength.setText(R.string.auth_strength_weak);
            tvPasswordStrength.setTextColor(ContextCompat.getColor(this, R.color.auth_strength_weak));
        }
    }

    private void updateConfirmMatchIndicator() {
        String password = textOf(edtPassword);
        String confirmation = textOf(edtConfirm);
        boolean matched = AuthFormValidator.isValidNewPassword(password)
                && password.equals(confirmation);
        ivConfirmMatchCheck.setVisibility(matched ? View.VISIBLE : View.GONE);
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
