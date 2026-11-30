package com.example.campsitereservationsystem

import androidx.compose.runtime.mutableStateListOf
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.DocumentChange

/**
 *  Responsible for overall notification handling. Retrieves, saves, and listens for
 *  notifications in Firestore
 *
 *  Manages sent and received notifications in Firestore
 *  Notifications are stored in the notifications' collection.
 *  Snapshot listener check for incoming notifications and updates received
 *  notifications list.
 *
 *  @param userID - id of the current user
 *  @param onNewNotification - callback used when a receiving a new notification
 *  @property notifications - list of notifications received by current user
 *  @property sentNotifications - list of notifications sent by current user
 *  @constructor Creates a notification repository and start listening for
 *  incoming notifications
 */

class NotificationRepository(
    private val userID: String,
    private val onNewNotification: (Notification) -> Unit){

    private val db = Firebase.firestore
    private val notificationsRef = db.collection("notifications")

    private val _notifications = mutableStateListOf<Notification>()
    private val _sentNotifications = mutableStateListOf<Notification>()

    //Stops old notifications from popping-up on app launch
    private var firstSnapshot = true
    private val listener: ListenerRegistration

    init {
        listener = notificationsRef
            .whereEqualTo("receiverID", userID)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null){
                    return@addSnapshotListener
                }

                _notifications.clear()

                snapshot.documents.forEach { document ->
                    val notification = document.toObject(Notification::class.java)

                    if (notification != null){
                        _notifications.add(notification)
                    }
                }
                if(!firstSnapshot){
                    //Only allow pop-ups for notifications that were recently sent
                    snapshot.documentChanges.forEach {change ->
                    if (change.type == DocumentChange.Type.ADDED){
                        val notification = change.document.toObject(Notification::class.java)
                        onNewNotification(notification)
                        }
                    }

                }
                firstSnapshot = false
            }

    }

    val notifications: List<Notification>
        get() = _notifications

    val sentNotifications: List<Notification>
        get() = _sentNotifications

    /**
     * Saves a new notification to Firestore. Unique notification ID is created
     * using Firestore document ID before notification is stored
     *
     * @param notification - notification being store in Firestore
     */
    fun addNotification(notification: Notification){
        //Generate random ID for notifID with firestore document()
        val doc = notificationsRef.document()
        val newNotification = notification.copy(notifID = doc.id)

        doc.set(newNotification)
    }

    /**
     * Retrieves all notifications stored in Firestore
     *
     * @param onSuccess - callback receiving list of notifications
     */
    fun getAllNotifications(onSuccess: (List<Notification>) -> Unit){
        notificationsRef
            .get()
            .addOnSuccessListener { snapshot ->
                val notifications = snapshot.documents.mapNotNull { document ->
                    document.toObject(Notification::class.java)
                }
                onSuccess(notifications)
            }
    }

    /**
     * Retrieves notifications sent by current user. Updates sentNotifications
     * list with notifications whose senderID matches current user's ID
     */
    fun getSentNotifications(){
        //Collects all sent notifications
        notificationsRef
            .whereEqualTo("senderID", userID)
            .get()
            .addOnSuccessListener { snapshot ->
                _sentNotifications.clear()

                snapshot.documents.forEach {document ->
                    val notification = document.toObject(Notification::class.java)

                    if (notification != null){
                        _sentNotifications.add(notification)
                    }
                }
            }
    }

    /**
     * Stops listening for incoming notifications and clears the
     * local list of sent and received notifications
     *
     */
    fun stopListening() {
        //Stop receiving Firestore updates
        listener.remove()
        _notifications.clear()
        _sentNotifications.clear()
    }


}