package com.example.tictactoe.model

import org.junit.Assert.*
import org.junit.Test

class GameStateTest {

    @Test
    fun `initial state has empty board and player X`() {
        val state = GameState()
        assertTrue(state.board.all { row -> row.all { it == Cell.EMPTY } })
        assertEquals(Player.X, state.currentPlayer)
        assertNull(state.winner)
        assertFalse(state.isDraw)
    }

    @Test
    fun `makeMove places mark and switches turn`() {
        val state = GameState()
        val next = state.makeMove(0, 0)
        assertEquals(Cell.X, next.board[0][0])
        assertEquals(Player.O, next.currentPlayer)
    }

    @Test
    fun `move to occupied cell is rejected`() {
        val state = GameState().makeMove(0, 0)
        val rejected = state.makeMove(0, 0)
        assertSame(rejected, state)
    }

    @Test
    fun `move after game over is rejected`() {
        var state = GameState()
        state = state.makeMove(0, 0)
        state = state.makeMove(1, 0)
        state = state.makeMove(0, 1)
        state = state.makeMove(1, 1)
        state = state.makeMove(0, 2)
        assertTrue(state.isGameOver)
        assertEquals(Player.X, state.winner)
        val rejected = state.makeMove(2, 0)
        assertSame(rejected, state)
    }

    @Test
    fun `move out of bounds is rejected`() {
        val state = GameState()
        val rejected = state.makeMove(3, 3)
        assertSame(rejected, state)
        val rejected2 = state.makeMove(-1, 0)
        assertSame(rejected2, state)
    }

    @Test
    fun `X wins with top row`() {
        var state = GameState()
        state = state.makeMove(0, 0)
        state = state.makeMove(1, 0)
        state = state.makeMove(0, 1)
        state = state.makeMove(1, 1)
        state = state.makeMove(0, 2)
        assertEquals(Player.X, state.winner)
        assertTrue(state.isGameOver)
    }

    @Test
    fun `O wins with diagonal`() {
        var state = GameState()
        state = state.makeMove(0, 1)
        state = state.makeMove(0, 0)
        state = state.makeMove(0, 2)
        state = state.makeMove(1, 1)
        state = state.makeMove(2, 0)
        state = state.makeMove(2, 2)
        assertEquals(Player.O, state.winner)
        assertTrue(state.isGameOver)
    }

    @Test
    fun `draw detection works`() {
        var state = GameState()
        state = state.makeMove(0, 0)
        state = state.makeMove(0, 1)
        state = state.makeMove(0, 2)
        state = state.makeMove(1, 0)
        state = state.makeMove(1, 2)
        state = state.makeMove(1, 1)
        state = state.makeMove(2, 0)
        state = state.makeMove(2, 2)
        state = state.makeMove(2, 1)
        assertNull(state.winner)
        assertTrue(state.isDraw)
        assertTrue(state.isGameOver)
    }

    @Test
    fun `computeWinner returns null for empty board`() {
        val board = List(3) { List(3) { Cell.EMPTY } }
        assertNull(GameState.computeWinner(board))
    }

    @Test
    fun `computeWinner detects column win`() {
        val board = listOf(
            listOf(Cell.X, Cell.O, Cell.EMPTY),
            listOf(Cell.X, Cell.O, Cell.EMPTY),
            listOf(Cell.X, Cell.EMPTY, Cell.EMPTY)
        )
        assertEquals(Player.X, GameState.computeWinner(board))
    }

    @Test
    fun `computeWinner detects anti-diagonal win`() {
        val board = listOf(
            listOf(Cell.EMPTY, Cell.EMPTY, Cell.O),
            listOf(Cell.EMPTY, Cell.O, Cell.EMPTY),
            listOf(Cell.O, Cell.EMPTY, Cell.X)
        )
        assertEquals(Player.O, GameState.computeWinner(board))
    }
}
