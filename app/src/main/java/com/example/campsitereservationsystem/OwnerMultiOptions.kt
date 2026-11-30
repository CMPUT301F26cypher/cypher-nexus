package com.example.campsitereservationsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.unit.dp
import com.example.campsitereservationsystem.reusableButtons.SignOutButton

/**
 * This screen displays the multi-owner lottery options available to the campsite owner.
 *
 * It provides navigation to three different sections:
 * - Active Multi Lotteries: View existing multi-owner lottery groups.
 * - My Offers: View offers sent by the current owner.
 * - Others Offers: View offers received from other campsite owners.
 *
 * A Back button allows the owner to return to the previous screen.
 *
 * @param onMultiLotteries Called when the owner selects Active Multi Lotteries.
 * @param onMyOffers Called when the owner selects My Offers.
 * @param onOthersOffers Called when the owner selects Others Offers.
 * @param onBack Called when the owner wants to return to the previous screen.
 */
@Composable
fun OwnerMultiOptions(
    onMultiLotteries: () -> Unit,
    onMyOffers: () -> Unit,
    onOthersOffers: () -> Unit,
    onBack: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            OwnerHomeScreenButtons("Active Multi Lotteries") {
                onMultiLotteries()
            }
            Spacer(modifier = Modifier.height(25.dp))

            OwnerHomeScreenButtons("My Offers") {
                onMyOffers()
            }

            Spacer(modifier = Modifier.height(25.dp))

            //MY LOTTERIES
            OwnerHomeScreenButtons("Others Offers") {
                onOthersOffers()
            }

            Spacer(modifier = Modifier.height(25.dp))

        }
        Button(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF819F5C)
            )
        ) {
            Text(
                text = "Back",
                color = Color.Black
            )
        }
    }
}