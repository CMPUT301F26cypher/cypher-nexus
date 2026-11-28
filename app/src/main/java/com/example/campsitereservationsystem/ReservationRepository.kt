// Keeping live copies of the reservations and the campsite availability from Firestore.

package com.example.campsitereservationsystem

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

/**
 * Listens to the "reservations" and "availabilitySchedules" collections and keeps
 * an up-to-date copy of both. The campsite search date filter reads availability from here.
 */
class ReservationRepository {
    private val db = Firebase.firestore
    private val reservationsRef = db.collection("reservations")
    private val schedulesRef = db.collection("availabilitySchedules")

    private val storedReservations = mutableStateListOf<Reservation>()
    private val storedSchedules = mutableStateMapOf<String, AvailabilitySchedule>()

    val reservations: List<Reservation>
        get() = storedReservations

    init {
        watchReservations()
        watchSchedules()
    }

    /** Keeps the team's existing Firestore reservation listener. */
    private fun watchReservations() {
        reservationsRef.addSnapshotListener { snapshot, error ->
            if (error == null && snapshot != null) {
                // Replacing the local copy with the latest Firestore snapshot.
                storedReservations.clear()
                for (document in snapshot.documents) {
                    val reservation = document.toObject(Reservation::class.java)
                    if (reservation != null) {
                        storedReservations.add(reservation.copy(reservationID = document.id))
                    }
                }
            }
        }
    }

    /** Loads every campsite's availability. The document ID is the campsite ID. */
    private fun watchSchedules() {
        schedulesRef.addSnapshotListener { snapshot, error ->
            if (error == null && snapshot != null) {
                storedSchedules.clear()
                for (document in snapshot.documents) {
                    // Real dates, read the same way as everywhere else (see AvailabilityRepository.kt).
                    storedSchedules[document.id] = readAvailabilitySchedule(document)
                }
            }
        }
    }

    /**
     * Looks up the availability of a campsite.
     *
     * @param campsiteId The campsite ID.
     * @return The schedule, or null if the owner has not saved any dates yet.
     */
    fun scheduleFor(campsiteId: String): AvailabilitySchedule? {
        return storedSchedules[campsiteId]
    }

    /**
     * Saves a reservation under the given ID.
     *
     * @param documentId The ID to save the reservation under.
     * @param reservation The booking record to store.
     */
    fun saveReservation(documentId: String, reservation: Reservation) {
        reservationsRef.document(documentId).set(reservation)
    }

    /**
     * Saves the replacement record using the same operation as [saveReservation].
     *
     * @param documentId The ID of the reservation being updated.
     * @param updatedReservation The replacement record.
     */
    fun updateReservation(documentId: String, updatedReservation: Reservation) {
        saveReservation(documentId, updatedReservation)
    }
}
