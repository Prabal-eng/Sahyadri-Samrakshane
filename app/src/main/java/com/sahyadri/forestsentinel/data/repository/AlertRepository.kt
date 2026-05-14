package com.sahyadri.forestsentinel.data.repository

import android.content.Context
import androidx.work.*
import com.sahyadri.forestsentinel.data.local.AlertDao
import com.sahyadri.forestsentinel.data.local.AlertEntity
import com.sahyadri.forestsentinel.data.local.SyncStatus
import com.sahyadri.forestsentinel.data.remote.FirebaseAlertRepository
import com.sahyadri.forestsentinel.worker.AlertSyncWorker
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class AlertRepository(
    private val dao: AlertDao,
    private val firebase: FirebaseAlertRepository,
    private val context: Context
) {
    fun getAll(): Flow<List<AlertEntity>> = dao.getAll()

    suspend fun submit(alert: AlertEntity) {
        dao.insert(alert)
        enqueueSyncWorker()
    }

    fun listenStatus(key: String) = firebase.listenStatus(key)

    private fun enqueueSyncWorker() {
        val req = OneTimeWorkRequestBuilder<AlertSyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork("alert_sync", ExistingWorkPolicy.KEEP, req)
    }
}
