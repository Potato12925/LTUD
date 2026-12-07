package com.example.ltud.feature.auth;

import android.content.Intent;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.example.ltud.R;
import com.example.ltud.core.base.BaseActivity;
import com.example.ltud.core.ui.FormValidator;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.data.repository.AuthRepository;
import com.example.ltud.databinding.ActivityResetPasswordBinding;
import com.google.android.material.snackbar.Snackbar;

public final class ResetPasswordActivity extends BaseActivity<ActivityResetPasswordBinding> {
    private AuthFlowState flow;
    private boolean busy;
    private AuthActionViewModel authViewModel;

    @NonNull @Override protected ActivityResetPasswordBinding createBinding(
            @NonNull LayoutInflater inflater) {
        return ActivityResetPasswordBinding.inflate(inflater);
    }

    @Override protected void initViews() {
        SystemBarInsets.applyToPadding(getBinding().rootResetPassword);
        flow = AuthFlowState.get();
        authViewModel = new ViewModelProvider(this).get(AuthActionViewModel.class);
        if (flow.resetToken() == null) finish();
    }

    @Override protected void observeData() {
        authViewModel.state().observe(this, state -> {
            if (state.phase == AuthActionViewModel.Phase.LOADING
                    && state.action == AuthActionViewModel.Action.RESET) setBusy(true);
            if (state.phase == AuthActionViewModel.Phase.COOLDOWN
                    && state.action == AuthActionViewModel.Action.RESET) setBusy(true);
            if (state.phase == AuthActionViewModel.Phase.IDLE) setBusy(false);
            if (state.phase != AuthActionViewModel.Phase.FINISHED
                    || state.action != AuthActionViewModel.Action.RESET || state.result == null) return;
            AuthRepository.Result<?> result = state.result;
            setBusy(false);
            authViewModel.acknowledge();
            if (result.isSuccess()) {
                flow.clear();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                if (result.hasFieldError("new_password"))
                    getBinding().layoutResetPassword.setError(
                            getString(R.string.auth_error_validation));
                Snackbar.make(getBinding().rootResetPassword, AuthErrorText.forResult(result),
                        Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        getBinding().btnResetPassword.setEnabled(!value);
    }

    @Override protected void initListeners() {
        getBinding().getRoot().findViewById(R.id.btnAuthBack).setOnClickListener(v -> finish());
        getBinding().btnResetPassword.setOnClickListener(v -> submit());
    }

    private void submit() {
        if (busy) return;
        String token = flow.resetToken();
        if (token == null) {
            Snackbar.make(getBinding().rootResetPassword, R.string.auth_error_reset_expired,
                    Snackbar.LENGTH_LONG).show();
            finish();
            return;
        }
        String password = FormValidator.getRawText(getBinding().edtResetPassword);
        String confirmation = FormValidator.getRawText(getBinding().edtResetConfirm);
        getBinding().layoutResetPassword.setError(null);
        getBinding().layoutResetConfirm.setError(null);
        if (!AuthFormValidator.isValidNewPassword(password)) {
            getBinding().layoutResetPassword.setError(getString(R.string.auth_error_password_requirements));
            return;
        }
        if (!password.equals(confirmation)) {
            getBinding().layoutResetConfirm.setError(getString(R.string.auth_error_password_mismatch));
            return;
        }
        authViewModel.reset(token, password);
    }
}
