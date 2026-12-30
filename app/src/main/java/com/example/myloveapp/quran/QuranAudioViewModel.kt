package com.example.myloveapp.quran

import android.content.Context
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class QuranAudioViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val engine: QuranAudioEngine
) : ViewModel() {
    val status: StateFlow<QuranAudioStatus> = engine.status

    fun toggle(surah: Int, ayah: Int) {
        val current = engine.status.value
        if (current.surah == surah && current.ayah == ayah && current.playing) {
            engine.pause()
            return
        }
        if (current.surah == surah && current.ayah == ayah) {
            QuranAudioService.start(context, QuranAudioService.ACTION_RESUME)
            return
        }
        QuranAudioService.start(context, QuranAudioService.ACTION_PLAY, surah, ayah)
    }

    fun next() = engine.next()
    fun previous() = engine.previous()
    fun seekTo(positionMs: Int) = engine.seekTo(positionMs)
    fun setRepeat(enabled: Boolean) = engine.setRepeatAyah(enabled)
}
