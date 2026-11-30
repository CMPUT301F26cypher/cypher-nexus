package com.example.campsitereservationsystem

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


/**
 * This screen displays all the invitations sent by the campsite owner.
 *
 * It retrieves the owner's sent invitations from the invite repository
 * and groups invitations belonging to the same offer together.
 * It also displays a loading indicator while invitations are being retrieved
 * and a message if the owner has not sent any invitations.
 *
 * @param user The currently logged-in user.
 * @param inviteRepository The repository used to retrieve sent invitations.
 * @param userRepository The repository used to retrieve recipient information.
 * @param onBack Called when the owner wants to return to the previous screen.
 */
@Composable
fun OwnerMyOffers(
    user: User?,
    inviteRepository: MultiLotteryInviteRepository,
    userRepository: UserRepository,
    onBack: () -> Unit
) {

    var invites by remember {
        mutableStateOf<List<MultiLotteryInvite>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(user?.id) {

        val ownerId = user?.id ?: return@LaunchedEffect

        isLoading = true

        invites = inviteRepository.getSentInvites(ownerId)

        isLoading = false
    }

    // Group invitations belonging to the same offer.
    val groupedInvites = invites.groupBy {
        it.groupId.ifBlank { it.id }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "My Offers",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {

            CircularProgressIndicator()

        } else if (invites.isEmpty()) {

            Text("You haven't sent any invitations yet.")

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                items(
                    items = groupedInvites.entries.toList(),
                    key = { it.key }
                ) { group ->

                    InviteGroupCard(
                        groupId = group.key,
                        invites = group.value,
                        userRepository = userRepository
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF819F5C)
            )
        ) {
            Text(
                text = "Back",
                color = Color.Black
            )
        }
    }
}



/**
 * This composable displays an individual invitation sent to another campsite owner.
 *
 * It retrieves the recipient owner's name using the user repository
 * and displays the campsite name, location, recipient name and invitation status.
 * The invitation status is displayed with a colour corresponding to its state.
 *
 * @param invite The invitation whose information will be displayed.
 * @param userRepository The repository used to retrieve the recipient owner's information.
 */
@Composable
fun SentInviteCard(
    invite: MultiLotteryInvite,
    userRepository: UserRepository
) {

    var recipientName by remember {
        mutableStateOf("Loading...")
    }

    LaunchedEffect(invite.recipientOwnerId) {

        userRepository.getUserById(invite.recipientOwnerId) { user ->
            recipientName = user?.name ?: "Unknown owner"
        }
    }

    val statusColor = when (invite.status) {
        "ACCEPTED" -> Color(0xFF4CAF50)
        "REJECTED" -> Color(0xFFB85C5C)
        else -> Color(0xFFE0A52B)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE0E0E0),
            contentColor = Color.Black
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = invite.campsiteName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = invite.campsiteLocation,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Invited owner: $recipientName",
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Status: ${invite.status}",
                color = statusColor,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

/**
 * This composable displays a group of invitations belonging to the same offer.
 *
 * It displays the campsite name, followed by individual invitation cards
 * for each invited owner. It also calculates and displays the total number
 * of accepted, rejected and pending invitations in the group.
 *
 * @param groupId The ID used to identify the invitation group.
 * @param invites The list of invitations belonging to this group.
 * @param userRepository The repository used to retrieve recipient information.
 */
@Composable
fun InviteGroupCard(
    groupId: String,
    invites: List<MultiLotteryInvite>,
    userRepository: UserRepository
) {

    val campsiteName = invites.firstOrNull()?.groupName
        ?: "Unknown campsite"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE0E0E0),
            contentColor = Color.Black
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = campsiteName,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Invitation Group",
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider()

            invites.forEach { invite ->

                SentInviteCard(
                    invite = invite,
                    userRepository = userRepository
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            HorizontalDivider()

            Spacer(modifier = Modifier.height(8.dp))

            val accepted = invites.count {
                it.status == "ACCEPTED"
            }

            val rejected = invites.count {
                it.status == "REJECTED"
            }

            val pending = invites.count {
                it.status == "PENDING"
            }

            Text(
                text = "Accepted: $accepted | Rejected: $rejected | Pending: $pending",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}