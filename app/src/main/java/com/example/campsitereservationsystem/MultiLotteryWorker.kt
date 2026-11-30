package com.example.campsitereservationsystem

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class MultiLotteryWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {

        val lotteryId = inputData.getString("lotteryId")
            ?: return Result.failure()

        return try {

            val db = Firebase.firestore

            val document = db.collection("multiCampsiteLotteries")
                .document(lotteryId)
                .get()
                .await()

            if (!document.exists()) {
                return Result.failure()
            }

            val lottery = document.toObject(
                MultiCampsiteLottery::class.java
            )?.copy(id = document.id)
                ?: return Result.failure()

            if (
                lottery.status != "OPEN" &&
                lottery.status != "FULL"
            ) {
                return Result.success()
            }

            val endTime = lottery.registrationEndTimestamp
                ?.toDate()?.time
                ?: return Result.failure()

            if (System.currentTimeMillis() < endTime) {
                return Result.retry()
            }

            val repository = MultiCampsiteLotteryRepository()

            val assignments = MultiLotteryDraw(
                lottery = lottery,
                repository = repository
            )

            Log.d(
                "MultiLotteryWorker",
                "Multi Lottery draw completed. Assignments: $assignments"
            )

            Result.success()

        } catch (e: Exception) {

            Log.e(
                "MultiLotteryWorker",
                "Multi Lottery draw failed",
                e
            )

            Result.retry()
        }
    }
}
