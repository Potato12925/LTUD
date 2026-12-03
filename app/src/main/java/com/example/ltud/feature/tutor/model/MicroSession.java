package com.example.ltud.feature.tutor.model;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a full Micro-Session payload returned by the data layer.
 */
public class MicroSession {

    @NonNull
    private final String sessionId;
    @NonNull
    private final String topicBadge;
    @NonNull
    private final String goalTitle;
    @NonNull
    private final String goalSubtitle;
    @NonNull
    private final List<Integer> durationOptionsMinutes;
    private final int defaultDurationMinutes;
    private final int rewardXp;
    @NonNull
    private final List<MicroSessionStep> steps;

    public MicroSession(
            @NonNull String sessionId,
            @NonNull String topicBadge,
            @NonNull String goalTitle,
            @NonNull String goalSubtitle,
            @NonNull List<Integer> durationOptionsMinutes,
            int defaultDurationMinutes,
            int rewardXp,
            @NonNull List<MicroSessionStep> steps) {
        this.sessionId = sessionId;
        this.topicBadge = topicBadge;
        this.goalTitle = goalTitle;
        this.goalSubtitle = goalSubtitle;
        this.durationOptionsMinutes = Collections.unmodifiableList(new ArrayList<>(durationOptionsMinutes));
        this.defaultDurationMinutes = defaultDurationMinutes;
        this.rewardXp = rewardXp;
        this.steps = Collections.unmodifiableList(new ArrayList<>(steps));
    }

    @NonNull
    public String getSessionId() {
        return sessionId;
    }

    @NonNull
    public String getTopicBadge() {
        return topicBadge;
    }

    @NonNull
    public String getGoalTitle() {
        return goalTitle;
    }

    @NonNull
    public String getGoalSubtitle() {
        return goalSubtitle;
    }

    @NonNull
    public List<Integer> getDurationOptionsMinutes() {
        return durationOptionsMinutes;
    }

    public int getDefaultDurationMinutes() {
        return defaultDurationMinutes;
    }

    public int getRewardXp() {
        return rewardXp;
    }

    @NonNull
    public List<MicroSessionStep> getSteps() {
        return steps;
    }
}
