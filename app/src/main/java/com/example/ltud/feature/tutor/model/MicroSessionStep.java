package com.example.ltud.feature.tutor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * Represents one step in a Micro-Session learning track.
 */
public class MicroSessionStep {

    private final int stepNumber;
    @NonNull
    private final String title;
    @Nullable
    private final String badgeText;
    @NonNull
    private final String body;
    @Nullable
    private final String bodyHighlightToken;
    @NonNull
    private final List<MicroSessionPile> piles;
    @Nullable
    private final String tipText;
    @Nullable
    private final String tipHighlightToken;

    public MicroSessionStep(
            int stepNumber,
            @NonNull String title,
            @Nullable String badgeText,
            @NonNull String body,
            @Nullable String bodyHighlightToken,
            @NonNull List<MicroSessionPile> piles,
            @Nullable String tipText,
            @Nullable String tipHighlightToken) {
        this.stepNumber = stepNumber;
        this.title = title;
        this.badgeText = badgeText;
        this.body = body;
        this.bodyHighlightToken = bodyHighlightToken;
        this.piles = Collections.unmodifiableList(piles);
        this.tipText = tipText;
        this.tipHighlightToken = tipHighlightToken;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    @Nullable
    public String getBadgeText() {
        return badgeText;
    }

    @NonNull
    public String getBody() {
        return body;
    }

    @Nullable
    public String getBodyHighlightToken() {
        return bodyHighlightToken;
    }

    @NonNull
    public List<MicroSessionPile> getPiles() {
        return piles;
    }

    @Nullable
    public String getTipText() {
        return tipText;
    }

    @Nullable
    public String getTipHighlightToken() {
        return tipHighlightToken;
    }
}
