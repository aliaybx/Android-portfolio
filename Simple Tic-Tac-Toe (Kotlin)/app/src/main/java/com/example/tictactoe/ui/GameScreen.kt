package com.example.tictactoe.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tictactoe.model.Cell
import com.example.tictactoe.model.GameState

@Composable
fun GameScreen() {
    var state by remember { mutableStateOf(GameState()) }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Tic-Tac-Toe",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = when {
                        state.winner != null -> "Player ${state.winner} wins!"
                        state.isDraw -> "It's a draw!"
                        else -> "Player ${state.currentPlayer}'s turn"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(16.dp))

                Board(
                    board = state.board,
                    enabled = !state.isGameOver,
                    onCellClick = { row, col ->
                        val newState = state.makeMove(row, col)
                        if (newState != state) state = newState
                    }
                )

                if (state.isGameOver) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { state = GameState() }) {
                        Text("Play Again", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun Board(
    board: List<List<Cell>>,
    enabled: Boolean,
    onCellClick: (Int, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .aspectRatio(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (row in 0..2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (col in 0..2) {
                    CellButton(
                        cell = board[row][col],
                        enabled = enabled && board[row][col] == Cell.EMPTY,
                        onClick = { onCellClick(row, col) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CellButton(
    cell: Cell,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (cell) {
        Cell.X -> Color(0xFF2196F3)
        Cell.O -> Color(0xFFFF5722)
        Cell.EMPTY -> Color(0xFFE0E0E0)
    }

    Surface(
        modifier = modifier.aspectRatio(1f),
        color = backgroundColor,
        shape = MaterialTheme.shapes.medium,
        onClick = onClick,
        enabled = enabled
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = when (cell) {
                    Cell.EMPTY -> ""
                    Cell.X -> "X"
                    Cell.O -> "O"
                },
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
