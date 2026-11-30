package com.example.campsitereservationsystem

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

class MultiLotteryInviteRepository {
    private val db = Firebase.firestore
    private val invitesRef = db.collection("multiLotteryInvites")

    // Create an invitation.
    suspend fun createInvite(
        invite: MultiLotteryInvite
    ): Boolean {

        if (
            invite.senderId.isBlank() ||
            invite.recipientOwnerId.isBlank() ||
            invite.campsiteId.isBlank() ||
            invite.senderId == invite.recipientOwnerId
        ) {
            return false
        }

        return try {
            // One invitation per sender/campsite/recipient combination.
            val inviteId = UUID.randomUUID().toString()

            val documentRef = invitesRef.document(inviteId)

            db.runTransaction { transaction ->

                val existing = transaction.get(documentRef)

                if (existing.exists()) {
                    return@runTransaction false
                }

                val newInvite = invite.copy(
                    id = inviteId,
                    createdAt = Timestamp.now()
                )

                transaction.set(documentRef, newInvite)

                true

            }.await()

        } catch (e: Exception) {
            println("Error creating invitation: ${e.message}")
            false
        }
    }

    // Retrieve invitations received by an owner.
    suspend fun getReceivedInvites(
        ownerId: String
    ): List<MultiLotteryInvite> {

        if (ownerId.isBlank()) return emptyList()

        return try {
            invitesRef
                .whereEqualTo("recipientOwnerId", ownerId)
                .get()
                .await()
                .documents
                .mapNotNull { document ->
                    document.toObject(
                        MultiLotteryInvite::class.java
                    )?.copy(id = document.id)
                }
                .sortedByDescending { it.createdAt }

        } catch (e: Exception) {
            println("Error retrieving received invitations: ${e.message}")
            emptyList()
        }
    }

    // Retrieve invitations sent by an owner.
    suspend fun getSentInvites(
        ownerId: String
    ): List<MultiLotteryInvite> {

        if (ownerId.isBlank()) return emptyList()

        return try {
            invitesRef
                .whereEqualTo("senderId", ownerId)
                .get()
                .await()
                .documents
                .mapNotNull { document ->
                    document.toObject(
                        MultiLotteryInvite::class.java
                    )?.copy(id = document.id)
                }
                .sortedByDescending { it.createdAt }

        } catch (e: Exception) {
            println("Error retrieving sent invitations: ${e.message}")
            emptyList()
        }
    }

    // Accept or reject an invitation.
    suspend fun respondToInvite(
        inviteId: String,
        ownerId: String,
        newStatus: String
    ): Boolean {

        if (
            inviteId.isBlank() ||
            ownerId.isBlank() ||
            newStatus !in listOf("ACCEPTED", "REJECTED")
        ) {
            return false
        }

        return try {

            val inviteRef = invitesRef.document(inviteId)

            db.runTransaction { transaction ->

                val document = transaction.get(inviteRef)

                if (!document.exists()) {
                    return@runTransaction false
                }

                // Only the invited owner can respond.
                if (
                    document.getString("recipientOwnerId") != ownerId
                ) {
                    return@runTransaction false
                }

                // An invitation can only be answered once.
                if (
                    document.getString("status") != "PENDING"
                ) {
                    return@runTransaction false
                }

                transaction.update(
                    inviteRef,
                    "status",
                    newStatus
                )

                true

            }.await()

        } catch (e: Exception) {
            println("Error responding to invitation: ${e.message}")
            false
        }
    }
    suspend fun getActiveAcceptedGroups(
        ownerId: String
    ): List<List<MultiLotteryInvite>> {

        if (ownerId.isBlank()) return emptyList()

        return try {
            val sentInvites = getSentInvites(ownerId)

            val groups = sentInvites.groupBy { it.groupId }

            val activeGroups = mutableListOf<List<MultiLotteryInvite>>()

            for ((groupId, _) in groups) {

                if (groupId.isBlank()) continue

                val allGroupInvites = invitesRef
                    .whereEqualTo("groupId", groupId)
                    .get()
                    .await()
                    .documents
                    .mapNotNull { document ->
                        document.toObject(
                            MultiLotteryInvite::class.java
                        )?.copy(id = document.id)
                    }

                // Only activate the group when EVERY invitation is accepted.
                if (
                    allGroupInvites.isNotEmpty() &&
                    allGroupInvites.all { it.status == "ACCEPTED" }
                ) {
                    activeGroups.add(allGroupInvites)
                }
            }

            activeGroups

        } catch (e: Exception) {
            println("Error retrieving active multi lotteries: ${e.message}")
            emptyList()
        }
    }
}