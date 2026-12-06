# Repository pattern: instructions for a coding agent

## Apply this pattern
Add `data/repository/<Entity>Repository.java` when a requested feature needs DAO access, background work, transactions, or local/remote coordination. A repository is the UI-facing data boundary; it is not a second place to render screen state or define SQLite schema. Inspect source/catalog before assuming a repository exists. Read `DAO_PATTERN.md`, `DATA.md`, and `API_CLIENT_PATTERN.md` plus `API_CONTRACT.md` if networking is involved.

## Decide the interface from the feature
1. List the exact user operations and their inputs/outputs (for example `listForUser(userId)`, `create(userId, input)`, `delete(userId, id)`). Include ownership IDs in each operation. Define what a missing row, validation failure, constraint error, and offline state return. Do not invent a generic repository API without consumers.
2. Inject the entity DAOs, shared remote service/client, and an application-scoped executor as required. Use application context only when needed. Check for an existing shared executor before adding one; never construct a network client or executor per repository operation.
3. Execute SQLite/file/network work off main. Deliver immutable domain results on main or expose a lifecycle-aware observable if already adopted. The screen/ViewModel is responsible for ignoring callbacks after destruction or a newer request.
4. If one user operation writes multiple tables, begin one transaction on a writable database, pass that database into each DAO, set successful only after every check/write passes, and always end it in `finally`. Return success only after commit.

## Asynchronous mechanism (uncompiled future reference)
```java
public void loadSubjects(String userId, Consumer<List<Subject>> onSuccess,
                         Consumer<Exception> onFailure) {
    diskExecutor.execute(() -> {
        try {
            List<Subject> subjects = subjectDao.listForUser(userId);
            mainHandler.post(() -> onSuccess.accept(subjects));
        } catch (SQLiteException error) {
            mainHandler.post(() -> onFailure.accept(error));
        }
    });
}
```
In real code, prefer one explicit result type if several operations share the same error handling. The sample assumes future `Subject`, DAO, executor, and handler; it has not been compiled. Do not pass a live Cursor or database handle across the callback.

## Local-first and failure behavior
- Read saved data locally when offline. Network/AI calls, when approved, live behind `data/remote` and must not overwrite local IDs/mastery or fabricate responses. Keep DTOs separate from DB models.
- Call only endpoints and send only fields in `API_CONTRACT.md`. Auth endpoints have endpoint-specific Bearer rules; do not attach tokens to public requests or invent other behavior. Keep HTTP status and response `code` in remote failures; map known API errors without branching on human-readable `message`.
- Treat transport failures (offline/timeout), HTTP failures, and malformed/empty response bodies as distinct failures. Do not report remote success when parsing failed. Do not retry mutating operations unless their retry safety is explicitly contracted.
- Use one centrally configured base URL and the shared client/serializer from `data/remote`; endpoint paths stay relative. POST/PATCH JSON bodies use `application/json`.
- Validate requested owner/subject relationships before mutations. Surface actionable failures rather than empty success or silent retries. For DB-plus-file deletion, commit scoped DB changes first and recover orphaned file cleanup separately.
- Never retain an Activity/Fragment or create a thread pool per click. Keep callbacks bounded; prevent duplicate writes and stale results at the caller.

## Verify the boundary
Test success, missing/foreign IDs, constraint failure, transaction rollback, offline read, and callback thread with the smallest practical tests. Check that the UI contains no SQL and that no success state appears before commit. Update STATUS only with observed results.

