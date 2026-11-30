
/*
 * EntrantCampsiteUITest.kt
 * Here we test how the entrant searches for campsites
 * and views their information.
 */

package com.example.campsitereservationsystem

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.campsitereservationsystem.EntrantPath.EntrantCampsiteListScreen
import com.example.campsitereservationsystem.EntrantPath.EntrantCampsiteDetailsScreen
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteController
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteRepository
import com.example.campsitereservationsystem.review.ReviewRepository
import com.example.campsitereservationsystem.review.Review
import com.google.firebase.firestore.ListenerRegistration
import io.mockk.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EntrantCampsiteUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var repository: CampsiteRepository
    private lateinit var reviewRepository: ReviewRepository
    private lateinit var controller: CampsiteController

    private val campsite = Campsite(
        id = "001",
        name = "Spruce Ridge",
        location = "Jasper",
        description = "Close to the mountains",
        amenities = listOf("Water", "Washrooms"),
        maxOccupancy = 6,
        ownerId = "owner001"
    )

    private val secondCampsite = Campsite(
        id = "002",
        name = "Lake View",
        location = "Banff",
        maxOccupancy = 4,
        ownerId = "owner002"
    )

    @Before
    fun setUp() {

        repository = mockk<CampsiteRepository>()

        reviewRepository = mockk<ReviewRepository>()

        val reservationRepository =
            mockk<ReservationRepository>()

        val listener =
            mockk<ListenerRegistration>(relaxed = true)

        every {
            repository.watchCampsites()
        } returns listener

        every {
            repository.campsites
        } returns listOf(campsite, secondCampsite)

        coEvery {
            reviewRepository.getReviewsByCampsite("001")
        } returns listOf(
            Review(
                campsiteId = "001",
                entrantId = "entrant001",
                rating = 5,
                comment = "Great campsite"
            )
        )

        coEvery {
            reviewRepository.getReviewsByCampsite("002")
        } returns emptyList()

        controller = CampsiteController(
            repository,
            reservationRepository
        )
    }

    // US 01.01.01
    // Here we check that the entrant can search for a campsite.
    @Test
    fun testSearchCampsites() {

        composeTestRule.setContent {
            EntrantCampsiteListScreen(
                onBack = {},
                onCampsiteSelected = {},
                recentlyViewedIds = emptyList(),
                reviewRepository = reviewRepository,
                repository = repository,
                controller = controller
            )
        }

        composeTestRule.onNodeWithText("Browse Campsites")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Search campsite name")
            .performTextInput("Spruce")

        composeTestRule.onNodeWithText("1 matching campsites")
            .assertExists()

        composeTestRule.onNodeWithText("Spruce Ridge")
            .assertExists()

        composeTestRule.onNodeWithText("Lake View")
            .assertDoesNotExist()
    }

    // US 01.01.04
    // Here we check the campsite summary.
    @Test
    fun testCampsiteSummary() {

        var selectedId = ""

        composeTestRule.setContent {
            EntrantCampsiteListScreen(
                onBack = {},
                onCampsiteSelected = { selectedId = it },
                recentlyViewedIds = emptyList(),
                reviewRepository = reviewRepository,
                repository = repository,
                controller = controller
            )
        }

        composeTestRule.onNodeWithText("Spruce Ridge")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Location: Jasper")
            .assertExists()

        composeTestRule.onNodeWithText("Max occupancy: 6")
            .assertExists()

        composeTestRule.onNodeWithText("★★★★★")
            .assertExists()

        composeTestRule.onNodeWithText("Spruce Ridge")
            .performClick()

        composeTestRule.runOnIdle {
            assertEquals("001", selectedId)
        }
    }

    // US 01.01.05
    // Here we check that the entrant can see campsite details.
    @Test
    fun testEntrantCampsiteDetails() {

        val user = mockk<User>(relaxed = true)
        val multiCampsiteLotteryRepository =
            mockk<MultiCampsiteLotteryRepository>(relaxed = true)

        composeTestRule.setContent {
            EntrantCampsiteDetailsScreen(
                user = user,
                campsite = campsite,
                reviewRepository = reviewRepository,
                MultiCampsiteLotteryRepository = multiCampsiteLotteryRepository,
                availabilitySchedule = mockk(relaxed = true),
                onJoinWaitingList = {},
                onWriteReview = {},
                onViewMap = {},
                onBack = {}
            )
        }

        composeTestRule.onNodeWithText("Campsite Details")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Spruce Ridge")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Location: Jasper")
            .assertExists()

        composeTestRule.onNodeWithText("Close to the mountains")
            .assertExists()

        composeTestRule.onNodeWithText("• Water")
            .assertExists()

        composeTestRule.onNodeWithText("• Washrooms")
            .assertExists()

        composeTestRule.onNodeWithText("Maximum occupancy: 6 people")
            .assertExists()
    }
}
