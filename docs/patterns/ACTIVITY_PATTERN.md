# Activity pattern

## Purpose, scope, and location
For a distinct Activity destination, use `feature/<feature>/<Name>Activity.java` with `activity_<name>.xml`. Search Manifest, catalog, and existing screens first. New ordinary screens extend `BaseActivity<Binding>`; legacy `AppCompatActivity` screens need no mass migration. A special lifecycle may justify direct inheritance; record why. Keep business work in data/domain.

## Complete Java template
`activity_example.xml` must contain a root with ID `rootExample` and a button `btnExample`, with visible text from `strings.xml`.
```java
package com.example.ltud.feature.example;

import android.view.LayoutInflater;
import androidx.annotation.NonNull;
import com.example.ltud.core.base.BaseActivity;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.databinding.ActivityExampleBinding;

public final class ExampleActivity extends BaseActivity<ActivityExampleBinding> {
    @NonNull @Override protected ActivityExampleBinding createBinding(
            @NonNull LayoutInflater inflater) {
        return ActivityExampleBinding.inflate(inflater);
    }

    @Override protected void initViews() {
        SystemBarInsets.applyToPadding(getBinding().rootExample);
    }

    @Override protected void initListeners() {
        getBinding().btnExample.setOnClickListener(view -> finish());
    }
}
```

## Sequence and use
`BaseActivity.onCreate`: superclass → optional `EdgeToEdge.enable` → binding → `setContentView` → `initViews` → `initListeners` → `observeData` → `loadData`. Override only needed hooks. `getBinding()` is valid after inflation. Override `useEdgeToEdge()` only for a deliberate screen-specific policy; apply `SystemBarInsets` once to a chosen view. Use `getInitialSavedInstanceState()` during setup if required, then normal Android `onSaveInstanceState` for transient state. Add an internal Activity to Manifest with `exported=false`; define and validate `EXTRA_*` IDs. Use a ViewModel for nontrivial retained async state after checking dependencies.

Correct: view binding, resource text, explicit intent, asynchronous repository. Wrong: reflection to inflate binding, SQL/network in Activity, duplicate inset listeners, mandatory empty hook overrides. Check rotation, missing extras, navigation, keyboard, and build before completion.
