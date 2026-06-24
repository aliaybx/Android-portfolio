package com.example.tictactoe.model

import android.util.Log

enum class Player { X, O }

enum class Cell { EMPTY, X, O }

data class GameState(
    val board: List<List<Cell>> = List(3) { List(3) { Cell.EMPTY } },
    val currentPlayer: Player = Player.X,
    val winner: Player? = null,
    val isDraw: Boolean = false
) {
    val isGameOver: Boolean get() = winner != null || isDraw

    fun makeMove(row: Int, col: Int): GameState {
        if (isGameOver) {
            Log.d("GameState", "Move rejected: game is over")
            return this
        }
        if (row !in 0..2 || col !in 0..2) {
            Log.e("GameState", "Move rejected: invalid position ($row, $col)")
            return this
        }
        if (board[row][col] != Cell.EMPTY) {
            Log.d("GameState", "Move rejected: cell ($row, $col) occupied")
            return this
        }
        val newBoard = board.mapIndexed { r, rowList ->
            rowList.mapIndexed { c, cell ->
                if (r == row && c == col) currentPlayer.toCell() else cell
            }
        }
        val newWinner = computeWinner(newBoard)
        val full = newBoard.all { row -> row.all { it != Cell.EMPTY } }
        val draw = newWinner == null && full
        Log.d("GameState", "Move ($row,$col) by $currentPlayer -> winner=$newWinner draw=$draw")
        return GameState(
            board = newBoard,
            currentPlayer = if (newWinner != null || draw) currentPlayer else currentPlayer.next(),
            winner = newWinner,
            isDraw = draw
        )
    }

    companion object {
        fun computeWinner(board: List<List<Cell>>): Player? {
            val lines = listOf(
                board[0], board[1], board[2],
                listOf(board[0][0], board[1][0], board[2][0]),
                listOf(board[0][1], board[1][1], board[2][1]),
                listOf(board[0][2], board[1][2], board[2][2]),
                listOf(board[0][0], board[1][1], board[2][2]),
                listOf(board[0][2], board[1][1], board[2][0])
            )
            for (line in lines) {
                if (line.all { it == Cell.X }) return Player.X
                if (line.all { it == Cell.O }) return Player.O
            }
            return null
        }
    }
}

fun Player.toCell(): Cell = if (this == Player.X) Cell.X else Cell.O

fun Player.next(): Player = if (this == Player.X) Player.O else Player.X
