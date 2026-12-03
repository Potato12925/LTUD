package com.example.ltud.feature.tutor.data;

import androidx.annotation.NonNull;

import com.example.ltud.feature.tutor.model.MicroSession;
import com.example.ltud.feature.tutor.model.TutorChatSession;

/**
 * Data boundary for AI Tutor Chat and Micro-Session screens.
 * Swap the implementation with a remote backend repository without modifying UI code.
 */
public interface TutorDataSource {

    interface Callback<T> {
        void onSuccess(@NonNull T data);

        void onError(@NonNull String errorMessage);
    }

    void loadChatSession(@NonNull String sessionId, @NonNull Callback<TutorChatSession> callback);

    void loadMicroSession(@NonNull String sessionId, @NonNull Callback<MicroSession> callback);
}
