package com.example.myloveapp.care

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class ScheduleRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val request = OneTimeWorkRequestBuilder<CareReconcileWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork("care-reconcile", ExistingWorkPolicy.REPLACE, request)
    }
}
