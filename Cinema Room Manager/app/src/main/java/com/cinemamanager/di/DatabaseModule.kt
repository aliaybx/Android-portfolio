package com.cinemamanager.di

import android.content.Context
import com.cinemamanager.data.BookingDao
import com.cinemamanager.data.CinemaDatabase
import com.cinemamanager.data.RoomDao
import com.cinemamanager.data.ScreeningDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CinemaDatabase =
        CinemaDatabase.getInstance(context)

    @Provides
    fun provideRoomDao(db: CinemaDatabase): RoomDao = db.roomDao()

    @Provides
    fun provideScreeningDao(db: CinemaDatabase): ScreeningDao = db.screeningDao()

    @Provides
    fun provideBookingDao(db: CinemaDatabase): BookingDao = db.bookingDao()
}
