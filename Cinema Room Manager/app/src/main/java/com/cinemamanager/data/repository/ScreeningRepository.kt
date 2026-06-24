package com.cinemamanager.data.repository

import com.cinemamanager.data.ScreeningDao
import com.cinemamanager.data.ScreeningWithRoom
import com.cinemamanager.data.model.ScreeningEntity
import com.cinemamanager.domain.model.Screening
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScreeningRepository @Inject constructor(
    private val screeningDao: ScreeningDao
) {
    fun getAllScreenings(): Flow<List<Screening>> = screeningDao.getAllScreenings().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun getScreeningById(id: Long): Screening? = screeningDao.getScreeningById(id)?.toDomain()

    suspend fun upsertScreening(screening: Screening): Long =
        screeningDao.upsertScreening(screening.toEntity())

    suspend fun deleteScreening(screening: Screening) =
        screeningDao.deleteScreening(screening.toEntity())

    private fun ScreeningWithRoom.toDomain() = Screening(
        id = id,
        movieTitle = movieTitle,
        roomId = roomId,
        startTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(startTimeMillis), ZoneId.systemDefault()),
        roomName = roomName
    )

    private fun ScreeningEntity.toDomain() = Screening(
        id = id,
        movieTitle = movieTitle,
        roomId = roomId,
        startTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(startTimeMillis), ZoneId.systemDefault()),
        roomName = ""
    )

    private fun Screening.toEntity() = ScreeningEntity(
        id = id,
        movieTitle = movieTitle,
        roomId = roomId,
        startTimeMillis = startTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )
}
