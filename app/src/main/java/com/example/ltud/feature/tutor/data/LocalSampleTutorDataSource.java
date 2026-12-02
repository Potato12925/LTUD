package com.example.ltud.feature.tutor.data;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.ltud.R;
import com.example.ltud.feature.tutor.model.MicroSession;
import com.example.ltud.feature.tutor.model.MicroSessionPile;
import com.example.ltud.feature.tutor.model.MicroSessionStep;
import com.example.ltud.feature.tutor.model.TutorChatSession;
import com.example.ltud.feature.tutor.model.TutorCodeBlock;
import com.example.ltud.feature.tutor.model.TutorMessage;
import com.example.ltud.feature.tutor.model.TutorMicroSessionLink;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Local sample data source supplying initial Figma showcase content from string resources.
 * Intended to be replaced by a real backend repository once API contracts are finalized.
 */
public class LocalSampleTutorDataSource implements TutorDataSource {

    public static final String DEFAULT_CHAT_SESSION_ID = "sample_knapsack_01";
    public static final String DEFAULT_MICRO_SESSION_ID = "sample_lis_nlogn";

    private final Context appContext;

    public LocalSampleTutorDataSource(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
    }

    @Override
    public void loadChatSession(@NonNull String sessionId, @NonNull Callback<TutorChatSession> callback) {
        List<TutorMessage> messages = Arrays.asList(
                new TutorMessage(
                        "date_today",
                        TutorMessage.Sender.DATE_DIVIDER,
                        null,
                        null,
                        appContext.getString(R.string.tutor_session_date_pill),
                        null,
                        Collections.emptyList(),
                        null,
                        null,
                        null,
                        null,
                        false
                ),
                new TutorMessage(
                        "msg_user_1",
                        TutorMessage.Sender.USER,
                        null,
                        null,
                        appContext.getString(R.string.tutor_user_question),
                        null,
                        Collections.emptyList(),
                        null,
                        null,
                        null,
                        appContext.getString(R.string.tutor_user_time),
                        true
                ),
                new TutorMessage(
                        "msg_ai_1",
                        TutorMessage.Sender.AI,
                        appContext.getString(R.string.tutor_ai_name),
                        appContext.getString(R.string.tutor_ai_role),
                        appContext.getString(R.string.tutor_ai_intro),
                        appContext.getString(R.string.tutor_ai_tip_text),
                        Arrays.asList("weight[i] → W", "dp[w]", "dp[w - weight[i]]"),
                        new TutorCodeBlock(
                                appContext.getString(R.string.tutor_ai_code_comment),
                                Arrays.asList(
                                        appContext.getString(R.string.tutor_ai_code_line1),
                                        appContext.getString(R.string.tutor_ai_code_line2)
                                )
                        ),
                        appContext.getString(R.string.tutor_ai_engine_meta),
                        new TutorMicroSessionLink(
                                DEFAULT_MICRO_SESSION_ID,
                                appContext.getString(R.string.tutor_open_micro_session)
                        ),
                        appContext.getString(R.string.tutor_ai_time),
                        false
                )
        );

        List<String> quickPrompts = Arrays.asList(
                appContext.getString(R.string.tutor_chip_compare),
                appContext.getString(R.string.tutor_chip_trace),
                appContext.getString(R.string.tutor_chip_quiz)
        );

        TutorChatSession session = new TutorChatSession(
                sessionId,
                appContext.getString(R.string.tutor_title),
                appContext.getString(R.string.tutor_subtitle),
                appContext.getString(R.string.tutor_topic_badge),
                messages,
                quickPrompts
        );
        callback.onSuccess(session);
    }

    @Override
    public void loadMicroSession(@NonNull String sessionId, @NonNull Callback<MicroSession> callback) {
        List<MicroSessionPile> step1Piles = Arrays.asList(
                new MicroSessionPile(
                        appContext.getString(R.string.micro_pile_1_val),
                        appContext.getString(R.string.micro_pile_1_label),
                        false
                ),
                new MicroSessionPile(
                        appContext.getString(R.string.micro_pile_2_val),
                        appContext.getString(R.string.micro_pile_2_label),
                        false
                ),
                new MicroSessionPile(
                        appContext.getString(R.string.micro_pile_3_val),
                        appContext.getString(R.string.micro_pile_3_label),
                        true
                ),
                new MicroSessionPile(
                        appContext.getString(R.string.micro_pile_4_val),
                        appContext.getString(R.string.micro_pile_4_label),
                        false
                )
        );

        List<MicroSessionStep> steps = Arrays.asList(
                new MicroSessionStep(
                        1,
                        appContext.getString(R.string.micro_step_1_title),
                        appContext.getString(R.string.micro_step_1_badge),
                        appContext.getString(R.string.micro_step_1_body),
                        "Patience Sorting",
                        step1Piles,
                        appContext.getString(R.string.micro_tip_text),
                        "tails"
                ),
                new MicroSessionStep(
                        2,
                        appContext.getString(R.string.micro_step_2_title),
                        null,
                        appContext.getString(R.string.micro_step_2_body),
                        null,
                        Collections.emptyList(),
                        null,
                        null
                ),
                new MicroSessionStep(
                        3,
                        appContext.getString(R.string.micro_step_3_title),
                        null,
                        appContext.getString(R.string.micro_step_3_body),
                        null,
                        Collections.emptyList(),
                        null,
                        null
                )
        );

        MicroSession session = new MicroSession(
                sessionId,
                appContext.getString(R.string.micro_topic_pill),
                appContext.getString(R.string.micro_goal_title),
                appContext.getString(R.string.micro_goal_subtitle),
                Arrays.asList(10, 15, 20),
                15,
                50,
                steps
        );
        callback.onSuccess(session);
    }
}
