package com.cinemamanager.di

import com.cinemamanager.data.repository.BookingRepository
import com.cinemamanager.data.repository.RoomRepository
import com.cinemamanager.data.repository.ScreeningRepository
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    // Hilt @Inject constructors handle RoomRepository, ScreeningRepository, BookingRepository
}
