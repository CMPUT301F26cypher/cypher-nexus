
/*
 * EntrantCampsiteDetailsScreen.kt
 *
 * This file is part of the View in our MVC architecture.
 * Here we show the campsite information, its reviews and
 * whether the entrant can join the lottery or not.
 *
 * Outstanding issues:
 * - We still need to test the lottery status and the Join
 *   Waiting List button with the actual waitlist functionality.
 */
// US 01.01.05 - View campsite details as an entrant.
package com.example.campsitereservationsystem.EntrantPath

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campsitereservationsystem.Action
import com.example.campsitereservationsystem.Lottery
import com.example.campsitereservationsystem.Permissions
import com.example.campsitereservationsystem.LotteryRepository
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.User
import com.example.campsitereservationsystem.review.Review
import com.example.campsitereservationsystem.review.ReviewRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt
//Image Display libraries
import coil3.compose.AsyncImage
import com.example.campsitereservationsystem.ImageRepository
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.campsitereservationsystem.NotificationController
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.setValue
import com.example.campsitereservationsystem.AvailabilitySchedule
import com.example.campsitereservationsystem.CalendarDates
import com.example.campsitereservationsystem.MultiCampsiteLottery
import com.example.campsitereservationsystem.MultiCampsiteLotteryRepository
import com.google.firebase.Timestamp
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * This screen lets the entrant see the campsite details,
 * join the waiting list if the lottery is active and write a review.
 *
 * @param campsite The campsite we want to display.
 * @param isLotteryActive Whether the lottery is active or not.
 * @param reviewRepository The repository we use to get the reviews.
 * @param onJoinWaitingList Callback used when the entrant wants to join.
 * @param onWriteReview Callback used to open the review screen.
 * @param onBack Callback used to go back to the previous screen.
 */
@Composable
fun EntrantCampsiteDetailsScreen(
    user: User,
    campsite: Campsite,
    reviewRepository: ReviewRepository,
    MultiCampsiteLotteryRepository: MultiCampsiteLotteryRepository,
    availabilitySchedule: AvailabilitySchedule?,
    onJoinWaitingList: () -> Unit,
    onWriteReview: () -> Unit,
    onViewMap: () -> Unit,
    onBack: () -> Unit
) {

    BackHandler(onBack = onBack)

    // Admins can look at a campsite but cannot join its lottery or write a review
    val canJoin = Permissions().isAllowed(user.roles, Action.JOIN_WAITLIST)
    val canReview = Permissions().isAllowed(user.roles, Action.RATE_CAMPSITE)

    val context = LocalContext.current

    val green = Color(0xFF819F5C)
    val darkGreen = Color(0xFF587437)
    val cardGray = Color(0xFFE0E0E0)

    val lotteryRepository = remember { LotteryRepository() }

    var lottery by remember(campsite.id) {
        mutableStateOf<Lottery?>(null)
    }

    var isLotteryLoading by remember(campsite.id) {
        mutableStateOf(true)
    }


    LaunchedEffect(campsite.id) {
        lotteryRepository.getLotteryByCampsiteID(campsite.id) { result ->
            lottery = result
            //isLotteryLoading = false
        }
    }

    //check lottery status here to and set isLotteryActive accordingly
    var isLotteryActive = false
    var isLotteryClosed = false
    var isLotteryFull = false

    var isAlreadyJoined by remember(campsite.id, user.id) {
        mutableStateOf(false)
    }
    var isCheckingWaitingList by remember(campsite.id, user.id) {
        mutableStateOf(true)
    }

    val multiLotteryRepository = remember {
        MultiCampsiteLotteryRepository()
    }

    var multiLottery by remember(campsite.id) {
        mutableStateOf<MultiCampsiteLottery?>(null)
    }

    var isMultiLotteryLoading by remember(campsite.id) {
        mutableStateOf(true)
    }

    var isAlreadyJoinedMulti by remember(campsite.id, user.id) {
        mutableStateOf(false)
    }

    var isCheckingMultiWaitingList by remember(campsite.id, user.id) {
        mutableStateOf(true)
    }

    lottery?.let {
        if (it.status == "OPEN") {
            isLotteryActive = true
        } else if (it.status == "CLOSED") {
            isLotteryClosed = true
        } else if (it.status == "FULL") {
            isLotteryFull = true
        }
        //last one not needed as the else{} handles it
        /*
         else if (it.status == "COMPLETED") {
            isLotteryCompleted = true
        }

             */
    }
    LaunchedEffect(campsite.id) {

        isMultiLotteryLoading = true

        try {

            multiLottery = multiLotteryRepository
                .getMultiLotteryForCampsite(campsite.id)

        } catch (e: Exception) {

            println("Error loading Multi Lottery: ${e.message}")
            multiLottery = null

        } finally {

            isMultiLotteryLoading = false
        }
    }

    LaunchedEffect(campsite.id, user.id, lottery?.campsiteID) {
        val currentLottery = lottery

        if (currentLottery == null) {
            isCheckingWaitingList = true
            return@LaunchedEffect
        }

        isCheckingWaitingList = true

        lotteryRepository.getWaitingList(
            campsiteID = campsite.id,
            onResult = { waitingList ->

                isAlreadyJoined = waitingList.any {
                    it.id == user.id
                }

                isCheckingWaitingList = false
            },
            onError = {
                isCheckingWaitingList = false
            }
        )
    }

    LaunchedEffect(campsite.id, user.id, multiLottery?.id) {

        val currentLottery = multiLottery

        if (currentLottery == null) {
            isAlreadyJoinedMulti = false
            isCheckingMultiWaitingList = false
            return@LaunchedEffect
        }

        isCheckingMultiWaitingList = true

        try {

            // The waiting list is already stored in MultiCampsiteLottery
            isAlreadyJoinedMulti = currentLottery.waitingList.any {
                it.id == user.id
            }

        } catch (e: Exception) {

            println("Error checking Multi Lottery waiting list: ${e.message}")

        } finally {

            isCheckingMultiWaitingList = false
        }
    }

    val scope = rememberCoroutineScope()

    // Here we store the reviews we get from Firebase
    var reviews by remember(campsite.id) {
        mutableStateOf<List<Review>>(emptyList())
    }

    // We use this to know if the user wants to see all the reviews
    var showAllReviews by remember(campsite.id) {
        mutableStateOf(false)
    }

    var isLoading by remember(campsite.id) {
        mutableStateOf(true)
    }

    var hasGeolocation by remember(campsite.id) {
        mutableStateOf(false)
    }

    var errorMessage by remember(campsite.id) {
        mutableStateOf<String?>(null)
    }

    // Hold image ByteArray and reference ImageRepository
    val imageRepo = remember { ImageRepository() }
    var imageBytes by remember (campsite.id){mutableStateOf<ByteArray?>(null)}

    // We get the reviews using the campsite ID
    LaunchedEffect(campsite.id) {
        imageRepo.getCampsiteImage(campsite.id) { bytes ->
            imageBytes = bytes
    }

        try {
            reviews = reviewRepository
                .getReviewsByCampsite(campsite.id)

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            errorMessage = "Could not load reviews"

        } finally {
            isLoading = false
        }
    }

    // We calculate the average using all the reviews
    val averageRating = if (reviews.isNotEmpty()) {
        reviews.map { it.rating }.average()
    } else {
        0.0
    }

    // We round the rating to know how many stars to fill
    val roundedRating = averageRating
        .roundToInt()
        .coerceIn(0, 5)

    // We put the newest reviews first
    val sortedReviews = reviews
        .sortedByDescending { it.createdAt }

    // For now, we show two reviews unless the user wants to see all of them
    val recentReviews = if (showAllReviews) {
        sortedReviews
    } else {
        sortedReviews.take(2)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        Text(
            text = "Campsite Details",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // We make this part scrollable so the user can see all the information
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {

            // Here we show the main information of the campsite
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = cardGray,
                    contentColor = Color.Black
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = campsite.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val bytes = imageBytes
                    if(bytes != null){
                        AsyncImage(
                            model = bytes,
                            contentDescription = "Campsite Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Text(
                        text = "Location: ${campsite.location}"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(text = campsite.description)

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Amenities",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // We go through the list and show each amenity
                    campsite.amenities.forEach { amenity ->
                        Text(text = "• $amenity")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Maximum occupancy: " +
                                "${campsite.maxOccupancy} people"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Here we show if the lottery is active or not
            Text(
                text = "Reservation Lottery",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()

            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isAlreadyJoined) {
                    "Already Joined"
                } else if (isLotteryActive) {
                    "Lottery Active"
                } else if (isLotteryClosed) {
                    "Lottery Registration has not started yet"
                } else if (isLotteryFull) {
                    "Lottery is full"
                } else {
                    "There is no active lottery"
                },
                color = if (isLotteryActive) {
                    darkGreen
                } else {
                    Color.Gray
                },
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            lottery?.let { currentLottery ->
                LotteryInformation(
                    lottery = currentLottery,
                    campsite = campsite,
                    schedule = availabilitySchedule
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            // The entrant can only press this button if the lottery is active
            if (!canJoin) {
                Text(
                    text = "Admins cannot join lotteries! Please switch your role view.",
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (canJoin) Button(
                onClick = {
                    lottery?.let { currentLottery ->
                        scope.launch {
                            joinLottery(
                                newEntrant = user,
                                campsite = campsite,
                                lottery = currentLottery,
                                isLotteryActive = isLotteryActive,
                                lotteryRepository = lotteryRepository,
                                scope = scope,
                                context = context
                            )

                            // Refresh waiting list after attempting to join
                            lotteryRepository.getWaitingList(
                                campsiteID = campsite.id,
                                onResult = { waitingList ->
                                    isAlreadyJoined = waitingList.any {
                                        it.id == user.id
                                    }
                                }
                            )
                        }
                    }
                },
                enabled = isLotteryActive &&
                        lottery != null &&
                        !isAlreadyJoined &&
                        !isCheckingWaitingList,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLotteryActive && !isAlreadyJoined) {
                        green
                    } else {
                        green.copy(alpha = 0.5f)
                    },
                    contentColor = Color.Black,
                    disabledContainerColor = green.copy(alpha = 0.5f),
                    disabledContentColor = Color.Black
                )
            ) {
                Text(
                    text = when {
                        isAlreadyJoined -> "Already Joined"
                        isLotteryActive -> "Join Waiting List"
                        else -> "Lottery Inactive"
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider()

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Multi Campsite Lottery",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            when {

                isMultiLotteryLoading -> {

                    Text(
                        text = "Checking for active Multi Lotteries...",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }

                multiLottery != null -> {

                    val otherCampsites = multiLottery!!.campsiteNames
                        .filter { it != campsite.name }

                    Text(
                        text = "This campsite is participating in a Multi Lottery with:",
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    otherCampsites.forEach { name ->

                        Text(
                            text = "• $name",
                            fontSize = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isAlreadyJoinedMulti) {
                            "Already Joined"
                        } else {
                            "Join the shared waiting list to participate in this Multi Lottery."
                        },
                        color = if (isAlreadyJoinedMulti) darkGreen else Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                else -> {

                    Text(
                        text = "There is no active Multi Lottery for this campsite.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(

                onClick = {

                    val currentLottery = multiLottery

                    if (currentLottery != null) {

                        scope.launch {

                            val joined = multiLotteryRepository.joinMultiWaitingList(
                                lotteryId = currentLottery.id,
                                entrant = user
                            )

                            if (joined) {
                                isAlreadyJoinedMulti = true
                            }
                        }
                    }
                },

                enabled = multiLottery != null &&
                        !isAlreadyJoinedMulti &&
                        !isCheckingMultiWaitingList &&
                        !isMultiLotteryLoading,

                modifier = Modifier.fillMaxWidth(),

                colors = ButtonDefaults.buttonColors(
                    containerColor = if (
                        multiLottery != null &&
                        !isAlreadyJoinedMulti
                    ) {
                        green
                    } else {
                        green.copy(alpha = 0.5f)
                    },
                    contentColor = Color.Black,
                    disabledContainerColor = green.copy(alpha = 0.5f),
                    disabledContentColor = Color.Black
                )

            ) {

                Text(
                    text = when {

                        isMultiLotteryLoading ->
                            "Checking Multi Lottery..."

                        multiLottery == null ->
                            "No Active Multi Lottery"

                        isAlreadyJoinedMulti ->
                            "Already Joined"

                        else ->
                            "Join Multi Lottery Waiting List"
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            HorizontalDivider()

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Map View",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))


            if (campsite.longitude != null && campsite.latitude != null){
                hasGeolocation = true
            }
            Button(
                onClick = onViewMap,
                enabled = hasGeolocation,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (hasGeolocation) {
                        green
                    } else {
                        green.copy(alpha = 0.5f)
                    },
                    contentColor = Color.Black,
                    disabledContainerColor = green.copy(alpha = 0.5f),
                    disabledContentColor = Color.Black
                )
            ){
                Text(
                    text = when {
                        hasGeolocation -> "View Map"
                        else -> "Map Unavalible"
                    }
                )
            }


            Spacer(modifier = Modifier.height(24.dp))

            HorizontalDivider()

            Spacer(modifier = Modifier.height(16.dp))


            // Here we show the reviews of the campsite
            Text(
                text = "Campsite Reviews",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // We display different messages depending on
            // whether the reviews have been loaded or not
            when {

                isLoading -> {
                    Text("Loading reviews...")
                }

                errorMessage != null -> {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                reviews.isEmpty() -> {
                    Text("Not rated yet")
                }

                else -> {

                    // We show the average as a number and as stars
                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "${"%.1f".format(averageRating)}/5",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {

                            Text(
                                text = "★".repeat(roundedRating) +
                                        "☆".repeat(5 - roundedRating),
                                fontSize = 22.sp,
                                color = darkGreen
                            )

                            Text(
                                text = "${reviews.size} reviews",
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Here we create a card for each review we want to show
                    recentReviews.forEach { review ->

                        // We make sure the rating stays between 0 and 5
                        val rating = review.rating.coerceIn(0, 5)

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = cardGray,
                                contentColor = Color.Black
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = "★".repeat(rating) +
                                            "☆".repeat(5 - rating),
                                    fontSize = 24.sp,
                                    color = darkGreen
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                Text(
                                    text = review.comment,
                                    fontSize = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // If there are more than two reviews,
                    // we give the user the option to see all of them
                    if (reviews.size > 2) {

                        TextButton(
                            onClick = {
                                showAllReviews = !showAllReviews
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = darkGreen
                            )
                        ) {
                            Text(
                                text = if (showAllReviews) {
                                    "Show Less"
                                } else {
                                    "View All ${reviews.size} Reviews"
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // This button takes the entrant to the screen
            // where they can write a review (hidden for admins)
            if (canReview) {
                Button(
                    onClick = onWriteReview,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = green,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Write a Review")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // We keep the Back button at the bottom
        // so the user does not have to scroll to go back
        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = green,
                contentColor = Color.Black
            )
        ) {
            Text("Back")
        }
    }
}



suspend fun joinLottery(
    newEntrant: User,
    campsite: Campsite,
    lottery: Lottery,
    isLotteryActive: Boolean,
    lotteryRepository: LotteryRepository,
    scope: CoroutineScope,
    context: Context
) {
    if (!isLotteryActive) return

    if (!Permissions().isAllowed(newEntrant.roles, Action.JOIN_WAITLIST)) return

    val db = Firebase.firestore

    try {
        // Retrieve the campsite owner from Firebase
        val ownerSnapshot = db.collection("users")
            .document(campsite.ownerId)
            .get()
            .await()

        if (!ownerSnapshot.exists()) {
            println("Could not find campsite owner")
            return
        }

        // Convert the Firestore document into a User
        val owner = User(
            id = ownerSnapshot.id,
            name = ownerSnapshot.getString("name") ?: "",
            email = ownerSnapshot.getString("email") ?: "",
            phone = ownerSnapshot.getString("phone") ?: "",
            roles = emptyList(),
            notificationsEnabled =
                ownerSnapshot.getBoolean("notificationsEnabled") ?: true,
            deviceId = ownerSnapshot.getString("deviceId") ?: ""
        )

        // Create notification controller as the campsite owner
        val notificationController =
            NotificationController(owner, context)

        // Retrieve the current waiting list
        lotteryRepository.getWaitingList(
            campsiteID = campsite.id,

            onResult = { waitingList ->

                // Check whether the entrant has already joined
                if (waitingList.any { it.id == newEntrant.id }) {
                    println("User is already on the waiting list")
                    notificationController.stopNotifications()
                    return@getWaitingList
                }

                // Add entrant to waiting list
                val updatedWaitingList = waitingList + newEntrant

                scope.launch {
                    try {
                        // Update Firebase waiting list
                        lotteryRepository.updateList(
                            lottery,
                            updatedWaitingList,
                            "waitingList"
                        )

                        println("Waiting list successfully updated")

                        // Notify entrant that they have joined
                        notificationController.sendNotification(
                            receiverID = newEntrant.id,
                            message = "Thank you for joining the waiting list for " +
                                    "${campsite.name}."
                        )

                        println("Notification successfully sent")

                        // Check lottery capacity
                        if (
                            lottery.status == "OPEN" &&
                            lottery.capacity > 0 &&
                            updatedWaitingList.size >= lottery.capacity
                        ) {
                            lotteryRepository.updateStatus(
                                lottery,
                                "FULL"
                            )

                            println("Lottery status changed to FULL")
                        }

                        notificationController.stopNotifications()

                    } catch (e: Exception) {
                        println("Error joining lottery: ${e.message}")
                        notificationController.stopNotifications()
                    }
                }
            },

            onError = {
                println("Could not retrieve waiting list")
                notificationController.stopNotifications()
            }
        )

    } catch (e: Exception) {
        println("Error retrieving campsite owner: ${e.message}")
    }
}

@Composable
fun ViewMap(){
    MapboxMap(
        Modifier.fillMaxSize(),
        mapViewportState = rememberMapViewportState {
            setCameraOptions {
                zoom(2.0)
                center(Point.fromLngLat(-98.0, 39.5))
                pitch(0.0)
                bearing(0.0)
            }
        },
        scaleBar = {
            ScaleBar(Modifier.padding(top = 60.dp))
        },
        logo = {
            Logo(Modifier.padding(bottom = 40.dp))
        },
        attribution = {
            Attribution(Modifier.padding(bottom = 40.dp))
        }
    )
}

@Composable
private fun LotteryInformation(
    lottery: Lottery,
    campsite: Campsite,
    schedule: AvailabilitySchedule?
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Registration period",
            fontWeight = FontWeight.Bold
        )

        Text("When you can join the waiting list.")
        Text("Start: ${formatLotteryTimestamp(lottery.registrationStartTimestamp)}")
        Text("End: ${formatLotteryTimestamp(lottery.registrationEndTimestamp)}")

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Booking period",
            fontWeight = FontWeight.Bold
        )

        Text("When winners can make a reservation.")
        Text("Start: ${formatLotteryTimestamp(lottery.bookingStartTimestamp)}")
        Text("End: ${formatLotteryTimestamp(lottery.bookingEndTimestamp)}")

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Stay dates (nights)",
            fontWeight = FontWeight.Bold
        )


        if (schedule == null) {
            Text("Stay dates are unavailable.")
        } else {
            val dates = (
                    schedule.availableDates + schedule.bookedDates
                    ).sorted()

            Text(
                text = if (dates.isEmpty()) {
                    "No stay dates have been set."
                } else {
                    dates.joinToString("\n") { date ->
                        val booked = if (date in schedule.bookedDates) {
                            " (already booked)"
                        } else {
                            ""
                        }

                        "${CalendarDates.shortText(date)}$booked"
                    }
                }
            )
        }

        //Put the price per night here
        //need to add it as a field in the register campsite stuff

        Text(
            text = "Price per night: $" + campsite.price,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun formatLotteryTimestamp(timestamp: Timestamp?): String {
    if (timestamp == null) return "Not set"

    val formatter = DateTimeFormatter.ofPattern(
        "MMM d, uuuu, h:mm a z",
        Locale.getDefault()
    )

    return timestamp.toDate().toInstant()
        .atZone(ZoneId.systemDefault())
        .format(formatter)
}
