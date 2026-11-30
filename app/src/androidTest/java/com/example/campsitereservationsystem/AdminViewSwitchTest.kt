package com.example.campsitereservationsystem

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.campsitereservationsystem.AdminPages.AdminHomeScreen
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdminViewSwitchTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun showAdminHome(
        onEntrantView: () -> Unit = {},
        onOwnerView: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            AdminHomeScreen(
                onImages = {},
                onNotifications = {},
                onProfiles = {},
                onCampsites = {},
                onMessages = {},
                onInbox ={},
                onEntrantView = onEntrantView,
                onOwnerView = onOwnerView,
                onSignOut = {}
            )
        }
    }
    // Test that the admin home screen shows the correct buttons
    @Test
    fun adminHomeShowsViewButtonsTest() {
        showAdminHome()
        composeTestRule.onNodeWithText("Entrant View").assertIsDisplayed()
        composeTestRule.onNodeWithText("Owner View").assertIsDisplayed()

    }

    // Test that admin can switch to entrant view
    @Test
    fun adminSwitchToEntrantView() {
        var entrantViewCalled = false
        var ownerViewCalled = false

        showAdminHome(
            onEntrantView = { entrantViewCalled = true },
            onOwnerView = { ownerViewCalled = true }
        )

        composeTestRule.onNodeWithText("Entrant View").performClick()
        composeTestRule.runOnIdle {
            assertTrue(entrantViewCalled)
            assertFalse(ownerViewCalled)
        }
    }

    @Test
    fun adminSwitchToOwnerView() {
        var entrantViewCalled = false
        var ownerViewCalled = false

        showAdminHome(
            onEntrantView = { entrantViewCalled = true },
            onOwnerView = { ownerViewCalled = true }
        )

        composeTestRule.onNodeWithText("Owner View").performClick()
        composeTestRule.runOnIdle {
            assertFalse(entrantViewCalled)
            assertTrue(ownerViewCalled)
        }
    }

    // Check that an Admin can go back to admin view from entrant view
    @Test
    fun adminEntrantReturnToAdminView() {
        var returned = false

        composeTestRule.setContent {
            EntrantHomeScreen(
                onBrowseCampsites = {},
                onJoinedLotteries = {},
                onBooking = {},
                onEntrantReservations = {},
                onQRScan = {},
                onEntrantProfile = {},
                onInbox = {},
                onSignOut = {},
                onReturnToAdmin = { returned = true }
            )
        }
        composeTestRule.onNodeWithText("Return to Admin View")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeTestRule.runOnIdle {
            assertTrue(returned)
        }
    }

    @Test
    fun adminOwnerReturnToAdminView() {
        var returned = false

        composeTestRule.setContent {
            OwnerHomeScreen(
                onMyCampsites = {},
                onMyLotteries = {},
                onMultiLotteries = {},
                onOwnerReservations = {},
                onOwnerNotifications = {},
                onInbox = {},
                onSignOut = {},
                onReturnToAdmin = { returned = true }
            )
        }
        composeTestRule.onNodeWithText("Return to Admin View")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeTestRule.runOnIdle {
            assertTrue(returned)
        }
    }

    @Test
    fun noReturnButtonFromRegularUsers() {
        composeTestRule.setContent {
            EntrantHomeScreen(
                onBrowseCampsites = {},
                onJoinedLotteries = {},
                onBooking = {},
                onEntrantReservations = {},
                onQRScan = {},
                onEntrantProfile = {},
                onInbox = {},
                onSignOut = {}
            )
        }
        composeTestRule.onNodeWithText("Browse Campsites")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Return to Admin View")
            .assertDoesNotExist()
    }
}
