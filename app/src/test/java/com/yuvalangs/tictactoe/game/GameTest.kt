package com.yuvalangs.tictactoe.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameTest {

    // Plays the moves in order, starting from a fresh game.
    private fun playMoves(moves: List<Int>): GameState =
        moves.fold(GameState()) { state, index -> state.play(index) }

    // Each pair: the winning line, and a move order that makes X complete it.
    // Moves alternate X, O, X, O, X. O never has 3 marks, so O cannot win first.
    private val xWinCases: List<Pair<List<Int>, List<Int>>> = listOf(
        listOf(0, 1, 2) to listOf(0, 3, 1, 4, 2),
        listOf(3, 4, 5) to listOf(3, 0, 4, 1, 5),
        listOf(6, 7, 8) to listOf(6, 0, 7, 1, 8),
        listOf(0, 3, 6) to listOf(0, 1, 3, 2, 6),
        listOf(1, 4, 7) to listOf(1, 0, 4, 2, 7),
        listOf(2, 5, 8) to listOf(2, 0, 5, 1, 8),
        listOf(0, 4, 8) to listOf(0, 1, 4, 2, 8),
        listOf(2, 4, 6) to listOf(2, 0, 4, 1, 6),
    )

    // Moves alternate X, O, X, O, X, O. X's 3 cells never form a line.
    private val oWinCases: List<Pair<List<Int>, List<Int>>> = listOf(
        listOf(0, 1, 2) to listOf(3, 0, 4, 1, 6, 2),
        listOf(3, 4, 5) to listOf(0, 3, 1, 4, 6, 5),
        listOf(6, 7, 8) to listOf(0, 6, 1, 7, 3, 8),
        listOf(0, 3, 6) to listOf(1, 0, 2, 3, 4, 6),
        listOf(1, 4, 7) to listOf(0, 1, 2, 4, 3, 7),
        listOf(2, 5, 8) to listOf(0, 2, 1, 5, 3, 8),
        listOf(0, 4, 8) to listOf(1, 0, 2, 4, 3, 8),
        listOf(2, 4, 6) to listOf(0, 2, 1, 4, 3, 6),
    )

    @Test
    fun new_game_starts_empty_with_x_to_play() {
        val state = GameState()

        assertEquals(List(9) { null }, state.board)
        assertEquals(Player.X, state.currentPlayer)
        assertNull(state.result)
    }

    @Test
    fun x_wins_on_every_line() {
        for ((line, moves) in xWinCases) {
            val state = playMoves(moves)
            assertEquals("X should win on line $line", GameResult.Win(Player.X), state.result)
            assertEquals("X should hold line $line", line, state.board.indices.filter { state.board[it] == Player.X })
        }
    }

    @Test
    fun o_wins_on_every_line() {
        for ((line, moves) in oWinCases) {
            val state = playMoves(moves)
            assertEquals("O should win on line $line", GameResult.Win(Player.O), state.result)
            assertEquals("O should hold line $line", line, state.board.indices.filter { state.board[it] == Player.O })
        }
    }

    @Test
    fun full_board_without_a_line_is_a_draw() {
        // X0 O1 X2 O4 X3 O5 X7 O6 X8: no line for either player, board full.
        val state = playMoves(listOf(0, 1, 2, 4, 3, 5, 7, 6, 8))

        assertEquals(GameResult.Draw, state.result)
        assertTrue(state.board.all { it != null })
    }

    @Test
    fun turns_alternate_after_each_legal_move() {
        val afterX = GameState().play(4)
        assertEquals(Player.X, afterX.board[4])
        assertEquals(Player.O, afterX.currentPlayer)

        val afterO = afterX.play(0)
        assertEquals(Player.O, afterO.board[0])
        assertEquals(Player.X, afterO.currentPlayer)
    }

    @Test
    fun move_on_taken_cell_is_ignored() {
        val state = GameState().play(0)
        val again = state.play(0)

        assertEquals(state, again)
        assertEquals(Player.O, again.currentPlayer)
    }

    @Test
    fun move_outside_the_board_is_ignored() {
        val state = GameState()

        assertEquals(state, state.play(-1))
        assertEquals(state, state.play(9))
    }

    @Test
    fun move_after_game_over_is_ignored() {
        // X wins on 0, 1, 2.
        val won = playMoves(listOf(0, 3, 1, 4, 2))
        val after = won.play(8)

        assertEquals(won, after)
        assertNull(after.board[8])
    }

    @Test
    fun reset_returns_a_fresh_game() {
        val played = playMoves(listOf(0, 3, 1, 4, 2))

        assertEquals(GameState(), played.reset())
    }
}
