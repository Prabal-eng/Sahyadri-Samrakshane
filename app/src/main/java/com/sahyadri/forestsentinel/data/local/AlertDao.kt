package com.sahyadri.forestsentinel.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alert: AlertEntity)

    @Query("SELECT * FROM alerts ORDER BY timestamp DESC")
    fun getAll(): Flow<List<AlertEntity>>

    @Query("SELECT * FROM alerts WHERE syncStatus = 'PENDING'")
    suspend fun getPending(): List<AlertEntity>

    @Query("UPDATE alerts SET syncStatus = :status, firebaseKey = :key WHERE id = :id")
    suspend fun updateSync(id: String, status: SyncStatus, key: String?)
}
