package com.example.campsitereservationsystem

import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

internal data class WonLotteryOpportunity(
    val id: String,
    val title: String,
    val bookingEnd: Timestamp?,
    val isMultiLottery: Boolean = false
)

internal data class LotteryBookingOption(
    val lottery: WonLotteryOpportunity,
    val campsite: Campsite
)

internal class LotteryBookingProblem(message: String) : Exception(message)

/* Adds remote booking without changing local demo controller. */
internal class LotteryBookingRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val lotteries = db.collection("lotteries")
    private val campsites = CampsiteRepository(db)
    private val rejectedBookings = db.collection("rejectedBookings")


    suspend fun availableBookings(userID: String): List<LotteryBookingOption> {
        if (userID.isBlank()) return emptyList()

        val now = Timestamp.now()

        val usedReservationIDs = db.collection("reservations")
            .whereEqualTo("entrantID", userID)
            .get()
            .await()
            .documents
            .map { it.id }
            .toSet()

        val rejectedBookingsForUser = rejectedBookings
            .whereEqualTo("entrantID", userID)
            .get()
            .await()
            .documents

        val rejectedLotteryIDs = rejectedBookingsForUser.mapNotNull {
            val id = it.getString("lotteryID") ?: return@mapNotNull null
            val isMulti = it.getBoolean("isMultiLottery") ?: false
            "${if (isMulti) "MULTI" else "REGULAR"}/$id"
        }.toSet()

        val options = mutableListOf<LotteryBookingOption>()

        // -----------------------------------------
        // 1. Retrieve regular lottery wins
        // -----------------------------------------

        val regularDocuments = lotteries.get().await().documents

        for (document in regularDocuments) {


            if (
                document.getString("status") != "COMPLETED" ||
                !document.hasUser("winners", userID) ||
                bookingPeriodProblem(document, now) != null
            ) continue

            val bookingID = reservationID(document.id, userID)

            if (
                bookingID in usedReservationIDs ||
                "REGULAR/${document.id}" in rejectedLotteryIDs
            ) continue

            val name = (document.get("campsite") as? Map<*, *>)
                ?.get("name") as? String

            val lottery = WonLotteryOpportunity(
                id = document.id,
                title = name?.takeIf { it.isNotBlank() }
                    ?: "Lottery ${document.id}",
                bookingEnd = document.getTimestamp("bookingEndTimestamp")
            )

            val campsite = campsites.getById(document.campsiteID())
                ?: continue

            options.add(
                LotteryBookingOption(
                    lottery = lottery,
                    campsite = campsite
                )
            )
        }

        // -----------------------------------------
        // 2. Retrieve multi-campsite lottery wins
        // -----------------------------------------

        val multiDocuments = db.collection("multiCampsiteLotteries")
            .get()
            .await()
            .documents

        for (document in multiDocuments) {
            println("========== MULTI LOTTERY DEBUG ==========")
            println("Lottery ID: ${document.id}")
            println("Status: ${document.getString("status")}")
            println("Entrant ID: $userID")
            println("Winners: ${document.get("winners")}")
            println("Assignments: ${document.get("winnerAssignments")}")
            println("Booking start: ${document.getTimestamp("bookingStartTimestamp")}")
            println("Booking end: ${document.getTimestamp("bookingEndTimestamp")}")

            if (
                document.getString("status") != "COMPLETED" ||
                !document.hasUser("winners", userID) ||
                bookingPeriodProblem(document, now) != null
            ) continue

            val bookingID = reservationID(
                document.id,
                userID,
                isMultiLottery = true
            )

            if (
                bookingID in usedReservationIDs ||
                "MULTI/${document.id}" in rejectedLotteryIDs
            ) continue

            // Find the campsite assigned to this entrant.
            // Firebase stores assignments as:
            // campsiteID -> List of entrant IDs

            val assignments = document.get("winnerAssignments") as? Map<*, *>

            val assignedCampsiteID = assignments
                ?.entries
                ?.firstOrNull { entry ->
                    val entrantIDs = entry.value as? List<*>
                    entrantIDs?.contains(userID) == true
                }
                ?.key as? String

            if (assignedCampsiteID.isNullOrBlank()) {
                println("SKIPPED: No campsite assigned to entrant")
                continue
            }

            println("SUCCESS: Entrant assigned to campsite $assignedCampsiteID")

            // Retrieve the actual assigned campsite
            val campsite = campsites.getById(assignedCampsiteID)
                ?: run {
                    println("SKIPPED: Could not find campsite $assignedCampsiteID")
                    continue
                }

            println("Assigned key: '$assignedCampsiteID' -> campsite.id='${campsite.id}'")

            println("SUCCESS: Found assigned campsite ${campsite.name}")

                val lottery = WonLotteryOpportunity(
                    id = document.id,
                    title = document.getString("groupName")
                        ?.takeIf { it.isNotBlank() }
                        ?: "Multi Campsite Lottery",
                    bookingEnd = document.getTimestamp("bookingEndTimestamp"),
                    isMultiLottery = true
                )

                options.add(
                    LotteryBookingOption(
                        lottery = lottery,
                        campsite = campsite
                    )
                )
            }

        // -----------------------------------------
        // 3. Return one combined booking list
        // -----------------------------------------

        return options.sortedWith(
            compareBy<LotteryBookingOption> {
                it.lottery.bookingEnd?.seconds ?: Long.MAX_VALUE
            }.thenBy {
                it.campsite.name
            }
        )
    }


    suspend fun schedule(campsiteID: String): AvailabilitySchedule {
        return readSchedule(db.collection("availabilitySchedules").document(campsiteID).get().await())
    }

    suspend fun confirm(
        lottery: WonLotteryOpportunity,
        user: User,
        campsite: Campsite,
        checkIn: String,
        checkOut: String,
        acceptedRules: Boolean
    ): Reservation {
        if (user.id.isBlank() || !Permissions().isAllowed(user.roles, Action.RESERVE_CAMPSITE)) {
            throw LotteryBookingProblem("Sign in as an entrant to reserve a campsite.")
        }
        if (!acceptedRules) throw LotteryBookingProblem("Please accept the campsite rules.")

        val lotteryRef = if (lottery.isMultiLottery) {
            db.collection("multiCampsiteLotteries").document(lottery.id)
        } else {
            lotteries.document(lottery.id)
        }
        val campsiteRef = db.collection("campsites").document(campsite.id)
        val scheduleRef = db.collection("availabilitySchedules").document(campsite.id)
        val reservationRef = db.collection("reservations")
            .document(
                reservationID(
                    lottery.id,
                    user.id,
                    lottery.isMultiLottery
                )
            )
        val notificationRef = db.collection("notifications").document()

        return db.runTransaction { transaction ->
            val currentLottery = transaction.get(lotteryRef)
            if (
                currentLottery.getString("status") != "COMPLETED" ||
                !currentLottery.hasUser("winners", user.id)
            ) {
                throw LotteryBookingProblem(
                    "This lottery does not have a winning opportunity for you."
                )
            }

            if (lottery.isMultiLottery) {
                val assignments = currentLottery.get("winnerAssignments") as? Map<*, *>
                val entrants = assignments?.get(campsite.id) as? List<*> ?: emptyList<Any>()

                if (user.id !in entrants.filterIsInstance<String>()) {
                    throw LotteryBookingProblem(
                        "This campsite was not assigned to you in this Multi Lottery."
                    )
                }
            } else {

                if (campsite.id != currentLottery.campsiteID()) {
                    throw LotteryBookingProblem(
                        "This campsite does not belong to this lottery."
                    )
                }
            }

            val existing = transaction.get(reservationRef).toObject(Reservation::class.java)
            if (existing != null) {
                throw LotteryBookingProblem("This win has already been used. Go back and refresh the Booking list.")
            }
            checkBookingPeriod(currentLottery)

            val currentCampsite = transaction.get(campsiteRef)
            if (!currentCampsite.exists()) throw LotteryBookingProblem("This campsite is no longer available.")
            if (currentCampsite.getString("rules").orEmpty() != campsite.rules) {
                throw LotteryBookingProblem("The campsite rules changed. Choose the campsite again to review them.")
            }
            val availability = readSchedule(transaction.get(scheduleRef))
            val problem = lotteryDateProblem(availability, checkIn, checkOut)
            if (problem.isNotEmpty()) throw LotteryBookingProblem(problem)

            // Real dates: the nights of the stay, for example ["2027-01-09", "2027-01-10"].
            val nights = CalendarDates.nightsBetween(checkIn, checkOut).toSet()
            val reservation = Reservation(
                reservationID = reservationRef.id,
                campsiteID = campsite.id,
                entrantID = user.id,
                startDate = checkIn,
                endDate = checkOut,
                status = ReserveStatus.CONFIRMED,
                rulesAcknowledged = true
            )

            // Moving the nights from "available" to "booked".
            transaction.update(scheduleRef, mapOf(
                "availableDates" to (availability.availableDates - nights).sorted(),
                "bookedDates" to (availability.bookedDates + nights).sorted()
            ))
            transaction.set(reservationRef, reservation)
            reservation

            // Reservation Confirmation Notification
            val notification = Notification(
                notifID = notificationRef.id,
                senderID = campsite.ownerId,
                receiverID = user.id,
                message= "Your reservation at ${campsite.name} " +
                        "from $checkIn to $checkOut has been confirmed.",
                timestamp = System.currentTimeMillis()
            )
            transaction.set(notificationRef, notification)
            reservation
        }.await()
    }
    suspend fun rejectBooking(
        userID: String,
        lotteryID: String,
        isMultiLottery: Boolean = false
    ) {
        if (userID.isBlank() || lotteryID.isBlank()) {
            throw LotteryBookingProblem("Invalid booking information.")
        }

        val rejectionID = reservationID(
            lotteryID,
            userID,
            isMultiLottery
        )

        rejectedBookings.document(rejectionID).set(
            mapOf(
                "entrantID" to userID,
                "lotteryID" to lotteryID,
                "isMultiLottery" to isMultiLottery,
                "rejectedAt" to Timestamp.now()
            )
        ).await()
    }
}

/* Matches LotteryRepository, which stores a lottery under its campsite ID. */
private fun DocumentSnapshot.campsiteID(): String {
    return getString("campsiteID")?.takeIf { it.isNotBlank() } ?: id
}

private fun DocumentSnapshot.hasUser(field: String, userID: String): Boolean {
    return userID.isNotBlank() && (get(field) as? List<*>).orEmpty().any {
        (it as? Map<*, *>)?.get("id") == userID
    }
}

private fun reservationID(
    lotteryID: String,
    userID: String,
    isMultiLottery: Boolean = false
): String {

    val prefix = if (isMultiLottery) {
        "MULTI-LOTTERY-"
    } else {
        "LOTTERY-"
    }

    return prefix + UUID.nameUUIDFromBytes(
        "$lotteryID/$userID".toByteArray(Charsets.UTF_8)
    )
}

private fun readSchedule(document: DocumentSnapshot): AvailabilitySchedule {
    if (!document.exists()) throw LotteryBookingProblem("The owner has not published availability for this campsite.")
    // Real dates, read the same way as everywhere else (see AvailabilityRepository.kt).
    return readAvailabilitySchedule(document)
}

private fun bookingPeriodProblem(document: DocumentSnapshot, now: Timestamp): String? {
    val start = document.getTimestamp("bookingStartTimestamp")
    val end = document.getTimestamp("bookingEndTimestamp")
    if (start == null && end == null)
        return null
    if (start == null || end == null || end <= start) {
        return "The owner needs to complete the lottery's booking period."
    }
    if (now < start) return "Booking for this lottery has not opened yet."
    if (now >= end) return "The booking deadline has passed."
    return null
}

private fun checkBookingPeriod(document: DocumentSnapshot) {
    bookingPeriodProblem(document, Timestamp.now())?.let { throw LotteryBookingProblem(it) }
}

/**
 * Checks a stay before it is booked.
 * @return An empty string if the stay is fine, or a message to show the entrant.
 */
internal fun lotteryDateProblem(schedule: AvailabilitySchedule, checkIn: String, checkOut: String): String {
    if (CalendarDates.nightsBetween(checkIn, checkOut).isEmpty()) {
        return "Choose a check-in and a later check-out."
    }
    if (checkIn < CalendarDates.today()) {
        return "Check-in cannot be in the past."
    }
    if (!schedule.canStay(checkIn, checkOut)) {
        return "Some selected nights are unavailable. Please choose another stay."
    }
    return ""
}
