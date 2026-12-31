package com.example.myloveapp.care

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.myloveapp.cycle.CycleReconcileWorker

class ScheduleRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val request = OneTimeWorkRequestBuilder<CareReconcileWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork("care-reconcile", ExistingWorkPolicy.REPLACE, request)
        val cycle = OneTimeWorkRequestBuilder<CycleReconcileWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork("cycle-reconcile", ExistingWorkPolicy.REPLACE, cycle)
    }
}
