# UI state pattern

## Purpose, scope, and location
Use `core/state/UiState<T>` for a simple asynchronous screen result. It is implemented and has no ViewModel dependency. Feature-specific state may add selection and owner IDs when those are actual screen requirements; do not duplicate the four generic statuses. The enum is `IDLE`, `LOADING`, `SUCCESS`, `EMPTY`, `ERROR`.

## Complete Java use template
```java
package com.example.ltud.feature.example;

import androidx.annotation.NonNull;
import com.example.ltud.core.state.UiState;
import java.util.List;

public final class ExampleStateMapper {
    private ExampleStateMapper() {}

    @NonNull public static <T> UiState<List<T>> fromItems(@NonNull List<T> items) {
        return items.isEmpty() ? UiState.empty() : UiState.success(items);
    }
}
```
This class is illustrative; do not add it to production solely to wrap one expression. A real ViewModel/repository may publish `UiState.loading()`, then `fromItems(items)` or `UiState.error(message)` on the main thread. The UI maps errors to `strings.xml`; never display raw sensitive exception text.

## Sequence and use
Decide whether an operation has started; use `idle()` before it, `loading()` while pending, `success(nonNullData)` for valid nonempty content, `empty()` for a truly empty successful result, and `error(nonblankMessage)` for a failed operation. `UiState` does not inspect collection emptiness automatically. For refresh/load-more, keep previous immutable content in screen/ViewModel state while the operation runs; only replace it after success. Do not use `Empty` for network failure or mix `UiState` with the future transport `ApiResponse` and operation `ApiResult`. Correct: one active status and immutable data. Wrong: null success, mutable submitted list, or error carrying success data. Test transitions and stale-request handling.
