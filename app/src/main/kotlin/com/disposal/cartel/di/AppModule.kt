package com.disposal.cartel.di

import android.content.Context
import androidx.room.Room
import com.disposal.cartel.data.local.db.AppDatabase
import com.disposal.cartel.data.local.db.WeightDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "cartel_db"
        ).build()
    }

    @Provides
    fun provideWeightDao(database: AppDatabase): WeightDao {
        return database.weightDao()
    }
}
