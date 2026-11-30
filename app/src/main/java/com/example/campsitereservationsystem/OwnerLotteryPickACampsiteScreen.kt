package com.example.campsitereservationsystem

import android.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteRepository
import com.google.firebase.Timestamp



/**
 * This screen allows a campsite owner to select a campsite for a lottery.
 *
 * It retrieves the owner's active multi-owner invitations and checks
 * existing lotteries to determine which campsites are available.
 * Campsites involved in pending or accepted multi-owner invitations,
 * or with an active booking period, are excluded from the selection.
 *
 * The owner can either select a campsite for a regular lottery or
 * initiate a multi-owner lottery.
 *
 * @param user The currently logged-in user.
 * @param campsiteRepository The repository used to manage campsite information.
 * @param campsitesWithoutLotteries The campsites initially available for lottery creation.
 * @param lotteryRepository The repository used to retrieve existing lotteries.
 * @param inviteRepository The repository used to retrieve multi-owner invitations.
 * @param onSelect Called when the owner selects a campsite for a regular lottery.
 * @param onSelectMulti Called when the owner selects a campsite for a multi-owner lottery.
 * @param onBack Called when the owner wants to return to the previous screen.
 */
@Composable
fun OwnerLotteryPickACampsiteScreen(
    user: User?,
    campsiteRepository: CampsiteRepository,
    campsitesWithoutLotteries: MutableList<Campsite>,
    lotteryRepository: LotteryRepository,
    inviteRepository: MultiLotteryInviteRepository,
    onSelect: (Campsite) -> Unit,
    onSelectMulti: (Campsite) -> Unit,
    onBack: () -> Unit
) {
    var availableCampsites by remember {
        mutableStateOf<List<Campsite>>(emptyList())
    }


    LaunchedEffect(campsitesWithoutLotteries, user?.id) {

        val currentTime = Timestamp.now()
        val ownerId = user?.id ?: return@LaunchedEffect

        // Retrieve invitations sent by this owner.
        val activeInvites = inviteRepository
            .getSentInvites(ownerId)
            .filter {
                it.status == "PENDING" || it.status == "ACCEPTED"
            }

// Get group names belonging to active multi-owner lotteries.
        val unavailableGroupNames = activeInvites.map {
            it.groupName
        }.toSet()

        val eligibleCampsites = mutableListOf<Campsite>()

        for (campsite in campsitesWithoutLotteries) {

            // Exclude campsites involved in pending or accepted invitations.
            if (campsite.name in unavailableGroupNames) {
                continue
            }

            val lottery = lotteryRepository.getLotteryByCampsiteIDSuspend(
                campsite.id
            )

            // If the campsite has never had a lottery, it is eligible.
            if (lottery == null) {
                eligibleCampsites.add(campsite)
                continue
            }

            val bookingEnd = lottery.bookingEndTimestamp

            val bookingIsActive =
                bookingEnd != null && currentTime < bookingEnd

            if (!bookingIsActive) {
                eligibleCampsites.add(campsite)
            }
        }

        availableCampsites = eligibleCampsites
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Pick a Campsite",
                fontSize = 40.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {
                items(availableCampsites.size) { index ->
                    val campsite = availableCampsites[index]

                    PickACampsiteCards(
                        name = campsite.name,
                        location = campsite.location,
                        onSelect = { onSelect(campsite) },
                        onSelectMulti = {onSelectMulti(campsite)}
                    )
                }
            }
        }

        Button(
            onClick = { onBack() },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .scale(1.2f),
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
 * This composable displays a campsite as a card in the campsite selection list.
 *
 * The card displays the campsite's name and location, along with two buttons
 * that allow the owner to select the campsite for either a regular lottery
 * or a multi-owner lottery.
 *
 * @param name The name of the campsite.
 * @param location The location of the campsite.
 * @param onSelect Called when the owner selects the campsite for a regular lottery.
 * @param onSelectMulti Called when the owner selects the campsite for a multi-owner lottery.
 */
@Composable
fun PickACampsiteCards(
    name: String,
    location: String,
    onSelect: () -> Unit,
    onSelectMulti: () -> Unit
){
    Card(
        modifier = Modifier
            .width(350.dp)
            .wrapContentHeight()
            .padding(
                top = 20.dp
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF676564)
        )
    ){
        Text(
            modifier = Modifier.padding(
                start = 15.dp,
                top = 15.dp,
            ),
            text = name,
            fontSize = 26.sp
        )
        //Spacer(modifier = Modifier.height(5.dp))
        Text(
            modifier = Modifier.padding(
                start = 15.dp,
                top = 5.dp,
            ),
            text = location,
            fontSize = 16.sp
        )

        //da buttons
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 18.dp,
                    bottom = 12.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ){
            PickACampsiteButtons("Select", onClick = onSelect)
            PickACampsiteButtons("Initiate Multi Owner Lottery", onClick = onSelectMulti)
        }
    }
}


/**
 * This composable creates a reusable button for the campsite selection cards.
 *
 * It displays the provided button text and executes the supplied callback
 * when the button is clicked.
 *
 * @param text The text displayed inside the button.
 * @param onClick The action performed when the button is clicked.
 */
@Composable
fun PickACampsiteButtons(
    text: String,
    onClick: () -> Unit
){
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF819F5C)
        ),
        modifier = Modifier
            .wrapContentWidth()
            .height(40.dp)
            .padding(
                top = 5.dp
            ),
        shape = RoundedCornerShape(10.dp)
    ){
        Text(
            text = text,
            color = Color.Black
        )
    }
}