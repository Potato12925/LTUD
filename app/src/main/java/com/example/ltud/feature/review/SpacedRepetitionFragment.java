package com.example.ltud.feature.review;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.ltud.R;
import com.example.ltud.core.components.AppHeaderView;
import com.example.ltud.feature.home.BottomNavHelper;
import com.example.ltud.feature.home.MainActivity;
import com.example.ltud.feature.profile.ProfileAvatarStorage;

public final class SpacedRepetitionFragment extends Fragment {

    private AppHeaderView headerTopBar;

    public SpacedRepetitionFragment() {
        super(R.layout.fragment_spaced_repetition);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        headerTopBar = view.findViewById(R.id.headerTopBar);

        ProfileAvatarStorage.bindHeaderOnResume(getViewLifecycleOwner(), headerTopBar);
        headerTopBar.setOnActionClickListener(v -> MainActivity.showPreviewNotice(this, v));
        BottomNavHelper.bindFragmentProfileAvatar(this, headerTopBar);
        view.findViewById(R.id.btnStartSpacedSession)
                .setOnClickListener(v -> MainActivity.showPreviewNotice(this, v));
    }

    @Override
    public void onDestroyView() {
        headerTopBar = null;
        super.onDestroyView();
    }
}
