package com.example.campsitereservationsystem

import androidx.compose.runtime.Composable
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteRepository
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import java.time.LocalDate


/**
    BannedUsersRepository.kt

    Keeps track of owners or entrants that have been banned from the app.
    These users cannot make a new profile with their email, or device ID.

    Bans are stored as 2 documents (email and deviceId)

 **/
class BannedUsersRepository (private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) {
    private val bannedRef = Firebase.firestore.collection("bannedUsers")
    private val usersRef = Firebase.firestore.collection("users")
    private val campsiteRepo = CampsiteRepository(db)
    private val reservationRepo = ReservationListRepository(db)


    /**
     * Bans a user by email and device ID.
     *
     * @param user the user being banned.
     * @param onDone called when once every ban document has been written
     *
     */
    suspend fun ban(user: User, onDone: () -> Unit = {}) {
        val email = user.email.trim().lowercase()

        if (email.isNotBlank()) {
            bannedRef.document("email:$email").set(mapOf("email" to email)).await()
        }
        if (user.deviceId.isNotBlank()) {
            bannedRef.document("deviceId:${user.deviceId}").set(mapOf("deviceId" to user.deviceId))
                .await()
        }
    }

    // A more simple version of banAndDelete from UserRepository.kt
    suspend fun banAndDelete(user: User) {
        ban(user)
        usersRef.document(user.id).delete().await()
    }

    /**
     * Moved this from UserRepository.kt to here bc it makes more sense
     * to have all banning functions in one place.
     *
     * Checks if a user is banned.
     *
     * @param email the user's email.
     * @param deviceId the user's device ID.
     * @param onResult is true when either one is banned.
     * @param onError called if there is an error (Firebase failure in this case).
     *
     */
    fun isBanned(
        email: String,
        deviceId: String,
        onResult: (Boolean) -> Unit,
        onError: () -> Unit
    ) {
        bannedRef.document("email:$email").get()
            .addOnSuccessListener { emailDoc ->
                if (emailDoc.exists() || deviceId.isBlank()) {
                    onResult(emailDoc.exists())
                    return@addOnSuccessListener
                }
                bannedRef.document("deviceId:$deviceId").get()
                    .addOnSuccessListener { deviceIdDoc ->
                        onResult(deviceIdDoc.exists())
                    }
                    .addOnFailureListener { onError() }
            }
            .addOnFailureListener { onError() }
    }

    /**
     * Removes the owner, bans them, deletes all their campsites, and rejects all current reservations.
     *
     * Return type is int bc it returns the number of active reservations (active.size)
     * @param ownerId the owner's ID.
     * @return the number of reservations rejected.
     */
    suspend fun removeOwner(ownerId: String): Int {
        require(ownerId.isNotBlank()) { "ownerId cannot be blank" }

        val found = findOwner(ownerId)
        val owner = found ?: User(id = ownerId, name = "", email = "", phone = "", roles = emptyList())

        // OwnerReservationListScreen logic

        // active is num of rejected reservations
        val active = ReservationLists.active(reservationRepo.loadForOwner(owner), LocalDate.now())
        for (info in active) {
            reservationRepo.cancel(info.reservation)
            reservationRepo.tellEntrantAboutReject(
                owner,
                info, // Ideally it should say bc the  campsite was removed instead of "rejected by the owner"
            )
        }
        // Check both the email and deviceId
        val keys = listOfNotNull(ownerId, owner.id, owner.deviceId).filter { it.isNotBlank() }.toSet()
        for (campsite in campsiteRepo.getAll().filter { it.ownerId in keys }) {
            removeCampsite(campsite)
        }
        if (found != null) banAndDelete(found)
        return active.size
    }

    // Functions for removeOwner

    // Deletes the campsite documents that are used by this ID
    private suspend fun removeCampsite(campsite: Campsite) {
        db.collection("lotteries").document(campsite.id).delete().await()
        db.collection("availabilitySchedules").document(campsite.id).delete().await()

        campsiteRepo.delete(campsite.id)
    }

    private fun toUser(doc: DocumentSnapshot) = User(
        id = doc.id,
        name = doc.getString("name") ?: "",
        email = doc.getString("email") ?: "",
        phone = doc.getString("phone") ?: "",
        roles = emptyList(),
        deviceId = doc.getString("deviceId") ?: ""
    )

    private suspend fun findOwner(ownerId: String): User? {
        val byId = usersRef.document(ownerId).get().await()
        if (byId.exists()) return toUser(byId)
        val byDevice = usersRef.whereEqualTo("deviceId", ownerId).limit(1).get().await()

        return byDevice.documents.firstOrNull()?.let { toUser(it) }

    }


}
