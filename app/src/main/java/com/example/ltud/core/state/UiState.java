package com.example.ltud.core.state;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.Objects;

/** A single display result; keep previous content separately during refresh or load-more. */
public final class UiState<T> {
    public enum Status { IDLE, LOADING, SUCCESS, EMPTY, ERROR }
    @NonNull private final Status status;
    @Nullable private final T data;
    @Nullable private final String errorMessage;

    private UiState(@NonNull Status status, @Nullable T data, @Nullable String errorMessage) {
        this.status = status;
        this.data = data;
        this.errorMessage = errorMessage;
    }
    public static <T> UiState<T> idle() { return new UiState<>(Status.IDLE, null, null); }
    public static <T> UiState<T> loading() { return new UiState<>(Status.LOADING, null, null); }
    public static <T> UiState<T> success(@NonNull T data) {
        return new UiState<>(Status.SUCCESS, Objects.requireNonNull(data, "data"), null);
    }
    public static <T> UiState<T> empty() { return new UiState<>(Status.EMPTY, null, null); }
    public static <T> UiState<T> error(@NonNull String message) {
        if (Objects.requireNonNull(message, "message").trim().isEmpty())
            throw new IllegalArgumentException("Error message must not be blank");
        return new UiState<>(Status.ERROR, null, message);
    }
    @NonNull public Status getStatus() { return status; }
    @Nullable public T getData() { return data; }
    @Nullable public String getErrorMessage() { return errorMessage; }
}
