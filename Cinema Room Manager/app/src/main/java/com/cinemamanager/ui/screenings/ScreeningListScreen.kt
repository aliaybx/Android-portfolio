package com.cinemamanager.ui.screenings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cinemamanager.domain.model.Screening
import com.cinemamanager.ui.components.AppTopBar
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ScreeningListScreen(
    onAddScreening: () -> Unit,
    onEditScreening: (Long) -> Unit,
    onSeats: (Long) -> Unit,
    onRooms: () -> Unit,
    viewModel: ScreeningViewModel = hiltViewModel()
) {
    val screenings by viewModel.screenings.collectAsState()
    val error by viewModel.error.collectAsState()
    var deleteTarget by remember { mutableStateOf<Screening?>(null) }

    Scaffold(
        topBar = { AppTopBar(title = "Screenings", onBackClick = onRooms) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddScreening) {
                Icon(Icons.Default.Add, contentDescription = "Add screening")
            }
        }
    ) { padding ->
        if (screenings.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.padding(16.dp))
                Text("No screenings yet.")
                TextButton(onClick = onRooms) { Text("Manage Rooms") }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(screenings, key = { it.id }) { screening ->
                    ScreeningCard(
                        screening = screening,
                        onEdit = { onEditScreening(screening.id) },
                        onDelete = { deleteTarget = screening },
                        onSeats = { onSeats(screening.id) }
                    )
                }
            }
        }
    }

    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete Screening") },
            text = { Text("Delete \"${deleteTarget!!.movieTitle}\"? This will also delete all related bookings.") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteScreening(deleteTarget!!); deleteTarget = null }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

private val timeFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")

@Composable
private fun ScreeningCard(screening: Screening, onEdit: () -> Unit, onDelete: () -> Unit, onSeats: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(screening.movieTitle, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${screening.roomName} · ${screening.startTime.format(timeFormatter)}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            IconButton(onClick = onSeats) { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Seats") }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
        }
    }
}
