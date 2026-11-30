/*
 * NotificationRowUITest.kt
 * Here we test that notification information
 * is displayed correctly.
 */

package com.example.campsitereservationsystem

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationRowUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testNotificationDetails() {

        val notification = Notification(
            notifID = "001",
            senderID = "owner001",
            receiverID = "entrant001",
            message = "You have won the lottery!",
            timestamp = System.currentTimeMillis(),
            ownerMessage = true
        )

        // Here we display the notification.
        composeTestRule.setContent {
            NotificationRow(
                notification = notification,
                sender = "John Smith"
            )
        }

        // Here we check that the information is displayed.
        composeTestRule
            .onNodeWithText("John Smith", substring = true)
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("You have won the lottery!")
            .assertIsDisplayed()
    }
}