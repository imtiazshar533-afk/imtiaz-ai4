package com.example.util

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class TranslateDirection(
    val sourceLangCode: String,
    val targetLangCode: String,
    val speechLanguageTag: String,
    val speakerLocale: Locale,
    val shortLabel: String,
    val urduTitle: String,
    val micPrompt: String,
    val inputHint: String
) {
    URDU_TO_ENGLISH(
        sourceLangCode = TranslateLanguage.URDU,
        targetLangCode = TranslateLanguage.ENGLISH,
        speechLanguageTag = "ur-PK",
        speakerLocale = Locale.US,
        shortLabel = "اردو → English",
        urduTitle = "اردو سے انگریزی",
        micPrompt = "اب اردو میں بولیں • Speak Urdu",
        inputHint = "یہاں اردو لکھیں یا مائیک دبائیں…"
    ),
    ENGLISH_TO_URDU(
        sourceLangCode = TranslateLanguage.ENGLISH,
        targetLangCode = TranslateLanguage.URDU,
        speechLanguageTag = "en-US",
        speakerLocale = Locale.forLanguageTag("ur-PK"),
        shortLabel = "English → اردو",
        urduTitle = "انگریزی سے اردو",
        micPrompt = "Now speak English • انگریزی بولیں",
        inputHint = "Type English here or press Mic…"
    );

    fun swapped(): TranslateDirection = when (this) {
        URDU_TO_ENGLISH -> ENGLISH_TO_URDU
        ENGLISH_TO_URDU -> URDU_TO_ENGLISH
    }
}

sealed class TranslateResult {
    data class Success(
        val originalText: String,
        val translatedText: String,
        val direction: TranslateDirection,
        val durationMs: Long,
        val isOfflineModelReady: Boolean
    ) : TranslateResult()

    data class Error(
        val message: String,
        val isOffline: Boolean
    ) : TranslateResult()
}

data class FirebaseConfigInfo(
    val isConfigured: Boolean,
    val projectId: String?,
    val packageName: String,
    val expectedPath: String = "app/google-services.json"
)

object FirebaseConfigInspector {
    fun inspect(context: Context): FirebaseConfigInfo {
        val pkg = context.packageName
        val appIdRes = context.resources.getIdentifier("google_app_id", "string", pkg)
        val projectIdRes = context.resources.getIdentifier("project_id", "string", pkg)
        val appId = if (appIdRes != 0) runCatching { context.getString(appIdRes) }.getOrNull() else null
        val projectId = if (projectIdRes != 0) runCatching { context.getString(projectIdRes) }.getOrNull() else null
        val configured = !appId.isNullOrBlank() &&
            !projectId.isNullOrBlank() &&
            projectId != "remixed-project-id"
        return FirebaseConfigInfo(
            isConfigured = configured,
            projectId = projectId?.takeIf { it.isNotBlank() },
            packageName = pkg
        )
    }
}

/**
 * Real, standalone on-device Urdu <-> English translator powered by Google ML Kit Translation.
 * Works without Firebase or an API key. Needs internet only once to download the Urdu pack;
 * afterwards translations finish in under 1 second even completely offline.
 */
class LiveUrduTranslator(context: Context) {
    private val appContext = context.applicationContext
    private val modelManager = RemoteModelManager.getInstance()
    private val urduModel = TranslateRemoteModel.Builder(TranslateLanguage.URDU).build()
    private val englishModel = TranslateRemoteModel.Builder(TranslateLanguage.ENGLISH).build()

    private val urToEn: Translator by lazy {
        Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.URDU)
                .setTargetLanguage(TranslateLanguage.ENGLISH)
                .build()
        )
    }

    private val enToUr: Translator by lazy {
        Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(TranslateLanguage.URDU)
                .build()
        )
    }

    private var released = false

    suspend fun areModelsReady(): Boolean = runCatching {
        val urduReady = modelManager.isModelDownloaded(urduModel).awaitResult()
        val engReady = modelManager.isModelDownloaded(englishModel).awaitResult()
        urduReady && engReady
    }.getOrDefault(false)

    suspend fun translate(
        rawText: String,
        direction: TranslateDirection
    ): TranslateResult {
        val clean = rawText.trim()
        if (clean.isEmpty()) {
            return TranslateResult.Error("پہلے کچھ بولیں یا لکھیں۔", isOffline = false)
        }
        if (released) {
            return TranslateResult.Error("مترجم بند ہے۔ اسکرین دوبارہ کھولیں۔", isOffline = false)
        }

        val startMs = System.currentTimeMillis()
        val translator = when (direction) {
            TranslateDirection.URDU_TO_ENGLISH -> urToEn
            TranslateDirection.ENGLISH_TO_URDU -> enToUr
        }

        return try {
            val modelsAlreadyReady = areModelsReady()
            if (!modelsAlreadyReady) {
                val net = NetworkInspector.inspect(appContext)
                if (!net.isConnected) {
                    return TranslateResult.Error(
                        message = "Internet nahi chal raha\n(انٹرنیٹ نہیں چل رہا — پہلی بار اردو/انگریزی ماڈل ڈاؤن لوڈ کرنے کے لیے انٹرنیٹ چلائیں)",
                        isOffline = true
                    )
                }
                val conditions = DownloadConditions.Builder().build()
                withTimeout(60_000L) {
                    translator.downloadModelIfNeeded(conditions).awaitResult()
                }
            }

            val translated = withTimeout(10_000L) {
                translator.translate(clean).awaitResult()
            }.trim()

            if (translated.isBlank()) {
                return TranslateResult.Error(
                    message = "ترجمہ خالی آیا۔ براہِ کرم جملہ دوبارہ بولیں یا لکھیں۔",
                    isOffline = false
                )
            }

            TranslateResult.Success(
                originalText = clean,
                translatedText = translated,
                direction = direction,
                durationMs = (System.currentTimeMillis() - startMs).coerceAtLeast(1L),
                isOfflineModelReady = true
            )
        } catch (e: TimeoutCancellationException) {
            val net = NetworkInspector.inspect(appContext)
            if (!net.isConnected) {
                TranslateResult.Error(
                    message = "Internet nahi chal raha\n(انٹرنیٹ بند ہو گیا یا بہت سست ہے)",
                    isOffline = true
                )
            } else {
                TranslateResult.Error(
                    message = "انٹرنیٹ سست ہے یا ماڈل ڈاؤن لوڈ میں وقت لگا۔ دوبارہ کوشش کریں۔",
                    isOffline = false
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty().lowercase(Locale.US)
            val looksOffline = e is IOException ||
                !NetworkInspector.inspect(appContext).isConnected ||
                "network" in msg ||
                "internet" in msg ||
                "unable to resolve host" in msg ||
                "download" in msg ||
                "offline" in msg ||
                "failed to connect" in msg

            if (looksOffline) {
                TranslateResult.Error(
                    message = "Internet nahi chal raha\n(انٹرنیٹ نہیں چل رہا — کنکشن چیک کریں اور دوبارہ دبائیں)",
                    isOffline = true
                )
            } else {
                TranslateResult.Error(
                    message = "ترجمہ مکمل نہیں ہو سکا۔ دوبارہ کوشش کریں۔\n(${e.localizedMessage ?: "Translate error"})",
                    isOffline = false
                )
            }
        }
    }

    fun release() {
        released = true
        runCatching { urToEn.close() }
        runCatching { enToUr.close() }
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { error ->
        if (cont.isActive) cont.resumeWithException(error)
    }
    addOnCanceledListener {
        if (cont.isActive) cont.cancel()
    }
}
