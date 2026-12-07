package com.example.ltud.data.remote;

import androidx.annotation.Nullable;

import org.json.JSONObject;

/** Parsed six-field backend envelope, including failures returned with non-2xx HTTP. */
public final class ApiResponse<T> {
    public final int status;
    public final boolean success;
    @Nullable public final String code;
    @Nullable public final String message;
    @Nullable public final T data;
    @Nullable public final Object errors;
    @Nullable public final Object meta;
    public final int retryAfterSeconds;

    ApiResponse(int status, JSONObject body, @Nullable T data, int retryAfterSeconds) {
        this.status = status;
        success = body.optBoolean("success", false);
        code = body.optString("code", null);
        message = body.optString("message", null);
        this.data = data;
        errors = body.isNull("errors") ? null : body.opt("errors");
        meta = body.isNull("meta") ? null : body.opt("meta");
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public boolean is(int expectedStatus, String expectedCode) {
        return status == expectedStatus && success && expectedCode.equals(code);
    }

    @Nullable
    public JSONObject objectData() {
        return data instanceof JSONObject ? (JSONObject) data : null;
    }

    @Nullable
    public String fieldError(String field) {
        if (!(errors instanceof JSONObject)) return null;
        Object values = ((JSONObject) errors).opt(field);
        if (!(values instanceof org.json.JSONArray)) return null;
        return ((org.json.JSONArray) values).optString(0, null);
    }
}
