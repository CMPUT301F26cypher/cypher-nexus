// Owner Availability screen: the owner picks which real dates lottery winners can book.
// Storyboard Frames 22-23 (new lottery) and 26, 28 (updating a lottery).
// It is the step between "Pick a Campsite" (Frame 21) and "Lottery Details" (Frame 24).

package com.example.campsitereservationsystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import java.time.YearMonth

/**
 * Tapping a date opens or closes it for booking. Booked and past dates cannot be changed.
 * Confirm saves the open dates and moves on to Lottery Details.
 *
 * @param campsite The campsite whose dates are being chosen.
 * @param repository Loads and saves the dates in Firestore.
 * @param onConfirmed Called after the dates are saved.
 * @param onCancel Called when the owner presses Cancel or Back.
 */
@Composable
fun OwnerAvailabilityScreen(
    campsite: Campsite,
    repository: AvailabilityRepository,
    isUpdate: Boolean = false,
    groupId: String? = null,
    multiCampsiteIds: List<String> = emptyList(),
    onConfirmed: () -> Unit,
    onCancel: () -> Unit
) {
    val today = CalendarDates.today()

    var schedule by remember { mutableStateOf(AvailabilitySchedule()) }
    var month by remember { mutableStateOf(YearMonth.now()) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }

    // When this is not empty, the error popup is shown with this message.
    var errorMessage by remember { mutableStateOf("") }

    // Loading the saved dates once, when the screen opens (Frame 26: an update shows them).
    LaunchedEffect(campsite.id) {
        repository.load(
            campsiteId = campsite.id,
            onLoaded = { saved ->
                schedule = saved
                month = CalendarDates.monthOf(saved.firstDateToShow(today))
                loading = false
            },
            onError = {
                errorMessage = "The saved dates could not be loaded. Check your connection and try again."
                loading = false
            }
        )
    }

    // How each day looks: green border = open, full green = already booked, light = past.
    fun styleOf(date: String): DayStyle {
        if (date in schedule.bookedDates) {
            return DayStyle.FILLED
        }
        if (date in schedule.availableDates) {
            return DayStyle.OUTLINED
        }
        if (date < today) {
            return DayStyle.FADED
        }
        return DayStyle.NORMAL
    }

    // Checking the dates, then saving them.
    fun confirm() {
        val problem = schedule.problem()
        if (problem.isNotEmpty()) {
            errorMessage = problem
            return
        }
        saving = true
        val saveOperation: (Boolean) -> Unit = { saved ->
            saving = false
            if (saved) {
                onConfirmed()
            } else {
                errorMessage =
                    "The dates could not be saved. Check your connection and try again."
            }
        }
        if (multiCampsiteIds.isNotEmpty()) {
            // Every campsite in the multi lottery gets its own schedule.
            // The group document is still written so anything reading it keeps working.
            val ids = multiCampsiteIds.toMutableSet()
            groupId?.let { ids.add(it) }
            repository.saveAvailableDatesToAll(ids, schedule.availableDates, saveOperation)
        } else {
            repository.saveAvailableDates(campsite.id, schedule.availableDates, saveOperation)
        }
    }

    BackHandler(onBack = onCancel)

    // Same layout as Frames 22-23 and 26, 28: title, campsite, calendar,
    // then a small green Cancel (bottom-left) and Confirm (bottom-right).
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 56.dp) // leaves room for the two buttons
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = if (isUpdate) "Update Availability" else "Availability",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(text = campsite.name, style = MaterialTheme.typography.titleMedium)
            Text(text = campsite.location, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(24.dp))

            if (loading) {
                Text("Loading dates…")
            } else {
                MonthCalendar(
                    month = month,
                    onMonthChange = { newMonth -> month = newMonth },
                    styleOf = { date -> styleOf(date) },
                    onDayClick = { date -> schedule = schedule.toggle(date, today) }
                )
            }
        }

        Button(
            onClick = onCancel,
            enabled = !saving,
            modifier = Modifier.align(Alignment.BottomStart),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF819F5C))
        ) {
            Text(text = "Cancel", color = Color.Black)
        }
        Button(
            onClick = { confirm() },
            enabled = !loading && !saving,
            modifier = Modifier.align(Alignment.BottomEnd),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF819F5C))
        ) {
            Text(text = if (saving) "Saving…" else "Confirm", color = Color.Black)
        }
    }

    // Error popup, the same as the Lottery Details form (Frame 25).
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
