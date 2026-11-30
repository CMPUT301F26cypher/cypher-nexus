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
import kotlinx.coroutines.launch


/**
 * This screen displays all pending invitations received by a campsite owner.
 *
 * It retrieves the invitations from the invite repository and filters
 * them to display only invitations with a pending status.
 * It also displays a loading indicator while invitations are being retrieved
 * and a message if the owner has no pending invitations.
 *
 * @param user The currently logged-in user.
 * @param inviteRepository The repository used to retrieve and manage invitations.
 * @param userRepository The repository used to retrieve information about other owners.
 * @param onBack Called when the owner wants to return to the previous screen.
 */
@Composable
fun OwnerOthersOffers(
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

    val scope = rememberCoroutineScope()

    // Retrieve invitations belonging to this owner.
    LaunchedEffect(user?.id) {

        val ownerId = user?.id ?: return@LaunchedEffect

        isLoading = true

        invites = inviteRepository.getReceivedInvites(ownerId)
            .filter { it.status == "PENDING" }

        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Received Offers",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {

            CircularProgressIndicator()

        } else if (invites.isEmpty()) {

            Text(
                text = "You have no pending invitations.",
                fontSize = 16.sp
            )

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = invites,
                    key = { it.id }
                ) { invite ->

                    ReceivedInviteCard(
                        ownerId = user?.id.orEmpty(),
                        invite = invite,
                        inviteRepository = inviteRepository,
                        userRepository = userRepository,

                        onResponded = { updatedInvite ->

                            invites = invites.filterNot {
                                it.id == updatedInvite.id
                            }
                        }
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
 * This composable displays an individual invitation received from another campsite owner.
 *
 * It retrieves and displays the name of the owner who sent the invitation,
 * along with the campsite name and location.
 * It also allows the receiving owner to accept or reject the invitation.
 * The invitation status is updated through the invite repository,
 * and an error message is displayed if the response cannot be saved.
 *
 * @param ownerId The ID of the owner receiving the invitation.
 * @param invite The invitation whose information will be displayed.
 * @param inviteRepository The repository used to update the invitation status.
 * @param userRepository The repository used to retrieve the sending owner's information.
 * @param onResponded Called when the invitation has been successfully accepted or rejected.
 */
@Composable
fun ReceivedInviteCard(
    ownerId: String,
    invite: MultiLotteryInvite,
    inviteRepository: MultiLotteryInviteRepository,
    userRepository: UserRepository,
    onResponded: (MultiLotteryInvite) -> Unit
) {

    var ownerName by remember {
        mutableStateOf("Loading...")
    }

    var isProcessing by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    val scope = rememberCoroutineScope()

    LaunchedEffect(invite.senderId) {

        userRepository.getUserById(invite.senderId) { user ->
            ownerName = user?.name ?: "Unknown owner"
        }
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
                text = invite.groupName,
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
                text = "Invited by: $ownerName",
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (errorMessage.isNotBlank()) {
                Text(
                    text = errorMessage,
                    color = Color.Red,
                    fontSize = 12.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Button(
                    onClick = {

                        scope.launch {

                            isProcessing = true
                            errorMessage = ""

                            val success =
                                inviteRepository.respondToInvite(
                                    inviteId = invite.id,
                                    ownerId = ownerId,
                                    newStatus = "ACCEPTED"
                                )

                            isProcessing = false

                            if (success) {
                                onResponded(
                                    invite.copy(status = "ACCEPTED")
                                )
                            } else {
                                errorMessage =
                                    "Could not accept invitation. Please try again."
                            }
                        }
                    },
                    enabled = !isProcessing,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF819F5C)
                    )
                ) {
                    Text(
                        text = "Accept",
                        color = Color.Black
                    )
                }

                Button(
                    onClick = {

                        scope.launch {

                            isProcessing = true
                            errorMessage = ""

                            val success =
                                inviteRepository.respondToInvite(
                                    inviteId = invite.id,
                                    ownerId = ownerId,
                                    newStatus = "REJECTED"
                                )

                            isProcessing = false

                            if (success) {
                                onResponded(
                                    invite.copy(status = "REJECTED")
                                )
                            } else {
                                errorMessage =
                                    "Could not reject invitation. Please try again."
                            }
                        }
                    },
                    enabled = !isProcessing,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB85C5C)
                    )
                ) {
                    Text(
                        text = "Reject",
                        color = Color.White
                    )
                }
            }

            if (isProcessing) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}