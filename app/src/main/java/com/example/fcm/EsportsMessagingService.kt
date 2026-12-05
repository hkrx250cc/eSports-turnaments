package com.example.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class EsportsMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed FCM token")
        val uid = Firebase.auth.currentUser?.uid ?: return
        val dbId = try {
            applicationContext.getString(R.string.firestore_database_id)
        } catch (_: Exception) {
            return
        }
        val db = FirebaseFirestore.getInstance(dbId)
        db.collection("users").document(uid).update(
            mapOf(
                "fcmToken" to token,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "TOURNAMENT ROOM UPDATED!"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "Check your registered tournament room details now."
        val channelId = when (message.data["category"]) {
            "APP_UPDATE" -> CHANNEL_APP_UPDATES
            "ANNOUNCEMENT" -> CHANNEL_ANNOUNCEMENTS
            else -> CHANNEL_ROOMS
        }
        showNotification(applicationContext, title, body, channelId)
    }

    companion object {
        private const val TAG = "EsportsFCM"
        const val CHANNEL_ROOMS = "tournament_rooms"
        const val CHANNEL_ANNOUNCEMENTS = "tournament_announcements"
        const val CHANNEL_APP_UPDATES = "app_updates"

        fun createChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channels = listOf(
                    NotificationChannel(
                        CHANNEL_ROOMS,
                        "Tournament Room Updates",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Instant Room ID, Password, and match start alerts"
                    },
                    NotificationChannel(
                        CHANNEL_ANNOUNCEMENTS,
                        "Tournament Announcements",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "New tournament schedules, reminders, and winners"
                    },
                    NotificationChannel(
                        CHANNEL_APP_UPDATES,
                        "Official APK Updates",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "Alerts when a new official APK release is published"
                    }
                )
                channels.forEach { manager.createNotificationChannel(it) }
            }
        }

        fun subscribeTournamentTopic(tournamentId: String) {
            val safeTopic = "tournament_${tournamentId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}"
            FirebaseMessaging.getInstance().subscribeToTopic(safeTopic)
            FirebaseMessaging.getInstance().subscribeToTopic("all_players")
        }

        fun showNotification(
            context: Context,
            title: String,
            body: String,
            channelId: String = CHANNEL_ROOMS
        ) {
            createChannels(context)
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                title.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
        }
    }
}
