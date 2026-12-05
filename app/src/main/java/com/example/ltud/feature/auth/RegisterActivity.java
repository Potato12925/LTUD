package com.example.ltud.feature.auth;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.ColorRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.ViewCompat;

import com.example.ltud.R;
import com.example.ltud.core.ui.FormValidator;
import com.example.ltud.core.ui.SimpleTextWatcher;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.core.ui.TextSpanHelper;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {
    private static final float BRAND_PILL_TEXT_SIZE_SP = 14f;
    private static final int GOOD_STRENGTH_SCORE_THRESHOLD = 3;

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
        tvBrand.setTextSize(TypedValue.COMPLEX_UNIT_SP, BRAND_PILL_TEXT_SIZE_SP);
        tvBrand.setTypeface(ResourcesCompat.getFont(this, R.font.inter_semibold));
    }

    private void styleTermsText() {
        String fullText = getString(R.string.auth_terms_full);
        SpannableString spannable = new SpannableString(fullText);
        int linkColor = ContextCompat.getColor(this, R.color.auth_link);
        TextSpanHelper.applyBoldColor(
                spannable, fullText, getString(R.string.auth_terms_highlight_tos), linkColor);
        TextSpanHelper.applyBoldColor(
                spannable, fullText, getString(R.string.auth_terms_highlight_privacy), linkColor);
        checkTerms.setText(spannable);
    }

    private void setupUniversityDropdown() {
        String[] options = getResources().getStringArray(R.array.auth_university_major_options);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, options);
        actvUniversityMajor.setAdapter(adapter);
        actvUniversityMajor.setOnItemClickListener((parent, view, position, id) -> {
            if (isCustomInputOption(position, options.length)) {
                actvUniversityMajor.setText("", false);
                actvUniversityMajor.requestFocus();
            }
        });
    }

    private static boolean isCustomInputOption(int position, int totalOptions) {
        return position == totalOptions - 1;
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

        edtPassword.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePasswordStrength();
                updateConfirmMatchIndicator();
            }
        });
        edtConfirm.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateConfirmMatchIndicator();
            }
        });
    }

    private void updatePasswordStrength() {
        String password = FormValidator.getRawText(edtPassword);
        AuthFormValidator.PasswordEvaluation evaluation =
                AuthFormValidator.evaluatePasswordStrength(password);
        renderStrengthSegments(evaluation.getScore());
        renderStrengthLabel(evaluation.getStrength());
    }

    private void renderStrengthSegments(int score) {
        int activeColor = ContextCompat.getColor(this,
                score >= GOOD_STRENGTH_SCORE_THRESHOLD
                        ? R.color.auth_success
                        : R.color.auth_strength_weak);
        int strongAccentColor = ContextCompat.getColor(this, R.color.auth_strength_strong);
        int inactiveColor = ContextCompat.getColor(this, R.color.auth_blue_tint);
        int maxScore = AuthFormValidator.STRENGTH_SEGMENT_COUNT;

        for (int index = 0; index < strengthSegments.length; index++) {
            int segmentColor = inactiveColor;
            if (index < score) {
                boolean isFinalStrongSegment = (score == maxScore && index == maxScore - 1);
                segmentColor = isFinalStrongSegment ? strongAccentColor : activeColor;
            }
            ViewCompat.setBackgroundTintList(strengthSegments[index],
                    ColorStateList.valueOf(segmentColor));
        }
    }

    private void renderStrengthLabel(AuthFormValidator.PasswordStrength strength) {
        ivPasswordStrengthIcon.setVisibility(strength.isAcceptable() ? View.VISIBLE : View.GONE);
        tvPasswordStrength.setText(strength.getLabelResId());
        @ColorRes int colorRes;
        if (strength == AuthFormValidator.PasswordStrength.EMPTY) {
            colorRes = R.color.auth_muted;
        } else if (strength.isAcceptable()) {
            colorRes = R.color.auth_success;
        } else {
            colorRes = R.color.auth_strength_weak;
        }
        tvPasswordStrength.setTextColor(ContextCompat.getColor(this, colorRes));
    }

    private void updateConfirmMatchIndicator() {
        boolean matched = AuthFormValidator.passwordsMatch(
                FormValidator.getRawText(edtPassword),
                FormValidator.getRawText(edtConfirm)
        );
        ivConfirmMatchCheck.setVisibility(matched ? View.VISIBLE : View.GONE);
    }

    private void submitRegistration() {
        clearValidationErrors();
        String name = FormValidator.getTrimmedText(edtName);
        String email = FormValidator.getTrimmedText(edtEmail);
        String password = FormValidator.getRawText(edtPassword);
        String confirmation = FormValidator.getRawText(edtConfirm);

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

    private void clearValidationErrors() {
        layoutName.setError(null);
        layoutEmail.setError(null);
        layoutPassword.setError(null);
        layoutConfirm.setError(null);
        tvTermsError.setVisibility(View.GONE);
    }
}
