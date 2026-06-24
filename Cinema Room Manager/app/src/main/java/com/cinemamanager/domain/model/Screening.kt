package com.cinemamanager.domain.model

import java.time.LocalDateTime

data class Screening(
    val id: Long = 0,
    val movieTitle: String,
    val roomId: Long,
    val startTime: LocalDateTime,
    val roomName: String = ""
)
