package com.example.ltud.feature.tutor;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ltud.R;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.feature.home.MainActivity;
import com.example.ltud.feature.tutor.data.LocalSampleTutorDataSource;
import com.example.ltud.feature.tutor.data.TutorDataSource;
import com.example.ltud.feature.tutor.model.TutorChatSession;
import com.example.ltud.feature.tutor.model.TutorCodeBlock;
import com.example.ltud.feature.tutor.model.TutorMessage;
import com.example.ltud.feature.tutor.model.TutorMicroSessionLink;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

/**
 * Data-driven Socratic AI Tutor chat screen backed by {@link TutorDataSource}.
 */
public class AiTutorChatActivity extends AppCompatActivity implements AiTutorChatAdapter.Listener {

    public static final String EXTRA_CHAT_SESSION_ID = "extra_chat_session_id";

    private TextView tvTutorTitle;
    private TextView tvTutorSubtitle;
    private TextView tvTopicBadge;
    private RecyclerView rvChatMessages;
    private LinearLayout layoutQuickPrompts;
    private EditText edtChatMessage;
    private BottomNavigationView bottomNavTutor;

    private AiTutorChatAdapter chatAdapter;
    private TutorDataSource dataSource;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ai_tutor_chat);
        initViews();
        setupDataSource();
        setupAdapter();
        setupListeners();
        loadData();
    }

    private void initViews() {
        View root = findViewById(R.id.rootAiTutorChat);
        SystemBarInsets.applyToPadding(root);
        tvTutorTitle = findViewById(R.id.tvTutorTitle);
        tvTutorSubtitle = findViewById(R.id.tvTutorSubtitle);
        tvTopicBadge = findViewById(R.id.tvTopicBadge);
        rvChatMessages = findViewById(R.id.rvChatMessages);
        layoutQuickPrompts = findViewById(R.id.layoutQuickPrompts);
        edtChatMessage = findViewById(R.id.edtChatMessage);
        bottomNavTutor = findViewById(R.id.bottomNavTutor);
        bottomNavTutor.setSelectedItemId(R.id.nav_review);
    }

    private void setupDataSource() {
        dataSource = new LocalSampleTutorDataSource(this);
    }

    private void setupAdapter() {
        chatAdapter = new AiTutorChatAdapter(this);
        rvChatMessages.setLayoutManager(new LinearLayoutManager(this));
        rvChatMessages.setAdapter(chatAdapter);
    }

    private void setupListeners() {
        findViewById(R.id.btnSearchChat).setOnClickListener(v -> showServiceUnavailable());
        findViewById(R.id.btnAttachFile).setOnClickListener(v -> showServiceUnavailable());
        findViewById(R.id.btnSendMessage).setOnClickListener(v -> {
            TutorAnimations.animatePop(v);
            showServiceUnavailable();
        });

        bottomNavTutor.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_review) {
                return true;
            }
            if (itemId == R.id.nav_home || itemId == R.id.nav_subjects || itemId == R.id.nav_profile) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra(MainActivity.EXTRA_SELECTED_TAB, itemId);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return false;
            }
            return false;
        });
    }

    private void showServiceUnavailable() {
        Toast.makeText(this, R.string.tutor_service_unavailable, Toast.LENGTH_SHORT).show();
    }

    private void loadData() {
        String sessionId = getIntent().getStringExtra(EXTRA_CHAT_SESSION_ID);
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = LocalSampleTutorDataSource.DEFAULT_CHAT_SESSION_ID;
        }
        dataSource.loadChatSession(sessionId, new TutorDataSource.Callback<>() {
            @Override
            public void onSuccess(@NonNull TutorChatSession session) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                renderSession(session);
            }

            @Override
            public void onError(@NonNull String errorMessage) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Toast.makeText(AiTutorChatActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderSession(@NonNull TutorChatSession session) {
        tvTutorTitle.setText(session.getTitle());
        tvTutorSubtitle.setText(session.getSubtitle());
        tvTopicBadge.setText(session.getTopicBadge());
        chatAdapter.submitList(session.getMessages());
        renderQuickPrompts(session.getQuickPrompts());
    }

    private void renderQuickPrompts(@NonNull List<String> prompts) {
        layoutQuickPrompts.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String prompt : prompts) {
            TextView chip = (TextView) inflater.inflate(
                    R.layout.item_tutor_quick_prompt, layoutQuickPrompts, false);
            chip.setText(prompt);
            chip.setOnClickListener(v -> {
                TutorAnimations.animatePop(v);
                edtChatMessage.setText(prompt);
                edtChatMessage.setSelection(edtChatMessage.getText().length());
            });
            TutorAnimations.animateEntrance(chip, layoutQuickPrompts.getChildCount());
            layoutQuickPrompts.addView(chip);
        }
    }

    @Override
    public void onHelpfulClick(@NonNull TutorMessage message) {
        Toast.makeText(this, R.string.tutor_helpful_recorded, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onCopyCodeClick(@NonNull TutorCodeBlock codeBlock) {
        String plainText = codeBlock.toPlainText();
        if (plainText.isEmpty()) {
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText(
                    getString(R.string.tutor_ai_name), plainText));
        }
        Toast.makeText(this, R.string.tutor_code_copied, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onListenClick(@NonNull TutorMessage message) {
        showServiceUnavailable();
    }

    @Override
    public void onOpenMicroSessionClick(@NonNull TutorMicroSessionLink link) {
        Intent intent = new Intent(this, MicroSessionActivity.class);
        intent.putExtra(MicroSessionActivity.EXTRA_MICRO_SESSION_ID, link.getSessionId());
        intent.putExtra(MicroSessionActivity.EXTRA_FROM_TUTOR, true);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                this, R.anim.slide_in_right, R.anim.slide_out_left);
        startActivity(intent, options.toBundle());
    }
}
