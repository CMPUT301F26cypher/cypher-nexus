package com.example.campsitereservationsystem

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import com.example.campsitereservationsystem.reusableButtons.InboxButton
import com.example.campsitereservationsystem.reusableButtons.SignOutButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.activity.compose.BackHandler

/*

 */

/**
 * This screen displays the home page for a campsite owner.
 *
 * It provides navigation buttons that allow the owner to access their
 * campsites, lotteries, multi-owner lotteries, reservations and notifications.
 *
 * The screen also provides access to the inbox and sign-out functionality.
 * If the owner is accessing the screen through the admin view, an additional
 * button allows them to return to the admin view. The device back button
 * also returns the user to the admin view when this option is available.
 *
 * @param onMyCampsites Called when the owner wants to view their campsites.
 * @param onMyLotteries Called when the owner wants to view their lotteries.
 * @param onMultiLotteries Called when the owner wants to view multi-owner lotteries.
 * @param onOwnerReservations Called when the owner wants to view their reservations.
 * @param onOwnerNotifications Called when the owner wants to view their notifications.
 * @param onInbox Called when the owner wants to open their inbox.
 * @param onSignOut Called when the owner wants to sign out.
 * @param onReturnToAdmin Called when the user wants to return to the admin view.
 * Defaults to null when the return option is unavailable.
 */
@Composable
fun OwnerHomeScreen(
    onMyCampsites: () -> Unit,
    onMyLotteries: () -> Unit,
    onMultiLotteries: () -> Unit,
    onOwnerReservations: () -> Unit,
    onOwnerNotifications: () -> Unit,
    onInbox: () -> Unit,
    onSignOut: () -> Unit,
    onReturnToAdmin: (() -> Unit)? = null
) {
    BackHandler(enabled = onReturnToAdmin != null) {
        onReturnToAdmin?.invoke()
    }
    //OWNER SCREEN VARIABLE
    var showCampsites by remember { mutableStateOf(false) }
    var showLotteries by remember { mutableStateOf(false) }
    var showReservations by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
                .verticalScroll(rememberScrollState())
        ) {
            //MY CAMPSITES
            OwnerHomeScreenButtons("My Campsites") {
                onMyCampsites()
            }
            Spacer(modifier = Modifier.height(25.dp))

            //MY LOTTERIES
            OwnerHomeScreenButtons("My Lotteries") {
                onMyLotteries()
            }

            Spacer(modifier = Modifier.height(25.dp))

            //MY LOTTERIES
            OwnerHomeScreenButtons("Multi Owner Lotteries") {
                onMultiLotteries()
            }

            Spacer(modifier = Modifier.height(25.dp))

            //RESERVATIONS
            OwnerHomeScreenButtons("Reservations") {
                onOwnerReservations()
            }

            Spacer(modifier = Modifier.height(25.dp))

            //NOTIFICATIONS
            OwnerHomeScreenButtons("Notifications") {
                onOwnerNotifications()
            }
            //BACK
            onReturnToAdmin?.let { returnToAdmin ->
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = returnToAdmin,
                    modifier = Modifier.width(300.dp),
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD9D9D9),
                        contentColor = Color.Black
                    )
                ) {
                    Text("Return to Admin View")
                }
            }
        }
        SignOutButton(
            onClick = onSignOut,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        )

        InboxButton(
            onClick = onInbox,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}


/**
 * This composable creates a reusable navigation button for the owner home screen.
 *
 * The button displays the provided text using a consistent style and layout.
 * When clicked, it executes the supplied callback to navigate to the
 * corresponding section of the application.
 *
 * @param buttonText The text displayed inside the button.
 * @param onClick The action performed when the button is clicked.
 */
@Composable
fun OwnerHomeScreenButtons(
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