package com.example.myloveapp.memories

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

data class ReminderPlan(
    val id: Long,
    val title: String,
    val dateLabel: String,
    val month: Int,
    val day: Int,
    val annual: Boolean,
    val daysBefore: Int,
    val triggerAtMillis: Long
)

object ReminderWork {
    private const val CHANNEL = "memory-dates"
    const val KEY_ID = "id"
    const val KEY_TITLE = "title"
    const val KEY_DATE = "date"
    const val KEY_MONTH = "month"
    const val KEY_DAY = "day"
    const val KEY_ANNUAL = "annual"
    const val KEY_BEFORE = "before"

    fun enqueue(context: Context, plan: ReminderPlan) {
        val delay = plan.triggerAtMillis - System.currentTimeMillis()
        if (delay <= 0L) {
            cancel(context, plan.id)
            return
        }
        val data = Data.Builder()
            .putLong(KEY_ID, plan.id)
            .putString(KEY_TITLE, plan.title)
            .putString(KEY_DATE, plan.dateLabel)
            .putInt(KEY_MONTH, plan.month)
            .putInt(KEY_DAY, plan.day)
            .putBoolean(KEY_ANNUAL, plan.annual)
            .putInt(KEY_BEFORE, plan.daysBefore)
            .build()
        val request = OneTimeWorkRequestBuilder<SpecialDateReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(name(plan.id), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context, id: Long) {
        WorkManager.getInstance(context).cancelUniqueWork(name(id))
    }

    private fun name(id: Long) = "special-date-$id"
}

class SpecialDateReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val title = inputData.getString(ReminderWork.KEY_TITLE).orEmpty().ifBlank { "Special date" }
        val date = inputData.getString(ReminderWork.KEY_DATE).orEmpty()
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(CHANNEL, "Special dates", NotificationManager.IMPORTANCE_DEFAULT)
        channel.description = "Reminders you turn on for your own dates"
        manager.createNotificationChannel(channel)
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(date)
            .setAutoCancel(true)
            .build()
        manager.notify(inputData.getLong(ReminderWork.KEY_ID, 0L).toInt(), notification)
        if (inputData.getBoolean(ReminderWork.KEY_ANNUAL, false)) {
            val zone = ZoneId.systemDefault()
            val anchorYear = if (inputData.getInt(ReminderWork.KEY_MONTH, 1) == 2 && inputData.getInt(ReminderWork.KEY_DAY, 1) == 29) 2020 else 2000
            val anchor = LocalDate.of(anchorYear, inputData.getInt(ReminderWork.KEY_MONTH, 1), inputData.getInt(ReminderWork.KEY_DAY, 1))
            val next = SpecialDateRules.nextOccurrence(anchor, annual = true, today = LocalDate.now(zone).plusDays(1))
            val at = next?.let {
                SpecialDateRules.reminderAt(it, inputData.getInt(ReminderWork.KEY_BEFORE, 0), zone, ZonedDateTime.now(zone))
            }
            if (next != null && at != null) {
                ReminderWork.enqueue(
                    applicationContext,
                    ReminderPlan(
                        id = inputData.getLong(ReminderWork.KEY_ID, 0L),
                        title = title,
                        dateLabel = next.toString(),
                        month = anchor.monthValue,
                        day = anchor.dayOfMonth,
                        annual = true,
                        daysBefore = inputData.getInt(ReminderWork.KEY_BEFORE, 0),
                        triggerAtMillis = at.toInstant().toEpochMilli()
                    )
                )
            }
        }
        return Result.success()
    }

    private companion object {
        const val CHANNEL = "memory-dates"
    }
}
