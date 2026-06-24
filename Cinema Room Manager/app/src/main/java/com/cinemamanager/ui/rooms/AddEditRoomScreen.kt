package com.cinemamanager.ui.rooms

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cinemamanager.ui.components.AppTopBar

@Composable
fun AddEditRoomScreen(
    roomId: Long?,
    onBack: () -> Unit,
    viewModel: AddEditRoomViewModel = hiltViewModel()
) {
    val name by viewModel.name.collectAsState()
    val rows by viewModel.rows.collectAsState()
    val cols by viewModel.cols.collectAsState()
    val saving by viewModel.saving.collectAsState()
    val done by viewModel.done.collectAsState()

    LaunchedEffect(roomId) { if (roomId != null) viewModel.loadRoom(roomId) }
    LaunchedEffect(done) { if (done) onBack() }

    Scaffold(
        topBar = { AppTopBar(title = if (roomId != null) "Edit Room" else "Add Room", onBackClick = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = viewModel::updateName,
                label = { Text("Room Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = if (rows == 0) "" else rows.toString(),
                onValueChange = { viewModel.updateRows(it.toIntOrNull() ?: 0) },
                label = { Text("Rows (A-Z)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = if (cols == 0) "" else cols.toString(),
                onValueChange = { viewModel.updateCols(it.toIntOrNull() ?: 0) },
                label = { Text("Columns (1-50)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = viewModel::save,
                enabled = name.isNotBlank() && rows > 0 && cols > 0 && !saving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (saving) "Saving..." else "Save")
            }
        }
    }
}
