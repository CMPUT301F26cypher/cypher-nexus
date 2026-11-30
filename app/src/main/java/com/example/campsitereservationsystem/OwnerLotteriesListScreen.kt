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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteRepository
import com.google.firebase.Timestamp

/**
 * This screen displays all lotteries belonging to the campsite owner.
 *
 * It retrieves the owner's campsites and separates them into campsites
 * with active lotteries and campsites without lotteries. The owner can
 * register new lotteries, update existing lotteries, view participants,
 * and delete lotteries.
 *
 * The screen also displays a confirmation dialog before deleting a lottery
 * and sorts existing lotteries by their registration end date.
 *
 * @param user The currently logged-in user.
 * @param campsiteRepository Repository used to retrieve the owner's campsites.
 * @param lotteryRepository Repository used to retrieve, update and delete lotteries.
 * @param onRegisterLottery Called when the owner wants to register a lottery
 * for campsites that do not currently have one.
 * @param onUpdateClick Called when the owner wants to update an existing lottery.
 * @param onParticipantsClick Called when the owner wants to view lottery participants.
 * @param onBack Called when the owner wants to return to the previous screen.
 */
@Composable
fun OwnerLotteriesListScreen(
    user: User?,
    campsiteRepository: CampsiteRepository,
    lotteryRepository: LotteryRepository,
    onRegisterLottery: (List<Campsite>) -> Unit,
    onUpdateClick: (Lottery, Campsite) -> Unit,
    onParticipantsClick: (Lottery, Campsite) -> Unit,
    onBack: () -> Unit
) {
    var campsites by remember {
        mutableStateOf(emptyList<Campsite>())
    }

    // Owners campsites with a lottery
    var lotteryCampsites by remember {
        mutableStateOf(emptyList<Campsite>())
    }

    // Owners campsites without a lottery
    var noLotteryCampsites by remember {
        mutableStateOf(emptyList<Campsite>())
    }

    //keep track of which lottery the owner is trying to delete
    var lotteryToDelete by remember {
        mutableStateOf<Lottery?>(null)
    }

    var lotteryEndDates by remember {
        mutableStateOf<Map<String, Timestamp>>(emptyMap())
    }

    // Retrieve the campsites belonging to the owner
    LaunchedEffect(user?.id) {
        if (user != null) {
            campsites = campsiteRepository.getByOwner(user.id)
        } else {
            campsites = emptyList()
        }
    }

    // Separate campsites depending on whether they have a lottery
    LaunchedEffect(campsites) {
        lotteryCampsites = emptyList()
        noLotteryCampsites = emptyList()
        lotteryEndDates = emptyMap()

        if (campsites.isEmpty()) return@LaunchedEffect

        var completedRequests = 0
        for (campsite in campsites) {

            lotteryRepository.getLotteryByCampsiteID(campsite.id) { lottery ->
                if (lottery != null && lottery.status != "COMPLETED") {
                    lotteryCampsites = lotteryCampsites + campsite
                    lottery.registrationEndTimestamp?.let { timestamp ->
                        lotteryEndDates =
                            lotteryEndDates + (campsite.id to timestamp)
                    }
                } else {
                    noLotteryCampsites = noLotteryCampsites + campsite
                }
                completedRequests++
                // Only sort once all requests have completed
                if (completedRequests == campsites.size) {
                    lotteryCampsites = lotteryCampsites.sortedBy {
                        lotteryEndDates[it.id]?.toDate()?.time ?: Long.MIN_VALUE
                    }
                }
            }
        }
    }

    val green = Color(0xFF819F5C)

    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = green,
        contentColor = Color.Black
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // Screen title
        Text(
            text = "My Lotteries",
            fontSize = 40.sp,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Register Lottery button
        Button(
            onClick = {
                onRegisterLottery(noLotteryCampsites)
            },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(
                    width = 275.dp,
                    height = 50.dp
                ),
            colors = buttonColors
        ) {
            Text(
                text = "Register Lottery",
                fontSize = 15.sp,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Scrollable list of campsites with lotteries
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Display a message if there are no lotteries
            if (lotteryCampsites.isEmpty()) {
                item {
                    Text(
                        text = "You have no registered lotteries."
                    )
                }
            }

            items(lotteryCampsites.size) { index ->
                val campsite = lotteryCampsites[index]

                // Reuse the separate campsite card function
                LotteryListCards(
                    campsite,
                    campsite.name,
                    campsite.location,
                    onDeleteClick = {
                        lotteryRepository.getLotteryByCampsiteID(
                            campsite.id
                        ) { lottery ->
                            lotteryToDelete = lottery
                        }
                    },
                    onUpdateClick = {
                        lotteryRepository.getLotteryByCampsiteID(
                            campsite.id
                        ) { lottery ->
                            if (lottery != null) {
                                onUpdateClick(lottery, campsite)
                            }
                        }
                    },
                    onParticipantsClick = {
                        lotteryRepository.getLotteryByCampsiteID(campsite.id) { lottery ->
                            if (lottery != null) {
                                onParticipantsClick(lottery, campsite)
                            }
                        }
                    }
                )
            }
        }
        // Display the delete confirmation dialog

        lotteryToDelete?.let { lottery ->

            DeleteLottery(
                lottery = lottery,

                onDismiss = {
                    lotteryToDelete = null
                },

                onDeleteLottery = { selectedLottery ->

                    lotteryRepository.deleteLottery(
                        selectedLottery,

                        onSuccess = {

                            // Remove the campsite from the lottery list
                            lotteryCampsites =
                                lotteryCampsites.filterNot {
                                    it.id == selectedLottery.campsiteID
                                }

                            // Add the campsite back to available campsites
                            val campsite = campsites.find {
                                it.id == selectedLottery.campsiteID
                            }

                            if (campsite != null) {
                                noLotteryCampsites =
                                    noLotteryCampsites + campsite
                            }

                            // Close the dialog after successful deletion
                            lotteryToDelete = null
                        },

                        onFailure = { exception ->

                            println(
                                "Failed to delete lottery: ${exception.message}"
                            )

                        }
                    )
                }
            )
        }


        Spacer(modifier = Modifier.height(12.dp))

        // Back button
        Button(
            onClick = onBack,
            colors = buttonColors,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Back")
        }
    }
}

/**
 * This composable displays a card containing information about a campsite
 * with a registered lottery.
 *
 * The card displays the campsite's name and location, along with buttons
 * that allow the owner to update or delete the lottery and view its participants.
 *
 * @param campsite The campsite associated with the lottery.
 * @param name The name of the campsite.
 * @param location The location of the campsite.
 * @param onDeleteClick Called when the owner clicks the delete button.
 * @param onUpdateClick Called when the owner clicks the update button.
 * @param onParticipantsClick Called when the owner clicks the participants button.
 */
@Composable
fun LotteryListCards(
    campsite: Campsite,
    name: String,
    location: String,
    onDeleteClick: () -> Unit,
    onUpdateClick: () -> Unit,
    onParticipantsClick: () -> Unit
) {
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

            // Campsite information
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = location,
                    fontSize = 14.sp
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // Campsite action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                LotteryListButtons(
                    text ="Update",
                    modifier = Modifier.weight(1f),
                    onClick ={ onUpdateClick() }
                )

                LotteryListButtons(
                    text ="Delete",
                    modifier = Modifier.weight(1f),
                    onClick = { onDeleteClick() }
                )

                LotteryListButtons(
                    text ="Participants",
                    modifier = Modifier.weight(1f),
                    onClick ={ onParticipantsClick() }
                )
            }
        }
    }
}

/**
 * This composable creates a reusable button for the lottery list cards.
 *
 * The button displays the provided text and executes the supplied callback
 * when clicked. It is used for actions such as updating or deleting a lottery
 * and viewing its participants.
 *
 * @param text The text displayed inside the button.
 * @param modifier The modifier used to customise the button's layout and appearance.
 * @param onClick The action performed when the button is clicked.
 */
@Composable
fun LotteryListButtons(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF819F5C),
            contentColor = Color.Black
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(
            horizontal = 4.dp,
            vertical = 8.dp
        )
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            color = Color.Black
        )
    }
}



/**
 * This composable displays a confirmation dialog before deleting a lottery.
 *
 * The dialog asks the owner to confirm whether they want to delete the selected
 * lottery. The owner can either confirm the deletion or cancel the action.
 *
 * @param lottery The lottery selected for deletion.
 * @param onDismiss Called when the owner cancels or dismisses the dialog.
 * @param onDeleteLottery Called when the owner confirms the deletion.
 * Passes the selected lottery to the deletion callback.
 */
@Composable
fun DeleteLottery(
    lottery: Lottery,
    onDismiss: () -> Unit,
    onDeleteLottery: (Lottery) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,

        containerColor = Color.White,
        titleContentColor = Color.Black,
        textContentColor = Color.Black,

        title = {
            Text("Delete Lottery?")
        },

        text = {
            Text(
                "Are you sure you want to delete this lottery? " +
                        "This action cannot be undone."
            )
        },

        confirmButton = {
            TextButton(
                onClick = {
                    onDeleteLottery(lottery)
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFB3261E)
                )
            ) {
                Text("Delete")
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFF819F5C)
                )
            ) {
                Text("Cancel")
            }
        }
    )
}