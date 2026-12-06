package com.example.ltud.core.ui;

import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;

import androidx.annotation.NonNull;

import com.example.ltud.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Reusable password visibility toggle that switches eye/eye-off icons while preserving
 * input text and cursor selection across authentication screens.
 */
public final class PasswordVisibilityHelper {

    private PasswordVisibilityHelper() {
    }

    public static void attach(
            @NonNull TextInputLayout layout,
            @NonNull TextInputEditText editText
    ) {
        layout.setEndIconMode(TextInputLayout.END_ICON_CUSTOM);
        updateIconAndTransform(layout, editText, false);

        layout.setEndIconOnClickListener(v -> {
            boolean currentlyVisible =
                    editText.getTransformationMethod() instanceof HideReturnsTransformationMethod;
            updateIconAndTransform(layout, editText, !currentlyVisible);
        });
    }

    private static void updateIconAndTransform(
            @NonNull TextInputLayout layout,
            @NonNull TextInputEditText editText,
            boolean visible
    ) {
        int selStart = editText.getSelectionStart();
        int selEnd = editText.getSelectionEnd();

        editText.setTransformationMethod(visible
                ? HideReturnsTransformationMethod.getInstance()
                : PasswordTransformationMethod.getInstance());

        layout.setEndIconDrawable(visible
                ? R.drawable.ic_auth_eye_off_field
                : R.drawable.ic_auth_eye_field);
        layout.setEndIconContentDescription(layout.getContext().getString(visible
                ? R.string.auth_password_hide_cd
                : R.string.auth_password_show_cd));

        int length = editText.getText() != null ? editText.getText().length() : 0;
        if (selStart >= 0 && selEnd >= 0 && selStart <= length && selEnd <= length) {
            editText.setSelection(selStart, selEnd);
        }
    }
}
