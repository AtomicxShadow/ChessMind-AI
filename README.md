# ChessMind AI

ChessMind AI is a dark charcoal and gold chess companion. The repository is being migrated to a shared Kotlin + Compose Multiplatform UI so Android and browser targets use the same screen components.

## Shared UI branch

Work in progress: `feature/shared-compose-web`.

- `shared`: shared Compose screens, navigation, theme, settings UI and shared app entry composable.
- `app`: Android launcher and Android Keystore-backed API-key storage.
- `webApp`: Kotlin/Wasm browser preview using the same `ChessMindApp` composable.
- Android analysis board uses Chesslib legal move validation.
- Browser analysis board currently previews the board layout and square selection only; full chess rules and Stockfish are not yet available in the browser target.

## Build

Requires JDK 17, Android SDK (for Android), and Gradle 8.9.

```bash
gradle :app:assembleDebug
gradle :webApp:wasmJsBrowserDistribution
```

The GitHub Actions workflow builds both targets and uploads artifacts when successful.

## Security

Android API keys remain encrypted with Android Keystore. The browser preview deliberately does not save API keys in browser storage and does not send them to a server.

## Current implementation status

- Shared Compose screens: home, live tournaments placeholder, games placeholder, analysis, AI coach, provider settings.
- Android board: chesslib legal moves, check/checkmate/stalemate status, undo and reset.
- Web: shared UI rendering and visual board preview.
- Not yet implemented: live tournament feed, Chess.com/Lichess imports, Stockfish 19 integration, AI provider requests, chat responses, web chess rules engine, dedicated promotion picker.
- Android and Web builds must pass CI before this migration is considered verified.
