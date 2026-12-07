# ChessMind AI

An Android chess companion combining a locally running Stockfish engine with an online AI coach.

## Product goals

- **Live AI commentary:** follow accessible live tournament broadcasts and ask questions about the latest move.
- **Interactive analysis board:** explore legal variations without changing the source game.
- **Game archive review:** import public Chess.com and Lichess games where permitted by their APIs and terms.
- **Local engine:** run Stockfish on-device; show evaluations, principal variations and MultiPV candidates.
- **AI explanations:** send verified engine output and position context to an online language model for clear explanations.

## Architecture

- Android app: Kotlin + Jetpack Compose
- Chess rules and PGN/FEN: dedicated chess-rules layer
- Engine: Stockfish via UCI, integrated locally (JNI/native process to be selected after device profiling)
- Persistence: Room
- Online services: repository interfaces with provider-specific adapters
- AI: backend-mediated API; never ship provider secrets in the APK

## Development principles

1. Never invent engine evaluations or best moves.
2. Validate every move against the chess-rules implementation.
3. Keep live broadcast state separate from user analysis variations.
4. Respect Chess.com/Lichess API limits, access rules and broadcast licensing.
5. Live move suggestions are disabled for a user's ongoing rated games; coaching is for broadcasts, completed games and independent analysis.

## Status

Initial Android application scaffold. Engine, provider integrations, AI backend and automated tests are planned modules, not yet implemented.

## Build

Open the project in a recent Android Studio version with JDK 17 and Android SDK installed. The Gradle configuration uses the Android Gradle Plugin and Kotlin Compose plugin declared in the root build files.
