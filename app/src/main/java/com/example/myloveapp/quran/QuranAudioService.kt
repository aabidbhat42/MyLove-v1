package com.example.myloveapp.quran

import android.app.Notification
import android.content.pm.ServiceInfo
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class QuranAudioService : android.app.Service() {
    @Inject lateinit var engine: QuranAudioEngine
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var watch: Job? = null
    private lateinit var session: MediaSession

    override fun onCreate() {
        super.onCreate()
        createChannel()
        session = MediaSession(this, "quran-audio").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() = engine.resume()
                override fun onPause() = engine.pause()
                override fun onSkipToNext() = engine.next()
                override fun onSkipToPrevious() = engine.previous()
                override fun onSeekTo(pos: Long) = engine.seekTo(pos.toInt())
            })
            isActive = true
        }
        foreground(QuranAudioStatus())
        watch = scope.launch {
            engine.status.collect { status ->
                session.setPlaybackState(playbackState(status))
                val manager = getSystemService(NotificationManager::class.java)
                manager.notify(NOTIFICATION_ID, notification(status))
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        foreground(engine.status.value)
        when (intent?.action) {
            ACTION_PAUSE -> engine.pause()
            ACTION_RESUME -> engine.resume()
            ACTION_NEXT -> engine.next()
            ACTION_PREVIOUS -> engine.previous()
            ACTION_PLAY -> {
                val surah = intent.getIntExtra(EXTRA_SURAH, 0)
                val ayah = intent.getIntExtra(EXTRA_AYAH, 0)
                if (surah > 0 && ayah > 0) engine.play(surah, ayah)
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        watch?.cancel()
        scope.cancel()
        session.isActive = false
        session.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?) = null

    private fun notification(status: QuranAudioStatus): Notification {
        val place = if (status.surah != null && status.ayah != null) {
            "English audio ${status.surah}:${status.ayah}"
        } else {
            "English audio"
        }
        val text = status.message ?: "Translation by Talal Itani, ClearQuran.com. Not an Arabic recitation."
        val playAction = Notification.Action.Builder(
            if (status.playing) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
            if (status.playing) "Pause" else "Play",
            pending(if (status.playing) ACTION_PAUSE else ACTION_RESUME)
        ).build()
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(place)
            .setContentText(text)
            .setOnlyAlertOnce(true)
            .setOngoing(status.playing)
            .addAction(Notification.Action.Builder(android.R.drawable.ic_media_previous, "Previous", pending(ACTION_PREVIOUS)).build())
            .addAction(playAction)
            .addAction(Notification.Action.Builder(android.R.drawable.ic_media_next, "Next", pending(ACTION_NEXT)).build())
            .setStyle(Notification.MediaStyle().setMediaSession(session.sessionToken))
            .build()
    }

    private fun foreground(status: QuranAudioStatus) {
        val notice = notification(status)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notice, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIFICATION_ID, notice)
        }
    }

    private fun pending(action: String): PendingIntent {
        val intent = Intent(this, QuranAudioService::class.java).setAction(action)
        return PendingIntent.getService(
            this,
            action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun playbackState(status: QuranAudioStatus): PlaybackState {
        val state = if (status.playing) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
        return PlaybackState.Builder()
            .setActions(
                PlaybackState.ACTION_PLAY or
                    PlaybackState.ACTION_PAUSE or
                    PlaybackState.ACTION_SKIP_TO_NEXT or
                    PlaybackState.ACTION_SKIP_TO_PREVIOUS or
                    PlaybackState.ACTION_SEEK_TO
            )
            .setState(state, status.positionMs.toLong(), 1f)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(CHANNEL_ID, "Quran audio", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "quran-audio"
        const val NOTIFICATION_ID = 42
        const val ACTION_PLAY = "com.example.myloveapp.quran.PLAY"
        const val ACTION_PAUSE = "com.example.myloveapp.quran.PAUSE"
        const val ACTION_RESUME = "com.example.myloveapp.quran.RESUME"
        const val ACTION_NEXT = "com.example.myloveapp.quran.NEXT"
        const val ACTION_PREVIOUS = "com.example.myloveapp.quran.PREVIOUS"
        const val EXTRA_SURAH = "surah"
        const val EXTRA_AYAH = "ayah"

        fun start(context: android.content.Context, action: String, surah: Int = 0, ayah: Int = 0) {
            val intent = Intent(context, QuranAudioService::class.java)
                .setAction(action)
                .putExtra(EXTRA_SURAH, surah)
                .putExtra(EXTRA_AYAH, ayah)
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
