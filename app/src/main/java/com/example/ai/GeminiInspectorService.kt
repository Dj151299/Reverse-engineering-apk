package com.example.ai

import android.util.Log
import com.example.model.AnalysisFocus
import com.example.model.AppLanguage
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

private const val TAG = "GeminiInspectorService"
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

class GeminiInspectorService {

    private val sharedSystemInstruction = content {
        text(
            "You are a mobile file, media, and Android APK security analyst. " +
                "Provide accurate, calm, educational, and security-awareness explanations based strictly on the provided metadata. " +
                "Never invent metadata that was not provided. Format clearly with concise headings and bullet points suitable for a phone screen."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = sharedSystemInstruction,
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

    suspend fun streamMetadataAnalysis(
        metadata: String,
        language: AppLanguage,
        focus: AnalysisFocus,
        onResetForAttempt: () -> Unit,
        onTextUpdate: (String) -> Unit
    ): String {
        val prompt = buildPrompt(metadata, language, focus)
        return runWithFallback { model ->
            onResetForAttempt()
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onTextUpdate(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    private fun buildPrompt(
        metadata: String,
        language: AppLanguage,
        focus: AnalysisFocus
    ): String {
        val languageInstruction = when (language) {
            AppLanguage.GUJARATI ->
                "Write the entire explanation in clear, natural Gujarati (ગુજરાતી). Keep technical identifiers like package names, permission names, SHA-256, DEX, ABI, and codec terms in English where helpful."
            AppLanguage.ENGLISH ->
                "Write the entire explanation in clear, concise English."
        }

        val focusInstruction = when (focus) {
            AnalysisFocus.OVERVIEW ->
                "Summarize: (1) What type of file this is, (2) Key technical details, (3) Notable permissions or native libraries if it is an APK (or quality/codec profile if media), and (4) Any unusual signs or safety tips."
            AnalysisFocus.SECURITY ->
                "Focus deeply on security & privacy awareness: assess permission risk combinations (if APK), native library/DEX surface, integrity verification via SHA-256, potential red flags, and practical safety recommendations before opening or installing."
            AnalysisFocus.TECHNICAL ->
                "Provide a deep technical breakdown of the file format, structural metadata, ABI/DEX architecture (if APK) or bitrate/resolution/stream profile (if media), and engineering observations."
        }

        return """
            Analyze the following extracted file/APK/media metadata for educational and security-awareness purposes.
            $languageInstruction
            $focusInstruction

            Metadata:
            $metadata
        """.trimIndent()
    }
}
