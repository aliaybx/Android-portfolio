package com.cinemamanager.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.cinemamanager.data.model.BookingEntity
import com.cinemamanager.data.model.RoomEntity
import com.cinemamanager.data.model.ScreeningEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomDao {
    @Query("SELECT * FROM rooms ORDER BY name")
    fun getAllRooms(): Flow<List<RoomEntity>>

    @Query("SELECT * FROM rooms WHERE id = :id")
    suspend fun getRoomById(id: Long): RoomEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoom(room: RoomEntity): Long

    @Delete
    suspend fun deleteRoom(room: RoomEntity)
}

data class ScreeningWithRoom(
    val id: Long,
    val movieTitle: String,
    val roomId: Long,
    val startTimeMillis: Long,
    val roomName: String
)

@Dao
interface ScreeningDao {
    @Query("SELECT s.id, s.movieTitle, s.roomId, s.startTimeMillis, r.name AS roomName FROM screenings s INNER JOIN rooms r ON r.id = s.roomId ORDER BY s.startTimeMillis DESC")
    fun getAllScreenings(): Flow<List<ScreeningWithRoom>>

    @Query("SELECT * FROM screenings WHERE id = :id")
    suspend fun getScreeningById(id: Long): ScreeningEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScreening(screening: ScreeningEntity): Long

    @Delete
    suspend fun deleteScreening(screening: ScreeningEntity)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE screeningId = :screeningId")
    fun getBookingsForScreening(screeningId: Long): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE screeningId = :screeningId AND seatRow = :row AND seatCol = :col")
    suspend fun getBooking(screeningId: Long, row: Int, col: Int): BookingEntity?

    @Insert
    suspend fun createBooking(booking: BookingEntity): Long

    @Delete
    suspend fun deleteBooking(booking: BookingEntity)
}

@Database(
    entities = [RoomEntity::class, ScreeningEntity::class, BookingEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CinemaDatabase : RoomDatabase() {
    abstract fun roomDao(): RoomDao
    abstract fun screeningDao(): ScreeningDao
    abstract fun bookingDao(): BookingDao

    companion object {
        @Volatile
        private var INSTANCE: CinemaDatabase? = null

        fun getInstance(context: Context): CinemaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CinemaDatabase::class.java,
                    "cinema_manager.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
