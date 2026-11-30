package com.example.campsitereservationsystem

import androidx.test.ext.junit.runners.AndroidJUnit4
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdminBanTest {

    private val permissions = Permissions()

    // Check that an admin can remove a profile, campsite, and owners.
    @Test
    fun adminCanRemove() {
        val roles = listOf(Role.ADMIN)
        assertTrue(permissions.isAllowed(roles, Action.REMOVE_PROFILE))
        assertTrue(permissions.isAllowed(roles, Action.REMOVE_CAMPSITE))
        assertTrue(permissions.isAllowed(roles, Action.REMOVE_OWNER))
    }

    // Check that entrants and owners cannot remove other profiles, or campsitses
    fun entrantsAndOwnersCannotRemove() {
        for (roles in listOf(listOf(Role.ENTRANT), listOf(Role.OWNER))) {
            assertFalse(permissions.isAllowed(roles, Action.REMOVE_PROFILE))
            assertFalse(permissions.isAllowed(roles, Action.REMOVE_OWNER))
        }
    }

}