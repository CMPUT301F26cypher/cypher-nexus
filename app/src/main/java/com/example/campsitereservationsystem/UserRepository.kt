package com.example.campsitereservationsystem

import android.content.Context
import android.provider.Settings
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import kotlin.text.get
import com.google.firebase.firestore.SetOptions


// Gets the device ID of the current device
// US 01.09.01
//  // As an entrant, I want to be identified by my device, so that I do not have to use a username and password.
object DeviceId {
    fun get(context: Context): String =
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
}

/*
    UserRepository:
    Keeps track of user's data.
    Can log them in without username or password.
    It remembers the user's Device ID.

    Keeps track of banned users too.
    If someone gets banned they cannot make a new profile with
    their email, or device ID.

 */

class UserRepository(
    private val onUserChanged: (User?) -> Unit = {}
) {
    private val db = Firebase.firestore
    private val usersRef = db.collection("users")
    private val bannedRef = db.collection("bannedUsers")

    private var listener: ListenerRegistration? = null

    private fun toUser(doc: DocumentSnapshot): User {
        val roleNames = doc.get("roles") as? List<*> ?: emptyList<Any>()
        val roles = roleNames
            .mapNotNull { runCatching { Role.valueOf(it.toString()) }.getOrNull() }.toList()
        return User(
            id = doc.id,
            name = doc.getString("name") ?: "",
            email = doc.getString("email") ?: "",
            phone = doc.getString("phone") ?: "",
            roles = roles.ifEmpty { listOf(Role.ENTRANT) },
            notificationsEnabled = doc.getBoolean("notificationsEnabled") ?: true,
            deviceId = doc.getString("deviceId") ?: ""
        )
    }

    private fun toMap(user: User) = mapOf(
        "name" to user.name,
        "email" to user.email,
        "phone" to user.phone,
        "roles" to user.roles.map { it.name },
        "notificationsEnabled" to user.notificationsEnabled,
        "deviceId" to user.deviceId
    )


    // Functions for firebase
    // startListening watches the user's document
    fun startListening(userId: String) {
        listener?.remove()
        listener = usersRef.document(userId).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                return@addSnapshotListener
            }
            if (snapshot.exists()) onUserChanged(toUser(snapshot))
            else onUserChanged(null)
        }
    }

    // Stops getting firestore updates
    fun stopListening() {
        listener?.remove()
        listener = null
    }

    //Retrieves all profile images
    fun getAllUsers(onSuccess: (List<User>) -> Unit){
        usersRef.get().addOnSuccessListener { snapshot ->
            val users = snapshot.documents.map { document ->
                toUser(document)
            }
            onSuccess(users)
        }
    }

    // Checks if the device ID is remembered
    fun findByDeviceId(
        deviceId: String,
        onResult: (User?) -> Unit,
        onError: () -> Unit = {}
    ) {
        if (deviceId.isBlank()) {
            onResult(null)
            return
        }
        // made some changes so the user can log in by their device ID
        usersRef.whereEqualTo("deviceId", deviceId).limit(1).get()
            .addOnSuccessListener { snapshot ->
                onResult(snapshot.documents.firstOrNull()?.let { toUser(it) })
                val user = snapshot.documents.firstOrNull()?.let { toUser(it) }
            }
            .addOnFailureListener { onError() }
    }

    // Logging in and Registering
    // Creates a new user
    // Checks if the email is already in use
    fun register(
        user: User,
        password: String,
        onSuccess: (User) -> Unit,
        onEmailTaken: () -> Unit,
        onBanned: () -> Unit = {},
        onError: () -> Unit = {}
    ) {
        val email = user.email.trim().lowercase()
        isBanned(email, user.deviceId, onError = { onError() }, onResult = { banned ->
            if (banned) {
                onBanned()
                return@isBanned
            }
            usersRef.whereEqualTo("email", email).limit(1).get()
                .addOnSuccessListener { snapshot ->
                    if (!snapshot.isEmpty) {
                        onEmailTaken()
                        return@addOnSuccessListener
                    }
                    val doc = usersRef.document()
                    val newUser = user.copy(
                        id = doc.id,
                        email = email
                    )
                    doc.set(toMap(newUser))
                        .addOnSuccessListener {
                            startListening(newUser.id)
                            onSuccess(newUser)
                        }
                        .addOnFailureListener { onError() }
                }
                .addOnFailureListener { onError() }
        })
    }


    // Finds a user by email and remembers this device
    fun login(
        email: String,
        password: String,
        deviceId: String,
        onResult: (User?) -> Unit,
        onError: () -> Unit = {}
    ) {
        usersRef.whereEqualTo("email", email.trim().lowercase()).limit(1).get()
            .addOnSuccessListener { snapshot ->
                val found = snapshot.documents.firstOrNull()?.let { toUser(it) }
                if (found == null) {
                    onResult(null)
                    return@addOnSuccessListener
                }

                // Remember the device
                val remembered = found.copy(deviceId = deviceId)
                usersRef.document(found.id).set(
                    toMap(remembered),
                    SetOptions.merge()
                )
                    .addOnSuccessListener {
                        startListening(remembered.id)
                        onResult(remembered)
                    }
                    .addOnFailureListener { onError() }
            }
            .addOnFailureListener { onError() }
    }

    // Stop listening, but still remember the device ID for next time
    fun logout(user: User) {
        stopListening()
    }

    // Deletes the users document and stops interacting with fire base
    fun delete(user: User, onSuccess: () -> Unit = {}) {
        stopListening()
        usersRef.document(user.id).delete()
            .addOnSuccessListener { onSuccess() }
    }

    // Saves changes to an existing user
    fun updateUser(user: User) {
        usersRef.document(user.id).set(
            toMap(user),
            SetOptions.merge()
        )
    }

    // New functions for banning people
    fun banAndDelete(user: User, onSuccess: () -> Unit = {}) {
        val email = user.email.trim().lowercase()
        if (email.isNotBlank()) {
            bannedRef.document("email:$email").set(mapOf("email" to email))
        }
        if (user.deviceId.isNotBlank()) {
            bannedRef.document("deviceId:${user.deviceId}").set(mapOf("deviceId" to user.deviceId))
        }
        usersRef.document(user.id).delete()
            .addOnSuccessListener { onSuccess }
    }

    private fun isBanned(
        email: String,
        deviceId: String,
        onResult: (Boolean) -> Unit,
        onError: () -> Unit
    ) {
        bannedRef.document("email:$email").get()
            .addOnSuccessListener { emailDoc ->
                if (emailDoc.exists() || deviceId.isNotBlank()) {
                    onResult(emailDoc.exists())
                    return@addOnSuccessListener
                }
                bannedRef.document("deviceId:$deviceId").get()
                    .addOnSuccessListener { deviceIdDoc ->
                        onResult(deviceIdDoc.exists())
                    }
                    .addOnFailureListener { onError() }
            }
            .addOnFailureListener { onError() }
    }

    // Admins can delete owners and that owner is banned from making a new account
    fun deleteByOwnerId(ownerId: String) {
        if (ownerId.isBlank()) return
        usersRef.document(ownerId).get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                banAndDelete(toUser(doc))
            }
            else {
                findByDeviceId(ownerId, onResult = { u ->
                    if (u != null) banAndDelete(u)
                })
            }
        }
    }

    fun getUserById(
        userId: String,
        onResult: (User?) -> Unit
    ) {
        usersRef.document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    onResult(toUser(document))
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }
}
