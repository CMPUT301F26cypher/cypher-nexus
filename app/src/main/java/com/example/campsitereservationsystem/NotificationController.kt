package com.example.campsitereservationsystem

import android.Manifest
import android.content.Context
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationCompat

/**
 *  Responsible for sending and displaying notifications.
 *  Uses NotificationRepository to store and retrieve
 *  notifications from Firestore. Checks user notification
 *  preferences and android permissions before displaying
 *
 *  Reference:
 *      Android Developer, "NotificationManager"
 *      https://developer.android.com/reference/kotlin/android/app/NotificationManager
 *      -Used as a reference for understanding how to create notification channels
 *      and display notifications on device
 *
 *      Android Developer, "Create a Notification"
 *      https://developer.android.com/develop/ui/compose/notifications/create-notification?authuser=1
 *      -Used a reference for understanding how to build notifications using
 *      NotificationCompat.Builder, and check notification
 *      permissions
 *
 *
 *  @param user - id of the current user
 *  @param context - callback used when a receiving a new notification
 *  @property notifications - list of notifications received by current user
 *  @property sentNotifications - list of notifications sent by current user
 *  @constructor Creates a notification controller
 */


class NotificationController(
    private val user: User,
    private val context: Context
) {
    private val channelID = "cypherNotifications"

    private val manager = context.getSystemService(
        Context.NOTIFICATION_SERVICE)
            as NotificationManager
    private val repository = NotificationRepository(user.id){notification ->
        displayNotification(notification.message)
    }

    init {
        //Channels are required for Android 8.0+ or API 26+
        val channel = NotificationChannel(
            channelID,
            "Campsite Notifications",
            NotificationManager.IMPORTANCE_HIGH
        )
        manager.createNotificationChannel(channel)
    }

    //Access list of notifications
    val notifications: List<Notification>
        get() = repository.notifications
    val sentNotifications: List<Notification>
        get() = repository.sentNotifications

    /**
     * Displays an Android notification on user device. Only displayed
     * if notifications are enabled on the app and on device.
     *
     * @param message - message displayed in notification
     */
    fun displayNotification(message: String){
        //Checks user preference
        if (!user.notificationsEnabled){
            return
        }

        //Checks Notification permission
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ){
            return
        }

        //Create Notification(Appearance and content)
        val notification = NotificationCompat.Builder(context, channelID)
            .setContentTitle("Campsite Notifications")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(true)
            .build()

        //Notify() displays notification
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    /**
     * Sends notification to another user. Creates notifications using
     * multiple parameters before storing it in Firestore.
     *
     * @param receiverID - id of user receiving notification
     * @param message - message content of notification
     */
    fun sendNotification(receiverID: String, message: String){
        //create notification record
        val notification = Notification(
            notifID = "",
            senderID = user.id,
            receiverID = receiverID,
            message = message,
            timestamp = System.currentTimeMillis()
        )
        //saves notification
        repository.addNotification(notification)

    }

    fun getSentNotifications(){
        //Gather all sent notifications from current user
        repository.getSentNotifications()
    }

    /**
     * Stops listening for incoming notifications. Clears local
     * lists of sent and received notifications.
     */
    fun stopNotifications(){
        //stops detecting for notifications
        repository.stopListening()
    }

}