package com.disposal.cartel.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.disposal.cartel.domain.model.WeightReading

@Database(entities = [WeightReading::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun weightDao(): WeightDao
}
