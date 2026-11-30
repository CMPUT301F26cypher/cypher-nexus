package com.example.campsitereservationsystem

import com.google.firebase.Timestamp

data class MultiLotteryInvite(
    val id: String = "",
    val groupId: String = "",
    val groupName: String = "",
    val senderId: String = "",
    val campsiteId: String = "",
    val campsiteName: String = "",
    val campsiteLocation: String = "",
    val recipientOwnerId: String = "",
    val status: String = "PENDING",  //PENDING, ACCEPTED, REJECTED, COMPLETED
    val createdAt: Timestamp = Timestamp.now()
)
