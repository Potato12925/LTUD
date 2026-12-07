package com.example.ltud.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Transport DTO for GET /analytics/overview. */
public final class AnalyticsOverviewDto {
    public final int currentStreakDays;
    public final int longestStreakDays;
    public final int totalStudyMinutes;
    public final int completedSessions;
    public final int dueReviewsCount;
    public final double averageRetentionPercent;
    public final int reviewedConceptsCount;
    public final double averageStabilityDays;
    @NonNull public final List<RetentionPointDto> curve;
    @NonNull public final List<WeakConceptDto> weakConcepts;

    public AnalyticsOverviewDto(
            int currentStreakDays,
            int longestStreakDays,
            int totalStudyMinutes,
            int completedSessions,
            int dueReviewsCount,
            double averageRetentionPercent,
            int reviewedConceptsCount,
            double averageStabilityDays,
            @NonNull List<RetentionPointDto> curve,
            @NonNull List<WeakConceptDto> weakConcepts
    ) {
        this.currentStreakDays = currentStreakDays;
        this.longestStreakDays = longestStreakDays;
        this.totalStudyMinutes = totalStudyMinutes;
        this.completedSessions = completedSessions;
        this.dueReviewsCount = dueReviewsCount;
        this.averageRetentionPercent = averageRetentionPercent;
        this.reviewedConceptsCount = reviewedConceptsCount;
        this.averageStabilityDays = averageStabilityDays;
        this.curve = Collections.unmodifiableList(new ArrayList<>(curve));
        this.weakConcepts = Collections.unmodifiableList(new ArrayList<>(weakConcepts));
    }

    @NonNull
    public static AnalyticsOverviewDto fromJson(@NonNull JSONObject json) throws JSONException {
        JSONObject streak = json.optJSONObject("streak");
        JSONObject studyTime = json.optJSONObject("study_time");
        JSONObject retention = json.optJSONObject("ebbinghaus_retention");
        JSONArray curveArray = retention != null ? retention.optJSONArray("curve") : null;
        JSONArray weakArray = json.optJSONArray("weak_concepts");

        List<RetentionPointDto> curve = new ArrayList<>();
        if (curveArray != null) {
            for (int i = 0; i < curveArray.length(); i++) {
                JSONObject point = curveArray.getJSONObject(i);
                curve.add(new RetentionPointDto(
                        point.optInt("day", 0),
                        point.optDouble("retention_percent", 0.0)
                ));
            }
        }

        List<WeakConceptDto> weakList = new ArrayList<>();
        if (weakArray != null) {
            for (int i = 0; i < weakArray.length(); i++) {
                weakList.add(WeakConceptDto.fromJson(weakArray.getJSONObject(i)));
            }
        }

        return new AnalyticsOverviewDto(
                streak != null ? streak.optInt("current_days", 0) : 0,
                streak != null ? streak.optInt("longest_days", 0) : 0,
                studyTime != null ? studyTime.optInt("total_minutes", 0) : 0,
                studyTime != null ? studyTime.optInt("completed_sessions", 0) : 0,
                json.optInt("due_reviews_count", 0),
                retention != null ? retention.optDouble("average_retention_percent", 0.0) : 0.0,
                retention != null ? retention.optInt("reviewed_concepts_count", 0) : 0,
                retention != null ? retention.optDouble("average_stability_days", 0.0) : 0.0,
                curve,
                weakList
        );
    }

    public static final class RetentionPointDto {
        public final int day;
        public final double retentionPercent;

        public RetentionPointDto(int day, double retentionPercent) {
            this.day = day;
            this.retentionPercent = retentionPercent;
        }
    }

    public static final class WeakConceptDto {
        public final long nodeId;
        public final long subjectId;
        @NonNull public final String subjectName;
        @NonNull public final String title;
        @NonNull public final String masteryStatus;
        public final int masteryScore;
        public final int incorrectAttempts;
        public final int totalAttempts;
        @Nullable public final Double accuracyPercent;

        public WeakConceptDto(
                long nodeId,
                long subjectId,
                @NonNull String subjectName,
                @NonNull String title,
                @NonNull String masteryStatus,
                int masteryScore,
                int incorrectAttempts,
                int totalAttempts,
                @Nullable Double accuracyPercent
        ) {
            this.nodeId = nodeId;
            this.subjectId = subjectId;
            this.subjectName = subjectName;
            this.title = title;
            this.masteryStatus = masteryStatus;
            this.masteryScore = masteryScore;
            this.incorrectAttempts = incorrectAttempts;
            this.totalAttempts = totalAttempts;
            this.accuracyPercent = accuracyPercent;
        }

        @NonNull
        public static WeakConceptDto fromJson(@NonNull JSONObject json) throws JSONException {
            String subjectName = JsonHelper.optNullableString(json, "subject_name");
            String title = JsonHelper.optNullableString(json, "title");
            String masteryStatus = JsonHelper.optNullableString(json, "mastery_status");
            return new WeakConceptDto(
                    json.optLong("node_id", 0L),
                    json.optLong("subject_id", 0L),
                    subjectName != null ? subjectName : "",
                    title != null ? title : "",
                    masteryStatus != null ? masteryStatus : "GAP",
                    json.optInt("mastery_score", 0),
                    json.optInt("incorrect_attempts", 0),
                    json.optInt("total_attempts", 0),
                    JsonHelper.optNullableDouble(json, "accuracy_percent")
            );
        }
    }
}
