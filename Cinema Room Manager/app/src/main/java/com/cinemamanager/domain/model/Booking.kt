package com.cinemamanager.domain.model

data class Booking(val id: Long = 0, val screeningId: Long, val seatRow: Int, val seatCol: Int, val customerName: String)
