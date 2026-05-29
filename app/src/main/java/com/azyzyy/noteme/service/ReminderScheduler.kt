package com.azyzyy.noteme.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import com.azyzyy.noteme.MainActivity
import com.azyzyy.noteme.data.model.Note

object ReminderScheduler {

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            return am.canScheduleExactAlarms()
        }
        return true
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        }
    }

    fun schedule(context: Context, note: Note) {
        val time = note.reminderTime ?: return
        if (time <= System.currentTimeMillis()) {
            Toast.makeText(context, "Waktu pengingat sudah lewat", Toast.LENGTH_SHORT).show()
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val broadcastIntent = buildBroadcastIntent(context, note)
        val broadcastPending = PendingIntent.getBroadcast(
            context,
            note.id.hashCode(),
            broadcastIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Show intent — opens ReminderScreen when user taps alarm in status bar
        val showIntent = Intent(context, MainActivity::class.java).apply {
            data = Uri.parse("noteme://reminder/${note.id}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val showPending = PendingIntent.getActivity(
            context,
            note.id.hashCode() + 1,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                // Fallback: set inexact alarm + warn user
                alarmManager.set(AlarmManager.RTC_WAKEUP, time, broadcastPending)
                Toast.makeText(
                    context,
                    "Izinkan 'Alarm & Pengingat' di Pengaturan agar pengingat tepat waktu",
                    Toast.LENGTH_LONG
                ).show()
                return
            }
        }

        // Use setAlarmClock — muncul di status bar, tidak bisa di-doze, paling andal
        val alarmInfo = AlarmManager.AlarmClockInfo(time, showPending)
        alarmManager.setAlarmClock(alarmInfo, broadcastPending)
    }

    fun cancel(context: Context, noteId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            noteId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(pendingIntent)
    }

    fun snooze(context: Context, note: Note, minutes: Int = 10) {
        val snoozedNote = note.copy(reminderTime = System.currentTimeMillis() + minutes * 60_000L)
        schedule(context, snoozedNote)
    }

    private fun buildBroadcastIntent(context: Context, note: Note) =
        Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_NOTE_ID, note.id)
            putExtra(ReminderReceiver.EXTRA_TITLE, note.title.ifBlank { "Pengingat" })
            putExtra(ReminderReceiver.EXTRA_CONTENT, note.content)
        }
}
