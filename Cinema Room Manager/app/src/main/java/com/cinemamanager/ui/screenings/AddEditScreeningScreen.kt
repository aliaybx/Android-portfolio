package com.cinemamanager.ui.screenings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cinemamanager.ui.components.AppTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreeningScreen(
    screeningId: Long?,
    onBack: () -> Unit,
    viewModel: AddEditScreeningViewModel = hiltViewModel()
) {
    val movieTitle by viewModel.movieTitle.collectAsState()
    val selectedRoomId by viewModel.selectedRoomId.collectAsState()
    val dateText by viewModel.dateText.collectAsState()
    val timeText by viewModel.timeText.collectAsState()
    val rooms by viewModel.rooms.collectAsState()
    val saving by viewModel.saving.collectAsState()
    val done by viewModel.done.collectAsState()
    val error by viewModel.error.collectAsState()
    var roomExpanded by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(screeningId) { if (screeningId != null) viewModel.loadScreening(screeningId) }
    LaunchedEffect(done) { if (done) onBack() }
    LaunchedEffect(error) { error?.let { snackbar.showSnackbar(it); viewModel.clearError() } }

    Scaffold(
        topBar = { AppTopBar(title = if (screeningId != null) "Edit Screening" else "Add Screening", onBackClick = onBack) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            OutlinedTextField(
                value = movieTitle, onValueChange = viewModel::updateMovieTitle,
                label = { Text("Movie Title") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(expanded = roomExpanded, onExpandedChange = { roomExpanded = it }) {
                OutlinedTextField(
                    value = rooms.find { it.id == selectedRoomId }?.name ?: "",
                    onValueChange = {}, readOnly = true, label = { Text("Room") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roomExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(type = ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = roomExpanded, onDismissRequest = { roomExpanded = false }) {
                    rooms.forEach { room ->
                        DropdownMenuItem(
                            text = { Text("${room.name} (${room.rows}x${room.cols})") },
                            onClick = { viewModel.updateRoomId(room.id); roomExpanded = false }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = dateText, onValueChange = viewModel::updateDateText,
                label = { Text("Date (yyyy-MM-dd)") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = timeText, onValueChange = viewModel::updateTimeText,
                label = { Text("Time (HH:mm)") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = viewModel::save,
                enabled = movieTitle.isNotBlank() && selectedRoomId != null && !saving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (saving) "Saving..." else "Save")
            }
        }
    }
}
