package com.example.campsitereservationsystem.AdminPages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import com.example.campsitereservationsystem.reusableButtons.InboxButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Row
import com.example.campsitereservationsystem.reusableButtons.SignOutButton

/**
 * Provides main men for admins. Allows admins to access
 * pages including image gallery, review notifications,
 * user profiles, campsites, and messages. Sign out and inbox
 * are also displayed.
 *
 * @param onImages - callback for opening image gallery
 * @param onNotifications - callback for review notifications
 * @param onProfiles - callback for reviewing user profiles
 * @param onCampsites - callback for reviewing campsites
 * @param onMessages - callback for reviewing messages
 * @param onInbox - callback for opening inbox
 * @param onEntrantView - callback for opening the entrant view
 * @param onOwnerView - callback for opening the owner view
 * @param onSignOut - callback for signing out the current user
 */
@Composable
fun AdminHomeScreen(
    onImages: () -> Unit,
    onNotifications: () -> Unit,
    onProfiles: () -> Unit,
    onCampsites: () -> Unit,
    onMessages: () -> Unit,
    onInbox: () -> Unit,
    onEntrantView: () -> Unit,
    onOwnerView: () -> Unit,
    onSignOut: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
                .verticalScroll(rememberScrollState())
        ) {

            //Image Gallery
            AdminMenuButtons("Image Gallery") {
                onImages()
            }
            Spacer(modifier = Modifier.height(25.dp))

            //Review Notifications
            AdminMenuButtons("Review Notifications") {
                onNotifications()
            }

            Spacer(modifier = Modifier.height(25.dp))

            //Review Profiles
            AdminMenuButtons("Review Profiles") {
                onProfiles()
            }

            Spacer(modifier = Modifier.height(25.dp))

            //Review Campsites
            AdminMenuButtons("Review Campsites") {
                onCampsites()
            }

            Spacer(modifier = Modifier.height(25.dp))

            //Review Messages
            AdminMenuButtons("Review Messages") {
                onMessages()
            }

            Spacer(modifier = Modifier.height(25.dp))

            Row(
                modifier = Modifier.width(300.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = onEntrantView,
                    modifier = Modifier.width(140.dp),
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF819F5C),
                        contentColor = Color.Black
                    )
                ) {
                    Text("Entrant View")
                }

                Button(
                    onClick = onOwnerView,
                    modifier = Modifier.width(140.dp),
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF819F5C),
                        contentColor = Color.Black
                    )
                ) {
                    Text("Owner View")
                }
            }
        }

        // Sign Out button
        SignOutButton(
            onClick = onSignOut,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        )

        // Inbox Button
        InboxButton(
            onClick = onInbox,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )

    }
}


/**
 * Creates a reusable navigation button for all admin screens
 *
 * @param buttonText - text displayed
 * @param onClick - callback executed when button is pressed
 */
@Composable
fun AdminMenuButtons(
    buttonText: String,
    onClick: () -> Unit
) {
    //MY CAMPSITES
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF819F5C)
        ),
        modifier = Modifier.size(
            width = 300.dp,
            height = 75.dp,
        ),
        shape = RoundedCornerShape(5.dp)
    ) {
        Text(
            text = buttonText,
            color = Color.Black,
            fontSize = 25.sp
        )
    }
}