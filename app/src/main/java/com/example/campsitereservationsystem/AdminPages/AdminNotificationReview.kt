package com.example.campsitereservationsystem.AdminPages

import com.example.campsitereservationsystem.Notification
import com.example.campsitereservationsystem.NotificationRepository
import com.example.campsitereservationsystem.UserRepository
import com.example.campsitereservationsystem.User
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campsitereservationsystem.NotificationRow

/**
 * Notifications from Firestore are displayed in descending order by timestamp.
 * For Admin message review only messages sent by owners to entrants are display.
 * For Admin notification review all notifications are displays.
 *
 * @param userID - id of current user(admin)
 * @param showOnlyMessages - identifies which screen is opened(Message or Notification Review)
 * @param onBack - callback for returning to admin menu screen
 */
@Composable
fun AdminNotificationReview(
    userID: String,
    showOnlyMessages: Boolean = false,
    onBack: () -> Unit

) {
    val notificationRepo = remember(userID) { NotificationRepository(userID) {} }
    val userRepo = remember { UserRepository() }

    var notifications by remember { mutableStateOf<List<Notification>>(emptyList()) }
    var users by remember { mutableStateOf<List<User>>(emptyList()) }

    // Retrieve all notifications and users
    LaunchedEffect(notificationRepo) {
        notificationRepo.getAllNotifications {
            notifications = if(showOnlyMessages){
                it.filter{ notification -> notification.ownerMessage}
            } else{
                it
            }
            notifications = notifications.sortedByDescending {
                it.timestamp }
        }

        userRepo.getAllUsers {
            users = it
        }
    }

    // Stop repository listener when leaving the screen
    DisposableEffect(notificationRepo) {
        onDispose { notificationRepo.stopListening() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text( if (showOnlyMessages) "Review Messages"
            else "Review Notifications", fontSize = 30.sp)
        Spacer(modifier = Modifier.height(25.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            items(notifications, key = { it.notifID }) { notification ->

                var sender = notification.senderID
                var receiver = notification.receiverID

                for (user in users){
                    if (user.id == notification.senderID){
                        sender = user.name
                    }
                    if (user.id == notification.receiverID){
                        receiver = user.name
                    }
                }

                NotificationRow(
                    notification = notification,
                    sender = sender,
                    receiver = receiver
                )
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        AdminMenuButtons("Back", onBack)
    }
}
