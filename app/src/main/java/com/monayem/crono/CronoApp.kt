package com.monayem.crono

import android.app.Application
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class CronoApp : Application() {

    override fun onCreate() {
        super.onCreate()
        setupCTWorker()
    }

    private fun setupCTWorker() {
        try {
            val workRequest = PeriodicWorkRequestBuilder<CTWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(this).enqueue(workRequest)
        } catch (e: Exception) {
            // Ignored during unit tests if WorkManager is not initialized
        }
    }
}
