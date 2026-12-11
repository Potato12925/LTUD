# Project status

## Feature API integration (Profile, Subjects, Flashcards, SM-2, Analytics, Search) — 7 December 2026 (compile/unit/lint verified)

- Connected authenticated Flask APIs under `/api/v1` via shared `AuthRepository.executeAuthorized(...)` (single-flight refresh + retry on `TOKEN_EXPIRED`), DTOs in `data/remote/dto/`, and four repositories (`ProfileRepository`, `SubjectRepository`, `FlashcardRepository`, `AnalyticsRepository`).
- Wired `GET/PUT /users/me` into `ProfileActivity` and `EditProfileActivity`; `GET/POST/PUT/DELETE /subjects` into `HomeFragment`, `SubjectsFragment`, and `SubjectFormDialog`; `POST/GET /flashcards`, `GET /reviews/due`, and `POST /reviews/{id}/submit` into `CreateFlashcardFragment`, `SpacedRepetitionFragment`, and `SpacedReviewSessionDialog`; and `GET /analytics/overview` + `GET /search` into `ReviewAnalyticsFragment`, `ProfileActivity`, and `GlobalSearchDialog`. Guest Mode and offline preview data remain intact when no session is active.
- `:app:assembleDebug`, `:app:testDebugUnitTest` (49/49 tests passed across suites including `RemoteSubjectsFilterTest` and `AuthErrorTextTest`), `:app:lintDebug` (0 errors, 0 new warnings), and `:app:assembleDebugAndroidTest` (including `BackendDtoAndSyncInstrumentedTest`) passed offline. Live emulator/backend end-to-end flows remain for manual/device execution.

## Registration contract update — 7 December 2026 (local implementation verified)

- Split the former combined register input into a university dropdown/free-text field and a separate major text field with the existing auth field styling. Both fields are optional, trimmed, checked to 255 Unicode characters, and sent as distinct nullable JSON fields on the initial registration request. Email normalization remains in `AuthRepository`; password acceptance now counts Unicode code points and enforces the 1024-byte UTF-8 limit without changing password content. Server `VALIDATION_ERROR` field keys map to the corresponding form inputs.
- Login and `/auth/me` update the account-scoped profile cache from safe user `university` and `major` fields, preserving missing values and clearing explicit nulls. The profile display no longer substitutes sample school/major data for an authenticated account with no affiliation. Registration verification and OTP resend still send only challenge/OTP data and do not create a session.
- `:app:compileDebugJavaWithJavac`, `:app:testDebugUnitTest` (47 tests, 0 failures), and `:app:compileDebugAndroidTestJavaWithJavac` passed offline. Instrumented fake-server tests were compiled but not run, and real Backend registration/OTP/profile behavior and device UI remain for manual testing.

## Android 17 local Backend connection — 6 December 2026

- Diagnosed the login timeout on the Pixel_7 Android 17 emulator: the app targets SDK 37 and lacked runtime `ACCESS_LOCAL_NETWORK`. A live `ApiClient` GET `/health` timed out at TCP connect before permission; the same test returned HTTP 200 and healthy data after granting it. The host's GET health and POST login validation responses were reachable, and the emulator app had INTERNET with no global proxy.
- Declared `ACCESS_LOCAL_NETWORK` for debug builds and request it once when an Activity resumes for the configured local Backend. Added phase and elapsed-time Logcat diagnostics in `ApiClient` without logging request bodies, credentials, or tokens. Kept base URL and timeouts unchanged.
- Verified debug install, four focused transport instrumented tests, permission prompt after revoke, and a successful app-UID TCP connection after granting through the prompt. A real login with an account was not tested. Automatic session restoration can start before the permission prompt on a cold launch; a transient failure then routes to login without clearing the stored session.

## Auth API integration — 6 December 2026 (partial, live behavior unverified)

- User confirmed that the supplied ten-endpoint auth handoff replaces the earlier no-auth boundary and corrected the password minimum to 8 characters (maximum 128). `API_CONTRACT.md` and ADR-011 now record this; existing user CRUD remains documented. Local Backend health returned HTTP 200; OPTIONS returned the documented method for all ten auth routes, and unauthenticated `GET /auth/me` returned 401 `UNAUTHORIZED`. Success payloads and unlisted error codes were not verified.
- Added shared platform HTTP/JSON transport, async `AuthRepository`, Keystore-encrypted access/refresh token pair, single-flight refresh for `/auth/me`, guarded session restoration, local-first logout cleanup, and account-scoped profile cache. Public auth requests omit Bearer tokens; the refresh token is used only for refresh.
- Connected manual registration, registration OTP verification/resend, login, forgot-password OTP, reset-password, current-user retrieval, refresh, and logout. Added minimal OTP and reset screens; preserved Google controls, guest entry, and unrelated screens. Registration's university/major field remains visible but is not sent by the documented register API.
- Adjusted only auth-related copy needed for actual OTP behavior (recovery CTA, server-driven expiry note, password error) and disabled saved UI state for password/OTP inputs. Emulator HTTP is scoped to debug network security; release needs an HTTPS endpoint before deployment.
- `:app:compileDebugJavaWithJavac`, `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:app:lintDebug` passed with Android Studio JDK 25 and offline Gradle. The first lint run found a missing `includeSubdomains` attribute in the new debug network config; it was fixed and lint reran successfully. On Pixel_7 AVD, 14 new focused instrumentation tests passed for transport, OTP state, repository flows/concurrency, secure token-pair storage, and OTP/reset screen launch. A full device run before the last auth test addition had 3 unrelated pre-existing test failures (`CoreBaseAdapterTest` theme context, `SharedNavigationUiTest` assertion, `WelcomeActivityTest` missing `FLAG_ACTIVITY_NEW_TASK`); the auth tests passed. Real account/OTP delivery, server-side rotation/revocation, and complete manual UI navigation were not tested.

## Resource Directory Reorganization & Cleanup — 6 December 2026

- Audited and reorganized `app/src/main/res/` without changing UI appearance or application logic:
  - Consolidated 13 duplicate drawables (`bg_circle_primary`, `bg_rounded_12_primary`, `bg_circle_pill_blue`, `bg_pill_blue_tint`, `bg_card_subtle_16`, `bg_dot_mastered`, `bg_pill_mint`, `bg_card_panel_8`, `ic_filter_tune` + `app:tint`, and `img_avatar_student` replacing `ic_student_avatar.png`).
  - Renamed all 15 opaque Figma-hash PNGs (`ic_auth_<hash>.png` -> descriptive `ic_auth_*.png`), standardized welcome PNG prefixes (`img_welcome_*.png`), removed redundant `lg_` prefixes on shared drawables and `color/selector_bottom_nav_item.xml`, aligned profile-edit drawables (`bg_profile_edit_*`, `ic_profile_edit_*`), and renamed `dialog_home_graph_fullscreen.xml` -> `dialog_graph_fullscreen.xml` and `item_weak_concept.xml` -> `item_review_weak_concept.xml`.
  - Replaced raw HEX values in UI vector drawables (`ic_welcome_*`, `ic_close`, `ic_fullscreen`, `ic_recenter`, `ic_zoom_in`, `ic_zoom_out`) with `@color/*` and `@android:color/transparent`.
  - Consolidated `values/dimens.xml` (10 -> 7), deduplicated identical `(light, dark)` tokens and regrouped `values/colors.xml` + `values-night/colors.xml` (172 -> 160), moved `ShapeAppearance.LearnGraph.Circle` from `themes.xml` to `styles.xml`, and removed 2 unused strings (`auth_error_password_short`, `auth_provider_unavailable`) in both `values/strings.xml` and `values-en/strings.xml`.
- Verified `.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --offline` (`BUILD SUCCESSFUL`; 46/46 unit tests passed across 14 suites, `lintDebug` 0 errors / 55 warnings with 0 `UnusedResources`). Device/emulator UI checks were not run.

## Auth Enhancements, Biometric Gate, Guest Isolation & EN Localization — 6 December 2026

- Implemented reusable email validation (`AuthFormValidator.bindEmailValidation`) on blur, live-clear, and submit across `LoginActivity`, `RegisterActivity`, and `ForgotPasswordActivity`.
- Implemented `PasswordVisibilityHelper` (eye/eye-off icon toggle preserving input and cursor position) and the dynamic 5-rule password checklist (`AuthFormValidator.evaluatePasswordChecklist` + `RegisterActivity`).
- Added `AuthSessionStore` (Android Keystore AES-GCM encrypted token storage) and `BiometricAuthHelper` (`BiometricPrompt` / `BiometricManager` capability checks, lockout/enrollment/cancellation handling, Settings toggle in `ProfileActivity`, and strict bound-credential gate).
- Isolated Guest Mode (`AppPreferences.GUEST_DISPLAY_NAME = "John Doe"`, `guest_local` ID, separate guest profile keys), added `InstitutionDomainPolicy` + `GoogleEduAuthManager` (configurable Workspace domain allowlist & trusted `hd`/`email_verified` validation), and added English localization (`values-en/strings.xml` + `LocaleHelper` + Settings language picker).

## Welcome, Auth Logo & 2D Knowledge Graph Migration — 6 December 2026

- Updated Welcome & Onboarding (`activity_welcome.xml`, `WelcomeActivity.java`, `strings.xml`): removed all `AI 2.0` and `LG` badge references, integrated the exported Figma `LearnGraph/Logo` vector mark (`ic_learngraph_logo_mark.xml` + `bg_learngraph_logo.xml`), and replaced `KnowledgeOrbView` with the 2D Obsidian-style `KnowledgeGraph2DView` preview.
- Updated Authentication UI (`activity_login.xml`, `LoginActivity.java`, `activity_register.xml`, `RegisterActivity.java`, `component_auth_topbar.xml`, `component_app_header.xml`): integrated the new LearnGraph AI logo across Login, Register, Forgot Password, and `AppHeaderView`; removed GitHub, Apple, and M365 social buttons so Google (`Tiếp tục với Google` + `Edu .edu.vn`) is the sole social login option.
- Replaced 3D Knowledge Graph (`KnowledgeGraph3DView`, `KnowledgeOrbView` deleted) with `KnowledgeGraphData`, `GraphLayoutEngine`, and `KnowledgeGraph2DView` across `HomeFragment`, `KnowledgeGraphFragment`, `KnowledgeGraphFullscreenDialog`, `MockHomeMiniGraphData`, `MockKnowledgeGraphData`, and `WelcomeActivity`. Added `GraphLayoutEngineTest` (3 unit tests + benchmark) and verified `assembleDebug`, `testDebugUnitTest` (32/32 passed across 10 suites), `lintDebug` (0 `UnusedResources`), and `assembleDebugAndroidTest` (`BUILD SUCCESSFUL`). Device/emulator visual and instrumented runs were not performed (`adb` unavailable).

## Shared ViewBinding and RecyclerView foundation — 5 December 2026

- Enabled ViewBinding and declared RecyclerView directly. Added `BaseActivity`, `BaseFragment`, RecyclerView `BaseAdapter`, `OnItemClickListener`, and `UiState`. Migrated only `ForgotPasswordActivity` and `SpacedRepetitionFragment`; the existing Tutor adapter remains independent for multiple view types.
- Updated core catalog, architecture rules, and coding patterns. No backend client or schema change was made. `:app:assembleDebug`, `:app:testDebugUnitTest` (including two `UiStateTest` cases), and `:app:lintDebug` passed after removing a pre-existing UTF-8 BOM from `fragment_home.xml` that ViewBinding's resource parser rejected. Added `CoreBaseAdapterTest` as an instrumented test without a production fake adapter; its APK was built, but no device run was performed. Lint reported warnings; device lifecycle and visual checks remain user testing.

## Backend API contract and integration guidance — 5 December 2026

- Updated the documented current Backend contract from the user-provided Flask REST/JSON specification: centralized `/api/v1` base URL, no JWT/login/register API, current health and user CRUD endpoints, six-field response envelope, pagination metadata, error codes, snake_case user fields, and epoch-millisecond `created_at`.
- Added API client/repository integration rules for shared networking and serialization, generic response DTOs, nullability/PATCH semantics, pagination, HTTP and transport errors, and retry boundaries. Superseded the former Spring Boot/JWT/API assumptions in the docs; kept AI/auth product features marked as future/unavailable.
- Documentation only. No Android networking source or dependency was added. The checked Gradle files contain no HTTP client/JSON serializer, and source search found no current API client; Backend connectivity remains unimplemented and runtime behavior was not tested.

## Codebase-wide Clean Code refactoring — 5 December 2026

- Removed dead/superseded code and orphaned resources: deleted `ProfilePlaceholderFragment.java`, `fragment_profile_placeholder.xml`, `MainActivity.replayWelcome()`, `ExampleUnitTest.java`, 7 unused drawables (`bg_lg_avatar_circle`, `bg_lg_dot_primary`, `ic_check_circle_outline`, `ic_nav_graph`, `ic_nav_library`, `ic_nav_tutor`, `ic_welcome_arrow_right`), 13 unused color tokens (light & night), 25 unused strings, and unused Fragment `root` fields; relocated `welcome_socratic_tutor.png` and `welcome_study_roadmap.png` to `drawable-nodpi/`.
- Consolidated duplicated UI utilities in `core/ui`: extended `SystemBarInsets` (`applyBottomBarPadding`, `applyBottomEndMargin`) and `FormValidator` (`getRawText`), extracted `SimpleTextWatcher` and `TextSpanHelper`, deduplicated `AppHeaderView` text/visibility binding, and added `MainActivity.withHost(...)` / `MainActivity.showPreviewNotice(...)` + `openSubFragment(...)`.
- Refactored feature complexity and Clean Code smells: moved password strength evaluation (`PasswordStrength`, `PasswordEvaluation`, `passwordsMatch`) to `AuthFormValidator`; replaced multi-argument/flag builders in `ReviewAnalyticsFragment` (`DueCardSpec`, `StreakDayState`) and `SubjectsFragment` (`SubjectStats`, `SubjectVisualStyle`, `SlideRowSpec`, `SubjectCardBinder`, testable `filterAndSortSubjects`); decomposed `KnowledgeGraph3DView.onDraw` and `ProfileAvatarStorage.copyAndDownscaleToStaging`; moved API-31 XML `clipToOutline` calls to Java `setClipToOutline(true)` for minSdk 24 compatibility.
- Expanded automated tests (`AuthFormValidatorTest`, `AppPreferencesTest`, `SubjectsFilterTest`, `SharedInfrastructureTest`) and verified `.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --offline` passed (`BUILD SUCCESSFUL`; 27/27 JVM unit tests passed across 8 suites, 0 failed, 0 skipped; 0 `UnusedResources`, `HardcodedText`, `UnusedAttribute`, `RtlSymmetry`, `DisableBaselineAlignment`, `Autofill`, `IconLocation`, and `Typography*` lint issues). Device/emulator visual checks and `connectedDebugAndroidTest` were not run (`adb` unavailable).

## Reusable Header & Bottom Navigation unification — 3 December 2026

- Added `core/components/AppHeaderView.java` (`component_app_header.xml`, `bg_lg_pill_touch_target.xml`, `values/attrs.xml`) as a pure-UI configurable top header supporting back button vs. brand icon, overline/title/subtitle, optional pill badge/picker (with `48dp` touch target), icon or text action button, circular avatar via `AvatarBinder`, bottom divider, detach tag cleanup, and `applyTopBarInsets()`.
- Added `component_bottom_nav.xml` and `feature/home/BottomNavHelper.java` (`bindProfileActivity`, `bindSectionSubActivity`, `bindSecondaryProfileAvatar`, `bindFragmentProfileAvatar`) to share bottom navigation layout, tab-reselection routing, and `MainActivity.createTabIntent(...)` navigation across `MainActivity`, `ProfileActivity`, and `AiTutorChatActivity`. Removed legacy `MainActivity.EXTRA_SELECTED_TAB` and orphaned header/nav resources.
- Migrated `ProfileActivity`, `EditProfileActivity`, `SlideScannerActivity`, `AiTutorChatActivity`, `MicroSessionActivity`, `HomeFragment`, `SubjectsFragment`, `KnowledgeGraphFragment`, `ReviewAnalyticsFragment`, `CreateFlashcardFragment`, and `SpacedRepetitionFragment` to `AppHeaderView` and lifecycle-driven `ProfileAvatarStorage.bindHeaderOnResume()`.
- Added `BottomNavHelperTest` (3 unit tests) and `SharedNavigationUiTest` (2 instrumented tests). Verified `.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --offline` passed (`BUILD SUCCESSFUL`; 20/20 JVM unit tests passed across 7 test suites, 0 failed, 0 skipped; 0 lint warnings on all new/updated header and bottom-nav components). Device/emulator visual inspection and `connectedDebugAndroidTest` were not run.

## Profile & Settings UI implementation — 3 December 2026

- Implemented Figma section `05. Hồ sơ & Cài đặt (Profile & Settings)` (`3:2079` and `3:2014`) in `feature/profile/ProfileActivity.java` (`activity_profile.xml`) and `feature/profile/EditProfileActivity.java` (`activity_edit_profile.xml`), registered in `AndroidManifest.xml` with `exported="false"`, and wired from `MainActivity` (`nav_profile` and header avatar).
- Added DayNight color tokens, Vietnamese string/plurals resources, and vector/shape drawables matching the Figma design; added `LearnGraphApplication` and `ThemeModeHelper` so saved Dark Mode applies across all Activities; extended `AppPreferences`, `SystemBarInsets`, and `ProfileAvatarStorage` for local profile fields, settings toggles, daily goal selection, and staged internal-storage avatar updates.
- Profile statistics (`14 ngày`, `78%`, `124`) and offline sync status remain local UI baseline values until backend/DAO synchronization is implemented.
- Verified `.\gradlew.bat assembleDebug testDebugUnitTest lintDebug --offline` passed (11/11 unit tests passed, 0 failed, 0 skipped). Device/emulator visual inspection and `connectedDebugAndroidTest` were not run.

## AI Tutor Entry Points (Figma & Android UI) — 3 December 2026

- Updated Figma (`LearnGraph-AI-App-UI-UX`, fileKey `npND9pJ69j6Gvo5QNbQS58`) and verified visually via `get_screenshot`:
  - Added Quick Action Row `Hỏi AI Tutor Socratic` on Home (`3:601`).
  - Fixed the horizontal overlap between `Hỏi AI Tutor` (`3:1952`) and `M3 - Học ngay →` (`2009:803`) on Knowledge Graph (`3:1805`).
  - Added the 2-button quick action row (`Tạo Flashcard` / `Hỏi AI Tutor`) under `Hôm nay cần ôn` on Review & Analytics (`3:824`).
- Updated Android UI and navigation to match Figma:
  - Added `cardQuickTutor` (`Hỏi AI Tutor Socratic`) in `fragment_home.xml` / `HomeFragment.java` launching `AiTutorChatActivity`, and wired `btnStartPath` (`Bắt đầu học`) to `MicroSessionActivity`.
  - Wired `btnAskAiTutor` (`Hỏi AI Tutor`) → `AiTutorChatActivity` and `btnStudyNow` (`Học ngay →`) → `MicroSessionActivity` in `KnowledgeGraphFragment.java`.
  - Updated `fragment_review_analytics.xml` / `ReviewAnalyticsFragment.java` with the 2-button quick row (`btnQuickCreateFlashcard` + `btnQuickAiTutor`) and wired `btnQuickAiTutor` and the `Lỗ hổng` card's `Vá kiến thức` CTA to `AiTutorChatActivity`.
  - Added `MainActivity.EXTRA_SELECTED_TAB` + `onNewIntent` / `openAiTutor()` / `openMicroSession()`, updated `AiTutorChatActivity` bottom nav to route back to `MainActivity` tabs, and added `MicroSessionActivity.EXTRA_FROM_TUTOR` so `Hỏi AI` opens `AiTutorChatActivity` when launched from Home or Knowledge Graph.
- Verified `.\gradlew.bat assembleDebug testDebugUnitTest lintDebug --offline` passed (`BUILD SUCCESSFUL`). Instrumented/device visual tests were not run.

## AI Tutor Chat & Micro-Session UI — 2 December 2026

- Implemented both screens from Figma section `04. AI Tutor & Phiên học Vi mô` (`7:5`: `3:457` and `3:1339`) in `feature/tutor` using a data-driven structure ready for backend integration:
  - **Models & Data boundary**: `feature/tutor/model/` (`TutorChatSession`, `TutorMessage`, `TutorCodeBlock`, `TutorMicroSessionLink`, `MicroSession`, `MicroSessionStep`, `MicroSessionPile`) and `feature/tutor/data/` (`TutorDataSource` + `LocalSampleTutorDataSource`). Replacing `LocalSampleTutorDataSource` with a remote repository requires no changes to the UI/adapter layer.
  - **AI Tutor Chat (`AiTutorChatActivity`, `AiTutorChatAdapter`)**: `RecyclerView` + `ListAdapter`/`DiffUtil` rendering `DATE_DIVIDER`, `USER`, and `AI` items (`item_tutor_date_divider.xml`, `item_tutor_user_message.xml`, `item_tutor_ai_message.xml`), optional tip callouts, code blocks, action buttons, micro-session CTA link, dynamic quick-prompt chips (`item_tutor_quick_prompt.xml`), and 4-tab Material 3 `BottomNavigationView`.
  - **Micro-Session (`MicroSessionActivity`)**: dynamically renders goal metadata, duration options (`item_micro_duration_option.xml`), segmented progress track, collapsible steps (`item_micro_step.xml`), visual pile cards (`item_micro_pile_card.xml`), and sticky bottom actions (`Hỏi AI` / `Tiếp tục bước ...`).
  - Registered both Activities (`exported="false"`) in `AndroidManifest.xml` and linked `AiTutorChatActivity` ↔ `MicroSessionActivity` via `EXTRA_MICRO_SESSION_ID`.
- Verified `.\gradlew.bat assembleDebug testDebugUnitTest lintDebug --offline` passed (`BUILD SUCCESSFUL`, 9 unit tests passed) after Clean Code refactoring, unit test additions, and rebase onto `master` on 3 December 2026. Instrumented/device visual tests were not run; AI chat messaging and audio/search actions remain UI-only until backend APIs are connected.

## Welcome visual cleanup — 2 December 2026

- Replaced the hand-built Socratic chat and roadmap preview layouts with the supplied static images `welcome_socratic_tutor.png` and `welcome_study_roadmap.png` in `activity_welcome.xml`; kept the first-step orb and shared welcome feature rows.
- Added a shared 24dp surface-colored outline to clip both preview images cleanly at the corners.
- Removed the opaque black canvas from the roadmap screenshot so the rounded card blends into the onboarding surface.
- Removed the preview-only route item/layouts, avatar, drawables, colors, strings, and Java step-binding code. The screenshots remain illustrative static content.
- Resource processing and Java compilation passed offline; no device visual review was performed.

## Figma Welcome & Auth UI + Entry Flow alignment — 2 December 2026

- Aligned all six screens in Figma section `01. Welcome & Xác thực` (`3:2`, `21:2`, `21:88`, `3:259`, `3:78`, `3:379`) across `feature/welcome` and `feature/auth` layouts, drawables, colors (light/night), styles, and strings:
  - Welcome (`activity_welcome.xml`, `view_welcome_socratic_preview.xml`, `view_welcome_roadmap_preview.xml`, `item_welcome_route_step.xml`, `item_welcome_feature.xml`): tonal pill `Bỏ qua` button with star icon, uniform `360dp` visual container height, `24dp` hero radius, `28x10dp` active pill dot indicator, `ic_welcome_socratic_avatar.png` + online dot and asymmetric chat bubbles for Socratic preview, M3 `LinearProgressIndicator` + green/indigo/gray numbered steps + outlined chips for Roadmap preview, `< Quay lại` chevron button, and underlined `Đăng nhập` link.
  - Auth (`component_auth_topbar.xml`, `activity_login.xml`, `activity_register.xml`, `activity_forgot_password.xml`): primary CTA buttons now include the Figma star-in-circle icon; Login matches `#EFF4FF` fields, `Xác thực` biometric pill, horizontal divider, `Edu Google / GitHub / Apple` row, and single-line footer; Register matches topbar school icon, mint badge sparkle, single `Trường đại học & Chuyên ngành` dropdown, `6dp` password strength meter + `check_circle` status + match check, highlighted terms spans, and white SSO cards; Forgot Password matches white sparkle badge, single-line footer, and optional email prefill from Login.
- Updated entry & auth navigation flow (`AppPreferences`, `WelcomeActivity`, `LoginActivity`, `ForgotPasswordActivity`, `MainActivity`):
  - Added `onboarding_completed` persistence in `AppPreferences` while preserving `learngraph_entry/guest_selected`.
  - First launch shows `WelcomeActivity`; completing step 3 (`Bắt đầu ngay →`) or tapping `Đã có tài khoản? Đăng nhập` marks onboarding completed and routes to `LoginActivity` (replaying from Guest `MainActivity` via `EXTRA_FORCE_SHOW` finishes cleanly back to `MainActivity`). Relaunch opens `MainActivity` if guest selected or `LoginActivity` if onboarding completed.
  - System back in `WelcomeActivity` steps back through slides 3 → 2 → 1 via `OnBackPressedCallback`. Explicit guest selection on `LoginActivity` enters `MainActivity` with `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`. `MainActivity` adds a `btnOpenLogin` action.
- Verified `.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest --offline` passed after final edits. Device/emulator visual inspection and `connectedDebugAndroidTest` were not run; auth submission and SSO/biometric actions remain UI-only (`auth_service_unavailable`) until backend contracts are implemented.

## Welcome onboarding alignment — 30 November 2026

- Compared the three onboarding frames in the connected Figma file using Figma MCP metadata and rendered screenshots. Kept the step 1 3D orb section intact as requested.
- Updated onboarding copy and feature rows to match the frames, added static Socratic chat and personalized-roadmap previews for steps 2 and 3, and aligned the shared header, indicators, and actions. Reused the existing local feature SVGs, theme colors, and Material controls.
- The primary CTA uses the exported Figma star-in-circle icon and the 200dp visual button width shown by the centered button content in the 358dp action frame.
- Feature icon backgrounds follow the requested lavender, mint, and peach palette in light mode, with darker DayNight variants.
- `:app:compileDebugJavaWithJavac --offline` and `git diff --check` passed. Device visual review and automated tests were not run; the chat and roadmap are static onboarding illustrations.

## Welcome feature icons — 30 November 2026

- Replaced welcome feature symbol glyphs with local SVG assets exported through the Figma edu MCP from the three onboarding frames. `WelcomeActivity` now binds image drawables for feature rows; the 3D orb view and its section were left unchanged.
- Drawable wiring and XML/resource validity checked by `compileDebugJavaWithJavac --offline`; visual device review was not performed.

## Activity initialization structure — 30 November 2026

- Reviewed all five production Activities. `WelcomeActivity` already separates view binding, text loading, listeners, and step rendering. Extracted `initViews()` and/or `setupListeners()` in `LoginActivity`, `RegisterActivity`, `ForgotPasswordActivity`, and `MainActivity` while preserving call order and behavior.
- Added the Activity `onCreate` grouping convention to `docs/rules/CODING_STYLE.md`. `compileDebugJavaWithJavac --offline` and `git diff --check` passed; device behavior was not checked.

## Auth UI implementation — 30 November 2026

- Added Figma-derived login, registration, and password-recovery screens in `feature/auth`, with Material 3 XML layouts, local Inter fonts, local icon assets, shared auth top bar/styles, and DayNight color resources. Welcome's login action now opens `LoginActivity`.
- Form inputs are empty by default; email/password/name/confirmation/terms errors are local and inline. Guest entry remains explicit. Social providers and help actions show unavailable feedback. No login, registration, OTP, recovery request, session, or backend call is simulated.
- Refined auth input layout after review on a Pixel_7 emulator: reduced the displayed email, lock, and password-eye glyphs with inset drawables; centered input text/hints vertically; and fixed the registration person icon tint. All three auth screens rendered and their input bounds/hints were inspected on device.
- `assembleDebug` and `lintDebug` passed after these refinements. This verifies screen rendering only; form submission still has no backend/session implementation.
- M0 auth remains **partial (UI only)**. The Figma mock's streak, sample credentials, and automatic sync claim were not imported as real user data. The recovery mock mixes OTP copy with a recovery-link CTA; backend behavior remains unresolved in `API_CONTRACT.md` and `DECISIONS.md`.

## Verified UI implementation — 01 December 2026

- Implemented the Home dashboard UI in `feature/home/MainActivity.java`, `feature/home/HomeMiniGraphView.java`, `res/layout/activity_main.xml`, `res/layout/item_home_subject.xml`, and `res/menu/menu_bottom_nav.xml` matching Figma section `7:3` (node `3:601`).
- Implemented the Slide Scanner & AI Extraction UI in `feature/scanner/SlideScannerActivity.java`, `res/layout/activity_slide_scanner.xml`, and `res/layout/item_scanner_concept_node.xml` (registered in `AndroidManifest.xml` with `exported="false"`) matching Figma section `7:3` (node `3:1138`).
- Downloaded Figma static PNGs (`img_avatar_student.png`, `img_slide_scan_preview.png`) into `res/drawable-nodpi/`; added light/dark color tokens in `values/colors.xml` and `values-night/colors.xml`, vector drawables, shape backgrounds, and Vietnamese string resources in `values/strings.xml`.
- Displayed sample UI data (greeting, streak, mini graph, recommended path, 3 followed subjects, 4 ConceptNodes, 2 ConceptEdges, and warning box) for layout fidelity. Gallery image selection via `ActivityResultContracts.GetContent` updates the slide preview; camera, crop, search, graph detail, study session, and AI backend services are not connected and report unavailability via `Snackbar`.
- `assembleDebug` and `lintDebug` passed (with `-Pandroid.overridePathCheck=true` due to non-ASCII characters in the Windows workspace path). `testDebugUnitTest` failed to launch `ExampleUnitTest` in this environment; device/emulator visual verification remains for the user.

## Verified Figma section 03 UI implementation — 30 November 2026

- Implemented the native Android (Java 11 + XML Views + Material 3) UI for all 5 frames in Figma section `7:4` (`LearnGraph-AI-App-UI-UX`):
  1. `SubjectsFragment` (`fragment_subjects.xml`, `item_subject_card.xml`, `item_subject_slide.xml`) with live search/sort filtering, subject selection, and 3-segment detail tabs.
  2. `KnowledgeGraphFragment` (`fragment_knowledge_graph.xml`, `KnowledgeGraphCanvasView.java`) with pan/pinch-zoom/recenter, status filter pills, 24-node interactive canvas, and dynamic selected-node diagnostic card.
  3. `ReviewAnalyticsFragment` (`fragment_review_analytics.xml`, `item_review_due_card.xml`, `item_weak_concept.xml`) with 7-day streak strip, due review cards, Ebbinghaus sparkline bars, weak concept rows, and cheat-sheet export banner.
  4. `CreateFlashcardFragment` (`fragment_create_flashcard.xml`) with AI banner, subject/difficulty `ChipGroup`s, outlined `TextInputLayout` validation, and SM-2/reverse switches.
  5. `SpacedRepetitionFragment` (`fragment_spaced_repetition.xml`) with SM-2 queue stats, `LinearProgressIndicator`, reminder switches/time chips, and upcoming schedule rows.
- Extended `MainActivity` (`activity_main.xml`, `menu_bottom_nav.xml`) with a 4-tab `BottomNavigationView` host (`HomeFragment`, `SubjectsFragment`, `ReviewAnalyticsFragment`, `ProfilePlaceholderFragment`) and navigation helpers, preserving `WelcomeActivity` and guest replay.
- Added `lg_*` light/dark color tokens in `values/colors.xml` and `values-night/colors.xml`, shared dimensions in `values/dimens.xml`, shared drawables (`bg_lg_*`), `component_lg_top_bar.xml`, and feature strings in `values/strings.xml`.
- **UI-only scope**: All 5 screens currently render sample/preview data and show inline `Snackbar` notices for unimplemented SQLite/AI/PDF actions; no database, repository, or backend API was added.
- `assembleDebug` and `lintDebug` passed (`BUILD SUCCESSFUL`) when invoked via `gradle-wrapper.jar` with `-Pandroid.overridePathCheck=true` (required because the Windows workspace path contains non-ASCII characters). `testDebugUnitTest` failed to start `ExampleUnitTest` in this environment (`Could not execute test class`), and device/emulator visual verification was not run.

## Verified implementation guidance — 28 November 2026

- Revised all nine `docs/patterns/` files as coding-agent procedures: each now directs when to reuse or create code, where it belongs, the implementation sequence, and the evidence to collect. Future examples remain explicitly uncompiled and absent from production source.
- Added nine reference patterns under `docs/patterns/` and task-based routing in `AGENTS.md`. They distinguish the implemented two-Activity entry flow and shared helpers from future SQLite, DAO, repository, adapter, Fragment, ViewModel, CRUD, and migration examples. No schema, dependency, or unused production class was added.
- Moved welcome orb outline clipping from the API 31-only XML attribute to `KnowledgeOrbView.setClipToOutline(true)` (available at the app's minSdk 24) and removed unused `black`/`white` resources. No visual change is intended; device visual comparison remains unverified.
- Added instrumented tests for guest choice persistence, repeat inset dispatch, and welcome Skip behavior. `assembleDebugAndroidTest` compiled them; they were not executed because `adb devices` found no connected device.
- `assembleDebug`, `testDebugUnitTest`, `lintDebug`, and `assembleDebugAndroidTest` passed. Lint now reports one AGP update advisory (9.3.3 versus 9.5.3); Gradle configuration was preserved. Documentation path and 300-line checks, plus `git diff --check`, passed.

## Verified text resources — 27 November 2026

- All current user-visible text in the welcome and guest-home screens, including dynamic step labels, accessibility descriptions, and layout preview text, is referenced from `app/src/main/res/values/strings.xml`. Related welcome copy uses string arrays; step labels use formatted strings. Internal preference and Intent keys remain in Java.
- `AGENTS.md`, `docs/rules/CODING_STYLE.md`, `docs/rules/DESIGN_SYSTEM.md`, and `docs/project/COMPONENT_CATALOG.md` now require string resources for one-use UI text as well as reused text.
- `assembleDebug` and `lintDebug` passed. Lint reported four unrelated warnings (welcome `clipToOutline` API level, AGP version, and two unused colors). Localization files for other languages and device-level visual checks are not present.

## Verified architecture — 27 November 2026

- Current source packages: `feature/welcome` (`WelcomeActivity`, `KnowledgeOrbView`), `feature/home` (`MainActivity`), `core/preferences` (`AppPreferences`), and `core/ui` (`SystemBarInsets`). Manifest and welcome XML refer to the relocated classes.
- `AppPreferences` retains the installed `learngraph_entry/guest_selected` preference. Both Activities use `SystemBarInsets` for system bar padding.
- No SQLite helper, DAO, repository, ViewModel, Fragment, or adapter exists in the current source. The actual reuse inventory is `docs/project/COMPONENT_CATALOG.md`; no schema or dependency changed.
- `assembleDebug`, `testDebugUnitTest`, and `lintDebug` succeeded after the refactor. Lint reported warnings, including an existing `clipToOutline` API-level warning in the welcome layout. Device navigation, process recreation, and visual behavior after the package move remain unverified.

## Verified repository state — 26 November 2026

- The checked-out app was an Android Studio template in `com.example.ltud`, with one `MainActivity` showing “Hello World”. The user confirmed retaining `com.example.ltud`; the planned namespace in AGENTS.md and older snapshot do not match this checkout.
- Implemented a native, three-step welcome screen from the supplied Stitch design in `WelcomeActivity`, `KnowledgeOrbView`, `activity_welcome.xml`, and `item_welcome_feature.xml`. It has next/back/skip/dots, restores the step after rotation, and stores an explicit guest choice in SharedPreferences. `MainActivity` offers replay. The login button reports that authentication is unavailable.
- The hero is a local Canvas illustration. GPA scores, streaks, AI chat messages, and other sample figures in the Stitch HTML were not imported as real data. The post-onboarding screen remains a guest placeholder; dashboard, auth, data, and AI features are not implemented.
- `KnowledgeOrbView` now animates a deterministic multicolor 3D particle sphere, draws precomputed synapse connections, and responds to horizontal and vertical drag. Its animator is cancelled when detached. Build and runtime checks for this animation revision were not run at the user's request.
- Refined the orb to follow the user's supplied Three.js sample: 2,100 spherical particles with soft halos, 750 nearby-node links, a pulsing nebula core, and continuous drag/auto rotation. Build and runtime checks remain unrun at the user's request.
- Enlarged the rendered orb diameter and reduced the particle count to 1,200 at the user's request; kept the existing links and animation. Build and runtime checks were not run.
- Updated dimension guidance (27 November 2026): `dimens.xml` is reserved for values reused across screens/components. Screen-specific dimensions now live in their owning layout/drawables; the fixed three-step indicators are declared in `activity_welcome.xml`. No build or tests were run.
- `assembleDebug`, `testDebugUnitTest`, and `lintDebug` passed before the final sticky-action layout edit; `assembleDebug` passed again after that edit. On an emulator, the first welcome screen rendered, skip opened step 3, explicit guest selection opened `MainActivity`, and relaunch bypassed onboarding. The user requested stopping further checks before a final lint rerun or broader visual review.

The older baseline below was documented on 26 November 2026 without repository verification. The inventory above is the current implementation evidence.

| Area | Snapshot status | Evidence to inspect |
|---|---|---|
| Gradle/SDK/theme | Verified in current checkout | `app/build.gradle.kts`, version catalog, Manifest, themes |
| M1 onboarding | Three-step welcome implemented; feature contract describes four planned steps | `feature/welcome/WelcomeActivity.java`, `activity_welcome.xml` |
| Preferences | Explicit guest flag implemented | `core/preferences/AppPreferences.java` |
| MainActivity | Guest placeholder and replay implemented | `feature/home/MainActivity.java` |
| M0 auth/profile | Planned | auth/profile, backend/session |
| M1 entry auth routing | Incomplete per source | navigation/Manifest, welcome/main |
| M2 subject/dashboard | Planned | DAO, UI, tests |
| M3 scanner/AI | Planned | FileProvider, storage, AiService |
| M4 graph | Planned | GraphMerger, DAO, viewer |
| M5 diagnostic | Planned | RootCauseAnalyzer, attempts |
| M6 study/tutor | Planned | planner, session, service |
| M7 review and M8 settings | Planned | UI and persistence |
| SQLite, Models, Repository, Remote | Absent in current source | inspect `app/src/main/java/com/example/ltud/` |

## How to update
- After inspecting the repository, update status to `verified`, `partial`, `planned`, or `blocked`, with path/test evidence and date; do not duplicate commit history.
- UI mocks do not establish completion. A passing build does not prove backend/UI functionality.
- The next task depends on the user's request; P0 is a default roadmap recommendation, not permission to implement everything.

## Latest test results
- `assembleDebug` passed before and after the package refactor on 27 November 2026; `testDebugUnitTest` and `lintDebug` passed afterward with lint warnings.
- Blockers/known issues: see `docs/project/DECISIONS.md` for unresolved contracts; do not infer the current app is broken.
