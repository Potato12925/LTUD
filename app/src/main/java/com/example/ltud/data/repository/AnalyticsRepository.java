package com.example.ltud.data.repository;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.ltud.data.remote.dto.AnalyticsOverviewDto;
import com.example.ltud.data.remote.dto.GlobalSearchResultDto;

import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Repository for study analytics overview and global cross-entity search. */
public final class AnalyticsRepository {
    private final AuthRepository authRepository;

    public AnalyticsRepository(@NonNull Context context) {
        this.authRepository = AuthRepository.get(context);
    }

    public AnalyticsRepository(@NonNull AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void fetchOverview(@Nullable Long subjectId,
                              @NonNull AuthRepository.Callback<AnalyticsOverviewDto> callback) {
        String path = subjectId != null && subjectId > 0
                ? "/analytics/overview?subject_id=" + subjectId
                : "/analytics/overview";
        authRepository.executeAuthorized("GET", path, null, response -> {
            if (!response.is(200, "SUCCESS")) {
                return AuthRepository.unexpected(response);
            }
            JSONObject data = response.objectData();
            if (data == null) {
                return AuthRepository.Result.fail("UNEXPECTED_RESPONSE", response.status, 0);
            }
            return AuthRepository.Result.ok(AnalyticsOverviewDto.fromJson(data));
        }, callback);
    }

    public void search(@NonNull String query,
                       @NonNull String type,
                       int limit,
                       @NonNull AuthRepository.Callback<GlobalSearchResultDto> callback) {
        String trimmed = query.trim();
        if (trimmed.isEmpty()) {
            callback.onResult(AuthRepository.Result.fail("VALIDATION_ERROR", 422, 0));
            return;
        }
        String path = "/search?q=" + urlEncode(trimmed)
                + "&type=" + urlEncode(type)
                + "&limit=" + Math.max(1, limit);
        authRepository.executeAuthorized("GET", path, null, response -> {
            if (!response.is(200, "SUCCESS")) {
                return AuthRepository.unexpected(response);
            }
            JSONObject data = response.objectData();
            if (data == null) {
                return AuthRepository.Result.fail("UNEXPECTED_RESPONSE", response.status, 0);
            }
            return AuthRepository.Result.ok(GlobalSearchResultDto.fromJson(data));
        }, callback);
    }

    @NonNull
    private static String urlEncode(@NonNull String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException error) {
            return value;
        }
    }
}
