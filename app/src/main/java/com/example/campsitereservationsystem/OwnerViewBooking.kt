
package com.example.campsitereservationsystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.time.YearMonth
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite

@Composable
fun OwnerViewBookingPage(
    campsite: Campsite,
    repository: AvailabilityRepository,
    onBack: () -> Unit
) {
    var schedule by remember(campsite.id) {
        mutableStateOf<AvailabilitySchedule?>(null)
    }

    var loading by remember(campsite.id) {
        mutableStateOf(true)
    }

    var error by remember(campsite.id) {
        mutableStateOf(false)
    }

    LaunchedEffect(campsite.id) {
        repository.load(
            campsiteId = campsite.id,

            onLoaded = { saved ->
                schedule = saved
                loading = false
            },

            onError = {
                error = true
                loading = false
            }
        )
    }

    if (loading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (error || schedule == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Could not load campsite availability.")

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onBack) {
                Text("Back")
            }
        }
    } else {
        OwnerViewBooking(
            campsite = campsite,
            schedule = schedule!!,
            onBack = onBack
        )
    }
}


/**
 * Read-only calendar showing the availability and booked dates
 * for a campsite owned by the current owner.
 *
 * Green outline = available for booking.
 * Solid green = already booked.
 * Faded = past date.
 *
 * The owner can navigate months but cannot change dates.
 */


@Composable
fun OwnerViewBooking(
    campsite: Campsite,
    schedule: AvailabilitySchedule,
    onBack: () -> Unit
) {

    val today = CalendarDates.today()

    var month by remember(campsite.id) {
        mutableStateOf(
            CalendarDates.monthOf(schedule.firstDateToShow(today))
        )
    }

    // Determines how each date should look.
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

    // Back button on the device.
    BackHandler {
        onBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Bookings",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = campsite.name,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = campsite.location,
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Shared calendar, but without an active date-click callback.
            MonthCalendar(
                month = month,
                onMonthChange = { newMonth ->
                    month = newMonth
                },
                styleOf = { date ->
                    styleOf(date)
                },
                onDayClick = { /* Read-only: dates cannot be changed */ }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Calendar legend.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(16.dp),
                        color = Color.Transparent,
                        border = androidx.compose.foundation.BorderStroke(
                            2.dp,
                            Color(0xFF819F5C)
                        ),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                    ) {}

                    Spacer(modifier = Modifier.width(6.dp))

                    Text("Available")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(16.dp),
                        color = Color(0xFF819F5C),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                    ) {}

                    Spacer(modifier = Modifier.width(6.dp))

                    Text("Booked")
                }
            }
        }

        Button(
            onClick = onBack,
            modifier = Modifier.align(Alignment.BottomStart),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF819F5C)
            )
        ) {
            Text("Back", color = Color.Black)
        }
    }
}


