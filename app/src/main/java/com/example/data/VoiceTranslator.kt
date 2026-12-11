package com.example.data

import android.util.Base64
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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
import kotlinx.coroutines.withTimeout

class VoiceTranslator {
    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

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
        block: suspend (GenerativeModel) -> T,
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

    suspend fun translateVoiceNote(audioDataUri: String, targetLanguage: String): Result<String> {
        return try {
            val base64Part = audioDataUri.substringAfter("base64,", "")
            require(base64Part.isNotEmpty()) { "Voice audio data is missing." }
            val audioBytes = Base64.decode(base64Part, Base64.DEFAULT)
            require(audioBytes.isNotEmpty()) { "Voice audio is empty." }

            val langLabel = if (targetLanguage.equals("Urdu", ignoreCase = true)) {
                "Urdu (اردو script ONLY — strictly NO Hindi, NO Devanagari)"
            } else {
                "English ONLY"
            }

            val prompt = content {
                inlineData(audioBytes, "audio/mp4")
                text(
                    "Listen carefully to this voice message. Transcribe what is spoken and translate it accurately into $langLabel. " +
                        "Never output Hindi or Devanagari script. " +
                        "Respond cleanly in 2 short lines:\nHeard: <original spoken words>\n$targetLanguage: <natural translation>"
                )
            }

            val resultText = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { buffer.append(it) }
                }
                buffer.toString().trim()
            }
            if (resultText.isBlank()) {
                Result.failure(IllegalStateException("Could not translate empty voice response."))
            } else {
                Result.success(resultText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Voice translation timed out", e)
            Result.failure(IllegalStateException("Voice translation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Voice translation failed", e)
            Result.failure(e)
        }
    }

    suspend fun translateVoiceNoteEnglishAndUrdu(audioDataUri: String): Result<String> {
        return try {
            val base64Part = audioDataUri.substringAfter("base64,", "")
            require(base64Part.isNotEmpty()) { "Voice audio data is missing." }
            val audioBytes = Base64.decode(base64Part, Base64.DEFAULT)
            require(audioBytes.isNotEmpty()) { "Voice audio is empty." }

            val prompt = content {
                inlineData(audioBytes, "audio/mp4")
                text(
                    "Listen carefully to this voice message. Convert and translate its exact meaning ONLY into English and Urdu. " +
                        "CRITICAL RULES:\n" +
                        "1. Output ONLY English and Urdu (اردو script).\n" +
                        "2. NEVER include Hindi, NEVER use Devanagari characters (अ-ह), and NEVER mention Hindi.\n" +
                        "3. Respond cleanly in exactly this format:\n" +
                        "English: <clear English meaning>\n" +
                        "Urdu (اردو): <natural Urdu meaning in Urdu script>"
                )
            }

            val resultText = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { buffer.append(it) }
                }
                buffer.toString().trim()
            }
            if (resultText.isBlank()) {
                Result.failure(IllegalStateException("Could not translate empty voice response."))
            } else {
                Result.success(resultText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Bilingual voice translation timed out", e)
            Result.failure(IllegalStateException("Voice translation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Bilingual voice translation failed", e)
            Result.failure(e)
        }
    }

    suspend fun transcribeVoiceNote(audioDataUri: String): Result<String> {
        return try {
            val base64Part = audioDataUri.substringAfter("base64,", "")
            require(base64Part.isNotEmpty()) { "Voice audio data is missing." }
            val audioBytes = Base64.decode(base64Part, Base64.DEFAULT)
            require(audioBytes.isNotEmpty()) { "Voice audio is empty." }

            val prompt = content {
                inlineData(audioBytes, "audio/mp4")
                text(
                    "Transcribe what is spoken in this voice message accurately in its original language. " +
                        "Return only the clean transcript text without extra labels."
                )
            }

            val resultText = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { buffer.append(it) }
                }
                buffer.toString().trim()
            }
            if (resultText.isBlank()) {
                Result.failure(IllegalStateException("No speech detected in voice message."))
            } else {
                Result.success(resultText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Voice transcription timed out", e)
            Result.failure(IllegalStateException("Voice transcription timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Voice transcription failed", e)
            Result.failure(e)
        }
    }

    suspend fun translateTextMessage(text: String, targetLanguage: String): Result<String> {
        return try {
            val clean = text.trim()
            require(clean.isNotEmpty()) { "Message text is empty." }
            val langLabel = if (targetLanguage.equals("Urdu", ignoreCase = true)) {
                "Urdu (اردو script ONLY — strictly NO Hindi)"
            } else {
                "English ONLY"
            }
            val prompt = content {
                text("Translate the following message cleanly into $langLabel. Never use Hindi or Devanagari script. Return only the translated text:\n$clean")
            }
            val resultText = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { buffer.append(it) }
                }
                buffer.toString().trim()
            }
            if (resultText.isBlank()) {
                Result.failure(IllegalStateException("Translation returned empty output."))
            } else {
                Result.success(resultText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Text translation timed out", e)
            Result.failure(IllegalStateException("Translation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Text translation failed", e)
            Result.failure(e)
        }
    }

    private companion object {
        const val TAG = "VoiceTranslator"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded",
        )
    }
}
