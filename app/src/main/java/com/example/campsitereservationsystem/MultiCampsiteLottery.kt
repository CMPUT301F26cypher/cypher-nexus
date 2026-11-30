package com.example.campsitereservationsystem

import com.google.firebase.Timestamp

data class MultiCampsiteLottery(
    val id: String = "",
    val groupId: String = "",
    val groupName: String = "",
    val campsiteIds: List<String> = emptyList(),
    val campsiteNames: List<String> = emptyList(),
    val ownerIds: List<String> = emptyList(),

    // Lottery details
    val numWinners: Int = 0,
    val capacity: Int = 0,

    val registrationStartTimestamp: Timestamp? = null,
    val registrationEndTimestamp: Timestamp? = null,
    val bookingStartTimestamp: Timestamp? = null,
    val bookingEndTimestamp: Timestamp? = null,

    var campsite: com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite? = null,
    var campsiteID: String = "", //this will be the same campsiteID from campsite

    val status: String = "CLOSED",
    //val createdAt: Timestamp = Timestamp.now()

    var waitingList: MutableList<User> = mutableListOf(),
    var winners: MutableList<User> = mutableListOf(),
    val winnerAssignments: Map<String, List<String>> = emptyMap()
)