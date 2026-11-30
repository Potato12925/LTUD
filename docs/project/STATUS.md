# Project status

## Verified Scan Slide & AI Extraction UI — 30 November 2026

- Implemented the Figma Scan Slide & AI Extraction screen (`LearnGraph AI - Quét Slide & Trích xuất AI (Material 3)`, node `3:1138`) in `ScanSlideActivity` (`feature/scanner/ScanSlideActivity.java`, `activity_scan_slide.xml`, `item_scan_concept_node.xml`), registered in `AndroidManifest.xml` (`exported="false"`), and wired from `MainActivity` (`cardQuickScan` and `fabScanSlide`).
- Includes fixed top header with back navigation and `NT` avatar, status banner (`AI đã nhận diện 98%`), simulated Bellman-Ford slide preview frame with 4 corner brackets and 3 action chips, extracted `ConceptNodes` list (4 nodes), `ConceptEdges` preview (2 edges), knowledge gap alert box, and fixed bottom CTA bar (`Chụp lại` / `Lưu vào Đồ thị Tri thức`).
- All UI colors use light/dark tokens in `values/colors.xml` and `values-night/colors.xml`; all copy uses `values/strings.xml`.
- Currently renders static preview slide and extraction data; camera/gallery capture, crop/rotate, and AI/graph persistence show a `Snackbar` until M3/M4 backend and storage layers are implemented.
- `assembleDebug` and `lintDebug` passed via `GradleWrapperMain` after the final edit. Unit tests, instrumented tests, and device visual checks were not run.

## Verified Home dashboard UI — 30 November 2026

- Implemented the Figma Home dashboard (`LearnGraph AI - Trang chủ (Extended FAB Quét Slide)`, node `3:601`) in `MainActivity` (`feature/home/MainActivity.java`, `activity_main.xml`, `item_home_subject.xml`, `FocusGraphPreviewView.java`).
- Includes top app bar (brand logo, search button, avatar menu with onboarding replay via `WelcomeActivity.EXTRA_FORCE_SHOW`), greeting + streak/goal pill, focus knowledge graph preview card, today's recommended study plan card, quick scan card, tracked subjects list, Extended FAB (`Quét Slide`), and 4-tab `BottomNavigationView`.
- All UI colors use light/dark tokens in `values/colors.xml` and `values-night/colors.xml`, and all UI copy/labels use `values/strings.xml`.
- Dashboard metrics, focus graph preview, and subject cards currently render static sample resources; search, scan, graph detail, study session, subject management, and the other 3 bottom tabs show an unavailable `Snackbar` until their modules are implemented.
- `assembleDebug` and `lintDebug` passed via `GradleWrapperMain` (`gradlew.bat` fails in this workspace path due to Windows ANSI codepage encoding on non-ASCII directory names). Unit tests, instrumented tests, and emulator/device visual checks were not run.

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
