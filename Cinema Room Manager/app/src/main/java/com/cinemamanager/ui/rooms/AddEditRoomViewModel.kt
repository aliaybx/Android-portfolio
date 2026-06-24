package com.cinemamanager.ui.rooms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cinemamanager.data.repository.RoomRepository
import com.cinemamanager.domain.model.Room
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditRoomViewModel @Inject constructor(
    private val repository: RoomRepository
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _rows = MutableStateFlow(8)
    val rows: StateFlow<Int> = _rows.asStateFlow()

    private val _cols = MutableStateFlow(10)
    val cols: StateFlow<Int> = _cols.asStateFlow()

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    private val _done = MutableStateFlow(false)
    val done: StateFlow<Boolean> = _done.asStateFlow()

    private var editingId: Long? = null

    fun loadRoom(roomId: Long) {
        viewModelScope.launch {
            val room = repository.getRoomById(roomId) ?: return@launch
            editingId = room.id
            _name.value = room.name
            _rows.value = room.rows
            _cols.value = room.cols
        }
    }

    fun updateName(value: String) { _name.value = value }
    fun updateRows(value: Int) { _rows.value = value.coerceIn(1, 26) }
    fun updateCols(value: Int) { _cols.value = value.coerceIn(1, 50) }

    fun save() {
        viewModelScope.launch {
            _saving.value = true
            try {
                repository.upsertRoom(Room(id = editingId ?: 0, name = _name.value, rows = _rows.value, cols = _cols.value))
                _done.value = true
            } catch (e: Exception) {
                _saving.value = false
            }
        }
    }
}
