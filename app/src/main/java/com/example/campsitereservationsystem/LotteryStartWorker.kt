package com.example.campsitereservationsystem

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class LotteryStartWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {

        val campsiteID = inputData.getString("campsiteID")
            ?: return Result.failure()

        return try {

            val db = Firebase.firestore

            // Retrieve lottery from Firestore
            val document = db.collection("lotteries")
                .document(campsiteID)
                .get()
                .await()

            if (!document.exists()) {
                return Result.failure()
            }

            val lottery = document.toObject(Lottery::class.java)
                ?: return Result.failure()

            // Only open lotteries that are currently CLOSED
            if (lottery.status != "CLOSED") {
                return Result.success()
            }

            // Check registration start time
            val startTime = lottery.registrationStartTimestamp
                ?.toDate()?.time
                ?: return Result.failure()

            val currentTime = System.currentTimeMillis()

            // Safety check in case the worker runs early
            if (currentTime < startTime) {
                return Result.retry()
            }

            // Registration has started!
            document.reference.update("status", "OPEN").await()

            Log.d("LotteryStartWorker", "Lottery is now OPEN")

            Result.success()

        } catch (e: Exception) {
            Log.e("LotteryStartWorker", "Worker failed: ${e.message}", e)
            Result.retry()
        }
    }
}