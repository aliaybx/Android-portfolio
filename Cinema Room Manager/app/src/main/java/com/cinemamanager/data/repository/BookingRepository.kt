package com.cinemamanager.data.repository

import com.cinemamanager.data.BookingDao
import com.cinemamanager.data.model.BookingEntity
import com.cinemamanager.domain.model.Booking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRepository @Inject constructor(
    private val bookingDao: BookingDao
) {
    fun getBookingsForScreening(screeningId: Long): Flow<List<Booking>> =
        bookingDao.getBookingsForScreening(screeningId).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun createBooking(screeningId: Long, seatRow: Int, seatCol: Int, customerName: String): Long =
        bookingDao.createBooking(BookingEntity(screeningId = screeningId, seatRow = seatRow, seatCol = seatCol, customerName = customerName))

    suspend fun deleteBooking(booking: Booking) =
        bookingDao.deleteBooking(booking.toEntity())

    private fun BookingEntity.toDomain() = Booking(id, screeningId, seatRow, seatCol, customerName)
    private fun Booking.toEntity() = BookingEntity(id, screeningId, seatRow, seatCol, customerName)
}
