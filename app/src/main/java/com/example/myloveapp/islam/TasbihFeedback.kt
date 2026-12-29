package com.example.myloveapp.islam

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator

interface TasbihFeedback {
    fun tap()
}

class AndroidTasbihFeedback(
    private val context: Context
) : TasbihFeedback {
    override fun tap() {
        val vibrator = context.getSystemService(Vibrator::class.java) ?: return
        if (!vibrator.hasVibrator()) return
        vibrator.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}
