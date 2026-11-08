package com.trailmate.srilanka

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

object TripReminderScheduler {
    private const val CHANNEL_ID = "trailmate_trip_reminders"

    fun schedule(context: Context, title: String, destination: String, startDate: String) {
        val start = runCatching { LocalDate.parse(startDate.trim(), DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull() ?: return
        val today = LocalDate.now()
        if (!start.isAfter(today)) return
        createChannel(context)
        val reminderAt = LocalDateTime.of(start.minusDays(1), LocalTime.of(9, 0)).atZone(ZoneId.systemDefault())
        val delayMs = Duration.between(java.time.ZonedDateTime.now(), reminderAt).toMillis().coerceAtLeast(1_000L)
        val data = Data.Builder()
            .putString("trip_title", title)
            .putString("trip_destination", destination)
            .putString("trip_start", start.toString())
            .build()
        val request = OneTimeWorkRequestBuilder<TripReminderWorker>()
            .setInputData(data)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            uniqueName(title), ExistingWorkPolicy.REPLACE, request
        )
    }

    fun cancel(context: Context, title: String) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(uniqueName(title))
    }

    private fun uniqueName(title: String) = "trailmate-trip-reminder-${title.trim().lowercase().hashCode()}"

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Trip reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Reminders the day before a saved TrailMate trip starts"
                }
            )
        }
    }

    internal fun showReminder(context: Context, title: String, destination: String, start: String) {
        createChannel(context)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_trailmate)
            .setContentTitle("Your trip is tomorrow 🌿")
            .setContentText("$title · $destination starts $start. Check your plans and weather.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$title to $destination starts tomorrow ($start). Check your itinerary, budget and destination weather before you leave."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify((title + start).hashCode(), notification)
    }
}

class TripReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val title = inputData.getString("trip_title") ?: return Result.failure()
        val destination = inputData.getString("trip_destination") ?: "your destination"
        val start = inputData.getString("trip_start") ?: "tomorrow"
        TripReminderScheduler.showReminder(applicationContext, title, destination, start)
        return Result.success()
    }
}
