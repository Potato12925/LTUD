package com.example.ltud.feature.review;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.ltud.core.base.BaseFragment;
import com.example.ltud.core.components.AppHeaderView;
import com.example.ltud.databinding.FragmentSpacedRepetitionBinding;
import com.example.ltud.feature.home.BottomNavHelper;
import com.example.ltud.feature.home.MainActivity;
import com.example.ltud.feature.profile.ProfileAvatarStorage;

public final class SpacedRepetitionFragment extends BaseFragment<FragmentSpacedRepetitionBinding> {

    private AppHeaderView headerTopBar;

    public SpacedRepetitionFragment() {
        super();
    }

    @NonNull
    @Override
    protected FragmentSpacedRepetitionBinding createBinding(@NonNull LayoutInflater inflater,
                                                              @Nullable ViewGroup container) {
        return FragmentSpacedRepetitionBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initViews() {
        headerTopBar = getBinding().headerTopBar;
    }

    @Override
    protected void initListeners() {
        ProfileAvatarStorage.bindHeaderOnResume(getViewLifecycleOwner(), headerTopBar);
        headerTopBar.setOnActionClickListener(v -> MainActivity.showPreviewNotice(this, v));
        BottomNavHelper.bindFragmentProfileAvatar(this, headerTopBar);
        getBinding().btnStartSpacedSession
                .setOnClickListener(v -> MainActivity.showPreviewNotice(this, v));
    }

    @Override
    protected void releaseViews() {
        headerTopBar = null;
    }
}
