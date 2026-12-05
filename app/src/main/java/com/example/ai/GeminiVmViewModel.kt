package com.example.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiVmViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class GeminiChatMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String
)

sealed interface GeminiUiState {
    data object Idle : GeminiUiState
    data object Loading : GeminiUiState
    data class Streaming(val partialText: String) : GeminiUiState
    data class Error(val message: String) : GeminiUiState
}

class GeminiVmViewModel : ViewModel() {

    private val sharedSystemInstruction = content {
        text(
            "You are the Gemini assistant running inside WinPulse VM on Android. " +
                "Give concise, helpful, practical answers for Windows commands, gaming optimization, " +
                "coding, browsing, and general questions."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val chatHistory = mutableListOf<Content>()
    private var nextMessageId = 1L

    private val _messages = MutableStateFlow(
        listOf(
            GeminiChatMessage(
                id = 0L,
                isUser = false,
                text = "Gemini is ready inside your VM. Ask anything about Windows, PowerShell, coding, or games!"
            )
        )
    )
    val messages: StateFlow<List<GeminiChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val uiState: StateFlow<GeminiUiState> = _uiState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun sendMessage(rawPrompt: String) {
        val userPrompt = rawPrompt.trim()
        if (userPrompt.isEmpty()) return
        if (_uiState.value is GeminiUiState.Loading || _uiState.value is GeminiUiState.Streaming) return

        val userMsg = GeminiChatMessage(
            id = nextMessageId++,
            isUser = true,
            text = userPrompt
        )
        _messages.value = _messages.value + userMsg
        _uiState.value = GeminiUiState.Loading

        viewModelScope.launch {
            try {
                val replyText = runWithFallback { model ->
                    val chat = model.startChat(history = chatHistory.toList())
                    val accumulatedText = StringBuilder()
                    chat.sendMessageStream(userPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulatedText.append(delta)
                            _uiState.value = GeminiUiState.Streaming(accumulatedText.toString())
                        }
                    }
                    accumulatedText.toString()
                }

                if (replyText.isNotBlank()) {
                    chatHistory.add(content("user") { text(userPrompt) })
                    chatHistory.add(content("model") { text(replyText) })
                    _messages.value = _messages.value + GeminiChatMessage(
                        id = nextMessageId++,
                        isUser = false,
                        text = replyText
                    )
                    _uiState.value = GeminiUiState.Idle
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "Received Gemini chat reply (${replyText.length} chars)")
                    }
                } else {
                    _uiState.value = GeminiUiState.Error("Gemini returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini chat timed out after fallback attempt", e)
                _uiState.value = GeminiUiState.Error("Request timed out. Check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini chat failed", e)
                _uiState.value = GeminiUiState.Error(
                    e.localizedMessage ?: "Failed to reach Gemini."
                )
            }
        }
    }

    fun clearChat() {
        chatHistory.clear()
        _messages.value = listOf(
            GeminiChatMessage(
                id = nextMessageId++,
                isUser = false,
                text = "Started a fresh Gemini conversation inside your VM."
            )
        )
        _uiState.value = GeminiUiState.Idle
    }
}
