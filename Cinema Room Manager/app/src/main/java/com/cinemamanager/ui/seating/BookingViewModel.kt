package com.cinemamanager.ui.seating

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cinemamanager.data.repository.BookingRepository
import com.cinemamanager.data.repository.RoomRepository
import com.cinemamanager.data.repository.ScreeningRepository
import com.cinemamanager.domain.model.Booking
import com.cinemamanager.domain.model.Screening
import com.cinemamanager.ui.components.SeatState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val screeningRepository: ScreeningRepository,
    private val roomRepository: RoomRepository,
    private val bookingRepository: BookingRepository
) : ViewModel() {

    private val _screening = MutableStateFlow<Screening?>(null)
    val screening: StateFlow<Screening?> = _screening.asStateFlow()

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    private val _selectedSeat = MutableStateFlow<Pair<Int, Int>?>(null)
    val selectedSeat: StateFlow<Pair<Int, Int>?> = _selectedSeat.asStateFlow()

    private val _seats = MutableStateFlow<List<SeatState>>(emptyList())
    val seats: StateFlow<List<SeatState>> = _seats.asStateFlow()

    private val _rowCount = MutableStateFlow(0)
    val rowCount: StateFlow<Int> = _rowCount.asStateFlow()

    private val _colCount = MutableStateFlow(0)
    val colCount: StateFlow<Int> = _colCount.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadScreening(screeningId: Long) {
        viewModelScope.launch {
            val s = screeningRepository.getScreeningById(screeningId) ?: run {
                _error.value = "Screening not found"
                return@launch
            }
            val room = roomRepository.getRoomById(s.roomId) ?: run {
                _error.value = "Room not found"
                return@launch
            }
            _screening.value = s
            _rowCount.value = room.rows
            _colCount.value = room.cols

            combine(
                bookingRepository.getBookingsForScreening(screeningId).catch { _error.value = "Failed to load bookings" },
                _selectedSeat
            ) { bookings, selected -> buildSeatList(bookings, room.rows, room.cols, selected) }
                .collect { _seats.value = it }
        }
    }

    private fun buildSeatList(
        bookings: List<Booking>, rows: Int, cols: Int, selected: Pair<Int, Int>?
    ): List<SeatState> {
        val bookedSet = bookings.map { Pair(it.seatRow, it.seatCol) }.toSet()
        return (0 until rows).flatMap { r ->
            (0 until cols).map { c ->
                SeatState(
                    row = r, col = c,
                    isBooked = Pair(r, c) in bookedSet,
                    isSelected = Pair(r, c) == selected,
                    customerName = bookings.find { it.seatRow == r && it.seatCol == c }?.customerName
                )
            }
        }
    }

    fun selectSeat(row: Int, col: Int) {
        val current = _selectedSeat.value
        _selectedSeat.value = if (current == Pair(row, col)) null else Pair(row, col)
    }

    fun bookSelectedSeat(customerName: String) {
        val seat = _selectedSeat.value ?: return
        viewModelScope.launch {
            try {
                bookingRepository.createBooking(_screening.value!!.id, seat.first, seat.second, customerName)
                _selectedSeat.value = null
            } catch (e: Exception) {
                _error.value = "Failed to book seat"
            }
        }
    }

    fun clearError() { _error.value = null }
}
