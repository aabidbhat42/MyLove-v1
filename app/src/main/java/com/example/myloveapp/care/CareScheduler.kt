package com.example.myloveapp.care

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.myloveapp.data.dao.CareReminderDao
import com.example.myloveapp.data.preferences.UserPreferences
import com.example.myloveapp.islam.DeviceLocationReader
import com.example.myloveapp.islam.PrayerCalculator
import com.example.myloveapp.islam.PrayerDayResult
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class CareScheduler @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context,
    private val store: CarePreferenceStore,
    private val reminders: CareReminderDao,
    private val prayers: UserPreferences,
    private val calculator: PrayerCalculator,
    private val location: DeviceLocationReader
) {
    fun notificationsAllowed(): Boolean {
        if (Build.VERSION.SDK_INT < 33) return true
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun reconcile(): String? {
        val settings = store.current()
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        if (!notificationsAllowed()) {
            cancelManaged()
            val saved = reminders.all()
            saved.forEach { cancelReminder(it.id) }
            val anyEnabled = settings.bedtime.enabled || settings.wake.enabled || settings.hydration.enabled ||
                settings.prayer.enabledNames().isNotEmpty() || saved.any { it.enabled }
            return if (anyEnabled) {
                "Notifications are off for this app, so reminders are saved but will not appear."
            } else {
                null
            }
        }
        schedulePoint("bedtime", settings.bedtime.enabled, ScheduleRules.nextWeekly(now, settings.bedtime.minutes, settings.bedtime.daysMask, settings.quiet), CareNotices.bedtime(), CHANNEL_SLEEP)
        schedulePoint("wake", settings.wake.enabled, ScheduleRules.nextWeekly(now, settings.wake.minutes, settings.wake.daysMask, settings.quiet), CareNotices.wake(), CHANNEL_SLEEP)
        val hydration = settings.hydration
        schedulePoint(
            "hydration",
            hydration.enabled,
            ScheduleRules.nextHydration(now, hydration.startMinute, hydration.endMinute, hydration.intervalHours, hydration.daysMask, settings.quiet),
            CareNotices.hydration(),
            CHANNEL_WATER
        )
        val prayerMessage = schedulePrayers(settings, now, zone)
        reminders.all().forEach { reminder ->
            schedulePoint(
                "care-${reminder.id}",
                reminder.enabled,
                ScheduleRules.nextWeekly(now, reminder.minutes, reminder.daysMask, settings.quiet),
                CareNotices.custom(reminder.title, reminder.description),
                CHANNEL_CARE
            )
        }
        return prayerMessage
    }

    private suspend fun schedulePrayers(settings: CareSettings, now: ZonedDateTime, zone: ZoneId): String? {
        val enabled = settings.prayer.enabledNames()
        ScheduleRules.PRAYERS.forEach { name ->
            if (name !in enabled) cancel(ScheduleRules.workName("prayer-$name"))
        }
        if (enabled.isEmpty()) return null
        val prayerSettings = prayers.prayerSettings.first()
        val point = if (prayerSettings.useDeviceLocation) location.lastKnown() else null
        val today = calculator.calculate(prayerSettings, point, now.toLocalDate(), zone, Locale.getDefault())
        val tomorrow = calculator.calculate(prayerSettings, point, now.toLocalDate().plusDays(1), zone, Locale.getDefault())
        if (today is PrayerDayResult.Unavailable) {
            enabled.forEach { cancel(ScheduleRules.workName("prayer-$it")) }
            return today.message
        }
        val plans = ScheduleRules.prayerPlans(
            listOf(today, tomorrow),
            enabled,
            settings.prayer.minutesBefore,
            settings.quiet,
            settings.prayer.respectQuietHours,
            now.toInstant().toEpochMilli(),
            zone
        )
        plans.forEach { plan ->
            val at = Instant.ofEpochMilli(plan.triggerAtMillis).atZone(zone)
            schedulePoint("prayer-${plan.name}", true, at, CareNotices.prayer(plan.name), CHANNEL_PRAYER)
        }
        enabled.filter { name -> plans.none { it.name == name } }.forEach { cancel(ScheduleRules.workName("prayer-$it")) }
        return null
    }

    private fun schedulePoint(kind: String, enabled: Boolean, at: ZonedDateTime?, notice: ShownNotice, channel: String) {
        val name = ScheduleRules.workName(kind)
        if (!enabled || at == null) {
            cancel(name)
            return
        }
        val delay = at.toInstant().toEpochMilli() - System.currentTimeMillis()
        if (delay <= 60_000L) {
            cancel(name)
            return
        }
        val data = Data.Builder()
            .putString(KEY_TITLE, notice.title)
            .putString(KEY_BODY, notice.body)
            .putString(KEY_CHANNEL, channel)
            .build()
        val request = OneTimeWorkRequestBuilder<RoutineWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
    }

    private fun cancelManaged() {
        listOf("bedtime", "wake", "hydration").forEach { cancel(ScheduleRules.workName(it)) }
        ScheduleRules.PRAYERS.forEach { cancel(ScheduleRules.workName("prayer-$it")) }
    }

    fun cancelReminder(id: Long) = cancel(ScheduleRules.workName("care-$id"))

    private fun cancel(name: String) {
        WorkManager.getInstance(context).cancelUniqueWork(name)
    }

    private suspend fun <T> kotlinx.coroutines.flow.Flow<T>.firstOrNull(): T? = try {
        kotlinx.coroutines.flow.first(this)
    } catch (failed: Exception) {
        null
    }

    companion object {
        const val CHANNEL_SLEEP = "sleep-routine"
        const val CHANNEL_WATER = "hydration"
        const val CHANNEL_PRAYER = "prayer-reminders"
        const val CHANNEL_CARE = "care-reminders"
        const val KEY_TITLE = "title"
        const val KEY_BODY = "body"
        const val KEY_CHANNEL = "channel"
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface CareEntryPoint {
    fun scheduler(): CareScheduler
}

class RoutineWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val title = inputData.getString(CareScheduler.KEY_TITLE).orEmpty().ifBlank { "Reminder" }
        val body = inputData.getString(CareScheduler.KEY_BODY).orEmpty()
        val channelId = inputData.getString(CareScheduler.KEY_CHANNEL) ?: CareScheduler.CHANNEL_CARE
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(channelId, channelId.replace('-', ' '), NotificationManager.IMPORTANCE_DEFAULT)
        manager.createNotificationChannel(channel)
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .build()
        manager.notify((channelId + title).hashCode(), notification)
        val scheduler = EntryPointAccessors.fromApplication(applicationContext, CareEntryPoint::class.java).scheduler()
        scheduler.reconcile()
        return Result.success()
    }
}

class CareReconcileWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        EntryPointAccessors.fromApplication(applicationContext, CareEntryPoint::class.java).scheduler().reconcile()
        return Result.success()
    }
}
