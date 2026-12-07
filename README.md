# ChessMind AI

An Android chess companion combining a locally running Stockfish engine with an online AI coach.

## Product goals

- **Live AI commentary:** follow accessible live tournament broadcasts and ask questions about the latest move.
- **Interactive analysis board:** explore legal variations without changing the source game.
- **Game archive review:** import public Chess.com and Lichess games where permitted by their APIs and terms.
- **Local engine:** run Stockfish on-device; show evaluations, principal variations and MultiPV candidates.
- **AI explanations:** send verified engine output and position context to a language model for clear explanations.

## AI provider settings

The app includes a settings screen for separate Gemini, DeepSeek, Groq and custom OpenAI-compatible provider credentials. User-entered values are encrypted locally with AES/GCM using an Android Keystore-protected key. Provider API transport, connectivity tests, model fallback and server-side proxy support are not yet implemented. Never commit real API keys to the repository. For production multi-device use, route requests through a secure backend rather than exposing credentials.

## Architecture

- Android app: Kotlin + Jetpack Compose
- Chess rules and PGN/FEN: dedicated chess-rules layer
- Engine: Stockfish via UCI, integrated locally (JNI/native process to be selected after device profiling)
- Persistence: Room (planned)
- Online services: provider-specific adapters (planned)
- AI: provider adapter layer (planned)

## Development principles

1. Never invent engine evaluations or best moves.
2. Validate every move against the chess-rules implementation.
3. Keep live broadcast state separate from user analysis variations.
4. Respect Chess.com/Lichess API limits, access rules and broadcast licensing.
5. Live move suggestions are disabled for a user's ongoing rated games; coaching is for broadcasts, completed games and independent analysis.
6. Keep user API credentials out of source control, logs and analytics.

## Status

Initial Android foundation with provider-settings UI and encrypted local credential storage. Provider API clients, connectivity testing, AI chat, Stockfish integration, broadcast feeds and automated tests remain to be implemented. This repository has not yet been verified through a successful Android build.

## Build

Open the project in a recent Android Studio version with JDK 17 and Android SDK installed. The Gradle configuration uses the Android Gradle Plugin and Kotlin Compose plugin declared in the root build files.
