# API integration pattern — future implementation

## Purpose, scope, and location
Use when a real Backend endpoint is requested. The current source has no HTTP client or DTO stack. Read `API_CONTRACT.md`, `API_CLIENT_PATTERN.md`, `REPOSITORY_PATTERN.md`, and SECURITY rules; inspect source and Gradle first. Place shared network configuration/client and response envelope in `data/remote`, feature services and request/response DTOs beside their real feature/data boundary, mappers at data boundary, and repository in `data/repository`. Names are `RetrofitClient`, `<Feature>ApiService`, `ApiResponse<T>`, `ApiResult<T>`, `ApiError`, `ApiErrorHandler`, `<Operation>RequestDto`, `<Entity>ResponseDto`, `<Entity>Mapper`, `<Entity>Repository`. These are planned names, not implemented classes.

## Complete Java boundary template (uncompiled future reference)
```java
package com.example.ltud.data.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public final class ApiResponse<T> {
    private final boolean success;
    @Nullable private final String code;
    @Nullable private final String message;
    @Nullable private final T data;
    @Nullable private final Object errors;
    @Nullable private final Object meta;

    public ApiResponse(boolean success, @Nullable String code, @Nullable String message,
                       @Nullable T data, @Nullable Object errors, @Nullable Object meta) {
        this.success = success;
        this.code = code;
        this.message = message;
        this.data = data;
        this.errors = errors;
        this.meta = meta;
    }
    public boolean isSuccess() { return success; }
    @Nullable public String getCode() { return code; }
    @Nullable public String getMessage() { return message; }
    @Nullable public T getData() { return data; }
    @Nullable public Object getErrors() { return errors; }
    @Nullable public Object getMeta() { return meta; }
}
```
This illustrates the documented six keys only. `errors`/`meta` require precise serializer types once JSON shapes are confirmed; do not copy this into production without a real serializer and endpoint tests. `ApiResponse` is the wire envelope; `ApiResult` is the data operation outcome; `UiState` is display state.

## Sequence and use
Confirm exact route, method, fields, nullability, errors, and authorization. Choose one shared Retrofit/HTTP/JSON stack only when needed and approved; configure a central base URL. Use service methods for contracted endpoints, explicit snake_case DTO mappings, and mapper conversion to domain/local data. `created_at` is epoch milliseconds. Repository executes asynchronously, maps transport/HTTP/application failures to typed results, and posts results to UI state; UI never calls service directly. Preserve omitted vs explicit-null PATCH semantics. Do not invent auth, AI, JWT, or retry behavior. Correct: current contracted user CRUD with fake-server tests. Wrong: interpreting `POST /users` as registration or treating HTTP 200 with `success=false` as success. Exceptions require a documented contract decision. Check fixtures for success/error/nullable/pagination, offline, malformed bodies, and main-thread callback delivery before completion.
