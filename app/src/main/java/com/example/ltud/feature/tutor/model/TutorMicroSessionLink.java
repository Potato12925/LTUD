package com.example.ltud.feature.tutor.model;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Call-to-action link from an AI Tutor message to a targeted Micro-Session.
 */
public class TutorMicroSessionLink {

    @NonNull
    private final String sessionId;
    @NonNull
    private final String label;

    public TutorMicroSessionLink(@NonNull String sessionId, @NonNull String label) {
        this.sessionId = sessionId;
        this.label = label;
    }

    @NonNull
    public String getSessionId() {
        return sessionId;
    }

    @NonNull
    public String getLabel() {
        return label;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TutorMicroSessionLink)) {
            return false;
        }
        TutorMicroSessionLink that = (TutorMicroSessionLink) other;
        return sessionId.equals(that.sessionId) && label.equals(that.label);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sessionId, label);
    }
}
