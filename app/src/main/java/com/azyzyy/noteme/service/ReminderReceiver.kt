package com.azyzyy.noteme.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.azyzyy.noteme.MainActivity
import com.azyzyy.noteme.R

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getStringExtra(EXTRA_NOTE_ID) ?: return
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Pengingat Catatan"
        val content = intent.getStringExtra(EXTRA_CONTENT) ?: "Kamu punya catatan yang perlu diselesaikan"

        // Deep link intent → buka ReminderScreen saat notifikasi ditap
        val deepLinkIntent = Intent(context, MainActivity::class.java).apply {
            data = Uri.parse("noteme://reminder/$noteId")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            noteId.hashCode(),
            deepLinkIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmSound = android.media.RingtoneManager.getDefaultUri(
            android.media.RingtoneManager.TYPE_ALARM
        ) ?: android.media.RingtoneManager.getDefaultUri(
            android.media.RingtoneManager.TYPE_NOTIFICATION
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title.ifBlank { "Pengingat Catatan" })
            .setContentText(content.ifBlank { "Waktunya mengerjakan catatanmu!" })
            .setStyle(NotificationCompat.BigTextStyle().bigText(content.ifBlank { "Waktunya mengerjakan catatanmu!" }))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setSound(alarmSound)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setLights(0xFF2438C.toInt(), 1000, 500)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(noteId.hashCode(), notification)
    }

    companion object {
        const val CHANNEL_ID = "noteme_reminders_v2"
        const val EXTRA_NOTE_ID = "note_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_CONTENT = "content"
    }
}
