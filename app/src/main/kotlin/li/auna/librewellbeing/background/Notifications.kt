package li.auna.librewellbeing.background

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import li.auna.librewellbeing.MainActivity
import li.auna.librewellbeing.R

class Notifications(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    fun createChannels() =
        manager.createNotificationChannels(
            listOf(
                channel(
                    COLLECTION_CHANNEL,
                    R.string.channel_collection,
                    R.string.channel_collection_description,
                    NotificationManager.IMPORTANCE_LOW,
                ),
                channel(
                    RECAP_CHANNEL,
                    R.string.channel_recap,
                    R.string.channel_recap_description,
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )
        )

    fun collection(pause: PendingIntent): Notification =
        builder(COLLECTION_CHANNEL)
            .setContentTitle(context.getString(R.string.collection_title))
            .setContentText(context.getString(R.string.collection_text))
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setSilent(true)
            .setOngoing(true)
            .addAction(0, context.getString(R.string.collection_pause), pause)
            .build()

    fun canShowRecap() =
        manager.areNotificationsEnabled() &&
            manager.getNotificationChannel(RECAP_CHANNEL).importance !=
                NotificationManager.IMPORTANCE_NONE

    fun showRecap(title: String, text: String) =
        manager.notify(
            RECAP_ID,
            builder(RECAP_CHANNEL)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .build(),
        )

    private fun channel(id: String, name: Int, description: Int, importance: Int) =
        NotificationChannel(id, context.getString(name), importance).also {
            it.description = context.getString(description)
            it.setShowBadge(false)
        }

    private fun builder(channel: String) =
        NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_wellbeing)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setContentIntent(
                PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE,
                )
            )

    companion object {
        const val COLLECTION_ID = 1
        private const val RECAP_ID = 2
        private const val COLLECTION_CHANNEL = "collection"
        private const val RECAP_CHANNEL = "recap"
    }
}
