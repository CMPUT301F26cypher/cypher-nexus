/*
 * CampsiteControllerTest.kt
 * Here we test the logic for registering,
 * updating and filtering campsites.
 */

package com.example.campsitereservationsystem

import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteController
import com.example.campsitereservationsystem.OwnerCampsitesPath.CampsiteRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*

class CampsiteControllerTest {

    private lateinit var repository: CampsiteRepository
    private lateinit var controller: CampsiteController
    private lateinit var campsite: Campsite

    @Before
    fun setUp() {
        repository = mock(CampsiteRepository::class.java)

        val reservationRepository =
            mock(ReservationRepository::class.java)

        controller = CampsiteController(
            repository,
            reservationRepository
        )

        campsite = Campsite(
            id = "001",
            name = "Spruce Ridge",
            location = "Jasper",
            maxOccupancy = 6,
            ownerId = "owner001"
        )
    }

    // US 02.01.01 - Register a campsite.
    @Test
    fun testRegisterCampsite() {
        runBlocking {
            `when`(repository.save(campsite))
                .thenReturn("001")

            assertEquals(
                "001",
                controller.registerCampsite(campsite)
            )
        }
    }

    // We check that an invalid campsite cannot be registered.
    @Test(expected = IllegalArgumentException::class)
    fun testInvalidCampsite() {
        runBlocking {
            controller.registerCampsite(
                campsite.copy(maxOccupancy = 0)
            )
        }
    }

    // US 02.01.03 - Update a campsite.
    @Test
    fun testUpdateCampsite() {
        runBlocking {
            val updated = campsite.copy(name = "New Campsite")

            controller.updateCampsite(updated)

            verify(repository).update(updated)
        }
    }

    // US 01.01.01 - Search for campsites.
    @Test
    fun testFilterCampsites() {
        `when`(repository.campsites)
            .thenReturn(listOf(campsite))

        val result = controller.filterCampsites(
            "Jasper", 4, null, null
        )

        assertEquals(1, result.size)
        assertEquals(campsite, result[0])
    }
}