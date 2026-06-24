package com.cinemamanager.ui.seating

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cinemamanager.ui.components.AppTopBar
import com.cinemamanager.ui.components.SeatMap

@Composable
fun SeatsScreen(
    screeningId: Long,
    onBack: () -> Unit,
    viewModel: BookingViewModel = hiltViewModel()
) {
    val screening by viewModel.screening.collectAsState()
    val seats by viewModel.seats.collectAsState()
    val selectedSeat by viewModel.selectedSeat.collectAsState()
    val rowCount by viewModel.rowCount.collectAsState()
    val colCount by viewModel.colCount.collectAsState()
    val error by viewModel.error.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var showDialog by remember { mutableStateOf(false) }
    var customerName by remember { mutableStateOf("") }

    LaunchedEffect(screeningId) { viewModel.loadScreening(screeningId) }
    LaunchedEffect(error) {
        error?.let {
            snackbar.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = screening?.movieTitle ?: "Seats", onBackClick = onBack) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            screening?.let { s ->
                Text(
                    "${s.roomName} · ${s.startTime.toLocalDate()} ${s.startTime.toLocalTime()}",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            SeatMap(
                rowCount = rowCount,
                colCount = colCount,
                seats = seats,
                onSeatClick = { row, col ->
                    val seat = seats.find { it.row == row && it.col == col }
                    if (seat != null && !seat.isBooked) {
                        viewModel.selectSeat(row, col)
                    }
                }
            )

            if (selectedSeat != null) {
                Spacer(modifier = Modifier.height(16.dp))
                val rowLabel = ('A' + selectedSeat!!.first)
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Book Seat $rowLabel${selectedSeat!!.second + 1}")
                }
            }
        }
    }

    if (showDialog) {
        BookingDialog(
            customerName = customerName,
            onNameChange = { customerName = it },
            onConfirm = {
                if (customerName.isNotBlank()) {
                    viewModel.bookSelectedSeat(customerName)
                    customerName = ""
                    showDialog = false
                }
            },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
private fun BookingDialog(
    customerName: String,
    onNameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customer Name") },
        text = {
            OutlinedTextField(
                value = customerName,
                onValueChange = onNameChange,
                label = { Text("Name") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Confirm Booking")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
