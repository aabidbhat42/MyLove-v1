package com.example.myloveapp.ai.local

import com.example.myloveapp.ai.AiError
import com.example.myloveapp.ai.AiProvider
import com.example.myloveapp.ai.AiRequest
import com.example.myloveapp.ai.AiResult
import com.example.myloveapp.ai.StreamEvent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

interface ModelActivity {
    fun onLoading()
    fun onReady()
    fun onLoadFailed(message: String)
}

class LocalAiProvider(
    private val store: LocalModelStore,
    private val generator: LocalGenerator,
    private val activity: ModelActivity
) : AiProvider {
    override val name: String = "On-device Qwen2.5 0.5B"
    override val runsOnDevice: Boolean = true
    override val isConfigured: Boolean
        get() = store.isReady()

    override suspend fun generate(request: AiRequest): AiResult {
        var text = ""
        var failure: AiError? = null
        stream(request) { event ->
            when (event) {
                is StreamEvent.Token -> text += event.text
                is StreamEvent.Done -> Unit
                is StreamEvent.Error -> failure = event.error
            }
        }
        failure?.let { return AiResult.Failure(it) }
        if (text.isBlank()) return AiResult.Failure(AiError.Provider("The on-device model returned an empty reply."))
        return AiResult.Success(text)
    }

    override suspend fun stream(request: AiRequest, onEvent: suspend (StreamEvent) -> Unit) {
        if (!store.isReady()) {
            onEvent(StreamEvent.Error(AiError.NotConfigured))
            return
        }
        val prompt = LocalPrompt.render(request)
        val tokens = Channel<String>(Channel.UNLIMITED)
        try {
            coroutineScope {
                val collect = launch {
                    for (token in tokens) onEvent(StreamEvent.Token(token))
                }
                withContext(Dispatchers.IO) {
                    coroutineContext.ensureActive()
                    if (!generator.isLoaded) {
                        activity.onLoading()
                        generator.load(store.modelFile.absolutePath)
                        activity.onReady()
                    }
                    generator.generate(prompt) { partial -> tokens.trySend(partial) }
                }
                tokens.close()
                collect.join()
            }
            onEvent(StreamEvent.Done)
        } catch (cancelled: CancellationException) {
            generator.cancel()
            throw cancelled
        } catch (interrupted: InterruptedException) {
            generator.cancel()
            throw CancellationException("Stopped.", interrupted)
        } catch (outOfMemory: OutOfMemoryError) {
            generator.close()
            val message = "This phone does not have enough free memory to run the model. Close other apps and try again."
            activity.onLoadFailed(message)
            onEvent(StreamEvent.Error(AiError.Provider(message)))
        } catch (failed: Exception) {
            val message = "The on-device model could not answer. " + (failed.message?.take(160) ?: "Try again.")
            activity.onLoadFailed(message)
            onEvent(StreamEvent.Error(AiError.Provider(message)))
        } finally {
            tokens.close()
        }
    }
}
