package com.yuvalangs.tictactoe.game

// Pure Kotlin game logic. No Android imports, so it runs in plain unit tests.

enum class Player { X, O }

sealed interface GameResult {
    data class Win(val player: Player) : GameResult
    data object Draw : GameResult
}

data class GameState(
    val board: List<Player?> = List(9) { null },  // index 0..8, row-major
    val currentPlayer: Player = Player.X,
    val result: GameResult? = null,                // null = game in progress
)

// The 8 lines that win: 3 rows, 3 columns, 2 diagonals.
private val WINNING_LINES: List<List<Int>> = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
    listOf(0, 4, 8), listOf(2, 4, 6),
)

// Returns the new state after the current player marks cell [index].
// Illegal moves (game over, outside 0..8, cell already taken) return the same state.
fun GameState.play(index: Int): GameState {
    if (result != null) return this
    if (index !in 0..8) return this
    if (board[index] != null) return this

    val mover = currentPlayer
    val newBoard = board.toMutableList()
    newBoard[index] = mover

    val wins = WINNING_LINES.any { line -> line.all { newBoard[it] == mover } }
    val newResult: GameResult? = when {
        wins -> GameResult.Win(mover)
        newBoard.none { it == null } -> GameResult.Draw
        else -> null
    }

    // Switch turns only while the game is still running.
    val next = if (mover == Player.X) Player.O else Player.X
    return GameState(
        board = newBoard,
        currentPlayer = if (newResult == null) next else mover,
        result = newResult,
    )
}

fun GameState.reset(): GameState = GameState()
