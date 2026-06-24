package com.cinemamanager.ui.rooms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cinemamanager.data.repository.RoomRepository
import com.cinemamanager.domain.model.Room
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoomViewModel @Inject constructor(
    private val repository: RoomRepository
) : ViewModel() {

    private val _rooms = MutableStateFlow<List<Room>>(emptyList())
    val rooms: StateFlow<List<Room>> = _rooms.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllRooms().catch { e ->
                _error.value = e.message ?: "Failed to load rooms"
            }.collect { _rooms.value = it }
        }
    }

    fun deleteRoom(room: Room) {
        viewModelScope.launch {
            try {
                repository.deleteRoom(room)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to delete room"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
