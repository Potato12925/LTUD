# Implemented component catalog

This catalog reflects the checked-out app. Read the source before reusing a component. No database helper, DAO, repository, ViewModel, Fragment, adapter, or generic base class is implemented yet.

| Component | Source | Responsibility and current consumer | API / use | Dependencies and limits |
|---|---|---|---|---|
| `AppPreferences` | `app/src/main/java/com/example/ltud/core/preferences/AppPreferences.java` | Persists onboarding completion and explicit guest choice; used by `WelcomeActivity` and `LoginActivity` | `isGuestSelected()`, `selectGuest()`, `isOnboardingCompleted()`, `completeOnboarding()` | Android `SharedPreferences`; retains `learngraph_entry/guest_selected` and `onboarding_completed`. Does not store authenticated sessions or passwords. |
| `SystemBarInsets` | `app/src/main/java/com/example/ltud/core/ui/SystemBarInsets.java` | Adds system bar insets to the initial XML padding; used by Welcome, Home, and Auth Activities | `SystemBarInsets.applyToPadding(rootView)` after `setContentView` | AndroidX Core `ViewCompat`; intended for root views that need system-bar padding. Call once per view; does not handle custom IME inset policies. |
| `KnowledgeOrbView` | `app/src/main/java/com/example/ltud/feature/welcome/KnowledgeOrbView.java` | Draws the animated and draggable welcome illustration; used in `activity_welcome.xml` | XML tag with the full class name | Feature-specific Canvas view, not a general graph viewer; animation is cancelled on detach. |
| Welcome feature row | `app/src/main/res/layout/item_welcome_feature.xml` | Displays one title, description, and local vector icon in the welcome flow; inflated by `WelcomeActivity` | Set `ivFeatureIcon`, `tvFeatureTitle`, `tvFeatureDescription` after inflation | Feature-specific; icons are local Figma-exported SVG assets stored in `res/drawable`; does not provide a generic card API. |
| `Theme.LTUD` | `app/src/main/res/values/themes.xml`, `app/src/main/res/values-night/themes.xml` | Material 3 DayNight theme used by the application | `@style/Theme.LTUD` in Manifest | Reuse theme attributes and `values/colors.xml` tokens; onboarding palette is current visual baseline. |
| Auth top bar | `app/src/main/res/layout/component_auth_topbar.xml` | Back action, LearnGraph brand pill, and optional trailing icon; included by `RegisterActivity` and `ForgotPasswordActivity` | Include the layout, bind `btnAuthBack`, and configure `layoutAuthBrandPill`, `vAuthBrandBox`, `ivAuthBrandIcon`, `tvAuthBrand`, and `ivAuthTopRightIcon` | Static XML component; host owns navigation and visual variant. |
| Auth field/button styles | `app/src/main/res/values/styles.xml`, `app/src/main/res/values/dimens.xml`, `app/src/main/res/drawable/ic_auth_*_field.xml` | Shared Material 3 field, dropdown field, primary icon button, and text styling plus inset icon treatments for auth screens | `Widget.LearnGraph.Auth.*`, `TextAppearance.LearnGraph.Auth.*` | Uses light/night color tokens; icon insets keep decorative artwork compact while Material retains touch affordances; no backend behavior. |
| `AuthFormValidator` | `app/src/main/java/com/example/ltud/feature/auth/AuthFormValidator.java` | Shared email format and new-password minimum checks in login, registration, and recovery UI | Package-private `validateEmail()`, `isValidEmail()`, and `isValidNewPassword()` | Client-side validation only; server must validate again when connected. |

## Existing screen owners

- `feature/welcome/WelcomeActivity.java` owns three-step navigation, pill/dot indicators, `OnBackPressedCallback` step back, `EXTRA_FORCE_SHOW` replay, and entry routing to `LoginActivity` or `MainActivity`.
- `feature/home/MainActivity.java` owns the current guest placeholder, onboarding replay button, and explicit login navigation button.
- `feature/auth/LoginActivity.java`, `RegisterActivity.java`, and `ForgotPasswordActivity.java` own the three Figma-derived auth forms, inline validation, guest entry, and auth screen transitions. Their submit actions report unavailable service until a real backend/session layer exists.

## Before adding a component

Search the catalog and actual source, then decide whether reuse, configuration, or a small extraction serves the current feature. Keep one-use views with their screen and put their text in feature-named string resources. Add a catalog row only after an implementation has a consumer and has been checked.
