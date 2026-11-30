package com.example.campsitereservationsystem

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Provides a screen for sending messages between entrants and
 * campsite owners. Also identifies messages sent by owner for
 * admin message review.
 *
 * @param senderID - id of the user sending message
 * @param receiverID - id of user receiving message
 * @param receiverName - name os user receiving message
 * @param isOwnerMessage - tracks if message is sent by owner or entrant
 */
@Composable
fun MessageScreen(
    senderID: String,
    receiverID: String,
    receiverName: String,
    isOwnerMessage: Boolean,
    onBack: () -> Unit
){
    val notificationRepo = remember(senderID){ NotificationRepository(senderID){} }
    var message by remember{mutableStateOf("")}

    DisposableEffect(notificationRepo){
        onDispose {
            notificationRepo.stopListening()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text("Send Message", fontSize = 30.sp)

        Spacer(modifier = Modifier.height(15.dp))

        //Displays receiver
        Text("To: $receiverName", fontSize = 20.sp)

        Spacer(modifier = Modifier.height(15.dp))

        // Where use writes message
        OutlinedTextField(
            value = message,
            onValueChange = {message = it},
            label = {Text("Message")},
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )

        Spacer(modifier = Modifier.height(15.dp))
        //Creates message and records notifications in Firestore
        Button(
            onClick = {
                val notification = Notification(
                    senderID = senderID,
                    receiverID = receiverID,
                    message = message.trim(),
                    timestamp = System.currentTimeMillis(),
                    ownerMessage = isOwnerMessage
                )
                notificationRepo.addNotification(notification)
                onBack()
            },
            enabled = message.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF819F5C)
            )
        ){
            Text("Send Message", color = Color.Black)
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF819F5C)
            )
        ){
            Text("Back", color = Color.Black)
        }
    }
}