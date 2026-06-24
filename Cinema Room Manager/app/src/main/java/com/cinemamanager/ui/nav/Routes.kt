package com.cinemamanager.ui.nav

object Routes {
    const val ROOMS = "rooms"
    const val ADD_ROOM = "add_room?roomId={roomId}"
    const val SCREENINGS = "screenings"
    const val ADD_SCREENING = "add_screening?screeningId={screeningId}"
    const val SEATS = "seats/{screeningId}"

    fun addRoom(roomId: Long? = null) = if (roomId != null) "add_room?roomId=$roomId" else "add_room"
    fun addScreening(screeningId: Long? = null) = if (screeningId != null) "add_screening?screeningId=$screeningId" else "add_screening"
    fun seats(screeningId: Long) = "seats/$screeningId"
}
