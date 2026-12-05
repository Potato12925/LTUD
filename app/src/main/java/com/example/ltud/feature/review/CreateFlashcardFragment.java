package com.example.ltud.feature.review;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.ltud.R;
import com.example.ltud.core.components.AppHeaderView;
import com.example.ltud.core.ui.FormValidator;
import com.example.ltud.feature.home.BottomNavHelper;
import com.example.ltud.feature.home.MainActivity;
import com.example.ltud.feature.profile.ProfileAvatarStorage;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public final class CreateFlashcardFragment extends Fragment {

    private AppHeaderView headerTopBar;
    private TextView tvLinkedNodePill;
    private TextInputLayout tilFront;
    private TextInputLayout tilBack;
    private TextInputEditText edtFront;
    private TextInputEditText edtBack;
    private ChipGroup chipSubjects;
    private View btnAiGenerateFlashcard;
    private View btnSaveAndStart;
    private View btnSaveAndNext;

    public CreateFlashcardFragment() {
        super(R.layout.fragment_create_flashcard);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);
        setupListeners();
    }

    private void initViews(@NonNull View view) {
        headerTopBar = view.findViewById(R.id.headerTopBar);
        tvLinkedNodePill = view.findViewById(R.id.tvLinkedNodePill);
        tilFront = view.findViewById(R.id.tilFlashcardFront);
        tilBack = view.findViewById(R.id.tilFlashcardBack);
        edtFront = view.findViewById(R.id.edtFlashcardFront);
        edtBack = view.findViewById(R.id.edtFlashcardBack);
        chipSubjects = view.findViewById(R.id.chipGroupSubjects);
        btnAiGenerateFlashcard = view.findViewById(R.id.btnAiGenerateFlashcard);
        btnSaveAndStart = view.findViewById(R.id.btnSaveAndStart);
        btnSaveAndNext = view.findViewById(R.id.btnSaveAndNext);
    }

    private void setupListeners() {
        chipSubjects.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chipSubjectMath204) {
                tvLinkedNodePill.setText(R.string.flashcard_linked_math204);
            } else if (id == R.id.chipSubjectCs201) {
                tvLinkedNodePill.setText(R.string.flashcard_linked_cs201);
            } else {
                tvLinkedNodePill.setText(R.string.flashcard_linked_cs202);
            }
        });

        ProfileAvatarStorage.bindHeaderOnResume(getViewLifecycleOwner(), headerTopBar);
        headerTopBar.setOnActionClickListener(v -> MainActivity.showPreviewNotice(this, v));
        BottomNavHelper.bindFragmentProfileAvatar(this, headerTopBar);
        btnAiGenerateFlashcard.setOnClickListener(v -> MainActivity.showPreviewNotice(this, v));

        btnSaveAndStart.setOnClickListener(v -> {
            if (validateInputs()) {
                MainActivity.withHost(this, MainActivity::openSpacedRepetition);
            }
        });

        btnSaveAndNext.setOnClickListener(v -> {
            if (validateInputs()) {
                edtFront.setText("");
                edtBack.setText("");
                Snackbar.make(v, R.string.flashcard_saved_next_notice, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateInputs() {
        boolean isFrontValid = FormValidator.validateRequired(
                tilFront, edtFront, R.string.flashcard_front_error);
        boolean isBackValid = FormValidator.validateRequired(
                tilBack, edtBack, R.string.flashcard_back_error);
        return isFrontValid && isBackValid;
    }

    @Override
    public void onDestroyView() {
        headerTopBar = null;
        tvLinkedNodePill = null;
        tilFront = null;
        tilBack = null;
        edtFront = null;
        edtBack = null;
        chipSubjects = null;
        btnAiGenerateFlashcard = null;
        btnSaveAndStart = null;
        btnSaveAndNext = null;
        super.onDestroyView();
    }
}
