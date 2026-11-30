/*
 * EntrantReservationsUITest.kt
 * Here we test the Reservations screens (Frames 33-37 and 61-65).
 *
 * Part 1 opens the real entrant Reservations screen and checks the menu and Back.
 * Part 2 checks the pieces the Reservations screens are built from
 * (the list, the cards, the buttons and the cancel popup) using sample data
 */

package com.example.campsitereservationsystem

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class EntrantReservationsUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val entrant = User(id = "entrant001", name = "Test Entrant")

    // Dates are worked out from today, so the test works on any day.
    private val today = LocalDate.now()

    // A stay in the future: belongs in Active.
    private val activeStay = ReservationInfo(
        reservation = Reservation(
            reservationID = "res-active",
            campsiteID = "camp001",
            entrantID = "entrant001",
            startDate = today.plusDays(10).toString(),
            endDate = today.plusDays(13).toString(),
            status = ReserveStatus.CONFIRMED
        ),
        campsiteName = "Spruce Ridge",
        location = "Jasper",
        entrantName = "Test Entrant",
        ownerID = "owner001"
    )

    // A stay that already ended: belongs in Past.
    private val pastStay = ReservationInfo(
        reservation = Reservation(
            reservationID = "res-past",
            campsiteID = "camp002",
            entrantID = "entrant001",
            startDate = today.minusDays(10).toString(),
            endDate = today.minusDays(7).toString(),
            status = ReserveStatus.CONFIRMED
        ),
        campsiteName = "Lake Louise Camp",
        location = "Banff",
        entrantName = "Test Entrant",
        ownerID = "owner002"
    )

    // A cancelled stay: belongs in Past (cancelled), not in Active.
    private val cancelledStay = ReservationInfo(
        reservation = Reservation(
            reservationID = "res-cancelled",
            campsiteID = "camp003",
            entrantID = "entrant001",
            startDate = today.plusDays(20).toString(),
            endDate = today.plusDays(22).toString(),
            status = ReserveStatus.CANCELLED
        ),
        campsiteName = "Bow River Site",
        location = "Canmore",
        entrantName = "Test Entrant",
        ownerID = "owner003"
    )

    private val allStays = listOf(activeStay, pastStay, cancelledStay)

    // ------------------------------------------------------------------
    // Part 1: the real entrant Reservations screen
    // ------------------------------------------------------------------

    // US 01.06.01, Frame 61
    // Here we check that the menu shows the Active and Past buttons.
    @Test
    fun testMenu() {
        composeTestRule.setContent {
            EntrantReservationsListScreen(
                user = entrant,
                onViewCampsite = {},
                onMessageOwner = {},
                onBack = {}
            )
        }

        composeTestRule.onNodeWithText("Reservations").assertIsDisplayed()
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        composeTestRule.onNodeWithText("Past").assertIsDisplayed()
    }

    // Here we check that Active opens its list, Back on the list goes to the menu,
    // and Back on the menu leaves the Reservations screen.
    @Test
    fun testBackButton() {
        var wentBack = false
        composeTestRule.setContent {
            EntrantReservationsListScreen(
                user = entrant,
                onViewCampsite = {},
                onMessageOwner = {},
                onBack = { wentBack = true }
            )
        }

        composeTestRule.onNodeWithText("Active").performClick()
        composeTestRule.onNodeWithText("Active Reservations").assertIsDisplayed()

        composeTestRule.onNodeWithText("Back").performClick()
        composeTestRule.onNodeWithText("Reservations").assertIsDisplayed()
        assertFalse(wentBack)

        composeTestRule.onNodeWithText("Back").performClick()
        assertTrue(wentBack)
    }

    // Here we check that a user who is not signed in is asked to sign in.
    @Test
    fun testNotSignedIn() {
        composeTestRule.setContent {
            EntrantReservationsListScreen(
                user = null,
                onViewCampsite = {},
                onMessageOwner = {},
                onBack = {}
            )
        }

        composeTestRule.onNodeWithText("Sign in to see your reservations.").assertIsDisplayed()
    }

    // ------------------------------------------------------------------
    // Part 2: the Reservations pieces with sample data
    // ------------------------------------------------------------------

    // US 01.06.01, Frame 62
    // Here we check that the Active list shows only the future stay, with its details.
    @Test
    fun testActiveList() {
        composeTestRule.setContent {
            ReservationListBody(
                loading = false,
                error = null,
                list = ReservationLists.active(allStays, today),
                emptyText = "You have no active reservations."
            ) { info ->
                ReservationCard(info = info, showEntrantName = false)
            }
        }

        composeTestRule.onNodeWithText("Spruce Ridge").assertIsDisplayed()
        composeTestRule.onNodeWithText("Jasper").assertIsDisplayed()
        composeTestRule.onNodeWithText(ReservationLists.bookedDates(activeStay.reservation))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Status CONFIRMED").assertIsDisplayed()

        // The past and cancelled stays are not in the Active list.
        composeTestRule.onNodeWithText("Lake Louise Camp").assertDoesNotExist()
        composeTestRule.onNodeWithText("Bow River Site").assertDoesNotExist()
    }

    // US 01.06.02, Frame 65
    // Here we check that the Past list shows the finished stay and the cancelled stay.
    @Test
    fun testPastList() {
        composeTestRule.setContent {
            ReservationListBody(
                loading = false,
                error = null,
                list = ReservationLists.past(allStays, today) + ReservationLists.cancelled(allStays),
                emptyText = "You have no past reservations."
            ) { info ->
                ReservationCard(info = info, showEntrantName = false)
            }
        }

        composeTestRule.onNodeWithText("Lake Louise Camp").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bow River Site").assertIsDisplayed()
        composeTestRule.onNodeWithText("Status CANCELLED").assertIsDisplayed()

        // The future stay is not in the Past list.
        composeTestRule.onNodeWithText("Spruce Ridge").assertDoesNotExist()
    }

    // Here we check the message shown while the reservations are loading.
    @Test
    fun testLoadingMessage() {
        composeTestRule.setContent {
            ReservationListBody(
                loading = true,
                error = null,
                list = allStays,
                emptyText = "You have no active reservations."
            ) { info ->
                ReservationCard(info = info, showEntrantName = false)
            }
        }

        composeTestRule.onNodeWithText("Loading reservations...").assertIsDisplayed()
        composeTestRule.onNodeWithText("Spruce Ridge").assertDoesNotExist()
    }

    // Here we check the message shown when there are no reservations.
    @Test
    fun testEmptyList() {
        composeTestRule.setContent {
            ReservationListBody(
                loading = false,
                error = null,
                list = emptyList(),
                emptyText = "You have no active reservations."
            ) { info ->
                ReservationCard(info = info, showEntrantName = false)
            }
        }

        composeTestRule.onNodeWithText("You have no active reservations.").assertIsDisplayed()
    }

    // Here we check that an error message is shown if loading failed.
    @Test
    fun testErrorMessage() {
        composeTestRule.setContent {
            ReservationListBody(
                loading = false,
                error = "Could not load reservations.",
                list = allStays,
                emptyText = "You have no active reservations."
            ) { info ->
                ReservationCard(info = info, showEntrantName = false)
            }
        }

        composeTestRule.onNodeWithText("Could not load reservations.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Spruce Ridge").assertDoesNotExist()
    }

    // Frame 34
    // Here we check that the owner's card shows the entrant's name.
    @Test
    fun testOwnerCardShowsEntrantName() {
        composeTestRule.setContent {
            ReservationCard(info = activeStay, showEntrantName = true)
        }
        composeTestRule.onNodeWithText("Test Entrant").assertIsDisplayed()
    }

    // Frame 63
    // Here we check that the View Campsite button on a card opens the right campsite.
    @Test
    fun testViewCampsiteButton() {
        var openedCampsite = ""
        composeTestRule.setContent {
            ReservationCard(info = activeStay, showEntrantName = false) {
                ReservationSmallButton("View Campsite") {
                    openedCampsite = activeStay.reservation.campsiteID
                }
            }
        }

        composeTestRule.onNodeWithText("View Campsite").performClick()
        assertEquals("camp001", openedCampsite)
    }

    // US 01.07.01, Frame 64
    // Here we check the cancel popup: "Back" closes it, "Cancel" confirms it.
    @Test
    fun testCancelPopup() {
        var pressedBack = false
        var pressedCancel = false

        composeTestRule.setContent {
            ReservationConfirmPopup(
                title = "Cancel Reservation?",
                message = "Are you sure you want to cancel the reservation for Spruce Ridge? " +
                        "This action cannot be undone.",
                cancelText = "Back",
                confirmText = "Cancel",
                onCancel = { pressedBack = true },
                onConfirm = { pressedCancel = true }
            )
        }

        composeTestRule.onNodeWithText("Cancel Reservation?").assertIsDisplayed()

        composeTestRule.onNodeWithText("Back").performClick()
        assertTrue(pressedBack)
        assertFalse(pressedCancel)

        composeTestRule.onNodeWithText("Cancel").performClick()
        assertTrue(pressedCancel)
    }
}
