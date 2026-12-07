# Shared UI migration plan

## Goal

Use one Kotlin + Compose Multiplatform UI implementation for the Android app and browser preview. The browser target is a preview/runtime target, not a second HTML/CSS recreation.

## Current repository baseline

- Android entry point: `app/src/main/java/com/chessmind/ai/MainActivity.kt`
- Android-only secure key storage: `SecureApiKeyStore.kt` (Android Keystore + SharedPreferences)
- Chess rules currently use Chesslib from the Android app.
- Android Gradle Plugin: 8.7.3
- Kotlin: 2.0.21
- Existing Android app remains intact on `main`.

## Migration sequence

1. Keep all work on `feature/shared-compose-web` until both targets are verified.
2. Add a Compose Multiplatform shared module with Android and Kotlin/Wasm browser targets.
3. Move theme, navigation, reusable components, and screens into `commonMain`; keep Android Activity and Android Keystore implementation in `androidMain` / the Android app module.
4. Introduce a platform boundary for API-key storage. Android continues to use Android Keystore. The browser preview must not persist raw provider keys in local storage or expose secrets in the generated site.
5. Isolate chess-rule execution behind a shared interface. Do not silently replace the Android Chesslib rules with a weaker implementation just to make the web target compile.
6. Add a browser entry point that renders the same shared Compose UI.
7. Add CI checks for the Android debug build and the browser Wasm production build. Only mark either target as working after its CI job succeeds.
8. Merge into `main` only after both builds pass and the Android screens have been checked for regressions.

## Compatibility notes

Compose Multiplatform's WebAssembly target is currently documented as Beta. The browser preview can therefore have browser-specific limitations, and rendering may vary slightly with viewport, fonts, and platform behavior even when the composable source is shared.

## Current status

- [x] Created an isolated migration branch.
- [x] Inspected the current Android Gradle setup, main UI, secure storage, and manifest.
- [ ] Shared Compose module and browser target.
- [ ] Shared UI extraction.
- [ ] Platform-specific secure storage boundary.
- [ ] Chess rules abstraction.
- [ ] Android + browser CI verification.
