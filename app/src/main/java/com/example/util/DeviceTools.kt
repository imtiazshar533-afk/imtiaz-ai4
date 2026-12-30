package com.example.util

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import java.util.Locale

data class NetworkSnapshot(
    val isConnected: Boolean,
    val transportLabel: String,
    val downMbpsEstimate: Double,
    val upMbpsEstimate: Double,
    val isMetered: Boolean,
    val qualityLabel: String,
    val measuredAtMillis: Long = System.currentTimeMillis()
)

object NetworkInspector {
    fun inspect(context: Context): NetworkSnapshot = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return@runCatching NetworkSnapshot(false, "Unavailable", 0.0, 0.0, false, "No Data")
        val network = cm.activeNetwork
            ?: return@runCatching NetworkSnapshot(false, "Disconnected", 0.0, 0.0, false, "Offline")
        val caps = cm.getNetworkCapabilities(network)
            ?: return@runCatching NetworkSnapshot(false, "No Capabilities", 0.0, 0.0, false, "Offline")

        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val transport = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            else -> "Other"
        }
        val downMbps = (caps.linkDownstreamBandwidthKbps / 1000.0).coerceAtLeast(0.0)
        val upMbps = (caps.linkUpstreamBandwidthKbps / 1000.0).coerceAtLeast(0.0)
        val metered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)

        val quality = when {
            !hasInternet -> "No Internet"
            downMbps >= 40 -> "Very Fast"
            downMbps >= 15 -> "Fast"
            downMbps >= 5 -> "Good"
            downMbps > 0 -> "Slow"
            else -> "Connected (Unknown Speed)"
        }

        NetworkSnapshot(
            isConnected = hasInternet,
            transportLabel = transport,
            downMbpsEstimate = downMbps,
            upMbpsEstimate = upMbps,
            isMetered = metered,
            qualityLabel = quality
        )
    }.getOrElse {
        NetworkSnapshot(false, "Unavailable", 0.0, 0.0, false, "Check Failed")
    }
}

class VoiceSpeaker(context: Context, private val onStateChange: (Boolean) -> Unit = {}) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ready = false
    private var initializing = false
    private var released = false

    private data class PendingSpeech(
        val text: String,
        val isFemale: Boolean,
        val preferUrdu: Boolean,
        val targetLocale: Locale?
    )
    private var pendingSpeech: PendingSpeech? = null

    private fun ensureInitialized() {
        if (ready || initializing || released) return
        initializing = true
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                initializing = false
                if (released) {
                    tts?.shutdown()
                    tts = null
                    return@TextToSpeech
                }
                if (status == TextToSpeech.SUCCESS) {
                    ready = true
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            mainHandler.post { if (!released) onStateChange(true) }
                        }

                        override fun onDone(utteranceId: String?) {
                            mainHandler.post { if (!released) onStateChange(false) }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post { if (!released) onStateChange(false) }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            mainHandler.post { if (!released) onStateChange(false) }
                        }
                    })
                    val queued = pendingSpeech
                    pendingSpeech = null
                    if (queued != null) {
                        mainHandler.post {
                            speakInternal(queued.text, queued.isFemale, queued.preferUrdu, queued.targetLocale)
                        }
                    }
                } else {
                    pendingSpeech = null
                    mainHandler.post { if (!released) onStateChange(false) }
                }
            }
        }.onFailure {
            initializing = false
            pendingSpeech = null
            mainHandler.post { if (!released) onStateChange(false) }
        }
    }

    fun speak(
        text: String,
        isFemale: Boolean,
        preferUrdu: Boolean = false,
        targetLocale: Locale? = null
    ) {
        if (released || text.isBlank()) return
        if (!ready) {
            pendingSpeech = PendingSpeech(text, isFemale, preferUrdu, targetLocale)
            onStateChange(true)
            ensureInitialized()
            return
        }
        speakInternal(text, isFemale, preferUrdu, targetLocale)
    }

    private fun speakInternal(
        text: String,
        isFemale: Boolean,
        preferUrdu: Boolean,
        targetLocale: Locale?
    ) {
        val engine = tts ?: return
        runCatching {
            val urduRegex = Regex("[\\u0600-\\u06FF]")
            val locale = targetLocale ?: if (preferUrdu || urduRegex.containsMatchIn(text)) {
                Locale.forLanguageTag("ur-PK")
            } else {
                Locale.US
            }
            val langResult = engine.setLanguage(locale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.US)
            }

            engine.setPitch(if (isFemale) 1.22f else 0.82f)
            engine.setSpeechRate(if (isFemale) 1.0f else 0.94f)

            val cleanText = text.replace(Regex("[•\\[\\]]"), " ")
            onStateChange(true)
            engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "imtiaz_ai_tts")
        }.onFailure {
            onStateChange(false)
        }
    }

    fun stop() {
        pendingSpeech = null
        runCatching { tts?.stop() }
        onStateChange(false)
    }

    fun release() {
        released = true
        pendingSpeech = null
        mainHandler.removeCallbacksAndMessages(null)
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ready = false
    }
}

object ExternalIntents {
    fun openMapsTraffic(context: Context, destination: String = "") {
        val uri = if (destination.isBlank()) {
            Uri.parse("geo:0,0?q=traffic+nearby")
        } else {
            Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${Uri.encode(destination)}&travelmode=driving")
        }
        val opened = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.isSuccess
        if (!opened) {
            Toast.makeText(
                context,
                "میپس ایپ نہیں ملی۔ انٹرنیٹ یا Google Maps چیک کریں۔",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun dialNumber(context: Context, number: String) {
        val opened = runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.isSuccess
        if (!opened) {
            Toast.makeText(
                context,
                "ڈائلر نہیں کھل سکا۔ براہِ راست $number ڈائل کریں۔",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun openFindMyDevice(context: Context) {
        val opened = runCatching {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/android/find")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.isSuccess
        if (!opened) {
            Toast.makeText(
                context,
                "براؤزر نہیں کھل سکا۔ google.com/android/find کھولیں۔",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun openWebSearch(context: Context, query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) {
            Toast.makeText(context, "پہلے کچھ لکھیں (Enter search text)", Toast.LENGTH_SHORT).show()
            return
        }
        val opened = runCatching {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=${Uri.encode(clean)}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.isSuccess
        if (!opened) {
            Toast.makeText(
                context,
                "انٹرنیٹ یا براؤزر دستیاب نہیں ہے۔",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
