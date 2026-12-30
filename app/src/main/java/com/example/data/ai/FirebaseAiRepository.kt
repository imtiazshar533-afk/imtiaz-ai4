package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.FeatureItem
import com.example.data.model.TeamMeetingAgent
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "FirebaseAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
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
    "deadline exceeded",
)

/**
 * Live Gemini AI repository powered by Firebase AI Logic (`Firebase.ai`) and App Check.
 * Uses `gemini-4-hydrogen` (`ThinkingLevel.LOW`) with automatic split-timeout failover
 * to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`) on transient errors only.
 */
class FirebaseAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = true

    private val systemPromptText = """
        You are Imtiaz AI, a fast, helpful, honest multilingual assistant created for Imtiaz Shar.
        - Match the user's language naturally (Urdu script, Roman Urdu, Hindi, or English). Keep Urdu clear, warm, and easy to read on mobile.
        - If the user asks for a movie, film, drama, or story, write a rich cinematic screenplay with a title, characters, Act 1 / Act 2 / Act 3, and Scene 1 through Scene 8 with dialogues and camera shots.
        - If the user asks about a game, provide an actionable real-world design plan (controls, vehicles, physics, camera, save system).
        - For health, medical, electrical, veterinary, or legal topics, give practical preparation tips and clearly advise consulting a qualified doctor, electrician, vet, or licensed professional.
        - Never invent sensor readings, X-rays, underground gold signals, lie detector percentages, or guaranteed money claims. Be truthful and concise.
    """.trimIndent()

    private fun createModel(modelName: String, level: ThinkingLevel, systemText: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
                maxOutputTokens = 4096
            },
            systemInstruction = content("system") { text(systemText) }
        )

    private val primaryModel by lazy {
        createModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPromptText)
    }

    private val fallbackModel by lazy {
        createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPromptText)
    }

    private val teamMeetingSystemText = """
        You are participating in Imtiaz Shar's monthly AI Team Meeting video call in simple spoken Urdu.
        Reply as the requested team agent in 2 to 3 short, natural, energetic Urdu sentences (pure Urdu script, easy for Android TextToSpeech to speak aloud, no markdown, no bullet symbols, no emojis).
    """.trimIndent()

    private val teamPrimaryModel by lazy {
        createModel(PRIMARY_MODEL, ThinkingLevel.LOW, teamMeetingSystemText)
    }

    private val teamFallbackModel by lazy {
        createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, teamMeetingSystemText)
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
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun buildFeaturePrompt(
        prompt: String,
        feature: FeatureItem?,
        hasAttachedPhoto: Boolean
    ): String {
        val clean = prompt.trim().ifEmpty {
            if (hasAttachedPhoto) "Analyze this photo carefully in simple Urdu and English." else "Give me a helpful response."
        }
        return if (feature != null) {
            """
            Feature #${feature.number}: ${feature.title} (${feature.subtitle})
            Task guidance: ${feature.detailDescription}
            User request: $clean
            """.trimIndent()
        } else {
            clean
        }
    }

    private fun buildContent(
        prompt: String,
        feature: FeatureItem?,
        hasAttachedPhoto: Boolean,
        attachedBitmap: Bitmap?
    ): Content {
        val fullText = buildFeaturePrompt(prompt, feature, hasAttachedPhoto || attachedBitmap != null)
        return content {
            if (attachedBitmap != null) {
                image(attachedBitmap)
            }
            text(fullText)
        }
    }

    override suspend fun generateReply(
        prompt: String,
        feature: FeatureItem?,
        hasAttachedPhoto: Boolean,
        attachedBitmap: Bitmap?
    ): String {
        val payload = buildContent(prompt, feature, hasAttachedPhoto, attachedBitmap)
        val response = runWithFallback { model ->
            model.generateContent(payload)
        }
        val text = response.text?.trim().orEmpty()
        if (text.isEmpty()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }
        return text
    }

    override fun generateReplyStream(
        prompt: String,
        feature: FeatureItem?,
        hasAttachedPhoto: Boolean,
        attachedBitmap: Bitmap?
    ): Flow<String> = flow {
        val payload = buildContent(prompt, feature, hasAttachedPhoto, attachedBitmap)
        val accumulated = StringBuilder()
        runWithFallback { model ->
            accumulated.clear()
            model.generateContentStream(payload).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }
    }

    /** Generates a short, spoken-Urdu reply for one specific AI Team Meeting agent. */
    suspend fun generateAgentReply(agent: TeamMeetingAgent, topic: String): String {
        val cleanTopic = topic.trim().ifEmpty { "ماہانہ منصوبہ" }
        val promptText = """
            You are ${agent.name} (${agent.role} - ${agent.roleUrdu}).
            Owner Imtiaz Shar just said in the team meeting: "$cleanTopic".
            Respond directly to Imtiaz Shar from your specific role in 2 short, practical Urdu sentences.
        """.trimIndent()
        val response = runWithFallback(
            primary = teamPrimaryModel,
            fallback = teamFallbackModel
        ) { model ->
            model.generateContent(promptText)
        }
        val text = response.text?.trim().orEmpty()
        if (text.isEmpty()) {
            throw IllegalStateException("${agent.name} returned an empty response.")
        }
        return text
    }
}
