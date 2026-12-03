package com.example.ltud.feature.tutor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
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

    private MicroSessionStep(@NonNull Builder builder) {
        this.stepNumber = builder.stepNumber;
        this.title = builder.title;
        this.badgeText = builder.badgeText;
        this.body = builder.body;
        this.bodyHighlightToken = builder.bodyHighlightToken;
        this.piles = Collections.unmodifiableList(new ArrayList<>(builder.piles));
        this.tipText = builder.tipText;
        this.tipHighlightToken = builder.tipHighlightToken;
    }

    @NonNull
    public static MicroSessionStep basic(int stepNumber, @NonNull String title, @NonNull String body) {
        return new Builder(stepNumber, title, body).build();
    }

    @NonNull
    public static Builder builder(int stepNumber, @NonNull String title, @NonNull String body) {
        return new Builder(stepNumber, title, body);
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

    /**
     * Fluent builder for constructing rich {@link MicroSessionStep} entries.
     */
    public static final class Builder {
        private final int stepNumber;
        @NonNull
        private final String title;
        @NonNull
        private final String body;
        @Nullable
        private String badgeText;
        @Nullable
        private String bodyHighlightToken;
        @NonNull
        private List<MicroSessionPile> piles = Collections.emptyList();
        @Nullable
        private String tipText;
        @Nullable
        private String tipHighlightToken;

        public Builder(int stepNumber, @NonNull String title, @NonNull String body) {
            this.stepNumber = stepNumber;
            this.title = title;
            this.body = body;
        }

        @NonNull
        public Builder badgeText(@Nullable String badgeText) {
            this.badgeText = badgeText;
            return this;
        }

        @NonNull
        public Builder bodyHighlightToken(@Nullable String bodyHighlightToken) {
            this.bodyHighlightToken = bodyHighlightToken;
            return this;
        }

        @NonNull
        public Builder piles(@NonNull List<MicroSessionPile> piles) {
            this.piles = piles;
            return this;
        }

        @NonNull
        public Builder tip(@Nullable String tipText, @Nullable String tipHighlightToken) {
            this.tipText = tipText;
            this.tipHighlightToken = tipHighlightToken;
            return this;
        }

        @NonNull
        public MicroSessionStep build() {
            return new MicroSessionStep(this);
        }
    }
}
