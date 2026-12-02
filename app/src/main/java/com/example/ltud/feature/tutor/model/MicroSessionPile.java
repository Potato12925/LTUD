package com.example.ltud.feature.tutor.model;

import androidx.annotation.NonNull;

/**
 * Represents one visual card item inside a Micro-Session illustration row.
 */
public class MicroSessionPile {

    @NonNull
    private final String valueText;
    @NonNull
    private final String captionText;
    private final boolean highlighted;

    public MicroSessionPile(
            @NonNull String valueText,
            @NonNull String captionText,
            boolean highlighted) {
        this.valueText = valueText;
        this.captionText = captionText;
        this.highlighted = highlighted;
    }

    @NonNull
    public String getValueText() {
        return valueText;
    }

    @NonNull
    public String getCaptionText() {
        return captionText;
    }

    public boolean isHighlighted() {
        return highlighted;
    }
}
