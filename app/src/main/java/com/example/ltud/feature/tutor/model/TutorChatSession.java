package com.example.ltud.feature.tutor.model;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Top-level state for an AI Tutor conversation screen.
 */
public class TutorChatSession {

    @NonNull
    private final String sessionId;
    @NonNull
    private final String title;
    @NonNull
    private final String subtitle;
    @NonNull
    private final String topicBadge;
    @NonNull
    private final List<TutorMessage> messages;
    @NonNull
    private final List<String> quickPrompts;

    public TutorChatSession(
            @NonNull String sessionId,
            @NonNull String title,
            @NonNull String subtitle,
            @NonNull String topicBadge,
            @NonNull List<TutorMessage> messages,
            @NonNull List<String> quickPrompts) {
        this.sessionId = sessionId;
        this.title = title;
        this.subtitle = subtitle;
        this.topicBadge = topicBadge;
        this.messages = Collections.unmodifiableList(new ArrayList<>(messages));
        this.quickPrompts = Collections.unmodifiableList(new ArrayList<>(quickPrompts));
    }

    @NonNull
    public String getSessionId() {
        return sessionId;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    @NonNull
    public String getSubtitle() {
        return subtitle;
    }

    @NonNull
    public String getTopicBadge() {
        return topicBadge;
    }

    @NonNull
    public List<TutorMessage> getMessages() {
        return messages;
    }

    @NonNull
    public List<String> getQuickPrompts() {
        return quickPrompts;
    }
}
