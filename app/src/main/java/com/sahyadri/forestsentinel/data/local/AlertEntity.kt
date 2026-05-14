package com.sahyadri.forestsentinel.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class SyncStatus { PENDING, SYNCED, FAILED }

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val alertType: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val photoPath: String,
    val aiSuggestion: String? = null,
    val aiConfidence: Float? = null,
    val notes: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val firebaseKey: String? = null
)
