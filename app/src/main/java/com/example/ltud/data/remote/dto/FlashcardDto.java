package com.example.ltud.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Transport DTOs for /flashcards and /reviews endpoints. */
public final class FlashcardDto {
    public final long id;
    @NonNull public final String userId;
    public final long subjectId;
    @Nullable public final Long nodeId;
    @NonNull public final String front;
    @NonNull public final String back;
    public final int difficulty;
    public final boolean isSuspended;
    public final int repetitions;
    public final int intervalDays;
    public final double easeFactor;
    public final int lapses;
    @Nullable public final Long lastReviewedAt;
    public final long nextReviewAt;
    public final long createdAt;
    public final long updatedAt;

    public FlashcardDto(
            long id,
            @NonNull String userId,
            long subjectId,
            @Nullable Long nodeId,
            @NonNull String front,
            @NonNull String back,
            int difficulty,
            boolean isSuspended,
            int repetitions,
            int intervalDays,
            double easeFactor,
            int lapses,
            @Nullable Long lastReviewedAt,
            long nextReviewAt,
            long createdAt,
            long updatedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.subjectId = subjectId;
        this.nodeId = nodeId;
        this.front = front;
        this.back = back;
        this.difficulty = difficulty;
        this.isSuspended = isSuspended;
        this.repetitions = repetitions;
        this.intervalDays = intervalDays;
        this.easeFactor = easeFactor;
        this.lapses = lapses;
        this.lastReviewedAt = lastReviewedAt;
        this.nextReviewAt = nextReviewAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @NonNull
    public static FlashcardDto fromJson(@NonNull JSONObject json) throws JSONException {
        if (!json.has("id") || !json.has("subject_id")) {
            throw new JSONException("Missing required flashcard identifiers");
        }
        String front = JsonHelper.optNullableString(json, "front");
        String back = JsonHelper.optNullableString(json, "back");
        if (front == null || back == null) {
            throw new JSONException("Missing flashcard content");
        }
        String userId = JsonHelper.optNullableString(json, "user_id");
        return new FlashcardDto(
                json.getLong("id"),
                userId != null ? userId : "",
                json.getLong("subject_id"),
                JsonHelper.optNullableLong(json, "node_id"),
                front,
                back,
                json.optInt("difficulty", 2),
                json.optBoolean("is_suspended", false),
                json.optInt("repetitions", 0),
                json.optInt("interval_days", 0),
                json.optDouble("ease_factor", 2.5),
                json.optInt("lapses", 0),
                JsonHelper.optNullableLong(json, "last_reviewed_at"),
                json.optLong("next_review_at", 0L),
                json.optLong("created_at", 0L),
                json.optLong("updated_at", 0L)
        );
    }

    @NonNull
    public static List<FlashcardDto> listFromJson(@NonNull JSONArray array) throws JSONException {
        List<FlashcardDto> result = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) {
            result.add(fromJson(array.getJSONObject(i)));
        }
        return Collections.unmodifiableList(result);
    }
}
