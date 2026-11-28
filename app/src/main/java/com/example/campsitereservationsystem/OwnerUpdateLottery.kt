
//waiting for the calendar stuff to be finished before working on this

/*
package com.example.campsitereservationsystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite

@Composable
fun OwnerUpdateLottery(
    campsite: Campsite,
    lotteryRepository: LotteryRepository,
    repository: LotteryDetailsRepository,
    onSaved: () -> Unit,
    onCancel: () -> Unit
){
    BackHandler(onBack = onCancel)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Lottery Details",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = campsite.name,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        LotteryFields(
            registration = registration,
            booking = booking,
            numWinners = numWinners,
            capacity = capacity,
            onRegistrationChange = { registration = it },
            onBookingChange = { booking = it },
            onNumWinnersChange = { numWinners = it },
            onCapacityChange = { capacity = it }
        )

        Button(
            onClick = { saveLottery() },
            //enabled = !loading && !saving,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF819F5C)
            )

        ) {
            Text(
                text = if (saving) "Saving…" else "Save Lottery",
                color = Color.Black
            )
        }
        OutlinedButton(
            onClick = onCancel,
            enabled = !saving,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(
                width = 1.dp,
                color = Color(0xFF819F5C)
            )
        ) {
            Text(
                text = "Cancel",
                color = Color.Black
            )
        }
    }

    // Frame 25: the error popup. The rest of the screen cannot be used until OK is pressed.
    if (errorMessage.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { errorMessage = "" },
            properties = DialogProperties(dismissOnClickOutside = false),
            title = { Text("An Error was encountered!") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { errorMessage = "" }) {
                    Text("OK")
                }
            }
        )
    }
}

/** The ten boxes of the form, with the same labels and order as Frame 24. */
@Composable
private fun LotteryFields(
    registration: LotteryPeriod,
    booking: LotteryPeriod,
    numWinners: String,
    capacity: String,
    onRegistrationChange: (LotteryPeriod) -> Unit,
    onBookingChange: (LotteryPeriod) -> Unit,
    onNumWinnersChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit
) {
    LotteryField("Number of Winners", numWinners) {
        onNumWinnersChange(it)
    }

    // Registration fields (US 02.04.03).
    LotteryField("Registration Start Date (MM/DD/YYYY)", registration.startDate) {
        onRegistrationChange(registration.copy(startDate = it))
    }
    LotteryField("Registration Start Time (24 hour clock)", registration.startTime) {
        onRegistrationChange(registration.copy(startTime = it))
    }
    LotteryField("Registration End Date (MM/DD/YYYY)", registration.endDate) {
        onRegistrationChange(registration.copy(endDate = it))
    }
    LotteryField("Registration End Time (24 hour clock)", registration.endTime) {
        onRegistrationChange(registration.copy(endTime = it))
    }

    // A small gap between the two groups, like Frame 24.
    Spacer(modifier = Modifier.height(4.dp))

    // Booking fields (US 02.04.04).
    LotteryField("Booking Start Date (MM/DD/YYYY)", booking.startDate) {
        onBookingChange(booking.copy(startDate = it))
    }
    LotteryField("Booking Start Time (24 hour clock)", booking.startTime) {
        onBookingChange(booking.copy(startTime = it))
    }
    LotteryField("Booking End Date (MM/DD/YYYY)", booking.endDate) {
        onBookingChange(booking.copy(endDate = it))
    }
    LotteryField("Booking End Time (24 hour clock)", booking.endTime) {
        onBookingChange(booking.copy(endTime = it))
    }
    LotteryField("Capacity (Optional)", capacity) {
        onCapacityChange(it)
    }

}

/** One text box on the Lottery Details form. */
@Composable
private fun LotteryField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF819F5C),
            unfocusedBorderColor = Color(0xFF819F5C),
            focusedLabelColor = Color(0xFF819F5C)
        )
    )
}
 */