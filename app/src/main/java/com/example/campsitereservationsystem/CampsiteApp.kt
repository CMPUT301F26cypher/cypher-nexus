package com.example.campsitereservationsystem

import androidx.compose.animation.core.animateValueAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.campsitereservationsystem.AdminPages.AdminHomeScreen
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteRepository
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteController
import kotlin.collections.emptyList
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite as OwnerCampsite
import com.example.campsitereservationsystem.review.ReviewRepository

import com.example.campsitereservationsystem.AdminPages.AdminImageGallery
import com.example.campsitereservationsystem.AdminPages.AdminNotificationReview
import com.example.campsitereservationsystem.AdminPages.AdminProfileReview

import com.example.campsitereservationsystem.EntrantPath.CampsiteListScreen
import android.app.Activity
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import java.util.UUID


private const val WELCOME = "welcome"
private const val POLICY = "policy"
private const val TEST_MENU = "test_menu"
private const val LOTTERY = "lottery"
private const val IMAGE_TEST = "image_test"
private const val ACCOUNT = "account"
private const val OWNER_WAITLIST = "owner_waitlist"
private const val BROWSE_CAMPSITES = "welcome_browse_campsites"

//********HOME SCREENS WHERE USER GOES AFTER LOGIN*********
private const val ENTRANT_SCREEN = "entrant_screen"

private const val OWNER_SCREEN = "owner_screen"

private const val ADMIN_SCREEN = "admin_screen"

//******************ENTRANT HOME SCREEN********************
private const val ENTRANT_CAMPSITES = "entrant_campsites"

private const val ENTRANT_VIEW_MAP = "entrant_view_map"
private const val ENTRANT_LOTTERIES = "entrant_lotteries"

private const val ENTRANT_BOOKING = "entrant_booking"

private const val ENTRANT_RESERVATIONS = "entrant_reservations"

private const val ENTRANT_QRSCAN= "entrant_qrscan"

private const val ENTRANT_PROFILE= "entrant_profile"

//********************OWNER HOME SCREEN********************

private const val OWNER_CAMPSITES = "owner_campsites"
//**********My Campsites buttons **********
private const val OWNER_REGISTER_CAMPSITE = "owner_register_campsite"

private const val OWNER_VIEW_BOOKING = "owner_view_booking"

private const val OWNER_LOTTERIES = "owner_lotteries"
//**********My Lotteries buttons **********
private const val OWNER_PICK_LOTTERY = "owner_pick_lottery"
private const val OWNER_AVAILABILITY = "owner_availability"

private const val OWNER_UPDATE_LOTTERY = "owner_update_lottery"
private const val OWNER_REGISTER_LOTTERY = "owner_register_lottery"

private const val OWNER_PICK_MULTI = "owner_pick_multi"
private const val OWNER_MULTI_OPTIONS = "owner_multi_options"

private const val OWNER_MY_OFFERS = "owner_my_offers"

private const val OWNER_OTHERS_OFFERS = "owner_others_offers"

//**********Multi Owner Lotteries buttons **********
private const val OWNER_MULTI_LOTTERIES = "owner_multi_lotteries"

private const val OWNER_MULTI_AVAILABILITY = "owner_multi_availability"

private const val OWNER_MULTI_DETAILS = "owner_multi_details"

private const val OWNER_PARTICIPANTS_LOTTERY = "owner_participants_lottery"

private const val OWNER_RESERVATIONS = "owner_reservations"

private const val OWNER_NOTIFICATIONS = "owner_notifications"

//********************ADMIN HOME SCREEN********************

private const val ADMIN_IMAGES = "admin_images"

private const val ADMIN_NOTIFICATIONS = "admin_notifications"

private const val ADMIN_PROFILES = "admin_profiles"

private const val ADMIN_PROFILE_DETAILS = "admin_profile"

private const val ADMIN_CAMPSITES = "admin_campsites"

private const val ADMIN_MESSAGES = "admin_messages"


// GENERAL ROUTES
private const val INBOX = "inbox"

private const val MESSAGING_SCREEN = "message_screen"


/** Connecting the team's existing screens with NavHost pattern.(In lab-7 format) */
@Composable
fun CampsiteApp() {
    // Keeping one controller for the app’s back stack.
    val navController = rememberNavController()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    // Using the existing device ID for the owner list and the demo guest.
    val deviceId = remember(context) { DeviceId.get(context) }
    // Passing this repository to the campsite routes.

    var signedInCamper by remember { mutableStateOf<User?>(null) }


    // REPOSITORIES
    val campsiteRepository = remember { CampsiteRepository() }
    val recentlyViewedIds = remember {
        mutableStateListOf<String>()
    }
    val reservationRepository = remember { ReservationRepository() }
    var userRepository = remember {
        UserRepository(onUserChanged = { updated: User? -> signedInCamper = updated })
    }
    val reviewRepository = remember { ReviewRepository() }
    val imageRepository = remember { ImageRepository() }    // NEW: used for adding profile image US 01.08.02


    var ownerCampsitesWithoutLottery = remember {
        mutableStateListOf<Campsite?>(null)
    }

    var selectedCampsite by remember {
        mutableStateOf<Campsite?>(null)
    }

    var selectedMultiCampsites by remember {
        mutableStateOf<List<Campsite>>(emptyList())
    }

    var selectedLottery by remember {
        mutableStateOf<Lottery?>(null)
    }

    var bookingCampsite by remember {
        mutableStateOf<Campsite?>(null)
    }

    var editingAvailability by remember {
        mutableStateOf(false)
    }

    var selectedMultiLotteryInvites by remember {
        mutableStateOf<List<MultiLotteryInvite>>(emptyList())
    }

    var selectedUser by remember{mutableStateOf<User?>(null)}

    var creatingMultiLottery by remember {
        mutableStateOf(false)
    }

    val multiCampsiteLotteryRepository = remember {
        MultiCampsiteLotteryRepository()
    }

    val lotteryDetailsRepository = remember {
        LotteryDetailsRepository()
    }

    val bannedUsers = remember { BannedUsersRepository() }


    // Cleaning up the user listener when CampsiteApp leaves composition.
    DisposableEffect(userRepository) {
        onDispose {
            userRepository.stopListening()
        }
    }


    val ownerSites = remember { mutableStateListOf<OwnerCampsite>() }
    // Keeping the account state above the routes so a change from the account screen can be read by the booking demo.
    val campsiteController = remember(
        campsiteRepository,
        reservationRepository
    ) {
        CampsiteController(
            repository = campsiteRepository,
            reservationRepository = reservationRepository
        )
    }
    //val ownerSites = remember { mutableStateListOf<Campsite>() }

    val deviceCamper = remember(deviceId) { User(id = deviceId) }
    // Using the account profile when one exists and the device profile otherwise.
    val currentUser = signedInCamper ?: deviceCamper //used for lotteryScreen testing
    val lotteryRepository = remember { LotteryRepository() }
    // Real-date availability for the owner Availability screen (Frames 22-23, 26, 28).
    val availabilityRepository = remember { AvailabilityRepository() }

    val multiLotteryInviteRepository = remember { MultiLotteryInviteRepository() }


    // Variables for Entrant and Owner Messaging
    var messageReceiverID by remember {mutableStateOf("")}
    var messageReceiverName by remember {mutableStateOf("")}
    var isOwnerMessage by remember {mutableStateOf(false)}

    fun signOut() {
        userRepository.logout(currentUser)
        signedInCamper = null

        // Clear information remembered for the previous session.
        recentlyViewedIds.clear()
        ownerSites.clear()
        ownerCampsitesWithoutLottery.clear()
        selectedCampsite = null
        selectedUser = null

        navController.navigate(ACCOUNT) {
            // Remove previous screens so Back cannot reopen them.
            popUpTo(navController.graph.id) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    fun returnToAdmin() {
        if (signedInCamper?.roles?.contains(Role.ADMIN) != true) return

        if (!navController.popBackStack(ADMIN_SCREEN, inclusive = false)) {
            navController.navigate(ADMIN_SCREEN) {
                popUpTo(navController.graph.id) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    }

    // Keeping the same button destinations that the team wired up in MainActivity.
    // Starting at Welcome and registering the other screens on the same stack.
    NavHost(navController = navController, startDestination = ACCOUNT) {
        composable(WELCOME) { page ->
            // Opening Welcome screen and its original four actions.
            // Keeping the original Welcome actions.
            WelcomeScreen(
                onFindCampsite = { navController.openPage(page, SCAN_CAMPSITE_ROUTE) },
                // Opens the real My Campsites (the old May 2027 demo calendar was removed).
                onManageCampsites = { navController.openPage(page, OWNER_CAMPSITES_ROUTE) },
                onPolicyClick = { navController.openPage(page, POLICY) },
                onOpenTestMenu = { navController.openPage(page, TEST_MENU) },
                onBrowseCampsites = { navController.openPage(page, BROWSE_CAMPSITES) }
            )
        }
        //Entrants can browse and filter camps
        composable(BROWSE_CAMPSITES) { page ->
            DisposableEffect(campsiteRepository) {
                val listener = campsiteRepository.watchCampsites()

                onDispose {
                    listener.remove()
                }
            }

            CampsiteListScreen(
                controller = campsiteController,
                onBack = {
                    navController.closePage(page)
                }
            )
        }

        composable(POLICY) { page ->
            // Showing efarr's existing policy screen (0af9fa9).
            PolicyScreen(onBack = { navController.closePage(page) })
        }
        composable(TEST_MENU) { page ->
            // Connecting the old test menu buttons to routes.
            TestMenu(
                onAccount = { navController.openPage(page, ACCOUNT) },
                onLottery = { navController.openPage(page, LOTTERY) },
                onImages = { navController.openPage(page, IMAGE_TEST) },
                onOwnerCampsites = { navController.openPage(page, OWNER_CAMPSITES_ROUTE) },
                onScan = { navController.openPage(page, SCAN_CAMPSITE_ROUTE) },
                //onBooking = { navController.openPage(page, BOOKING) },
                // TEMPORARY (US 02.04.03, 02.04.04): opens Lottery Details until My Lotteries exists.
                onLotteryDetails = { navController.openPage(page, TEMP_PICK_FOR_LOTTERY_ROUTE) },
                onBack = { navController.closePage(page) }
            )
        }

        // Registering jmrojas17's owner campsite and QR screens (e8087bc).

        campsiteRoutes(
            navController = navController,
            campsiteRepository = campsiteRepository,
            campsiteController = campsiteController,
            reservationRepository = reservationRepository,
            multiCampsiteLotteryRepository = multiCampsiteLotteryRepository,
            availabilityRepository = availabilityRepository,
            ownerId = signedInCamper?.id ?: deviceId,
            ownerSites = ownerSites,
            recentlyViewedIds = recentlyViewedIds,
            reviewRepository = reviewRepository,
            currentUser = currentUser
        )

        //*****************************ENTRANT_SCREEN AND SUBSEQUENT PAGES************************
        composable(ENTRANT_SCREEN) { page ->
            EntrantHomeScreen(
                onBrowseCampsites = { navController.openPage(page, BROWSE_CAMPSITES_ROUTE) },
                onJoinedLotteries = { navController.openPage(page, ENTRANT_LOTTERIES) },
                onBooking = { navController.openPage(page, ENTRANT_BOOKING) },
                onEntrantReservations = { navController.openPage(page, ENTRANT_RESERVATIONS) },
                onQRScan = { navController.openPage(page, SCAN_CAMPSITE_ROUTE) },
                onEntrantProfile = { navController.openPage(page, ENTRANT_PROFILE) },
                onInbox = {navController.openPage(page, INBOX)},
                onSignOut = { signOut() },
                onReturnToAdmin = if (Role.ADMIN in currentUser.roles) {
                    { returnToAdmin() }
                } else {
                    null
                }
            )
        }



        // Joined Lotteries page
        composable(ENTRANT_LOTTERIES) { page ->

            JoinedLotteriesListScreen(
                user = signedInCamper,
                lotteryRepository = lotteryRepository,

                onViewCampsite = { campsiteId ->

                    navController.openPage(
                        page,
                        siteRoute(ENTRANT_DETAILS_ROUTE, campsiteId)
                    )
                },

                onBack = {
                    navController.closePage(page)
                }
            )
        }


        //Booking page
        composable(ENTRANT_BOOKING) { page ->
            EntrantBookingListScreen(
                user = signedInCamper,
                onBack = {
                    navController.closePage(page)
                }
            )
        }

        //Entrant Reservations list page
        composable(ENTRANT_RESERVATIONS) { page ->
            EntrantReservationsListScreen(
                user = signedInCamper,
                // Frame 63: reusing Juan's campsite details screen for "View Campsite".
                onViewCampsite = { campsiteId ->
                    navController.openPage(page, siteRoute(ENTRANT_DETAILS_ROUTE, campsiteId))
                },
                onMessageOwner = { info ->
                    messageReceiverID = info.ownerID
                    messageReceiverName = "Campsite Owner"
                    isOwnerMessage = false
                    navController.openPage(page, MESSAGING_SCREEN)
                },
                onBack = {
                    navController.closePage(page)
                }
            )
        }


        //Entrant Profile page
        composable(ENTRANT_PROFILE) { page ->
            val user = signedInCamper

            if (user != null) {
                ProfileScreen(
                    user = user,
                    imageRepo = imageRepository,
                    onSave = { updated ->
                        userRepository.updateUser(updated)
                        signedInCamper = updated
                    },
                    onDelete = {
                        userRepository.delete(user) {
                            signOut()
                        }
                    },
                    onBack = {
                        navController.closePage(page)
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    signOut()
                }
            }
        }

        //*****************************OWNER_SCREEN AND SUBSEQUENT PAGES************************
        composable(OWNER_SCREEN) { page ->
            OwnerHomeScreen(
                onMyCampsites = { navController.openPage(page, OWNER_CAMPSITES_ROUTE) },
                onMyLotteries = { navController.openPage(page, OWNER_LOTTERIES) },
                onMultiLotteries = {navController.openPage(page, OWNER_MULTI_OPTIONS)},
                onOwnerReservations = { navController.openPage(page, OWNER_RESERVATIONS) },
                onOwnerNotifications = { navController.openPage(page, OWNER_NOTIFICATIONS) },
                onInbox = {navController.openPage(page, INBOX)},
                onSignOut = { signOut() },
                onReturnToAdmin = if (Role.ADMIN in currentUser.roles) {
                    { returnToAdmin() }
                } else {
                    null
                }
            )
        }

        /*
        //My Campsites Screens****************************

        //Campsite list screen
        composable(OWNER_CAMPSITES) { page ->
            OwnerCampsiteListScreen(
                user = signedInCamper,
                campsiteRepository = campsiteRepository,
                onRegisterCampsite = { navController.openPage(page, OWNER_REGISTER_CAMPSITE) },
                onBack = {
                    navController.closePage(page)
                }
            )
        }

        //Add Campsite screen
        composable(OWNER_REGISTER_CAMPSITE) { page ->
            OwnerAddCampsiteScreen(
                campsiteController = campsiteController,
                ownerId = signedInCamper?.id ?: deviceId,
                ownerSites = ownerSites,
                onBack = {
                    navController.closePage(page)
                }
            )
        }
         */

        //My Lotteries Screens****************************
        composable(OWNER_LOTTERIES) { page ->
            OwnerLotteriesListScreen(
                user = signedInCamper,
                campsiteRepository = campsiteRepository,
                lotteryRepository = lotteryRepository,

                onRegisterLottery = { campsites ->
                    ownerCampsitesWithoutLottery.clear()
                    ownerCampsitesWithoutLottery.addAll(campsites)

                    navController.openPage(page, OWNER_PICK_LOTTERY)
                },

                onUpdateClick = { lottery, campsite ->

                    selectedLottery = lottery
                    selectedCampsite = campsite
                    editingAvailability = true

                    navController.openPage(
                        page,
                        OWNER_UPDATE_LOTTERY
                    )
                },

                onParticipantsClick = { lottery, campsite ->
                    selectedLottery = lottery
                    selectedCampsite = campsite

                    navController.openPage(
                        page,
                        OWNER_PARTICIPANTS_LOTTERY
                    )
                },

                onBack = {
                    navController.openPage(page, OWNER_SCREEN)
                }
            )
        }

        //SCREEN THAT LISTS CAMPSITES FOR OWNER TO SELECT A LOTTERY
        composable(OWNER_PICK_LOTTERY) { page ->
            OwnerLotteryPickACampsiteScreen(
                user = signedInCamper,
                campsiteRepository = campsiteRepository,
                campsitesWithoutLotteries = ownerCampsitesWithoutLottery.filterNotNull() as MutableList<OwnerCampsite>,
                lotteryRepository = lotteryRepository,
                inviteRepository = multiLotteryInviteRepository,
                //onRegisterLottery = { navController.openPage(page, OWNER_REGISTER_LOTTERY) },
                onSelect = { campsite ->
                    // Remember which campsite the owner selected.
                    selectedCampsite = campsite
                    creatingMultiLottery = false

                    // Open the Lottery Details screen.
                    navController.openPage(page, OWNER_AVAILABILITY)
                },
                onSelectMulti = {campsite ->
                    // Remember which campsite the owner selected.
                    selectedCampsite = campsite

                    // Open the Lottery Details screen.
                    navController.openPage(page, OWNER_PICK_MULTI)
                },
                onBack = {
                    navController.openPage(page, OWNER_LOTTERIES)
                }
            )
        }

        //Multi Owner Lotteries
        composable(OWNER_MULTI_OPTIONS) { page ->
            OwnerMultiOptions(
                onMultiLotteries = { navController.openPage(page, OWNER_MULTI_LOTTERIES) },
                onMyOffers = { navController.openPage(page, OWNER_MY_OFFERS) } ,
                onOthersOffers = { navController.openPage(page, OWNER_OTHERS_OFFERS) } ,
                onBack = { navController.openPage(page, OWNER_SCREEN) }
            )
        }

        composable(OWNER_MULTI_LOTTERIES) { page ->

            OwnerMultiLotteries(
                user = currentUser,
                inviteRepository = multiLotteryInviteRepository,

                onCreateLottery = { group ->

                    selectedMultiLotteryInvites = group

                    coroutineScope.launch {

                        val allCampsites = campsiteRepository.getAll()

                        selectedMultiCampsites = allCampsites.filter { campsite ->
                            group.any { invite ->
                                invite.campsiteId == campsite.id
                            }
                        }

                        if (selectedMultiCampsites.isNotEmpty()) {
                            navController.openPage(
                                page,
                                OWNER_MULTI_AVAILABILITY
                            )
                        }
                    }
                },

                onBack = {
                    navController.openPage(page, OWNER_MULTI_OPTIONS)
                }
            )
        }

        composable(OWNER_MULTI_AVAILABILITY) { page ->

            val campsite = selectedMultiCampsites.firstOrNull()
            val groupId = selectedMultiLotteryInvites.firstOrNull()?.groupId

            if (campsite != null && groupId != null) {
                OwnerAvailabilityScreen(
                    campsite = campsite,
                    repository = availabilityRepository,
                    groupId = groupId,
                    multiCampsiteIds = selectedMultiCampsites.map { it.id },
                    onConfirmed = {
                        creatingMultiLottery = true

                        navController.openPage(
                            page,
                            OWNER_REGISTER_LOTTERY
                        )
                    },
                    onCancel = {
                        navController.openPage(page,OWNER_MULTI_LOTTERIES )
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.closePage(page)
                }
            }
        }

        composable(OWNER_MY_OFFERS) { page ->

            OwnerMyOffers(
                user = currentUser,
                inviteRepository = multiLotteryInviteRepository,
                userRepository = userRepository,
                onBack = {
                    navController.closePage(page)
                }
            )
        }

        composable(OWNER_OTHERS_OFFERS) { page ->

            OwnerOthersOffers(
                user = currentUser,
                inviteRepository = multiLotteryInviteRepository,
                userRepository = userRepository,
                onBack = {
                    navController.closePage(page)
                }
            )
        }



        composable(OWNER_PICK_MULTI) { page ->

            OwnerPickMultiLottery(
                user = currentUser,
                campsiteRepository = campsiteRepository,
                lotteryRepository = lotteryRepository,
                userRepository = userRepository,

                onConfirm = { selectedIds ->

                    coroutineScope.launch {

                        val groupId = UUID.randomUUID().toString()

                        // Get the campsite that initiated the multi-owner lottery.
                        val groupName = selectedCampsite?.name ?: "Multi Owner Lottery"

                        val allCampsites = campsiteRepository.getAll()

                        val selectedCampsites = allCampsites.filter {
                            it.id in selectedIds
                        }

                        for (campsite in selectedCampsites) {

                            val invite = MultiLotteryInvite(
                                groupId = groupId,
                                groupName = groupName,
                                senderId = currentUser.id,
                                campsiteId = campsite.id,
                                campsiteName = campsite.name,
                                campsiteLocation = campsite.location,
                                recipientOwnerId = campsite.ownerId
                            )

                            multiLotteryInviteRepository.createInvite(invite)
                        }

                        navController.openPage(page, OWNER_SCREEN)
                    }
                },

                onBack = {
                    navController.closePage(page)
                }
            )
        }

        // Frames 22-23: the owner picks which real dates winners can book.
        composable(OWNER_AVAILABILITY) { page ->
            val campsite = selectedCampsite

            if (campsite != null) {
                OwnerAvailabilityScreen(
                    campsite = campsite,
                    repository = availabilityRepository,
                    onConfirmed = {
                        creatingMultiLottery = false
                        // Frame 24: continue to Lottery Details.
                        navController.openPage(page, OWNER_REGISTER_LOTTERY)
                    },
                    onCancel = {
                        navController.closePage(page)
                    }
                )
            } else {
                // No campsite selected; return to the previous screen.
                LaunchedEffect(Unit) { navController.closePage(page) }
            }
        }

        composable(OWNER_REGISTER_LOTTERY) { page ->

            val campsite = selectedCampsite
            val multiCampsite = selectedMultiCampsites.firstOrNull()

            if (creatingMultiLottery && multiCampsite != null) {

                OwnerAddLotteryScreen(

                    campsite = multiCampsite,

                    lotteryRepository = lotteryRepository,

                    repository = lotteryDetailsRepository,

                    multiLotteryRepository = multiCampsiteLotteryRepository,

                    multiGroupId = selectedMultiLotteryInvites
                        .firstOrNull()?.groupId,

                    multiGroupName = selectedMultiLotteryInvites
                        .firstOrNull()?.groupName ?: "Multi Owner Lottery",

                    multiCampsites = selectedMultiCampsites,

                    onSaved = {
                        creatingMultiLottery = false

                        navController.openPage(
                            page,
                            OWNER_MULTI_LOTTERIES
                        )
                    },

                    onCancel = {
                        navController.openPage(
                            page,
                            OWNER_MULTI_AVAILABILITY
                        )
                    }
                )

            } else if (campsite != null) {

                // Original ordinary lottery creation.
                OwnerAddLotteryScreen(

                    campsite = campsite,

                    lotteryRepository = lotteryRepository,

                    repository = lotteryDetailsRepository,

                    onSaved = {
                        navController.openPage(page, OWNER_LOTTERIES)
                    },

                    onCancel = {
                        navController.openPage(page, OWNER_PICK_LOTTERY)
                    }
                )

            } else {

                LaunchedEffect(Unit) {
                    navController.closePage(page)
                }
            }
        }

        composable(OWNER_UPDATE_LOTTERY) { page ->

            val campsite = selectedCampsite
            val lottery = selectedLottery

            if (campsite != null && lottery != null) {

                if (!editingAvailability) {

                    OwnerAddLotteryScreen(
                        campsite = campsite,
                        lotteryRepository = lotteryRepository,
                        repository = lotteryDetailsRepository,
                        existingLottery = lottery,

                        /*
                        onContinueToAvailability = {
                            editingAvailability = true
                        },
                        */
                        onSaved = {
                            editingAvailability = false
                            navController.openPage(page, OWNER_LOTTERIES)
                        },

                        onCancel = {
                            editingAvailability = false
                            navController.openPage(page, OWNER_LOTTERIES)
                        }
                    )

                } else {

                    OwnerAvailabilityScreen(
                        campsite = campsite,
                        repository = availabilityRepository,
                        isUpdate = true,

                        onConfirmed = {
                            creatingMultiLottery = false
                            editingAvailability = false
                            // Show the final Lottery Details screen.
                            // See note below about preserving the edited values.
                        },

                        onCancel = {
                            // Only leave the page. We do NOT set editingAvailability = false here:
                            // changing it while this page is still on screen made the page redraw
                            // as OwnerAddLotteryScreen for a moment before leaving.
                            // It is safe to skip, because onUpdateClick (My Lotteries) sets it
                            // back to true every time Update is pressed.
                            navController.openPage(page, OWNER_LOTTERIES)
                        }
                    )
                }

            } else {
                LaunchedEffect(Unit) {
                    navController.closePage(page)
                }
            }
        }

        composable(OWNER_PARTICIPANTS_LOTTERY) { page ->
            val lottery = selectedLottery
            val campsite = selectedCampsite

            if (lottery != null && campsite != null) {
                OwnerLotteriesParticipants(
                    lottery = lottery,
                    campsite = campsite,
                    onBack = {
                        navController.openPage(page, OWNER_LOTTERIES)
                    }
                )
            }
        }

        //Reservations Screens****************************
        composable(OWNER_RESERVATIONS) { page ->
            OwnerReservationsListScreen(
                user = signedInCamper,
                onMessageEntrant = { info ->
                    messageReceiverID = info.reservation.entrantID
                    messageReceiverName = info.entrantName
                    isOwnerMessage = true
                    navController.openPage(page, MESSAGING_SCREEN)
                },
                onBack = {
                    navController.closePage(page)
                }
            )
        }
        //Notifications Screen
        composable(OWNER_NOTIFICATIONS) { page ->
            OwnerNotificationsListScreen(
                user = signedInCamper,
                onBack = {
                    navController.closePage(page)
                }
            )
        }
        //Messaging Screen
        composable(MESSAGING_SCREEN){ page ->
            val user = signedInCamper

            if (user != null && messageReceiverID.isNotBlank()){
                MessageScreen(
                    senderID = user.id,
                    receiverID = messageReceiverID,
                    receiverName = messageReceiverName,
                    isOwnerMessage = isOwnerMessage,
                    onBack = {
                        navController.closePage(page)
                    }
                )
            } else {
                LaunchedEffect(Unit){
                    navController.closePage(page)
                }
            }
        }

        composable(INBOX){page ->
            InboxScreen(
                userID = currentUser.id,
                onBack = {
                    navController.closePage(page)
                }
            )
        }

        //*****************************ADMIN_SCREEN AND SUBSEQUENT PAGES************************
        composable(ADMIN_SCREEN) { page ->
            AdminHomeScreen(
                onImages = { navController.openPage(page, ADMIN_IMAGES) },
                onNotifications = { navController.openPage(page, ADMIN_NOTIFICATIONS) },
                onProfiles = { navController.openPage(page, ADMIN_PROFILES) },
                onCampsites = { navController.openPage(page, ADMIN_CAMPSITES) },
                onMessages = { navController.openPage(page, ADMIN_MESSAGES) },
                onInbox = { navController.openPage(page, INBOX) },
                onEntrantView = { navController.openPage(page, ENTRANT_SCREEN) },
                onOwnerView = { navController.openPage(page, OWNER_SCREEN) },
                onSignOut = { signOut() }
            )
        }

        composable(ADMIN_IMAGES){ page ->
            AdminImageGallery(
                onBack = {
                    navController.closePage(page)
                }
            )
        }

        composable(ADMIN_NOTIFICATIONS){ page ->
            AdminNotificationReview(
                userID = currentUser.id,
                onBack = {
                    navController.closePage(page)
                }
            )
        }

        composable(ADMIN_PROFILES){ page ->
            AdminProfileReview(
                currentUserId = currentUser.id,
                onViewProfile = { user ->
                    selectedUser = user
                    navController.openPage(page, ADMIN_PROFILE_DETAILS)
                },
                onBack = {
                    navController.closePage(page)
                }
            )
        }

        composable(ADMIN_PROFILE_DETAILS){ page ->
            val user = selectedUser
            var banRequest by remember { mutableStateOf<User?>(null) }

            // Runs when the admin confirms a delete, which bans and deletes the user profile
            LaunchedEffect(banRequest) {
                val target = banRequest ?: return@LaunchedEffect
                bannedUsers.banAndDelete(target)
                banRequest = null
                navController.closePage(page)
            }

            if (user != null){
                val adminUserRepo = remember{ UserRepository() }

                ProfileScreen(
                    user = user,
                    imageRepo = imageRepository,
                    onSave = {},
                    onDelete = {
                        adminUserRepo.delete(user) {
                            selectedUser = null
                            navController.closePage(page)
                        }
                    },
                    onBack = {navController.closePage(page)},
                    adminView = true

                )
            } else{
                LaunchedEffect(Unit){navController.closePage(page)}
            }
        }

        composable(ADMIN_CAMPSITES) { page ->
            AdminCampsiteBrowseScreen(
                load = { campsiteRepository.getAll() },
                onViewDetails = { c -> navController.openPage(page, siteRoute(ADMIN_DETAILS_ROUTE,c.id)) },
                onRemoveCampsite = { c -> campsiteRepository.delete(c.id) },
                onRemoveOwner = { ownerId -> bannedUsers.removeOwner(ownerId) },
                loadReviews = { id -> reviewRepository.getReviewsByCampsite(id) },
                onRemoveReview = { r -> reviewRepository.deleteReview(r.id) },
                onRemoveRating = { r -> reviewRepository.removeRating(r.id) },
                onBack = { navController.closePage(page) }
            )
        }

        composable(ADMIN_MESSAGES){page ->
            AdminNotificationReview(
                userID = currentUser.id,
                showOnlyMessages = true,
                onBack = {navController.closePage(page)}
            )
        }


        //Once LotteryScreen is removed we can remove this chunk as well
        /*
        composable(LOTTERY) { page ->
            // Passing the original test entrants to aboogabingbong's lottery screen (83f3b25).
            LotteryScreen(
                onBack = { navController.closePage(page) },
                campsite = sampleCamp,
                lotteryRepository = lotteryRepository,
                currentUser
            )
        }
         */
        composable(IMAGE_TEST) { page ->
            ImageTestRoute(onBack = { navController.closePage(page) })
        }
        composable(ACCOUNT) { page ->
            // Keeping efarr's existing account and profile flow inside AccountTest (0af9fa9).
            AccountTest(
                user = signedInCamper,
                campsites = ownerSites,
                repo = userRepository,
                onUserChange = { signedInCamper = it },
                onExit = {
                    if (navController.previousBackStackEntry != null) {
                        navController.closePage(page)
                    } else {
                        (context as? Activity)?.finish()
                    }
                },

                onEntrantHome = {
                    navController.navigate(ENTRANT_SCREEN) {
                        popUpTo(ACCOUNT) { inclusive = true }
                    }
                },

                onOwnerHome = {
                    navController.navigate(OWNER_SCREEN) {
                        popUpTo(ACCOUNT) { inclusive = true }
                    }
                },

                onAdminHome = {
                    navController.navigate(ADMIN_SCREEN) {
                        popUpTo(ACCOUNT) { inclusive = true }
                    }
                }
            )
        }
        composable(OWNER_WAITLIST) { page ->
            val owner = signedInCamper
            if (owner != null && (Role.OWNER in owner.roles || Role.ADMIN in owner.roles)) {
                // campsites can be owned by deivce ID or owner ID
                val myCampsites = ownerSites.filter { it.ownerId == owner.id || it.ownerId == owner.deviceId }
                OwnerWaitingListScreen(
                    campsites = myCampsites,
                    loadEntrants = {c, done ->
                        lotteryRepository.getWaitingList(
                            c.id,
                            done,
                            { done(emptyList())}
                        )
                    },
                    onBack = { navController.closePage(page) }
                )
            }
        }
    }
}

/** Showing the same buttons as the team's original test menu. */
@Composable
private fun TestMenu(
    onAccount: () -> Unit,
    onLottery: () -> Unit,
    onImages: () -> Unit,
    onOwnerCampsites: () -> Unit,
    onScan: () -> Unit,
    onLotteryDetails: () -> Unit,
    onBack: () -> Unit
) {
    // Keeping the test menu in its original order with one callback per button.
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(onClick = onAccount) { Text("Account") }
        Button(onClick = onLottery) { Text("Lottery WIP") }
        Button(onClick = onImages) { Text("Image Upload Test Screen") }
        // Keeping the real owner list separate from the sample availability button on Welcome.
        Button(onClick = onOwnerCampsites) { Text("My Campsites") }
        Button(onClick = onScan) { Text("Scan QR Code") }
        Button(onClick = onLotteryDetails) { Text("Lottery Details (TEMP)") }
        Button(onClick = onBack) { Text("Back to welcome") }
    }
}

/** Reusing dcreyes1's image upload and notifications test (a2114fc, 5cb3df6). */
@Composable
private fun ImageTestRoute(onBack: () -> Unit) {
    val context = LocalContext.current
    val demoCamper = remember {
        User(id = "Testuser123", name = "Test user", email = "testDevice123")
    }
    val notifications = remember(context, demoCamper.id) {
        NotificationController(demoCamper, context)
    }

    // Stopping the notification listener when the user leaves this test screen.
    DisposableEffect(notifications) {
        onDispose { notifications.stopNotifications() }
    }
    /*
    ImageUploadTestScreen(
        onBack = onBack,
        notificationController = notifications,
        user = demoCamper
    ) */
}
