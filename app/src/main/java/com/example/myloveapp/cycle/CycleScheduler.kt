package com.example.myloveapp.cycle

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class CycleScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: CycleRepository
) {
    fun notificationsAllowed(): Boolean {
        if (Build.VERSION.SDK_INT < 33) return true
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun reconcile(): String? {
        val periods = repository.observePeriods().first()
        val stored = repository.observeProfile().first()
        if (stored == null && periods.isEmpty()) {
            CycleScheduler.KINDS.forEach { kind ->
                WorkManager.getInstance(context).cancelUniqueWork("cycle-$kind")
            }
            return null
        }
        val profile = stored ?: CycleProfileDefaults.fresh()
        val today = LocalDate.now()
        val checkIns = repository.observeCheckIns().first()
        val assessment = CycleIntelligence.assess(
            periods,
            today,
            profile.typicalCycleLength,
            repository.observeSymptoms().first(),
            repository.observeMoods().first(),
            checkIns
        )
        val plans = CycleReminderPlanner.plans(today, assessment, profile, checkIns.any { it.date == today })
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        KINDS.forEach { kind ->
            val plan = plans.firstOrNull { it.kind == kind }
            val at = plan?.let { zoned(it.date, it.minuteOfDay, zone) }
            schedule(kind, plan != null && notificationsAllowed(), at, now, profile.reminderWording)
        }
        return if (!notificationsAllowed() && profile.remindersEnabled) {
            "Cycle reminders are saved, but notifications are off for this app."
        } else {
            null
        }
    }

    private fun zoned(date: LocalDate, minuteOfDay: Int, zone: ZoneId): ZonedDateTime {
        return date.atStartOfDay(zone).plusMinutes(minuteOfDay.toLong())
    }

    private fun schedule(kind: String, enabled: Boolean, at: ZonedDateTime?, now: ZonedDateTime, wording: String) {
        val name = "cycle-$kind"
        if (!enabled || at == null || !at.isAfter(now.plusMinutes(1))) {
            WorkManager.getInstance(context).cancelUniqueWork(name)
            return
        }
        val delay = at.toInstant().toEpochMilli() - now.toInstant().toEpochMilli()
        val data = androidx.work.Data.Builder()
            .putString(KEY_BODY, wording.ifBlank { "Open MyLove for a private reminder." })
            .build()
        val request = OneTimeWorkRequestBuilder<CycleReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
    }

    companion object {
        val KINDS = listOf("period", "log", "check-in", "medication")
        const val CHANNEL = "cycle-private"
        const val KEY_BODY = "body"
    }
}

object CycleProfileDefaults {
    fun fresh() = com.example.myloveapp.data.entity.CycleProfile()
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface CycleEntryPoint {
    fun cycleScheduler(): CycleScheduler
}

class CycleReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val body = inputData.getString(CycleScheduler.KEY_BODY).orEmpty().ifBlank { "Open MyLove for a private reminder." }
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(CycleScheduler.CHANNEL, "Private reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
            lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
            description = "Generic reminders. Details stay inside the app."
        }
        manager.createNotificationChannel(channel)
        val publicVersion = NotificationCompat.Builder(applicationContext, CycleScheduler.CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("MyLove")
            .setContentText("Private reminder")
            .build()
        val notification = NotificationCompat.Builder(applicationContext, CycleScheduler.CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("MyLove")
            .setContentText(body)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .setAutoCancel(true)
            .build()
        manager.notify(body.hashCode(), notification)
        EntryPointAccessors.fromApplication(applicationContext, CycleEntryPoint::class.java).cycleScheduler().reconcile()
        return Result.success()
    }
}

class CycleReconcileWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        EntryPointAccessors.fromApplication(applicationContext, CycleEntryPoint::class.java).cycleScheduler().reconcile()
        return Result.success()
    }
}
