package com.example.myloveapp.ai.local

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.myloveapp.data.preferences.UserPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ModelPhase {
    NOT_DOWNLOADED,
    DOWNLOADING,
    PAUSED,
    FAILED,
    VERIFYING,
    LOADING,
    READY,
    UNAVAILABLE
}

data class ModelUiState(
    val phase: ModelPhase = ModelPhase.NOT_DOWNLOADED,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = LocalModelSpec.pinned.sizeBytes,
    val message: String? = null,
    val wifiOnly: Boolean = true
)

@Singleton
class ModelController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val store: LocalModelStore,
    private val transfer: ModelTransfer,
    private val preferences: UserPreferences
) : ModelActivity {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val stop = AtomicBoolean(false)
    private var job: Job? = null
    private val _state = MutableStateFlow(readState())
    val state: StateFlow<ModelUiState> = _state.asStateFlow()
    val spec: PinnedModel = store.spec

    init {
        scope.launch {
            preferences.modelWifiOnly.collect { wifiOnly ->
                _state.update { it.copy(wifiOnly = wifiOnly) }
            }
        }
    }

    fun download() {
        if (job?.isActive == true) return
        stop.set(false)
        job = scope.launch {
            val wifiOnly = preferences.modelWifiOnly.first()
            val blocked = DownloadGate.blockReason(
                wifiOnly = wifiOnly,
                unmetered = unmetered(),
                freeBytes = store.directory.usableSpace,
                neededBytes = store.spec.sizeBytes
            )
            if (blocked != null) {
                _state.update { it.copy(phase = ModelPhase.FAILED, message = blocked, wifiOnly = wifiOnly) }
                return@launch
            }
            _state.update {
                it.copy(phase = ModelPhase.DOWNLOADING, message = null, totalBytes = store.spec.sizeBytes)
            }
            val result = transfer.download(
                spec = store.spec,
                destination = store.modelFile,
                partial = store.partialFile,
                cancelled = stop::get,
                onProgress = { done, total ->
                    _state.update { state ->
                        state.copy(phase = ModelPhase.DOWNLOADING, downloadedBytes = done, totalBytes = total)
                    }
                },
                onVerify = {
                    _state.update { state -> state.copy(phase = ModelPhase.VERIFYING) }
                }
            )
            when (result) {
                TransferResult.Complete -> {
                    store.markVerified()
                    _state.update {
                        it.copy(
                            phase = ModelPhase.READY,
                            downloadedBytes = store.spec.sizeBytes,
                            message = "Checked and stored in private app storage. Chat works offline after this."
                        )
                    }
                }
                TransferResult.Cancelled -> _state.update {
                    it.copy(phase = ModelPhase.PAUSED, message = "Paused. Download again to continue from the saved part.")
                }
                is TransferResult.Failed -> _state.update {
                    it.copy(phase = ModelPhase.FAILED, message = result.message)
                }
            }
        }
    }

    fun cancel() {
        stop.set(true)
        job?.cancel()
        _state.update { it.copy(phase = ModelPhase.PAUSED, message = "Paused. Download again to continue from the saved part.") }
    }

    fun delete() {
        stop.set(true)
        job?.cancel()
        store.deleteAll()
        _state.update {
            it.copy(
                phase = ModelPhase.NOT_DOWNLOADED,
                downloadedBytes = 0L,
                message = "The model file was deleted from this phone."
            )
        }
    }

    fun setWifiOnly(enabled: Boolean) {
        scope.launch { preferences.setModelWifiOnly(enabled) }
    }

    override fun onLoading() {
        _state.update { state ->
            if (state.phase == ModelPhase.READY || state.phase == ModelPhase.LOADING) {
                state.copy(phase = ModelPhase.LOADING, message = "Loading the model into memory.")
            } else {
                state
            }
        }
    }

    override fun onReady() {
        _state.update { it.copy(phase = ModelPhase.READY, message = "On-device model is ready. Replies stay on this phone.") }
    }

    override fun onLoadFailed(message: String) {
        _state.update { it.copy(phase = ModelPhase.UNAVAILABLE, message = message) }
    }

    private fun readState(): ModelUiState {
        val total = store.spec.sizeBytes
        return when {
            store.isReady() -> ModelUiState(ModelPhase.READY, total, total, "Stored on this phone. Offline chat is available.")
            store.hasPartial() -> ModelUiState(ModelPhase.PAUSED, store.partialFile.length(), total, "A partial download is saved.")
            else -> ModelUiState(ModelPhase.NOT_DOWNLOADED, 0L, total, null)
        }
    }

    private fun unmetered(): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }
}
