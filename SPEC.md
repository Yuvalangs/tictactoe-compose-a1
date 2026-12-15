# Tic Tac Toe: SPEC

## What we build
A two-player Tic Tac Toe game for one Android device, written in Kotlin with
Jetpack Compose and Material 3 only (no XML layouts).
- Package: `com.yuvalangs.tictactoe`, app name "Tic Tac Toe", minSdk 24.

## Rules
- 3x3 board. Player X starts; players alternate (X, O, X, ...).
- A player wins by filling one of the 8 lines (3 rows, 3 columns, 2 diagonals).
- If the board is full and nobody has a line, the game is a draw.
- Moves on a taken cell, or after the game is over, are ignored.

## Screen and behaviour
- Always show whose turn it is ("X's turn" / "O's turn").
- When the game ends, show the result ("X wins", "O wins" or "Draw") and a "Play again" button.
- "Play again" clears the board and starts a new game with X.
- Rotating the phone mid-game keeps the board, the turn and the result.
- All text is in `strings.xml` (English) and `values-iw/strings.xml` (Hebrew). The Hebrew layout is RTL.

## Architecture
- `game/`: pure Kotlin (`Player`, `GameResult`, `GameState`, `play`, `reset`). No Android imports. Unit tested.
- UI: stateless composables (`Cell`, `Board`, `TurnIndicator`, `ResultBanner`) that receive state and lambdas. Each has previews (light, dark, Hebrew/RTL).
- State lives in `GameScreen`, saved with `rememberSaveable` and a custom `Saver`. No ViewModel.

## Out of scope
Networking, AI opponent, score tracking, saving games across app restarts.

## Tests
- Unit tests: every win line, draw, illegal moves, reset.
- UI test: the board survives activity recreation (`StateRestorationTester`).
