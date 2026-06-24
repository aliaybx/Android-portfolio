# PROJECT_MAP — Simple Tic-Tac-Toe (Kotlin / Android)

## [TECH_STACK]

| Component            | Version      | Notes                               |
|----------------------|--------------|-------------------------------------|
| Java                 | 25.0.1 LTS   | JVM target 17 (AGP 9 compat)        |
| Gradle               | 9.5.1        | Wrapper-managed                     |
| AGP                  | 9.1.1        | Android Gradle Plugin               |
| Kotlin               | 2.4.0        | KGP + Compose compiler plugin       |
| Compose BOM          | 2026.05.01   | Compose 1.11.0, Material3 1.4.x     |
| compileSdk / target  | 36           | Android 16 (Narwhal)                |
| minSdk               | 24           | Android 7.0                         |
| Testing              | JUnit 4.13.2 | Unit tests for GameState model      |

## [SYSTEM_FLOW]

```
App Launch (MainActivity)
  └─ setContent { GameScreen() }
       ├─ Board renders 3×3 grid (Surface cells)
       ├─ Status text: current player / win / draw
       │
       ├─ Tap empty cell ──► GameState.makeMove(row, col)
       │                        ├─ validates bounds + occupancy
       │                        ├─ places mark
       │                        ├─ checks win (8 lines)
       │                        ├─ checks draw (full board)
       │                        └─ returns new GameState
       │
       ├─ Win detected ──► "Player X/O wins!" (immutable)
       ├─ Draw detected ──► "It's a draw!" (immutable)
       │
       └─ "Play Again" button resets to GameState()
```

## [ARCHITECTURE]

```
app/src/main/java/com/example/tictactoe/
├── MainActivity.kt             11 lines   Entry point, setContent
├── model/
│   └── GameState.kt            60 lines   Immutable game state + win logic
└── ui/
    └── GameScreen.kt          137 lines   Compose UI: board, cells, status

app/src/test/java/com/example/tictactoe/
└── model/
    └── GameStateTest.kt       109 lines   10 test cases

Total: 317 lines of Kotlin, 3 source files, 1 test file
```

**Design decisions:**
- **No ViewModel** — state is local to the composable via `remember`; game is single-screen, stateless-after-restart.
- **No DI** — zero external runtime dependencies beyond Compose + AndroidX.
- **Immutable state** — `GameState` is a data class; each move produces a new instance. UI reads current state, writes new state.
- **Pure function win logic** — `GameState.computeWinner()` is a companion method testable without UI.

## [ORPHANS & PENDING]

| Item | Status | Notes |
|------|--------|-------|
| Gradle wrapper scripts (gradlew, gradlew.bat) | ✅ Done | Standard boilerplate |
| gradle-wrapper.jar | ⚠️ Needs download | Run `gradle wrapper` or open in Android Studio |
| .gitignore | ✅ Done | Standard Android ignores |
| local.properties (SDK path) | ⚠️ User-set | `sdk.dir=C\:\\Users\\...` |
| Android Studio sync | ⚠️ Pending | Requires Android SDK installed |
| Unit tests execution | ⚠️ Pending | `./gradlew test` after SDK setup |
| Physical device / emulator test | ⚠️ Pending | Manual QA |
