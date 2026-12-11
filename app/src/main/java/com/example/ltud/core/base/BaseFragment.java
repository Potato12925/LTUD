package com.example.ltud.core.base;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewbinding.ViewBinding;
import java.util.Objects;

/** Owns binding only for the Fragment view lifecycle. */
public abstract class BaseFragment<VB extends ViewBinding> extends Fragment {
    private VB binding;

    @NonNull protected abstract VB createBinding(@NonNull LayoutInflater inflater,
                                                  @Nullable ViewGroup container);
    @NonNull protected final VB getBinding() {
        return Objects.requireNonNull(binding, "Fragment view binding is unavailable");
    }

    protected final boolean hasBinding() {
        return binding != null;
    }

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater,
            @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = Objects.requireNonNull(createBinding(inflater, container), "createBinding returned null");
        return binding.getRoot();
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews();
        initListeners();
        observeData();
        loadData();
    }

    protected void initViews() {}
    protected void initListeners() {}
    protected void observeData() {}
    protected void loadData() {}
    protected void releaseViews() {}

    @Override public void onDestroyView() {
        try { releaseViews(); }
        finally {
            binding = null;
            super.onDestroyView();
        }
    }
}
