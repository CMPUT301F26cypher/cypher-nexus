package com.example.campsitereservationsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteRepository
import com.google.firebase.Timestamp



/**
 * This screen displays all active multi-owner lotteries that the current
 * owner is participating in.
 *
 * It retrieves the owner's accepted multi-owner invitation groups from
 * Firebase and displays each group along with its name, participating
 * campsites, and number of participating owners.
 *
 * The owner can select a group to proceed with setting the availability
 * for a multi-owner lottery. A loading indicator is displayed while the
 * groups are being retrieved, and a message is shown if no active groups
 * are found.
 *
 * @param user The currently logged-in user.
 * @param inviteRepository The repository used to retrieve multi-owner invitations.
 * @param onCreateLottery Called when the owner selects a group to set up
 * its lottery availability. Passes the selected group's invitations.
 * @param onBack Called when the owner wants to return to the previous screen.
 */
@Composable
fun OwnerMultiLotteries(
    user: User?,
    inviteRepository: MultiLotteryInviteRepository,
    onCreateLottery: (List<MultiLotteryInvite>) -> Unit,
    onBack: () -> Unit
) {
    var activeGroups by remember {
        mutableStateOf<List<List<MultiLotteryInvite>>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(user?.id) {
        val ownerId = user?.id ?: return@LaunchedEffect

        isLoading = true

        activeGroups =
            inviteRepository.getActiveAcceptedGroups(ownerId)

        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Active Multi Lotteries",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {

            CircularProgressIndicator()

        } else if (activeGroups.isEmpty()) {

            Text("There are no active multi-owner lotteries.")

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = activeGroups,
                    key = { it.first().groupId }
                ) { group ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE0E0E0)
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = group.first().groupName,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Participating Campsites:",
                                fontWeight = FontWeight.Bold
                            )

                            group.forEach { invite ->

                                Text(
                                    text = "• ${invite.campsiteName} - " +
                                            invite.campsiteLocation
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Participating owners: ${group.size}"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    onCreateLottery(group)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF819F5C)
                                )
                            ) {
                                Text(
                                    "Set Availability",
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF819F5C)
            )
        ) {
            Text("Back", color = Color.Black)
        }
    }
}