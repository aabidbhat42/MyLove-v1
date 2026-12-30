package com.example.myloveapp.quran

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class QuranAudioStatus(
    val surah: Int? = null,
    val ayah: Int? = null,
    val playing: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val repeatAyah: Boolean = false,
    val message: String? = null
)

@Singleton
class QuranAudioEngine @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context,
    private val repository: QuranRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _status = MutableStateFlow(QuranAudioStatus())
    val status: StateFlow<QuranAudioStatus> = _status.asStateFlow()
    private var catalog: QuranAudioCatalog? = null
    private var ayahCounts: Map<Int, Int> = emptyMap()
    private var player: MediaPlayer? = null
    private var progressJob: Job? = null
    private var resumeAfterInterruption = false
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(playbackAttributes())
        .setOnAudioFocusChangeListener { change -> onFocusChanged(change) }
        .build()

    fun play(surah: Int, ayah: Int) {
        scope.launch { playNow(surah, ayah) }
    }

    fun pause() {
        pauseInternal(clearResume = true)
    }

    private fun pauseInternal(clearResume: Boolean) {
        player?.takeIf { it.isPlaying }?.pause()
        if (clearResume) resumeAfterInterruption = false
        publish(playing = false)
    }

    fun resume() {
        val current = player ?: return
        if (!requestFocus()) return
        current.start()
        publish(playing = true, message = null)
        watchProgress()
    }

    fun toggle(surah: Int, ayah: Int) {
        val status = _status.value
        if (status.surah == surah && status.ayah == ayah && player != null) {
            if (status.playing) pause() else resume()
        } else {
            play(surah, ayah)
        }
    }

    fun next() {
        val status = _status.value
        val surah = status.surah ?: return
        val ayah = status.ayah ?: return
        val following = QuranAudioIndex.next(surah, ayah, ::countFor)
        if (following == null) {
            pause()
            return
        }
        play(following.first, following.second)
    }

    fun previous() {
        val status = _status.value
        val surah = status.surah ?: return
        val ayah = status.ayah ?: return
        val earlier = QuranAudioIndex.previous(surah, ayah, ::countFor) ?: return
        play(earlier.first, earlier.second)
    }

    fun seekTo(positionMs: Int) {
        val current = player ?: return
        val duration = current.duration.coerceAtLeast(0)
        val target = positionMs.coerceIn(0, duration)
        current.seekTo(target)
        publish(positionMs = target, durationMs = duration)
    }

    fun setRepeatAyah(enabled: Boolean) {
        _status.value = _status.value.copy(repeatAyah = enabled)
    }

    private suspend fun playNow(surah: Int, ayah: Int) {
        ensureCounts()
        _status.value = _status.value.copy(surah = surah, ayah = ayah, playing = false, message = null)
        val file = try {
            withContext(Dispatchers.IO) { cachedFile(surah, ayah) }
        } catch (failed: Exception) {
            publish(playing = false, message = failed.message ?: "The audio could not be played.")
            return
        }
        if (!requestFocus()) {
            publish(playing = false, message = "Another app is using the audio.")
            return
        }
        startPlayer(file)
    }

    private fun startPlayer(file: File) {
        progressJob?.cancel()
        player?.release()
        val created = MediaPlayer()
        created.setAudioAttributes(playbackAttributes())
        created.setDataSource(context, Uri.fromFile(file))
        created.setOnPreparedListener { ready ->
            ready.start()
            publish(playing = true, positionMs = 0, durationMs = ready.duration, message = null)
            watchProgress()
        }
        created.setOnCompletionListener {
            if (_status.value.repeatAyah) {
                it.seekTo(0)
                it.start()
                publish(playing = true, positionMs = 0)
            } else {
                next()
            }
        }
        created.setOnErrorListener { _, _, _ ->
            publish(playing = false, message = "Playback stopped because the audio file could not be read.")
            true
        }
        created.prepareAsync()
        player = created
    }

    private fun cachedFile(surah: Int, ayah: Int): File {
        val slice = loadCatalog().slice(surah, ayah)
            ?: throw IllegalStateException("This ayah has no audio in the licensed ClearQuran recording.")
        val directory = File(context.cacheDir, "quran-audio").apply { mkdirs() }
        val target = File(directory, "$surah-$ayah.mp3")
        if (target.isFile && target.length() > 0L) return target
        val compressed = readRange(QuranAudioIndex.SOURCE_URL, slice.offset, slice.compressedSize)
        val audio = ZipDeflate.inflate(compressed)
        val temporary = File(directory, "$surah-$ayah.part")
        temporary.writeBytes(audio)
        if (!temporary.renameTo(target)) {
            target.writeBytes(audio)
            temporary.delete()
        }
        return target
    }

    private fun readRange(url: String, offset: Long, size: Int): ByteArray {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Range", "bytes=$offset-${offset + size - 1}")
            connectTimeout = 15000
            readTimeout = 20000
        }
        try {
            val body = connection.inputStream.use { it.readBytes() }
            if (!acceptRangedBytes(connection.responseCode, body.size, size)) {
                throw IllegalStateException("The audio download was incomplete.")
            }
            return body
        } finally {
            connection.disconnect()
        }
    }

    private fun loadCatalog(): QuranAudioCatalog {
        catalog?.let { return it }
        val lines = context.assets.open("quran/clearquran-audio-index.txt")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readLines() }
        return QuranAudioIndex.parse(lines).also { catalog = it }
    }

    private suspend fun ensureCounts() {
        if (ayahCounts.isNotEmpty()) return
        ayahCounts = repository.catalog().surahs.associate { it.number to it.ayahCount }
    }

    private fun countFor(surah: Int): Int = ayahCounts[surah] ?: 0

    private fun requestFocus(): Boolean {
        return audioManager.requestAudioFocus(focusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    private fun onFocusChanged(change: Int) {
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                resumeAfterInterruption = _status.value.playing
                pauseInternal(clearResume = false)
            }
            AudioManager.AUDIOFOCUS_GAIN -> if (resumeAfterInterruption) resume()
        }
    }

    private fun watchProgress() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (_status.value.playing) {
                val current = player
                if (current != null) {
                    publish(positionMs = current.currentPosition, durationMs = current.duration)
                }
                kotlinx.coroutines.delay(500)
            }
        }
    }

    private fun publish(
        playing: Boolean = _status.value.playing,
        positionMs: Int = _status.value.positionMs,
        durationMs: Int = _status.value.durationMs,
        message: String? = _status.value.message
    ) {
        _status.value = _status.value.copy(
            playing = playing,
            positionMs = positionMs,
            durationMs = durationMs,
            message = message
        )
    }

    private fun playbackAttributes(): AudioAttributes {
        return AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
    }
}
