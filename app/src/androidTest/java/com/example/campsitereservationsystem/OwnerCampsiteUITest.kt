
/*
 * OwnerCampsiteUITest.kt
 * Here we test how the owner registers, edits
 * and views their campsites.
 */

package com.example.campsitereservationsystem

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.OwnerCampsitesPath.OwnerCampsitesScreen
import com.example.campsitereservationsystem.OwnerCampsitesPath.OwnerCampsiteDetailsScreen
import com.example.campsitereservationsystem.campsite.AddCampsiteScreen
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OwnerCampsiteUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val campsite = Campsite(
        id = "001",
        name = "Spruce Ridge",
        location = "Jasper",
        description = "Close to the mountains",
        amenities = listOf("Water", "Washrooms"),
        maxOccupancy = 6,
        ownerId = "owner001"
    )

    // US 02.01.01 and US 02.01.02
    // Here we check that the owner can enter campsite information.
    @Test
    fun testRegisterCampsite() {

        var savedName = ""
        var savedLocation = ""
        var savedOccupancy = ""

        composeTestRule.setContent {
            AddCampsiteScreen(
                onSave = { _, name, location, _, _, occupancy, _, _, _, _, _ ->
                    savedName = name
                    savedLocation = location
                    savedOccupancy = occupancy
                },
                onCancel = {}
            )
        }

        composeTestRule.onNodeWithText("Campsite Name")
            .performScrollTo()
            .performTextInput("Spruce Ridge")

        composeTestRule.onNodeWithText("Location")
            .performScrollTo()
            .performTextInput("Jasper")

        composeTestRule.onNodeWithText("Maximum Occupancy")
            .performScrollTo()
            .performTextInput("6")

        composeTestRule.onNodeWithText("Save Campsite")
            .performScrollTo()
            .performClick()

        composeTestRule.runOnIdle {
            assertEquals("Spruce Ridge", savedName)
            assertEquals("Jasper", savedLocation)
            assertEquals("6", savedOccupancy)
        }
    }

    // US 02.01.03
    // Here we check that the owner can edit a campsite.
    @Test
    fun testEditCampsite() {

        var updatedName = ""

        composeTestRule.setContent {
            AddCampsiteScreen(
                campsite = campsite,
                onSave = { _, name, _, _, _, _, _, _, _, _, _ ->
                    updatedName = name
                },
                onCancel = {}
            )
        }

        composeTestRule.onNodeWithText("Edit Campsite")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Campsite Name")
            .performScrollTo()
            .performTextReplacement("New Spruce Ridge")

        composeTestRule.onNodeWithText("Save Changes")
            .performScrollTo()
            .performClick()

        composeTestRule.runOnIdle {
            assertEquals("New Spruce Ridge", updatedName)
        }
    }

    // US 02.01.04
    // Here we check that the campsite details are displayed.
    @Test
    fun testOwnerCampsiteDetails() {

        composeTestRule.setContent {
            OwnerCampsiteDetailsScreen(
                campsite = campsite,
                onViewQRCode = {},
                onBack = {}
            )
        }

        composeTestRule.onNodeWithText("Owner Campsite Details")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Spruce Ridge")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Jasper")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Close to the mountains")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("• Water")
            .assertExists()

        composeTestRule.onNodeWithText("• Washrooms")
            .assertExists()

        composeTestRule.onNodeWithText("Maximum occupancy: 6 people")
            .assertExists()
    }

    // US 02.03.01
    // Here we check that the owner can see and select a campsite.
    @Test
    fun testOwnerCampsiteList() {

        var selectedCampsite: Campsite? = null

        composeTestRule.setContent {
            OwnerCampsitesScreen(
                campsites = listOf(campsite),
                onCampsiteClick = { selectedCampsite = it },
                onAddCampsite = {},
                onEditCampsite = {},
                onDeleteCampsite = {},
                onBack = {}
            )
        }

        composeTestRule.onNodeWithText("My Campsites")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Spruce Ridge")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.runOnIdle {
            assertEquals(campsite, selectedCampsite)
        }
    }
}
