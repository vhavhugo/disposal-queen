package com.disposal.cartel.data.local.db

import androidx.room.*
import com.disposal.cartel.domain.model.WeightReading
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightDao {
    @Query("SELECT * FROM WeightReading")
    fun getAllWeights(): Flow<List<WeightReading>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(weight: WeightReading)
}
