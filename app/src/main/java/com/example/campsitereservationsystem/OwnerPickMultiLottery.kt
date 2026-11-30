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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
 * This screen allows a campsite owner to select multiple campsites
 * for which they want to create a lottery.
 *
 * The function retrieves all campsites and filters out campsites
 * owned by the current user. It also checks whether an existing
 * lottery has finished its booking period before making a campsite
 * available for selection.
 *
 * The owner can select multiple eligible campsites and confirm
 * their selection or return to the previous screen.
 *
 * @param user The currently logged-in user.
 * @param campsiteRepository Repository used to retrieve campsite information.
 * @param lotteryRepository Repository used to retrieve lottery information.
 * @param userRepository Repository used to retrieve user information.
 * @param onBack Called when the owner wants to return to the previous screen.
 * @param onConfirm Called with the IDs of the selected campsites when
 * the owner confirms their selection.
 */
@Composable
fun OwnerPickMultiLottery(
    user: User?,
    campsiteRepository: CampsiteRepository,
    lotteryRepository: LotteryRepository,
    userRepository: UserRepository,
    onBack: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    var availableCampsites by remember {
        mutableStateOf<List<Campsite>>(emptyList())
    }

    // Stores the IDs of selected campsites
    var selectedCampsiteIds by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    LaunchedEffect(Unit) {

        val currentUserId = user?.id ?: return@LaunchedEffect

        val allCampsites = campsiteRepository.getAll()

        val eligibleCampsites = mutableListOf<Campsite>()
        val currentTime = Timestamp.now()

        for (campsite in allCampsites) {

            if (campsite.ownerId == currentUserId) {
                continue
            }

            val lottery = lotteryRepository.getLotteryByCampsiteIDSuspend(
                campsite.id
            )

            if (lottery == null) {
                eligibleCampsites.add(campsite)
                continue
            }

            val bookingEnd = lottery.bookingEndTimestamp

            if (bookingEnd != null && bookingEnd < currentTime) {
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
                text = "Select Campsites",
                fontSize = 40.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(availableCampsites.size) { index ->

                    val campsite = availableCampsites[index]

                    PickMultiLotteryCards(
                        campsite = campsite,
                        userRepository = userRepository,
                        isSelected = selectedCampsiteIds.contains(campsite.id),
                        onSelectionChange = { isSelected ->

                            selectedCampsiteIds =
                                if (isSelected) {
                                    selectedCampsiteIds + campsite.id
                                } else {
                                    selectedCampsiteIds - campsite.id
                                }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = { onBack() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF819F5C)
                    )
                ) {
                    Text(
                        text = "Back",
                        color = Color.Black
                    )
                }
                Button(
                    onClick = {
                        onConfirm(selectedCampsiteIds.toList())
                    },
                    enabled = selectedCampsiteIds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF819F5C)
                    )
                ) {
                    Text(
                        text = "Confirm (${selectedCampsiteIds.size})",
                        color = Color.Black
                    )
                }
            }
        }
    }
}



/**
 * This composable displays a card containing information about a campsite
 * that can be selected for a multiple-lottery registration.
 *
 * The card displays the campsite name, location and owner's name.
 * It also includes a checkbox that allows the owner to select or
 * deselect the campsite.
 *
 * The owner's name is retrieved from the user repository using
 * the campsite owner's ID.
 *
 * The card's background colour changes depending on whether
 * the campsite is currently selected.
 *
 * @param campsite The campsite whose information will be displayed.
 * @param userRepository Repository used to retrieve the campsite owner's information.
 * @param isSelected Indicates whether the campsite is currently selected.
 * @param onSelectionChange Called when the campsite's selection state changes.
 * Passes true if selected or false if deselected.
 */


@Composable
fun PickMultiLotteryCards(
    campsite: Campsite,
    userRepository: UserRepository,
    isSelected: Boolean,
    onSelectionChange: (Boolean) -> Unit
) {
    var ownerName by remember {
        mutableStateOf("Loading...")
    }
    LaunchedEffect(campsite.ownerId) {
        userRepository.getUserById(campsite.ownerId) { user ->
            ownerName = user?.name ?: "Unknown owner"
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                Color(0xFF819F5C)
            else
                Color(0xFFE0E0E0),
            contentColor = Color.Black
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // Campsite information and checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = campsite.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = campsite.location,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Owner: $ownerName",
                        fontSize = 14.sp
                    )
                }
                androidx.compose.material3.Checkbox(
                    checked = isSelected,
                    onCheckedChange = { checked ->
                        onSelectionChange(checked)
                    },
                    colors = androidx.compose.material3.CheckboxDefaults.colors(
                        checkedColor = Color(0xFF819F5C),
                        uncheckedColor = Color.Gray,
                        checkmarkColor = Color.Black
                    )
                )
            }
        }
    }
}
