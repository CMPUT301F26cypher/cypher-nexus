
/*
 * ReviewUITest.kt
 * Here we test how the entrant writes and posts
 * a review for a campsite.
 */

package com.example.campsitereservationsystem

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.campsitereservationsystem.EntrantPath.WriteReviewScreen
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.review.Review
import com.example.campsitereservationsystem.review.ReviewRepository
import io.mockk.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReviewUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var repository: ReviewRepository

    private val campsite = Campsite(
        id = "001",
        name = "Spruce Ridge",
        location = "Jasper",
        maxOccupancy = 6,
        ownerId = "owner001"
    )

    @Before
    fun setUp() {

        repository = mockk<ReviewRepository>()
        //we use a coroutine because addReview is suspend.
        coEvery {
            repository.addReview(any())
        } just Runs//We used just because it does not retunr any valuable value.
    }

    // US 01.13.02
    // Here we check that the entrant can post a review.
    @Test
    fun testPostReview() {

        var wentBack = false

        composeTestRule.setContent {
            WriteReviewScreen(
                campsite = campsite,
                entrantId = "entrant001",
                reviewRepository = repository,
                onBack = { wentBack = true }
            )
        }

        composeTestRule.onNodeWithText("Write a Review")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Spruce Ridge")
            .assertIsDisplayed()

        composeTestRule.onAllNodesWithText("☆")[4]
            .performScrollTo()
            .performClick()

        composeTestRule.onNodeWithText("5/5 stars")
            .assertExists()

        composeTestRule.onNodeWithText("Your Review")
            .performScrollTo()
            .performTextInput("Great campsite")

        composeTestRule.onNodeWithText("Post Review")
            .performScrollTo()
            .assertIsEnabled()
            .performClick()

        composeTestRule.runOnIdle {
            assertTrue(wentBack)
        }

        coVerify(exactly = 1) {
            repository.addReview(
                Review(
                    campsiteId = "001",
                    entrantId = "entrant001",
                    rating = 5,
                    comment = "Great campsite"
                )
            )
        }
    }

    // Here we check that an incomplete review cannot be posted.
    @Test
    fun testInvalidReview() {

        composeTestRule.setContent {
            WriteReviewScreen(
                campsite = campsite,
                entrantId = "entrant001",
                reviewRepository = repository,
                onBack = {}
            )
        }

        composeTestRule.onNodeWithText("Post Review")
            .performScrollTo()
            .assertIsNotEnabled()

        composeTestRule.onAllNodesWithText("☆")[4]
            .performScrollTo()
            .performClick()

        composeTestRule.onNodeWithText("5/5 stars")
            .assertExists()

        composeTestRule.onNodeWithText("Post Review")
            .performScrollTo()
            .assertIsNotEnabled()

        coVerify(exactly = 0) {
            repository.addReview(any())
        }
    }
}
