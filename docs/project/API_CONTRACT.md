# Backend REST API v1 (current user-provided contract)

This document combines the 5 December 2026 Flask user-API brief with the auth handoff confirmed by the user on 6 December 2026 as its replacement for the earlier no-auth boundary. Android integration and live Backend availability require separate verification. Do not assume a separate Backend repository.

## Runtime and base URL

- Backend: Flask REST API using JSON.
- Android Emulator base URL: `http://10.0.2.2:5000/api/v1`.
- A physical device must use the reachable IP address of the computer running Backend. Configure the URL in one central Android configuration source; never repeat or concatenate a host/base URL separately in endpoint methods.
- Endpoint paths below are relative to the base URL. Do not add another `/api/v1` prefix.
- This HTTP URL is for local development. Use HTTPS before exposing the app or Backend beyond the development network; do not weaken TLS validation or enable unrestricted cleartext traffic.
- `/auth/me` and `/auth/logout` require an access Bearer token; `/auth/refresh` requires a refresh Bearer token. Public auth operations send no Bearer token.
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

## Authentication endpoints (6 December handoff)

The user confirmed this handoff replaces the earlier statement that `/auth/*` and JWT were unavailable. These relative paths use the base URL above; do not duplicate `/api/v1`. Google/OAuth and social login remain outside the contract. Email OTP delivery is handled by Backend, not Android.

| Method/path | Request | Success status/code and data |
|---|---|---|
| `POST /auth/register` | `full_name`, normalized `email`, unchanged `password`, nullable `university`, nullable `major` | 202 `OTP_SENT`: `challenge_id`, `expires_in`, `resend_after`; account not yet created |
| `POST /auth/register/verify` | `challenge_id`, six-digit string `otp` | 201 `REGISTER_SUCCESS`: `user`; no session |
| `POST /auth/otp/resend` | `challenge_id` | 202 `OTP_SENT`: new `challenge_id`, `expires_in`, `resend_after` |
| `POST /auth/login` | `email`, `password` | 200 `LOGIN_SUCCESS`: `user`, `access_token`, `refresh_token`, `token_type` (`Bearer`), `expires_in`, `refresh_expires_in` |
| `GET /auth/me` | access Bearer | 200 `SUCCESS`: `user` |
| `POST /auth/refresh` | refresh Bearer; no body | 200 `TOKEN_REFRESHED`: new access and refresh token pair with TTLs |
| `POST /auth/logout` | access Bearer; no body | 200 `LOGOUT_SUCCESS`: null data; revokes current session |
| `POST /auth/password/forgot` | normalized `email` | 202 `PASSWORD_RESET_REQUESTED`: `challenge_id`, `expires_in`, `resend_after`; does not reveal account existence |
| `POST /auth/password/verify` | `challenge_id`, six-digit string `otp` | 200 `OTP_VERIFIED`: short-lived single-use `reset_token`, `expires_in` |
| `POST /auth/password/reset` | `reset_token`, `new_password` | 200 `PASSWORD_RESET_SUCCESS`: null data; revokes sessions |

- The 7 December registration handoff requires `full_name` as before, email trimmed and lowercased, and password unchanged with 8–128 Unicode characters and at most 1024 UTF-8 bytes. No other password complexity rule is specified as a Backend constraint. `university` and `major` are optional nullable strings, each trimmed to at most 255 characters; blank values become JSON null. Unicode is supported. Do not truncate inputs. Send these fields only with the initial registration request; verification and resend continue sending only their documented challenge/OTP fields. Backend retains pending registration data across resend.
- Login and refresh default TTLs are 900 and 604800 seconds if omitted; use returned positive values when present. Registration and resend challenge TTL/cooldown, and reset grant TTL, come from each response.
- The safe `user` object returned by registration verification, login, and `/auth/me` uses the user field names in the section above, including nullable or absent `university` and `major`; `id` is opaque. Preserve absent fields when refreshing the account-specific local profile cache; explicit null clears the corresponding cached value. Registration verification does not create an authenticated session.
- Registration errors include `OTP_INVALID`, `OTP_EXPIRED`, `OTP_ALREADY_USED`, `OTP_ATTEMPTS_EXCEEDED`, `EMAIL_ALREADY_EXISTS`, and `RATE_LIMITED` where applicable. Login uses 401 `INVALID_CREDENTIALS`; 401 protected-session codes include `UNAUTHORIZED`, `TOKEN_EXPIRED`, and `TOKEN_REVOKED`. 422 `VALIDATION_ERROR` may carry a field-to-string-list map. 429 may include `Retry-After`. The handoff does not enumerate reset-token failure codes or all status/code pairs; handle unknown codes generically.
- Never reuse an old challenge after successful resend or a rotated refresh token. Retry a protected request at most once after eligible refresh; only replay a request known safe to repeat. Clear local session on definitive revocation, but retain it on transient transport failure.

Known error status/code pairs:

| HTTP status | `code` | Handling guidance |
|---:|---|---|
| 422 | `VALIDATION_ERROR` | Map available field-level details when their shape is known; otherwise show a localized general validation error. |
| 404 | `USER_NOT_FOUND` | Surface a not-found result; do not convert it to an empty user. |
| 409 | `USER_ALREADY_EXISTS`, `EMAIL_ALREADY_EXISTS` | Report a conflict; do not guess which field unless structured `errors` identifies it. |
| 503 | `DATABASE_UNAVAILABLE` | Surface temporary unavailability and offer an explicit retry where appropriate. |

Other status/code combinations, field-level error schema, successful HTTP status codes, and endpoint-specific response payloads not stated above remain unspecified. Parse an envelope when present, but preserve the HTTP status and handle malformed or empty error bodies without crashing.

## Contract boundaries and documented differences

- Integrated authenticated Flask endpoints (`GET/PUT /users/me`, `GET/POST/PUT/DELETE /subjects`, `POST/GET /flashcards`, `GET /reviews/due`, `POST /reviews/{id}/submit`, `GET /analytics/overview`, and `GET /search`) under `/api/v1` via `AuthRepository.executeAuthorized(...)`, `ProfileRepository`, `SubjectRepository`, `FlashcardRepository`, `AnalyticsRepository`, and `data/remote/dto/*`. All wired screens keep Guest Mode / offline fallback behavior intact when no authenticated session is active.
- Scanning/AI document extraction, knowledge-graph persistence, diagnostics, tutor chat, and micro-session routes remain UI-only until Backend endpoints are supplied and verified.
- Update this contract and related decisions when the user supplies an approved Backend change. Examples are not permission to create new endpoints or alter database/API schemas.
