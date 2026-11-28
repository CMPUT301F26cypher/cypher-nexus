// The month calendar shared by the owner Availability screen (Frames 22-23, 26, 28)
// and the entrant Booking screen (Frames 56-57). Each screen decides how a day looks;
// this file only draws it.

package com.example.campsitereservationsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.YearMonth

// Colours taken from the storyboard frames.
private val CalendarGreen = Color(0xFF819F5C)
private val CalendarGrey = Color(0xFF676564)

/**
 * How one day square looks.
 * - [NORMAL]: plain number (not open for booking).
 * - [OUTLINED]: green border (open for booking).
 * - [FILLED]: full green (owner: already booked; entrant: your chosen dates).
 * - [GREYED]: grey square (entrant: booked by someone else).
 * - [FADED]: light number (a day in the past).
 */
enum class DayStyle {
    NORMAL,
    OUTLINED,
    FILLED,
    GREYED,
    FADED
}

/**
 * A month calendar with green ← → arrows, like the storyboard calendars.
 * The arrows go to any month of any year.
 *
 * @param month The month being shown.
 * @param onMonthChange Called with the new month when an arrow is pressed.
 * @param styleOf Tells the calendar how a "yyyy-MM-dd" day should look.
 * @param onDayClick Called with the "yyyy-MM-dd" day that was tapped.
 */
@Composable
fun MonthCalendar(
    month: YearMonth,
    onMonthChange: (YearMonth) -> Unit,
    styleOf: (String) -> DayStyle,
    onDayClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Month name between the two green arrows.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MonthArrow(isNext = false) { onMonthChange(month.minusMonths(1)) }
            Text(
                text = CalendarDates.monthTitle(month),
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            MonthArrow(isNext = true) { onMonthChange(month.plusMonths(1)) }
        }

        // Mon to Sun, lined up with the seven columns below.
        Row(modifier = Modifier.fillMaxWidth()) {
            for (name in listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")) {
                Text(
                    text = name,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // The 42 day squares: 6 rows of 7. Height = 6 squares of 40 dp + 5 gaps of 4 dp.
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            userScrollEnabled = false,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(CalendarDates.monthSquares(month)) { date ->
                if (date == null) {
                    Spacer(modifier = Modifier.height(40.dp))
                } else {
                    DaySquare(date = date, style = styleOf(date), onClick = { onDayClick(date) })
                }
            }
        }
    }
}

/** A round green arrow button. */
@Composable
private fun MonthArrow(isNext: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(36.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = CalendarGreen,
            contentColor = Color.Black
        )
    ) {
        if (isNext) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next month")
        } else {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous month")
        }
    }
}

/** One day of the calendar. Its look comes from [style]. */
@Composable
private fun DaySquare(date: String, style: DayStyle, onClick: () -> Unit) {
    val shape = RoundedCornerShape(6.dp)

    var backgroundColor = Color.Transparent
    var borderColor = Color.Transparent
    var textColor = Color.Black

    if (style == DayStyle.FILLED) {
        backgroundColor = CalendarGreen
    }
    if (style == DayStyle.GREYED) {
        backgroundColor = CalendarGrey
    }
    if (style == DayStyle.OUTLINED) {
        borderColor = CalendarGreen
    }
    if (style == DayStyle.FADED) {
        textColor = Color.LightGray
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(backgroundColor, shape)
            .border(2.dp, borderColor, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "${CalendarDates.dayNumber(date)}", color = textColor)
    }
}
