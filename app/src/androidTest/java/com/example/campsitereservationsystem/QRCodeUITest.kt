
/*
 * QRCodeUITest.kt
 * Here we test the generation, display and simulated
 * scanning of promotional QR Codes.
 */

package com.example.campsitereservationsystem

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.campsitereservationsystem.EntrantPath.QRCodeManager
import com.example.campsitereservationsystem.EntrantPath.QRCodeScreen
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteRepository
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteController
import com.example.campsitereservationsystem.review.ReviewRepository
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.android.gms.tasks.Tasks
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import io.mockk.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QRCodeUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val manager = QRCodeManager()


    private val campsite = Campsite(
        id = "001",
        name = "Spruce Ridge",
        location = "Jasper",
        description = "Close to the mountains",
        amenities = listOf("Water", "Washrooms"),
        maxOccupancy = 6,
        ownerId = "owner001"
    )

    // US 02.02.01
    // Here we check that the generated QR image can be decoded.
    @Test
    fun testQRCodeImage() {

        val content = manager.generateContent(campsite.id)
        val bitmap = manager.generateQRImage(content)

        assertEquals(512, bitmap.width)
        assertEquals(512, bitmap.height)

        val pixels = IntArray(bitmap.width * bitmap.height)

        bitmap.getPixels(
            pixels,
            0,
            bitmap.width,
            0,
            0,
            bitmap.width,
            bitmap.height
        )

        val source = RGBLuminanceSource(
            bitmap.width,
            bitmap.height,
            pixels
        )

        val binaryBitmap = BinaryBitmap(
            HybridBinarizer(source)
        )

        val result = QRCodeReader().decode(binaryBitmap)

        assertEquals(content, result.text)
        assertEquals("001", manager.decodeQRCode(result.text))
    }

    // US 02.02.01
    // Here we check that the owner can see the QR Code.
    @Test
    fun testQRCodeDisplay() {

        var wentBack = false

        composeTestRule.setContent {
            QRCodeScreen(
                campsiteId = campsite.id,
                campsiteName = campsite.name,
                onBack = { wentBack = true }
            )
        }

        composeTestRule.onNodeWithText("Promotional QR Code")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Spruce Ridge")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithContentDescription("QR Code for Spruce Ridge")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Back")
            .performClick()

        composeTestRule.runOnIdle {
            assertTrue(wentBack)
        }
    }

    // US 01.12.01
    // Here we simulate a QR scan and open the campsite details.
    @Test
    fun testScanQRCode() {

        val availabilityRepository = mockk<AvailabilityRepository>(relaxed = true)

        val multiCampsiteLotteryRepository =
            mockk<MultiCampsiteLotteryRepository>(relaxed = true)
        val repository = mockk<CampsiteRepository>()

        val reservationRepository =
            mockk<ReservationRepository>()

        every {
            reservationRepository.scheduleFor(any())
        } returns AvailabilitySchedule()

        val reviewRepository =
            mockk<ReviewRepository>(relaxed = true)

        val user = mockk<User>(relaxed = true)

        val controller = CampsiteController(
            repository,
            reservationRepository
        )

        coEvery {
            repository.getById("001")
        } returns campsite

        coEvery {
            reviewRepository.getReviewsByCampsite("001")
        } returns emptyList()

        val scanner = mockk<GmsBarcodeScanner>()
        val barcode = mockk<Barcode>()

        every {
            barcode.rawValue
        } returns "cypher://campsite/001"

        every {
            scanner.startScan()
        } returns Tasks.forResult(barcode)

        mockkStatic(GmsBarcodeScanning::class)

        every {
            GmsBarcodeScanning.getClient(any())
        } returns scanner

        try {

            composeTestRule.setContent {

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = SCAN_CAMPSITE_ROUTE
                ) {
                    campsiteRoutes(
                        navController = navController,
                        campsiteRepository = repository,
                        campsiteController = controller,
                        reservationRepository = reservationRepository,
                        availabilityRepository = availabilityRepository,
                        multiCampsiteLotteryRepository = multiCampsiteLotteryRepository,
                        ownerId = "owner001",
                        ownerSites = mutableListOf(),
                        recentlyViewedIds = mutableListOf(),
                        reviewRepository = reviewRepository,
                        currentUser = user
                    )
                }
            }

            composeTestRule.onNodeWithText("Open QR Scanner")
                .assertIsDisplayed()
                .performClick()

            composeTestRule.waitUntil(timeoutMillis = 10000) {
                composeTestRule
                    .onAllNodesWithText("Spruce Ridge")
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }

            composeTestRule.onNodeWithText("Campsite Details")
                .assertIsDisplayed()

            composeTestRule.onNodeWithText("Spruce Ridge")
                .assertIsDisplayed()

            coVerify {
                repository.getById("001")
            }

        } finally {
            unmockkStatic(GmsBarcodeScanning::class)
        }
    }
}
