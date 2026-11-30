package com.example.campsitereservationsystem

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class MultiLotteryStartWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {

        val lotteryId = inputData.getString("lotteryId")
            ?: return Result.failure()

        return try {

            val db = Firebase.firestore

            // Retrieve multi lottery from Firestore
            val document = db.collection("multiCampsiteLotteries")
                .document(lotteryId)
                .get()
                .await()

            if (!document.exists()) {
                return Result.failure()
            }

            val lottery = document.toObject(
                MultiCampsiteLottery::class.java
            ) ?: return Result.failure()

            // Only open lotteries that are currently CLOSED
            if (lottery.status != "CLOSED") {
                return Result.success()
            }

            // Check registration start time
            val startTime = lottery.registrationStartTimestamp
                ?.toDate()?.time
                ?: return Result.failure()

            val currentTime = System.currentTimeMillis()

            Log.d(
                "MultiLotteryStartWorker",
                "Current time: $currentTime, Start time: $startTime"
            )

            // Safety check in case the worker runs early
            if (currentTime < startTime) {
                Log.d(
                    "MultiLotteryStartWorker",
                    "Registration has not started yet. Retrying."
                )
                return Result.retry()
            }

            // Registration has started!
            document.reference.update("status", "OPEN").await()

            Log.d(
                "MultiLotteryStartWorker",
                "Multi lottery is now OPEN"
            )

            Result.success()

        } catch (e: Exception) {

            Log.e(
                "MultiLotteryStartWorker",
                "Worker failed: ${e.message}",
                e
            )

            Result.retry()
        }
    }
}