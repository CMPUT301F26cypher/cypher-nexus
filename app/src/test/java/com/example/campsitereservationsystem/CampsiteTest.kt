
/*
 * CampsiteTest.kt
 * Here we test our Campsite model to make sure
 * the campsite information is stored and updated correctly.
 */

package com.example.campsitereservationsystem

import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CampsiteTest {

    private lateinit var campsite: Campsite

    // Here we create a realistic campsite before each test.
    @Before
    fun setUp() {
        campsite = Campsite(
            id = "campsite001",
            name = "Spruce Ridge",
            location = "Jasper, Alberta",
            description = "Close to the mountains",
            amenities = listOf("Water", "Washrooms"),
            maxOccupancy = 6,
            ownerId = "owner001",
            latitude = 50.2,
            longitude = 50.2,
            tags = listOf("Mountain", "Family")
        )
    }

    // US 02.01.02 - We check that the campsite details are stored.
    @Test
    fun testCampsiteDetails() {
        assertEquals("campsite001", campsite.id)
        assertEquals("Spruce Ridge", campsite.name)
        assertEquals("Jasper, Alberta", campsite.location)
        assertEquals(
            "Close to the mountains",
            campsite.description
        )
        assertEquals(6, campsite.maxOccupancy)
        assertEquals("owner001", campsite.ownerId)
    }

    // We check that all the amenities are stored correctly.
    @Test
    fun testCampsiteAmenities() {
        assertEquals(2, campsite.amenities.size)
        assertTrue(campsite.amenities.contains("Water"))
        assertTrue(campsite.amenities.contains("Washrooms"))
    }

    // We check the map location of the campsite.
    @Test
    fun testCampsiteMapLocation() {
        assertEquals(50.2, campsite.latitude!!, 0.0001)
        assertEquals(50.2, campsite.longitude!!, 0.0001)
    }

    // We check that the campsite tags are stored.
    @Test
    fun testCampsiteTags() {
        assertEquals(2, campsite.tags.size)
        assertTrue(campsite.tags.contains("Mountain"))
        assertTrue(campsite.tags.contains("Family"))
    }
    // We check that the campsite can have no image.
    @Test
    fun testOptionalImage() {
        assertNull(campsite.imageData)
    }

    // We check the default values of an empty campsite.
    @Test
    fun testDefaultCampsite() {
        val emptyCampsite = Campsite()

        assertEquals("", emptyCampsite.id)
        assertEquals("", emptyCampsite.name)
        assertEquals(0, emptyCampsite.maxOccupancy)
        assertTrue(emptyCampsite.amenities.isEmpty())
        assertTrue(emptyCampsite.tags.isEmpty())
        assertNull(emptyCampsite.latitude)
        assertNull(emptyCampsite.longitude)
        assertNull(emptyCampsite.imageData)
    }

    // US 02.01.03 - We check that campsite details can be updated.
    @Test
    fun testUpdateCampsiteDetails() {
        val updatedCampsite = campsite.copy(
            name = "Spruce Ridge Campground",
            maxOccupancy = 10,
            amenities = listOf("Water", "Washrooms", "Electricity")
        )

        assertEquals(
            "Spruce Ridge Campground",
            updatedCampsite.name
        )
        assertEquals(10, updatedCampsite.maxOccupancy)
        assertTrue(updatedCampsite.amenities.contains("Electricity"))

        // We make sure the ID and owner stay the same.
        assertEquals(campsite.id, updatedCampsite.id)
        assertEquals(campsite.ownerId, updatedCampsite.ownerId)

        // The original campsite should not change.
        assertEquals("Spruce Ridge", campsite.name)
        assertEquals(6, campsite.maxOccupancy)
    }
}
