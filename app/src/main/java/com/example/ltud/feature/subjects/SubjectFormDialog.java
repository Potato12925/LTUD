package com.example.ltud.feature.subjects;

import android.content.Context;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.ltud.R;
import com.example.ltud.data.remote.dto.SubjectDto;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Reusable Material dialog for creating or editing a Subject. */
public final class SubjectFormDialog {
    public interface OnSubmitListener {
        void onSubmit(@NonNull String name,
                      @Nullable String code,
                      @Nullable String description,
                      @NonNull AlertDialog dialog);
    }

    private SubjectFormDialog() {
    }

    public static void show(@NonNull Context context,
                            @Nullable SubjectDto existing,
                            @NonNull OnSubmitListener onSubmitListener) {
        int pad = dp(context, 20);
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, dp(context, 12), pad, dp(context, 4));

        TextInputLayout nameLayout = createInputLayout(context, R.string.subject_field_name, false);
        TextInputEditText edtName = extractEditText(nameLayout);
        root.addView(nameLayout);

        TextInputLayout codeLayout = createInputLayout(context, R.string.subject_field_code, true);
        TextInputEditText edtCode = extractEditText(codeLayout);
        root.addView(codeLayout);

        TextInputLayout descLayout = createInputLayout(
                context, R.string.subject_field_description, true);
        TextInputEditText edtDesc = extractEditText(descLayout);
        root.addView(descLayout);

        if (existing != null) {
            edtName.setText(existing.name);
            if (existing.code != null) {
                edtCode.setText(existing.code);
            }
            if (existing.description != null) {
                edtDesc.setText(existing.description);
            }
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(existing == null ? R.string.subject_create_title : R.string.subject_edit_title)
                .setView(root)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.subject_save_action, null)
                .create();

        dialog.setOnShowListener(d -> {
            Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positive.setOnClickListener(v -> {
                String name = readTrimmed(edtName);
                if (name.isEmpty()) {
                    nameLayout.setError(context.getString(R.string.subject_name_required));
                    return;
                }
                nameLayout.setError(null);
                positive.setEnabled(false);
                String code = readTrimmed(edtCode);
                String description = readTrimmed(edtDesc);
                onSubmitListener.onSubmit(
                        name,
                        code.isEmpty() ? null : code,
                        description.isEmpty() ? null : description,
                        dialog
                );
            });
        });
        dialog.show();
    }

    @NonNull
    private static TextInputLayout createInputLayout(@NonNull Context context,
                                                     int hintRes,
                                                     boolean topMargin) {
        TextInputLayout layout = new TextInputLayout(context);
        layout.setHint(context.getString(hintRes));
        TextInputEditText editText = new TextInputEditText(context);
        editText.setSingleLine(hintRes != R.string.subject_field_description);
        layout.addView(editText, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (topMargin) {
            lp.topMargin = dp(context, 10);
        }
        layout.setLayoutParams(lp);
        return layout;
    }

    @NonNull
    private static TextInputEditText extractEditText(@NonNull TextInputLayout layout) {
        return (TextInputEditText) layout.getEditText();
    }

    @NonNull
    private static String readTrimmed(@NonNull TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private static int dp(@NonNull Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
