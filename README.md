# ChessMind AI

An Android chess companion combining a locally running Stockfish engine with an online AI coach.

## Product goals

- **Live AI commentary:** follow accessible live tournament broadcasts and ask questions about the latest move.
- **Interactive analysis board:** explore legal variations without changing the source game.
- **Game archive review:** import public Chess.com and Lichess games where permitted by their APIs and terms.
- **Local engine:** run Stockfish on-device; show evaluations, principal variations and MultiPV candidates.
- **AI explanations:** send verified engine output and position context to a language model for clear explanations.

## Interface

The current Compose UI includes a dark charcoal and gold visual system, bottom navigation, home dashboard, live tournaments, game library, analysis-board prototype, AI coach screen and provider settings. Sample tournament/game content is clearly marked as planned or placeholder; no live data is fabricated.

## AI provider settings

The app includes separate Gemini, DeepSeek, Groq and custom OpenAI-compatible credential fields. User-entered values are encrypted locally with AES/GCM using an Android Keystore-protected key. Provider API transport, connectivity tests, model fallback and server-side proxy support are not yet implemented. Never commit real API keys to the repository.

## Architecture

- Android app: Kotlin + Jetpack Compose
- Chess rules and PGN/FEN: Chesslib integration for legal move generation and FEN positions
- Engine: Stockfish via UCI, integrated locally (planned)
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

The analysis board now supports legal move selection, captures, check/checkmate/stalemate detection, castling, en passant, FEN display, move history and undo through Chesslib. Promotion currently uses the first legal promotion option; a dedicated promotion picker is still needed. Live feeds, account imports, Stockfish, AI chat and automated tests remain to be implemented. The board currently uses Unicode piece glyphs while the supplied custom piece artwork is being prepared for Android resources. This repository has not yet been verified through a successful Android build.

## Build

Open the project in a recent Android Studio version with JDK 17 and Android SDK installed. The Gradle configuration uses the Android Gradle Plugin and Kotlin Compose plugin declared in the root build files.
