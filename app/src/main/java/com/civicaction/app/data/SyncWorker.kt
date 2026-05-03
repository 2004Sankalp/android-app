package com.civicaction.app.data

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class SyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val reportDao = database.reportDao()

        val unsyncedReports = reportDao.getUnsyncedReports()
        if (unsyncedReports.isEmpty()) {
            return Result.success()
        }

        val auth = FirebaseAuth.getInstance()
        val firestore = FirebaseFirestore.getInstance()
        val storage = FirebaseStorage.getInstance()

        return try {
            // Ensure anonymous login
            if (auth.currentUser == null) {
                auth.signInAnonymously().await()
            }

            for (report in unsyncedReports) {
                // 1. Upload Image to Storage
                val imageUri = Uri.parse(report.imagePath)
                val storageRef = storage.reference.child("reports/${report.id}.jpg")
                storageRef.putFile(imageUri).await()
                val downloadUrl = storageRef.downloadUrl.await().toString()

                // 2. Save Document to Firestore
                val reportData = hashMapOf(
                    "id" to report.id,
                    "imageUrl" to downloadUrl,
                    "latitude" to report.latitude,
                    "longitude" to report.longitude,
                    "category" to report.category,
                    "timestamp" to report.timestamp,
                    "userId" to auth.currentUser?.uid,
                    "status" to "Reported"
                )

                firestore.collection("reports").document(report.id).set(reportData).await()

                // 3. Mark as Synced Locally
                reportDao.markAsSynced(report.id)
                Log.d("SyncWorker", "Successfully synced report: ${report.id}")
            }
            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Error syncing reports", e)
            Result.retry()
        }
    }
}
