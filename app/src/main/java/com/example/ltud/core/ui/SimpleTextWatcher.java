package com.example.ltud.core.ui;

import android.text.Editable;
import android.text.TextWatcher;

/**
 * Convenience {@link TextWatcher} adapter with empty default callbacks so callers only override
 * the event they care about.
 */
public abstract class SimpleTextWatcher implements TextWatcher {
    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable s) {
    }
}
