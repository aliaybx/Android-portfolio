# Tic-Tac-Toe

![Kotlin](https://img.shields.io/badge/Kotlin-2.4.0-blueviolet?logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-green)
![Android](https://img.shields.io/badge/Android-API%2024%2B-brightgreen?logo=android)
![Testing](https://img.shields.io/badge/Testing-JUnit-yellow)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen)

A classic Tic-Tac-Toe game built with **Jetpack Compose** and **immutable state management**. Two players take turns placing X and O on a 3×3 grid — first to three in a row wins.

---

## Overview

This is a clean, modern implementation of the timeless Tic-Tac-Toe game for Android. The focus is on **clean architecture**, **pure logic separation**, and **immutable state** — making the game logic fully testable independent of the UI. With only ~317 lines of Kotlin across 3 source files, it's a lean, well-structured project that demonstrates best practices in Compose UI development.

---

## Features

- **Two-Player Gameplay** — Players alternate placing X and O
- **Win Detection** — Automatically detects 8 possible win lines (3 rows, 3 columns, 2 diagonals)
- **Draw Detection** — Declares a draw when the board is full with no winner
- **Play Again** — Reset the board instantly with one tap
- **Status Display** — Shows current player's turn, winner, or draw
- **Immediate Feedback** — Visual cell updates on every move
- **Immutable State** — `GameState` is a data class; every move produces a new instance
- **Unit Tested** — 10 test cases covering win, draw, validation, and edge cases

---

## Tech Stack

| Technology | Purpose |
|---|---|
| **Kotlin 2.4.0** | Primary language |
| **Jetpack Compose** | Declarative UI framework |
| **Material 3** | Material Design theming |
| **JUnit 4** | Unit testing for game logic |
| **Immutable Data Class** | `GameState` as pure state container |

---

## Architecture

```
app/src/main/java/com/example/tictactoe/
├── MainActivity.kt              # Entry point — setContent { GameScreen() }
├── model/
│   └── GameState.kt             # Immutable game state + win/draw logic
└── ui/
    └── GameScreen.kt            # Compose UI: grid, status, play again

app/src/test/java/com/example/tictactoe/
└── model/
    └── GameStateTest.kt         # 10 unit tests
```

### Key Design Decisions

- **No ViewModel** — State is local to the composable via `remember`. The game is single-screen and stateless-after-restart, making a ViewModel unnecessary overhead.
- **No DI** — Zero external runtime dependencies beyond Compose + AndroidX.
- **Immutable State** — `GameState` is a `data class`. Each move produces a new instance via `copy()`. The UI reads the current state and writes a new state — no mutation.
- **Pure Function** — `GameState.computeWinner()` is a companion method testable without any UI context.

### Data Flow

```
User Tap → GameScreen.onCellClick(row, col)
         → GameState.makeMove(row, col)
              → validates bounds + occupancy
              → places mark
              → checks win (8 lines)
              → checks draw (full board)
              → returns new GameState
         → UI recomposes with new state
```

---

## Screenshots

```
screenshots/
├── game_start.png                # Empty board, X's turn
├── game_in_progress.png          # Mid-game with X and O placed
├── game_won.png                  # Player X wins with 3 in a row
└── game_draw.png                 # Full board, draw declared
```

---

## What I Learned

- **Immutable State Management** — Designing a pure state container using Kotlin `data class` with `copy()` for state transitions
- **Compose Without ViewModel** — When a ViewModel adds complexity without benefit; using `remember` + `mutableStateOf` for local screen state
- **Testable Game Logic** — Keeping all business logic in pure functions (`computeWinner()`) that can be unit tested without Android dependencies
- **Compose Unit Testing** — Writing 10 test cases covering all win conditions, draw detection, boundary checks, and invalid moves
- **Minimalist Architecture** — Proving that not every app needs Hilt, ViewModel, or repository layers; sometimes a simple composable + model is the best solution
- **Material 3 Theming** — Applying basic Material 3 colors, typography, and surface components

---

## Installation

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17+
- Android SDK 36+

### Steps

```bash
# Clone the repository
git clone https://github.com/aliaybx/tic-tac-toe.git

# Open in Android Studio and sync Gradle

# Run tests
./gradlew test

# Run on emulator/device
./gradlew installDebug
```

---

## Future Improvements

- [ ] **AI Opponent** — Add a single-player mode against a minimax AI
- [ ] **Score Tracking** — Keep score across multiple rounds
- [ ] **Animations** — Smooth cell transitions and win-line highlighting
- [ ] **Dark Mode** — Full Material 3 dark theme support
- [ ] **Sound Effects** — Play sounds on moves and wins
- [ ] **Online Multiplayer** — Play against friends over the network
- [ ] **Leaderboard** — Track high scores locally or via Firebase

---

## License

This project is available under the MIT License. See [LICENSE](LICENSE) for details.

---

## Author

**Ali Aybx** — Junior Android/Kotlin Developer  
[GitHub](https://github.com/aliaybx) • [LinkedIn](https://www.linkedin.com/in/ali-ayoub-233632369/)