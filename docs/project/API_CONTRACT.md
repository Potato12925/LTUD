# Backend REST API v1 (current user-provided contract)

This document records the Backend facts supplied by the user on 5 December 2026. It is the source of truth for Android integration until the Backend contract is explicitly updated. The Android integration itself is not verified as implemented. Do not access or assume a separate Backend repository.

## Runtime and base URL

- Backend: Flask REST API using JSON.
- Android Emulator base URL: `http://10.0.2.2:5000/api/v1`.
- A physical device must use the reachable IP address of the computer running Backend. Configure the URL in one central Android configuration source; never repeat or concatenate a host/base URL separately in endpoint methods.
- Endpoint paths below are relative to the base URL. Do not add another `/api/v1` prefix.
- This HTTP URL is for local development. Use HTTPS before exposing the app or Backend beyond the development network; do not weaken TLS validation or enable unrestricted cleartext traffic.
- The current Backend API does not require JWT and has no login or registration endpoints. Do not attach a fabricated Bearer token or infer an authentication flow.
- POST and PATCH requests use `Content-Type: application/json`. Responses are JSON. Do not send multipart unless a future endpoint contract explicitly requires it.

## Current endpoints

| Method and relative path | Known contract |
|---|---|
| `GET /health` | `data.status` is `"healthy"` and `data.version` is returned on success. Version type is not specified here. |
| `GET /health/database` | `data.connected` is `true` on success. |
| `GET /users?page=1&limit=20` | Paginated user list. `limit` must be from 1 through 100. Treat the shown query as an example; do not infer other defaults or page constraints. |
| `POST /users` | Creates a user. `id` and `full_name` are required. `auth_provider` defaults to `GUEST`. Other profile fields may be null. No additional validation, identifier type, or success status is specified here. |
| `GET /users/{user_id}` | Returns the user for the supplied ID. Keep the ID opaque; its type/format is unspecified. |
| `PATCH /users/{user_id}` | Partial update. Only `full_name`, `email`, `avatar_url`, `university`, and `major` are updateable; include at least one supported field. |
| `DELETE /users/{user_id}` | Deletes the specified user. Do not infer cascade, local-data, or retry behavior. |

User JSON field names are `id`, `full_name`, `email`, `avatar_url`, `university`, `major`, `auth_provider`, and `created_at`. `created_at` currently uses epoch milliseconds (Long), not ISO 8601. Optional/profile fields may be null as described above. Preserve snake_case wire names even if Java DTO property names use camelCase. Other scalar types and the ID format are not stated here; do not infer them where a concrete type is required.

For PATCH, preserve the distinction between an omitted field and an explicit JSON `null`. The Backend contract does not currently say whether null clears a value or is rejected/ignored; do not send null to clear a field until that behavior is confirmed. Do not send `id`, `auth_provider`, or `created_at` in PATCH.

## Response envelope

Every current JSON response uses all six envelope fields:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "Success",
  "data": null,
  "errors": null,
  "meta": null
}
```

- `data` may be an object, array, or null. Health and user endpoint data follow the endpoint contract above; do not treat the example's `null` as the shape for every operation.
- `errors` contains error detail or null. Its nested schema is not specified; retain/parse it without assuming a list or field structure.
- `meta` may be null. For user-list pagination, `meta.pagination` contains `page`, `limit`, `total_items`, `total_pages`, `has_next`, and `has_previous`. Do not assume metadata fields beyond these.
- On failure, `success` is false, `data` is null, and `meta` is null. The six envelope keys remain part of the response format.
- Determine failure using both HTTP status and machine-readable `code`, never the human-readable `message`.

Known error status/code pairs:

| HTTP status | `code` | Handling guidance |
|---:|---|---|
| 422 | `VALIDATION_ERROR` | Map available field-level details when their shape is known; otherwise show a localized general validation error. |
| 404 | `USER_NOT_FOUND` | Surface a not-found result; do not convert it to an empty user. |
| 409 | `USER_ALREADY_EXISTS`, `EMAIL_ALREADY_EXISTS` | Report a conflict; do not guess which field unless structured `errors` identifies it. |
| 503 | `DATABASE_UNAVAILABLE` | Surface temporary unavailability and offer an explicit retry where appropriate. |

Other status/code combinations, field-level error schema, successful HTTP status codes, and endpoint-specific response payloads not stated above remain unspecified. Parse an envelope when present, but preserve the HTTP status and handle malformed or empty error bodies without crashing.

## Contract boundaries and documented differences

- This current contract supersedes prior documentation that described Spring Boot, a JWT-protected Backend, `/auth/*`, `/users/me`, PUT profile updates, Gemini proxy routes, multipart upload, camelCase wire fields, and AI-specific error codes. Those routes and behaviors are not available under the information supplied for the current Backend; do not call or implement them without a new explicit contract.
- Earlier docs recorded SQL Server as the Backend database. The current Backend information confirms Flask but does not specify its database, so SQL Server must not be treated as verified current configuration.
- Product requirements for login, registration, scanning/AI, diagnostics, tutor, and study remain product/UI designs. Backend endpoints, payloads, response shapes, auth, and retry semantics for those features are unresolved. Do not invent them or present mock results as Backend data.
- Update this contract and related decisions when the user supplies an approved Backend change. Examples are not permission to create new endpoints or alter database/API schemas.
