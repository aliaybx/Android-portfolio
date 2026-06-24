package com.cinemamanager.data.repository

import com.cinemamanager.data.RoomDao
import com.cinemamanager.data.model.RoomEntity
import com.cinemamanager.domain.model.Room
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomRepository @Inject constructor(
    private val roomDao: RoomDao
) {
    fun getAllRooms(): Flow<List<Room>> = roomDao.getAllRooms().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun getRoomById(id: Long): Room? = roomDao.getRoomById(id)?.toDomain()

    suspend fun upsertRoom(room: Room): Long = roomDao.upsertRoom(room.toEntity())

    suspend fun deleteRoom(room: Room) = roomDao.deleteRoom(room.toEntity())

    private fun RoomEntity.toDomain() = Room(id, name, rows, cols)
    private fun Room.toEntity() = RoomEntity(id, name, rows, cols)
}
