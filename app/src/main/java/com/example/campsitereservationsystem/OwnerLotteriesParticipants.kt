package com.example.campsitereservationsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite


/**
 * This screen displays the participants registered on a campsite's lottery
 * waiting list.
 *
 * It displays the campsite name and a scrollable list of all entrants
 * currently registered for the selected lottery. Each participant is
 * displayed in a separate card showing their name.
 *
 * The screen also provides a back button to allow the owner to return
 * to the previous screen.
 *
 * @param lottery The lottery containing the list of registered participants.
 * @param campsite The campsite associated with the selected lottery.
 * @param onBack Called when the owner clicks the back button.
 */
@Composable
fun OwnerLotteriesParticipants(
    lottery: Lottery,
    campsite: Campsite,
    onBack: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // Screen title
        Text(
            text = "Participants",
            fontSize = 40.sp,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = campsite.name,
            fontSize = 15.sp,
            color = Color.Black,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Scrollable list of campsites with lotteries
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(lottery.waitingList.size) { index ->
                val user = lottery.waitingList[index]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE0E0E0),
                        contentColor = Color.Black
                    )
                ){
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        // Campsite information
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = user.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,

                            )
                        }
                    }
                }
            }
        }
        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF819F5C),
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Back")
        }
    }
}