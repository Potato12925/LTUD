package com.example.ltud.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONObject;

/** Shared null-safe JSON extraction helpers for snake_case backend payloads. */
public final class JsonHelper {
    private JsonHelper() {
    }

    @Nullable
    public static String optNullableString(@NonNull JSONObject object, @NonNull String key) {
        if (!object.has(key) || object.isNull(key)) {
            return null;
        }
        String value = object.optString(key, null);
        return value == null ? null : value;
    }

    @Nullable
    public static Long optNullableLong(@NonNull JSONObject object, @NonNull String key) {
        if (!object.has(key) || object.isNull(key)) {
            return null;
        }
        return object.optLong(key);
    }

    @Nullable
    public static Double optNullableDouble(@NonNull JSONObject object, @NonNull String key) {
        if (!object.has(key) || object.isNull(key)) {
            return null;
        }
        double value = object.optDouble(key, Double.NaN);
        return Double.isNaN(value) ? null : value;
    }
}
