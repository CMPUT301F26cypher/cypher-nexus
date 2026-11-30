package com.example.campsitereservationsystem

import android.app.NotificationManager
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationControllerTest {
    private lateinit var controller: NotificationController
    private lateinit var manager: NotificationManager

    // Create test user, notification manager
    @Before
    fun setup(){
        val context = InstrumentationRegistry
            .getInstrumentation().targetContext

        val user = User(
            id = "testUser123",
            notificationsEnabled = false
        )

        controller = NotificationController(user, context)

        manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager
    }

    // Checks if notification channel is made

    @Test
    fun testNotificationChannel(){
        assertNotNull(
            manager.getNotificationChannel("cypherNotifications")
        )
    }

    // Checks if disabled notifications are not displayed
    @Test
    fun testDisabledNotifications(){
        val before = manager.activeNotifications.size

        controller.displayNotification("Test notification")

        assertEquals(before, manager.activeNotifications.size)
    }

    @After
    fun cleanUp(){
        controller.stopNotifications()
    }

}