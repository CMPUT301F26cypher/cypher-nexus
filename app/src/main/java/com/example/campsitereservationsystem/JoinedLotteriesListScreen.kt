
/*
 * JoinedLotteriesListScreen.kt
 *
 * This file is part of the View in our MVC architecture.
 * Here we show all the lotteries the entrant has joined,
 * including the ones joined using our WOW Factor.
 *
 * Outstanding issues:
 * - We still need to test the screen with actual registrations.
 * - For now, we refresh the list when the entrant opens the screen.
 */

package com.example.campsitereservationsystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val JoinedLotteryGreen = Color(0xFF819F5C)

/**
 * Here we show the lotteries the current entrant has joined.
 *
 * @param user The current registered user.
 * @param lotteryRepository The repository we use to get the lotteries.
 * @param onViewCampsite Callback used to open the campsite details.
 * @param onBack Callback used to go back to the previous screen.
 */
@Composable
fun JoinedLotteriesListScreen(
    user: User?,
    lotteryRepository: LotteryRepository,
    onViewCampsite: (String) -> Unit,
    onBack: () -> Unit
) {

    BackHandler(onBack = onBack)

    // Here we store the lotteries the entrant has joined
    var joinedLotteries by remember(user?.id) {
        mutableStateOf<List<Lottery>>(emptyList())
    }

    // Store the Multi Lotteries joined by the entrant.
    var joinedMultiLotteries by remember(user?.id) {
        mutableStateOf<List<MultiCampsiteLottery>>(emptyList())
    }

    // Track which Multi Lottery the entrant wants to leave.
    var multiLotteryToLeave by remember {
        mutableStateOf<MultiCampsiteLottery?>(null)
    }

    val multiLotteryRepository = remember {
        MultiCampsiteLotteryRepository()
    }

    var isLoading by remember(user?.id) {
        mutableStateOf(true)
    }

    var errorMessage by remember(user?.id) {
        mutableStateOf("")
    }

    var refreshCount by remember {
        mutableStateOf(0)
    }

    // Keep track of which lottery the entrant wants to leave
    var lotteryToLeave by remember {
        mutableStateOf<Lottery?>(null)
    }

    val coroutineScope = rememberCoroutineScope()

    var leaveErrorMessage by remember {
        mutableStateOf("")
    }

    // We get the lotteries using the ID of the current user
    LaunchedEffect(user?.id, lotteryRepository, refreshCount) {

        isLoading = true
        errorMessage = ""

        joinedLotteries = emptyList()
        joinedMultiLotteries = emptyList()

        try {

            if (user == null || user.id.isBlank()) {

                errorMessage =
                    "You need to sign in to view your lotteries."

            } else {

                // Retrieve regular lotteries.
                joinedLotteries =
                    lotteryRepository.getJoinedLotteries(user.id)

                // Retrieve Multi Lotteries.
                joinedMultiLotteries =
                    multiLotteryRepository.getJoinedMultiLotteries(user.id)
            }

        } catch (cancelled: CancellationException) {

            throw cancelled

        } catch (error: Exception) {

            errorMessage = "Unable to load joined lotteries."

        } finally {

            isLoading = false
        }
    }

    val greenButtonColors = ButtonDefaults.buttonColors(
        containerColor = JoinedLotteryGreen,
        contentColor = Color.Black
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        Text(
            text = "Joined Lotteries",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Here we show the information depending on the current state
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {

            when {

                // We show a loading indicator while getting the lotteries
                isLoading -> {

                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = JoinedLotteryGreen
                    )
                }

                // If something goes wrong, we let the entrant try again
                errorMessage.isNotEmpty() -> {

                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = errorMessage,
                            textAlign = TextAlign.Center
                        )

                        if (user != null && user.id.isNotBlank()) {

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    refreshCount++
                                },
                                colors = greenButtonColors
                            ) {
                                Text("Try Again")
                            }
                        }
                    }
                }

                // We let the entrant know if they have not joined any lotteries
                joinedLotteries.isEmpty() &&
                        joinedMultiLotteries.isEmpty() -> {

                    Text(
                        text = "You have not joined any lotteries yet.",
                        modifier = Modifier.align(Alignment.Center),
                        textAlign = TextAlign.Center
                    )
                }

                // Here we display all the lotteries the entrant has joined
                else -> {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        item {

                            Text(
                                text = "${joinedLotteries.size + joinedMultiLotteries.size} joined lotteries",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        items(joinedLotteries) { lottery ->
                            JoinedLotteryCard(
                                lottery = lottery,
                                userID = user?.id.orEmpty(),
                                onViewCampsite = onViewCampsite,
                                onLeaveClick = { selectedLottery ->
                                    lotteryToLeave = selectedLottery
                                }
                            )
                        }
                        // Display all Multi Lotteries joined by the entrant.
                        if (joinedMultiLotteries.isNotEmpty()) {

                            item {

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Multi Campsite Lotteries",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            items(joinedMultiLotteries) { multiLottery ->

                                JoinedMultiLotteryCard(
                                    lottery = multiLottery,
                                    userID = user?.id.orEmpty(),
                                    onViewCampsite = onViewCampsite,
                                    onLeaveClick = { selectedLottery ->
                                        multiLotteryToLeave = selectedLottery
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Display the leave confirmation dialog
        lotteryToLeave?.let { lottery ->

            LeaveLottery(
                lottery = lottery,
                user = user,

                onDismiss = {
                    lotteryToLeave = null
                    leaveErrorMessage = ""
                },

                onLeaveLottery = { selectedLottery ->

                    if (user != null) {

                        coroutineScope.launch {

                            try {

                                // Remove the entrant from Firebase
                                val success = lotteryRepository.leaveWaitingList(
                                    selectedLottery.campsiteID,
                                    user.id
                                )

                                if (success) {

                                    // Remove the lottery from the displayed list
                                    joinedLotteries = joinedLotteries.filterNot {
                                        it.campsiteID == selectedLottery.campsiteID
                                    }

                                    // Close the confirmation dialog
                                    lotteryToLeave = null
                                    leaveErrorMessage = ""

                                } else {

                                    leaveErrorMessage =
                                        "Unable to leave this lottery. " +
                                                "You may no longer be registered or " +
                                                "the lottery may have started."
                                }

                            } catch (error: Exception) {

                                leaveErrorMessage =
                                    "Something went wrong while leaving the lottery."

                                println(
                                    "Failed to leave lottery: ${error.message}"
                                )
                            }
                        }
                    }
                }
            )
        }

        multiLotteryToLeave?.let { lottery ->

            AlertDialog(

                onDismissRequest = {
                    multiLotteryToLeave = null
                    leaveErrorMessage = ""
                },

                title = {
                    Text("Leave Multi Lottery?")
                },

                text = {
                    Column {

                        Text(
                            "Are you sure you want to leave " +
                                    "${lottery.groupName}?"
                        )

                        if (leaveErrorMessage.isNotEmpty()) {

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = leaveErrorMessage,
                                color = Color(0xFFB3261E)
                            )
                        }
                    }
                },

                confirmButton = {

                    TextButton(
                        onClick = {

                            if (user != null) {

                                coroutineScope.launch {

                                    val success =
                                        multiLotteryRepository.leaveMultiWaitingList(
                                            lotteryId = lottery.id,
                                            entrantId = user.id
                                        )

                                    if (success) {

                                        joinedMultiLotteries =
                                            joinedMultiLotteries.filterNot {
                                                it.id == lottery.id
                                            }

                                        multiLotteryToLeave = null
                                        leaveErrorMessage = ""

                                    } else {

                                        leaveErrorMessage =
                                            "Unable to leave this Multi Lottery. " +
                                                    "Registration may have ended or " +
                                                    "you may no longer be registered."
                                    }
                                }
                            }
                        },

                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color(0xFFB3261E)
                        )
                    ) {
                        Text("Leave")
                    }
                },

                dismissButton = {

                    TextButton(
                        onClick = {
                            multiLotteryToLeave = null
                            leaveErrorMessage = ""
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        // We keep the Back button at the bottom left
        Button(
            onClick = onBack,
            colors = greenButtonColors
        ) {
            Text("Back")
        }
    }
}

/**
 * Here we show the information of each joined lottery.
 *
 * @param lottery The lottery the entrant has joined.
 * @param userID The ID of the current entrant.
 * @param onViewCampsite Callback used to open the campsite details.
 */
@Composable
private fun JoinedLotteryCard(
    lottery: Lottery,
    userID: String,
    onViewCampsite: (String) -> Unit,
    onLeaveClick: (Lottery) -> Unit
){

    val campsite = lottery.campsite

    // We check if the entrant was selected as a winner
    val isWinner = lottery.winners.any {
        it.id == userID
    }

    val entrantStatus = when {

        lottery.status == "COMPLETED" && isWinner ->
            "Selected as a winner"

        lottery.status == "COMPLETED" ->
            "Not selected"

        lottery.status == "DRAWING" ->
            "Lottery in progress"

        else ->
            "Joined Waiting List"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE0E0E0),
            contentColor = Color.Black
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = campsite?.name ?: "Campsite",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Location: ${campsite?.location ?: "Unavailable"}"
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Lottery Status: ${lottery.status}"
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Number of Winners: ${lottery.numWinners}"
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Entrants: ${lottery.waitingList.size}"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = entrantStatus,
                color = Color(0xFF587437),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                //horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {


                // We use the existing campsite details screen
                Button(
                    onClick = {
                        onViewCampsite(lottery.campsiteID)
                    },
                    enabled = lottery.campsiteID.isNotBlank(),
                    //modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JoinedLotteryGreen,
                        contentColor = Color.Black
                    )
                ) {
                    Text("View Campsite")
                }

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = {
                        onLeaveClick(lottery)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JoinedLotteryGreen,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Leave Lottery")
                }
            }
        }
    }
}
@Composable
fun LeaveLottery(
    lottery: Lottery,
    user: User?,
    onDismiss: () -> Unit,
    onLeaveLottery: (Lottery) -> Unit,
    errorMessage: String = ""
) {
    AlertDialog(
        onDismissRequest = onDismiss,

        containerColor = Color.White,
        titleContentColor = Color.Black,
        textContentColor = Color.Black,

        title = {
            Text("Leave Lottery?")
        },

        text = {
            Column {
                Text(
                    "Are you sure you want to leave this lottery?"
                )

                if (errorMessage.isNotEmpty()) {

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = errorMessage,
                        color = Color(0xFFB3261E)
                    )
                }
            }
        },

        confirmButton = {
            TextButton(
                onClick = {
                    onLeaveLottery(lottery)
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFB3261E)
                )
            ) {
                Text("Leave")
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

@Composable
private fun JoinedMultiLotteryCard(
    lottery: MultiCampsiteLottery,
    userID: String,
    onViewCampsite: (String) -> Unit,
    onLeaveClick: (MultiCampsiteLottery) -> Unit
) {

    val isWinner = lottery.winners.any {
        it.id == userID
    }

    val entrantStatus = when {

        lottery.status == "COMPLETED" && isWinner ->
            "Selected as a winner"

        lottery.status == "COMPLETED" ->
            "Not selected"

        lottery.status == "DRAWING" ->
            "Lottery in progress"

        lottery.status == "FULL" ->
            "Waiting list is full"

        else ->
            "Joined Multi Lottery Waiting List"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE0E0E0),
            contentColor = Color.Black
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = lottery.groupName.ifBlank {
                    "Multi Campsite Lottery"
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Participating Campsites:",
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            lottery.campsiteNames.forEach { name ->

                Text(
                    text = "• $name"
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Lottery Status: ${lottery.status}"
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Number of Winners: ${lottery.numWinners}"
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Entrants: ${lottery.waitingList.size}"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = entrantStatus,
                color = Color(0xFF587437),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {

                // Open the details screen for the first participating campsite.
                Button(
                    onClick = {
                        lottery.campsiteIds.firstOrNull()?.let {
                            onViewCampsite(it)
                        }
                    },
                    enabled = lottery.campsiteIds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JoinedLotteryGreen,
                        contentColor = Color.Black
                    )
                ) {
                    Text("View Campsite")
                }

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = {
                        onLeaveClick(lottery)
                    },
                    enabled = lottery.status == "OPEN" ||
                            lottery.status == "FULL",
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JoinedLotteryGreen,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Leave Lottery")
                }
            }
        }
    }
}