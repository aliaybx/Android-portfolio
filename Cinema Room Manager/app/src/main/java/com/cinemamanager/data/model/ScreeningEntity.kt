package com.cinemamanager.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "screenings",
    foreignKeys = [ForeignKey(
        entity = RoomEntity::class,
        parentColumns = ["id"],
        childColumns = ["roomId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("roomId")]
)
data class ScreeningEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val movieTitle: String,
    val roomId: Long,
    val startTimeMillis: Long
)
