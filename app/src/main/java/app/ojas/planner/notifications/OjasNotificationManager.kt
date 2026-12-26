package app.ojas.planner.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.ojas.planner.MainActivity
import app.ojas.planner.R
import app.ojas.planner.data.local.PreferencesStore
import app.ojas.planner.domain.util.IndianFormat
import kotlinx.coroutines.flow.first
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object OjasNotificationManager {
    const val CHANNEL_DIGEST = "ojas_daily_digest"
    const val CHANNEL_REMINDERS = "ojas_reminders"
    const val CHANNEL_HYDRATION = "ojas_hydration"
    private const val WORK_NAME = "ojas_calm_digest_worker"

    fun registerChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_DIGEST,
                "Morning & Evening Digest",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = "Calm morning daily rhythm and evening Three Good Things." },
        )
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_REMINDERS,
                "Reminders & Care Doses",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply { description = "Scheduled reminders, skincare routines, and medicine doses." },
        )
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_HYDRATION,
                "Hydration Nudge",
                NotificationManager.IMPORTANCE_LOW,
            ).apply { description = "Gentle afternoon water check-in." },
        )
    }

    fun hasPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun showNotification(
        context: Context,
        id: Int,
        channelId: String,
        title: String,
        body: String,
    ): Boolean {
        if (!hasPermission(context)) return false
        registerChannels(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_ojas)
            .setContentTitle(title)
            .setContentText(body)
            .setColor(0xFF007AFF.toInt())
            .setAutoCancel(true)
            .setContentIntent(pending)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(id, notif)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun syncPeriodicSchedule(context: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<OjasDigestWorker>(3, TimeUnit.HOURS).build()
        wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}

class OjasDigestWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val prefs = PreferencesStore(applicationContext)
        val settings = prefs.settingsFlow.first()
        if (!settings.notificationsEnabled) return Result.success()

        val now = LocalTime.now()
        if (IndianFormat.isWithinQuietHours(now.hour, now.minute, settings.quietHours)) {
            return Result.success()
        }

        when (now.hour) {
            in 7..10 -> OjasNotificationManager.showNotification(
                context = applicationContext,
                id = 1001,
                channelId = OjasNotificationManager.CHANNEL_DIGEST,
                title = "Good morning · Ojas",
                body = "Your calm daily rhythm is ready. Check Today's Top 3.",
            )
            in 14..16 -> OjasNotificationManager.showNotification(
                context = applicationContext,
                id = 1002,
                channelId = OjasNotificationManager.CHANNEL_HYDRATION,
                title = "Pause for water · Ojas",
                body = "Daily target: ${settings.hydrationTarget} glasses. One glass resets focus.",
            )
            in 20..21 -> OjasNotificationManager.showNotification(
                context = applicationContext,
                id = 1003,
                channelId = OjasNotificationManager.CHANNEL_DIGEST,
                title = "Close the day gently · Ojas",
                body = "Capture one quiet line or Three Good Things before rest.",
            )
        }
        return Result.success()
    }
}
