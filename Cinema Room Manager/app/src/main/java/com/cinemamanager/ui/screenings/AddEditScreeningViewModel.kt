package com.cinemamanager.ui.screenings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cinemamanager.data.repository.RoomRepository
import com.cinemamanager.data.repository.ScreeningRepository
import com.cinemamanager.domain.model.Room
import com.cinemamanager.domain.model.Screening
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class AddEditScreeningViewModel @Inject constructor(
    private val screeningRepository: ScreeningRepository,
    private val roomRepository: RoomRepository
) : ViewModel() {

    private val _movieTitle = MutableStateFlow("")
    val movieTitle: StateFlow<String> = _movieTitle.asStateFlow()

    private val _selectedRoomId = MutableStateFlow<Long?>(null)
    val selectedRoomId: StateFlow<Long?> = _selectedRoomId.asStateFlow()

    private val _dateText = MutableStateFlow(LocalDate.now().toString())
    val dateText: StateFlow<String> = _dateText.asStateFlow()

    private val _timeText = MutableStateFlow("18:00")
    val timeText: StateFlow<String> = _timeText.asStateFlow()

    private val _rooms = MutableStateFlow<List<Room>>(emptyList())
    val rooms: StateFlow<List<Room>> = _rooms.asStateFlow()

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    private val _done = MutableStateFlow(false)
    val done: StateFlow<Boolean> = _done.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var editingId: Long? = null

    init {
        viewModelScope.launch { _rooms.value = roomRepository.getAllRooms().first() }
    }

    fun loadScreening(screeningId: Long) {
        viewModelScope.launch {
            val s = screeningRepository.getScreeningById(screeningId) ?: return@launch
            editingId = s.id
            _movieTitle.value = s.movieTitle
            _selectedRoomId.value = s.roomId
            _dateText.value = s.startTime.toLocalDate().toString()
            _timeText.value = s.startTime.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))
        }
    }

    fun updateMovieTitle(v: String) { _movieTitle.value = v }
    fun updateRoomId(v: Long) { _selectedRoomId.value = v }
    fun updateDateText(v: String) { _dateText.value = v }
    fun updateTimeText(v: String) { _timeText.value = v }

    fun save() {
        viewModelScope.launch {
            _saving.value = true
            try {
                val date = LocalDate.parse(_dateText.value)
                val time = LocalTime.parse(_timeText.value)
                screeningRepository.upsertScreening(
                    Screening(
                        id = editingId ?: 0,
                        movieTitle = _movieTitle.value,
                        roomId = _selectedRoomId.value ?: return@launch,
                        startTime = LocalDateTime.of(date, time)
                    )
                )
                _done.value = true
            } catch (e: Exception) {
                _error.value = "Invalid date/time format. Use yyyy-MM-dd for date and HH:mm for time."
                _saving.value = false
            }
        }
    }

    fun clearError() { _error.value = null }
}
