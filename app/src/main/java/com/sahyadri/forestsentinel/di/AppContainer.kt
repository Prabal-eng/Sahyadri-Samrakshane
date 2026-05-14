package com.sahyadri.forestsentinel.di

import android.content.Context
import com.google.android.gms.location.LocationServices
import com.sahyadri.forestsentinel.data.local.AlertDatabase
import com.sahyadri.forestsentinel.data.remote.FirebaseAlertRepository
import com.sahyadri.forestsentinel.data.remote.GeminiVisionService
import com.sahyadri.forestsentinel.data.repository.AlertRepository
import com.sahyadri.forestsentinel.data.repository.LocationRepository

/**
 * Manual DI — replaces Hilt entirely.
 * Zero annotation processing, zero extra JVM, zero kapt.
 * Everything is a lazy singleton created on first access.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val db by lazy { AlertDatabase.get(appContext) }
    val dao by lazy { db.dao() }

    val firebaseRepo by lazy { FirebaseAlertRepository() }
    val geminiService by lazy { GeminiVisionService() }
    val fusedLocation by lazy { LocationServices.getFusedLocationProviderClient(appContext) }

    val alertRepository by lazy { AlertRepository(dao, firebaseRepo, appContext) }
    val locationRepository by lazy { LocationRepository(fusedLocation, appContext) }
}
