
/*
 * ReviewTest.kt
 * Here we test the review model and its validations.
 */

package com.example.campsitereservationsystem

import com.example.campsitereservationsystem.review.Review
import com.example.campsitereservationsystem.review.ReviewRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.CollectionReference
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*

class ReviewTest {

    private lateinit var review: Review
    private lateinit var repository: ReviewRepository

    @Before
    fun setUp() {
        val db = mock(FirebaseFirestore::class.java)
        val collection = mock(CollectionReference::class.java)

        `when`(db.collection("reviews")).thenReturn(collection)

        repository = ReviewRepository(db)

        review = Review(
            id = "001",
            campsiteId = "campsite001",
            entrantId = "entrant001",
            rating = 5,
            comment = "Great campsite"
        )
    }

    // US 01.13.02 - We check that the review stores the correct information.
    @Test
    fun testReviewDetails() {
        assertEquals("001", review.id)
        assertEquals("campsite001", review.campsiteId)
        assertEquals("entrant001", review.entrantId)
        assertEquals(5, review.rating)
        assertEquals("Great campsite", review.comment)
    }

    // We check that an invalid rating is rejected, because over 5 is not posible.
    @Test(expected = IllegalArgumentException::class)
    fun testInvalidRating() {
        runBlocking {
            repository.addReview(review.copy(rating = 6))
        }
    }

    // We check that an empty comment is rejected.
    @Test(expected = IllegalArgumentException::class)
    fun testEmptyComment() {
        runBlocking {
            repository.addReview(review.copy(comment = ""))
        }
    }
}
