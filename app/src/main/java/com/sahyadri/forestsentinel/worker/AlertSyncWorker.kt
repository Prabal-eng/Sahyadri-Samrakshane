package com.sahyadri.forestsentinel.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sahyadri.forestsentinel.data.local.AlertDatabase
import com.sahyadri.forestsentinel.data.local.SyncStatus
import com.sahyadri.forestsentinel.data.remote.FirebaseAlertRepository

/**
 * No Hilt — dependencies pulled directly from singletons.
 * WorkManager instantiates this via the default WorkerFactory.
 */
class AlertSyncWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    private val dao = AlertDatabase.get(ctx).dao()
    private val firebase = FirebaseAlertRepository()

    override suspend fun doWork(): Result {
        val pending = dao.getPending()
        if (pending.isEmpty()) return Result.success()

        var hadFailure = false
        pending.forEach { alert ->
            try {
                val key = firebase.push(alert)
                dao.updateSync(alert.id, SyncStatus.SYNCED, key)
            } catch (e: Exception) {
                dao.updateSync(alert.id, SyncStatus.FAILED, null)
                hadFailure = true
            }
        }
        return if (hadFailure) Result.retry() else Result.success()
    }
}
