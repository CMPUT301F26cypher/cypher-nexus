package com.example.campsitereservationsystem

import android.content.Context
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.Blob

/**
 *  Responsible for overall image handling. Deletes, retrieves, and saves
 *  both campsite and profile images in Firestore
 *
 *  Images are stored as Blobs within a user or campsite document. This class
 *  is also responsible for converting image URI's into byte arrays for storage
 *  inside firebase.
 *
 *  Author/Question: https://stackoverflow.com/q/53538112
 *
 * Title: "Is it safe to store small images in Firestore"
 *
 * Answer: https://stackoverflow.com/a/53538513
 *
 * Date: November 29, 2018
 *
 * License: CC-BY-SA 4.0
 * - Used as to figure out how to save images into firebase
 *
 *
 */


class ImageRepository {
    private val db = Firebase.firestore

    private val campsRef = db.collection("campsites")
    private val usersRef = db.collection("users")
    private val imageMaxSize = 300_000 //Can change to anything under 900,000 (900KB)

    /**
     * Saves profile image to Firestore.
     * Images exceeding the max size are not saved.
     *
     * @param userID - id of the user
     * @param imageBytes - byte array of the profile image
     */
    fun saveProfileImage(userID: String, imageBytes:ByteArray) {
        if (imageBytes.size > imageMaxSize)
            return

        usersRef.document(userID).update(
            "profileImage",
            Blob.fromBytes(imageBytes))
    }

    /**
     * Deletes profile image by setting field to null in Firestore
     *
     * @param userID - id of the user
     */
    fun deleteProfileImage(userID: String) {
        usersRef.document(userID).update("profileImage", null)
    }
    /**
     * Saves campsite image to Firestore.
     * Images exceeding the max size are not saved.
     *
     * @param campsiteID - id of the campsite
     * @param imageBytes - byte array of the campsite image
     */
    fun saveCampsiteImage(campsiteID: String, imageBytes: ByteArray) {

        if (imageBytes.size > imageMaxSize) {
            return
        }

        campsRef.document(campsiteID)
            .update("imageData", Blob.fromBytes(imageBytes))
    }
    /**
     * Deletes campsite image by setting field to null in Firestore
     *
     * @param campsiteID - id of the user
     */
    fun deleteCampsiteImage(campsiteID: String){
        campsRef.document(campsiteID).update("imageData", null)
    }

    /**
     * Retrieves user profile image from Firestore
     *
     * @param userID - id of the user
     * @param onSuccess - callback receiving image bytes, or null if no image
     */
    fun getProfileImage(userID: String, onSuccess: (ByteArray?) -> Unit){
        usersRef.document(userID).get()
            .addOnSuccessListener { document ->
                onSuccess(document.getBlob("profileImage")?.toBytes())
            }
    }

    /**
     * Retrieves user profile image from Firestore
     *
     * @param campsiteID - id of the campsite
     * @param onSuccess - callback receiving image bytes, or null if no image
     */
    fun getCampsiteImage(campsiteID: String, onSuccess: (ByteArray?) -> Unit){
        campsRef.document(campsiteID).get()
            .addOnSuccessListener { document ->
                onSuccess(document.getBlob("imageData")?.toBytes())
            }
    }

    /**
     * Converts a selected image URI into byte array
     *
     * Reference:
     * Kotlinlang, "readBytes"
     * https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.io/read-bytes.html
     * - Used as a reference for understanding how byte arrays work and how to use the associated methods
     *
     * @param context - Android context used to access image
     * @param uri - URI of selected image
     * @return imageBytes - byte array containing image data, can be null
     */
    fun convertUriToBytes(context: Context, uri: Uri): ByteArray? {
        val inputStream = context.contentResolver.openInputStream(uri)

        val imageBytes = inputStream?.use {
            it.readBytes()
        }

        return imageBytes
    }

}