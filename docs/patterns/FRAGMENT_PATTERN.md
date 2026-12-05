# Fragment pattern

## Purpose, scope, and location
For a real tab or nested screen with its own view lifecycle, use `feature/<feature>/<Name>Fragment.java` and `fragment_<name>.xml`. Search the host and catalog first. New ordinary Fragments extend `BaseFragment<Binding>`; a special lifecycle may use `Fragment` directly with a documented reason. Keep a public empty constructor for recreation.

## Complete Java template
`fragment_example.xml` contains `btnExample`; the host supplies navigation.
```java
package com.example.ltud.feature.example;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.ltud.core.base.BaseFragment;
import com.example.ltud.databinding.FragmentExampleBinding;

public final class ExampleFragment extends BaseFragment<FragmentExampleBinding> {
    public ExampleFragment() { super(); }

    @NonNull @Override protected FragmentExampleBinding createBinding(
            @NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentExampleBinding.inflate(inflater, container, false);
    }

    @Override protected void initListeners() {
        getBinding().btnExample.setOnClickListener(view ->
                requireActivity().onBackPressedDispatcher.onBackPressed());
    }
}
```

## Sequence and use
`BaseFragment` inflates binding in `onCreateView`, runs `initViews`, `initListeners`, `observeData`, `loadData` in `onViewCreated`, calls `releaseViews` while binding exists, then clears binding in `onDestroyView`. Observe LiveData with `getViewLifecycleOwner()`. `loadData` runs for each new view: coordinate with a ViewModel if repeated fetching is undesirable. Use `ARG_*` IDs and validate them before loading; avoid large Bundle objects. Clear adapter/listeners/dialog references in `releaseViews` when retained elsewhere.

Correct: view lifecycle observer and no retained view reference. Wrong: observing with Activity owner, accessing binding after `onDestroyView`, automatic network reload without policy. Check recreation, rapid navigation, stale results, and build.
