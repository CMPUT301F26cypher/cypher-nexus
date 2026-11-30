package com.example.campsitereservationsystem

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import androidx.work.*
import java.util.concurrent.TimeUnit
import java.util.UUID

class MultiCampsiteLotteryRepository {

    private val db = Firebase.firestore

    private val lotteriesRef =
        db.collection("multiCampsiteLotteries")


    suspend fun createMultiLottery(
        multiLottery: MultiCampsiteLottery,
        context: Context
    ): Boolean {

        return try {

            // Save the Multi Lottery
            val documentReference = lotteriesRef
                .add(multiLottery)
                .await()

            // Get the actual Firestore document ID
            val lotteryId = documentReference.id

            // Get registration timestamps
            val startTime = multiLottery.registrationStartTimestamp
                ?.toDate()?.time

            val endTime = multiLottery.registrationEndTimestamp
                ?.toDate()?.time

            if (startTime == null || endTime == null) {
                throw IllegalStateException(
                    "Multi lottery registration timestamps are missing"
                )
            }

            // Schedule the worker that opens the lottery
            scheduleMultiLotteryStartWorker(
                context = context,
                lotteryId = lotteryId,
                startTime = startTime
            )

            // Schedule the worker that performs the lottery draw
            scheduleMultiLotteryWorker(
                context = context,
                lotteryId = lotteryId,
                endTime = endTime
            )

            println("Multi lottery successfully created")
            println("Start worker scheduled for: $startTime")
            println("Draw worker scheduled for: $endTime")

            true

        } catch (e: Exception) {

            println("Error creating multi lottery: ${e.message}")

            false
        }
    }


    suspend fun getAllMultiLotteries():
            List<MultiCampsiteLottery> {

        return try {

            lotteriesRef
                .get()
                .await()
                .documents
                .mapNotNull { document ->

                    document.toObject(
                        MultiCampsiteLottery::class.java
                    )?.copy(id = document.id)
                }

        } catch (e: Exception) {

            println(
                "Error retrieving multi lotteries: ${e.message}"
            )

            emptyList()
        }
    }

    suspend fun getMultiLotteryForCampsite(
        campsiteId: String
    ): MultiCampsiteLottery? {

        return try {

            val snapshot = lotteriesRef
                .whereArrayContains("campsiteIds", campsiteId)
                .get()
                .await()

            val now = Timestamp.now()

            snapshot.documents
                .mapNotNull { document ->

                    document.toObject(
                        MultiCampsiteLottery::class.java
                    )?.copy(id = document.id)

                }
                .firstOrNull { lottery ->

                    val start = lottery.registrationStartTimestamp
                    val end = lottery.registrationEndTimestamp

                    lottery.status == "OPEN" &&
                            start != null &&
                            end != null &&
                            now >= start &&
                            now <= end
                }

        } catch (e: Exception) {

            println("Error finding multi lottery: ${e.message}")

            null
        }
    }
    suspend fun joinMultiWaitingList(
        lotteryId: String,
        entrant: User
    ): Boolean {

        return try {

            val document = lotteriesRef.document(lotteryId)

            db.runTransaction { transaction ->

                val snapshot = transaction.get(document)

                if (!snapshot.exists()) {
                    return@runTransaction false
                }

                val lottery = snapshot.toObject(
                    MultiCampsiteLottery::class.java
                ) ?: return@runTransaction false

                val now = Timestamp.now()
                val start = lottery.registrationStartTimestamp
                val end = lottery.registrationEndTimestamp

                if (
                    lottery.status != "OPEN" ||
                    start == null ||
                    end == null ||
                    now < start ||
                    now > end
                ) {
                    return@runTransaction false
                }

                if (lottery.waitingList.any { it.id == entrant.id }) {
                    return@runTransaction false
                }

                if (
                    lottery.capacity > 0 &&
                    lottery.waitingList.size >= lottery.capacity
                ) {
                    return@runTransaction false
                }

                val updatedList = lottery.waitingList + entrant

                transaction.update(
                    document,
                    "waitingList",
                    updatedList
                )

                if (
                    lottery.capacity > 0 &&
                    updatedList.size >= lottery.capacity
                ) {
                    transaction.update(
                        document,
                        "status",
                        "FULL"
                    )
                }

                true

            }.await()

        } catch (e: Exception) {

            println("Error joining multi waiting list: ${e.message}")

            false
        }
    }

    suspend fun saveMultiLotteryDraw(
        lotteryId: String,
        winners: List<User>,
        assignments: Map<String, List<String>>
    ): Boolean {

        return try {

            lotteriesRef
                .document(lotteryId)
                .update(
                    mapOf(
                        "winners" to winners,
                        "winnerAssignments" to assignments,
                        "status" to "COMPLETED"
                    )
                )
                .await()

            true

        } catch (e: Exception) {

            println("Error saving multi lottery draw: ${e.message}")

            false
        }
    }

    fun scheduleMultiLotteryStartWorker(
        context: Context,
        lotteryId: String,
        startTime: Long
    ) {

        val delay = (startTime - System.currentTimeMillis())
            .coerceAtLeast(0L)

        val workRequest =
            OneTimeWorkRequestBuilder<MultiLotteryStartWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf("lotteryId" to lotteryId)
                )
                .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "multi_lottery_start_$lotteryId",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun scheduleMultiLotteryWorker(
        context: Context,
        lotteryId: String,
        endTime: Long
    ) {

        val delay = (endTime - System.currentTimeMillis())
            .coerceAtLeast(0L)

        val workRequest =
            OneTimeWorkRequestBuilder<MultiLotteryWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf("lotteryId" to lotteryId)
                )
                .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "multi_lottery_$lotteryId",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    suspend fun getJoinedMultiLotteries(
        entrantId: String
    ): List<MultiCampsiteLottery> {

        return try {

            lotteriesRef.get()
                .await()
                .documents
                .mapNotNull { document ->

                    document.toObject(
                        MultiCampsiteLottery::class.java
                    )?.copy(id = document.id)

                }
                .filter { lottery ->

                    lottery.waitingList.any {
                        it.id == entrantId
                    }
                }

        } catch (e: Exception) {

            println(
                "Error retrieving joined Multi Lotteries: ${e.message}"
            )

            throw e
        }
    }
    suspend fun leaveMultiWaitingList(
        lotteryId: String,
        entrantId: String
    ): Boolean {

        return try {

            val document = lotteriesRef.document(lotteryId)

            db.runTransaction { transaction ->

                val snapshot = transaction.get(document)

                if (!snapshot.exists()) {
                    return@runTransaction false
                }

                val lottery = snapshot.toObject(
                    MultiCampsiteLottery::class.java
                ) ?: return@runTransaction false


                if (lottery.status != "OPEN" && lottery.status != "FULL") {
                    return@runTransaction false
                }

                val endTime = lottery.registrationEndTimestamp
                    ?: return@runTransaction false

                if (Timestamp.now() > endTime) {
                    return@runTransaction false
                }

                val updatedList = lottery.waitingList
                    .filterNot { it.id == entrantId }

                if (updatedList.size == lottery.waitingList.size) {
                    return@runTransaction false
                }

                transaction.update(
                    document,
                    "waitingList",
                    updatedList
                )

                // If someone leaves a full lottery, reopen it.
                if (lottery.status == "FULL") {
                    transaction.update(
                        document,
                        "status",
                        "OPEN"
                    )
                }

                true

            }.await()

        } catch (e: Exception) {

            println(
                "Error leaving Multi Lottery: ${e.message}"
            )

            false
        }
    }
}