package com.cinemamanager.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bookings",
    foreignKeys = [ForeignKey(
        entity = ScreeningEntity::class,
        parentColumns = ["id"],
        childColumns = ["screeningId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [
        Index("screeningId"),
        Index("screeningId", "seatRow", "seatCol", unique = true)
    ]
)
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val screeningId: Long,
    val seatRow: Int,
    val seatCol: Int,
    val customerName: String
)
