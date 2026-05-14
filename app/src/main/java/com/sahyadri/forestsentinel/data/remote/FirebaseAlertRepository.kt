package com.sahyadri.forestsentinel.data.remote

import android.net.Uri
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import com.sahyadri.forestsentinel.data.local.AlertEntity
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.io.File

class FirebaseAlertRepository {
    private val db = FirebaseDatabase.getInstance()
    private val storage = FirebaseStorage.getInstance()

    suspend fun push(alert: AlertEntity): String {
        val photoUrl = uploadPhoto(alert.id, alert.photoPath)
        val payload = mapOf(
            "id" to alert.id,
            "alertType" to alert.alertType,
            "latitude" to alert.latitude,
            "longitude" to alert.longitude,
            "accuracy" to alert.accuracy,
            "photoUrl" to photoUrl,
            "aiSuggestion" to alert.aiSuggestion,
            "notes" to alert.notes,
            "timestamp" to alert.timestamp,
            "status" to "reported"
        )
        val ref = db.getReference("alerts").push()
        ref.setValue(payload).await()
        return ref.key ?: throw IllegalStateException("No Firebase key returned")
    }

    private suspend fun uploadPhoto(id: String, path: String): String {
        val ref = storage.reference.child("alerts/$id/photo.jpg")
        ref.putFile(Uri.fromFile(File(path))).await()
        return ref.downloadUrl.await().toString()
    }

    fun listenStatus(firebaseKey: String): Flow<String> = callbackFlow {
        val ref = db.getReference("alerts/$firebaseKey/status")
        val listener = object : ValueEventListener {
            override fun onDataChange(s: DataSnapshot) { trySend(s.getValue(String::class.java) ?: "reported") }
            override fun onCancelled(e: DatabaseError) { close(e.toException()) }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }
}
