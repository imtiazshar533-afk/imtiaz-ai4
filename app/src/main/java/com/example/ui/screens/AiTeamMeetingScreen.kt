package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import android.util.Log
import com.example.R
import com.example.data.ai.FirebaseAiRepository
import com.example.data.cloud.GoogleSignInButton
import com.example.data.cloud.TeamMeetingChatRecord
import com.example.data.cloud.TeamMeetingCloudRepository
import com.example.data.model.TeamMeetingAgent
import com.example.data.model.TeamMeetingCatalog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume

private val SpeakingBlue = Color(0xFF3B82F6)
private val SpeakingBlueGlow = Color(0xFF60A5FA)

/**
 * Lightweight sequential TTS engine allowing AI agents to talk in Urdu one by one.
 */
private class MeetingVoiceEngine(context: android.content.Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ready = false
    private var released = false
    private val waiters = mutableMapOf<String, () -> Unit>()

    init {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                if (released) {
                    runCatching { tts?.shutdown() }
                    tts = null
                    return@TextToSpeech
                }
                if (status == TextToSpeech.SUCCESS) {
                    ready = true
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit
                        override fun onDone(utteranceId: String?) {
                            if (utteranceId != null) {
                                mainHandler.post { waiters.remove(utteranceId)?.invoke() }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            if (utteranceId != null) {
                                mainHandler.post { waiters.remove(utteranceId)?.invoke() }
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            if (utteranceId != null) {
                                mainHandler.post { waiters.remove(utteranceId)?.invoke() }
                            }
                        }
                    })
                }
            }
        }
    }

    suspend fun speakAndWait(text: String, pitch: Float, rate: Float): Unit {
        if (released || text.isBlank()) return
        // Wait briefly for TTS init if still starting up
        var tries = 0
        while (!ready && !released && tries < 10) {
            delay(120)
            tries++
        }
        val engine = tts
        if (!ready || engine == null || released) {
            // Smooth fallback timing so blue border visibly rotates even if emulator lacks TTS voice
            delay((text.length * 42L).coerceIn(2200L, 6500L))
            return
        }

        val uttId = "meeting_${UUID.randomUUID()}"
        val completed = withTimeoutOrNull(14_000L) {
            suspendCancellableCoroutine<Unit> { cont ->
                waiters[uttId] = {
                    if (cont.isActive) cont.resume(Unit)
                }
                cont.invokeOnCancellation {
                    waiters.remove(uttId)
                    runCatching { engine.stop() }
                }
                mainHandler.post {
                    runCatching {
                        val res = engine.setLanguage(Locale.forLanguageTag("ur-PK"))
                        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                            engine.setLanguage(Locale.US)
                        }
                        engine.setPitch(pitch)
                        engine.setSpeechRate(rate)
                        val clean = text.replace(Regex("['\"•]"), " ")
                        val speakCode = engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, uttId)
                        if (speakCode != TextToSpeech.SUCCESS) {
                            waiters.remove(uttId)?.invoke()
                        }
                    }.onFailure {
                        waiters.remove(uttId)?.invoke()
                    }
                }
            }
        }
        if (completed == null) {
            waiters.remove(uttId)
            runCatching { engine.stop() }
        }
    }

    fun stop() {
        waiters.values.toList().forEach { it.invoke() }
        waiters.clear()
        runCatching { tts?.stop() }
    }

    fun release() {
        released = true
        stop()
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { tts?.shutdown() }
        tts = null
        ready = false
    }
}

@Composable
fun AiTeamMeetingScreen(
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onEndCall() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val agents = remember { TeamMeetingCatalog.agents }

    var activeSpeakerId by remember { mutableStateOf<String?>(null) } // "owner" or agent.id
    var activeSubtitleName by remember { mutableStateOf("Meeting Ready") }
    var activeSubtitleText by remember {
        mutableStateOf("مائیک دبائیں اور اردو میں بولیں — Jarvis، Editor، Manager اور Munshi ایک ایک کر کے اردو میں جواب دیں گے۔")
    }
    var meetingTopic by remember { mutableStateOf("") }
    var ownerBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isMutedSpeaker by remember { mutableStateOf(false) }
    var isMicMuted by remember { mutableStateOf(false) }
    var callSeconds by remember { mutableIntStateOf(0) }
    var isRunningTurn by remember { mutableStateOf(false) }
    var meetingJob by remember { mutableStateOf<Job?>(null) }

    val voiceEngine = remember(context) { MeetingVoiceEngine(context) }
    val aiRepo = remember { FirebaseAiRepository() }
    val chatCloudRepo = remember(context) { TeamMeetingCloudRepository(context) }

    var currentUser by remember { mutableStateOf(runCatching { Firebase.auth.currentUser }.getOrNull()) }
    var savedChats by remember { mutableStateOf<List<TeamMeetingChatRecord>>(emptyList()) }
    var showSavedChatsDialog by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        runCatching { Firebase.auth.addAuthStateListener(listener) }
        onDispose {
            runCatching { Firebase.auth.removeAuthStateListener(listener) }
            meetingJob?.cancel()
            voiceEngine.release()
        }
    }

    LaunchedEffect(currentUser?.uid) {
        if (currentUser == null) {
            savedChats = emptyList()
            return@LaunchedEffect
        }
        runCatching {
            chatCloudRepo.observeMessages(50L).collect { list ->
                savedChats = list
            }
        }
    }

    // Live call duration timer
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            callSeconds++
        }
    }

    // Blinking REC dot animation
    val recTransition = rememberInfiniteTransition(label = "rec_blink")
    val recAlpha by recTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "rec_alpha"
    )
    val pulseScale by recTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "wave_pulse"
    )

    fun stopSpeakingTurn() {
        meetingJob?.cancel()
        meetingJob = null
        voiceEngine.stop()
        activeSpeakerId = null
        isRunningTurn = false
    }

    fun startAgentsSequence(prompt: String, selectedAgents: List<TeamMeetingAgent> = agents) {
        stopSpeakingTurn()
        val topic = prompt.trim().ifEmpty { "ماہانہ یوٹیوب ویڈیو، برانڈ ڈیلز اور بجٹ کا جائزہ" }
        meetingJob = scope.launch {
            isRunningTurn = true
            try {
                // Brief highlight on Owner first & save owner message to Firebase
                activeSpeakerId = "owner"
                activeSubtitleName = "Imtiaz Shar (Owner)"
                activeSubtitleText = topic
                if (currentUser != null) {
                    scope.launch {
                        chatCloudRepo.saveMessage(
                            speakerId = "owner",
                            speakerName = "Imtiaz Shar",
                            role = "Owner",
                            message = topic
                        )
                    }
                }
                delay(700L)

                for (agent in selectedAgents) {
                    activeSpeakerId = agent.id
                    activeSubtitleName = "${agent.name} • ${agent.role}"
                    activeSubtitleText = "${agent.name} سوچ رہا ہے… (Live Gemini AI)"

                    val reply = try {
                        aiRepo.generateAgentReply(agent, topic)
                    } catch (e: TimeoutCancellationException) {
                        Log.w("AiTeamMeeting", "${agent.name} timed out", e)
                        "جواب میں زیادہ وقت لگ گیا۔ براہِ کرم انٹرنیٹ چیک کریں۔"
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e("AiTeamMeeting", "${agent.name} AI error", e)
                        "لائیو AI ایرر (${agent.name}): ${e.localizedMessage?.take(120) ?: "Internet/App Check issue"}"
                    }

                    activeSubtitleText = reply
                    if (currentUser != null && !reply.startsWith("لائیو AI ایرر")) {
                        scope.launch {
                            chatCloudRepo.saveMessage(
                                speakerId = agent.id,
                                speakerName = agent.name,
                                role = agent.role,
                                message = reply
                            )
                        }
                    }

                    if (isMutedSpeaker) {
                        delay(2600L)
                    } else {
                        voiceEngine.speakAndWait(reply, pitch = agent.pitch, rate = agent.speechRate)
                    }
                    delay(350L)
                }

                activeSpeakerId = null
                activeSubtitleName = "سب ایجنٹس بول چکے ✓"
                activeSubtitleText = "دوبارہ مائیک دبائیں یا کسی ایک ایجنٹ کے باکس پر ٹیپ کر کے الگ سے جواب سنیں۔"
            } finally {
                isRunningTurn = false
            }
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                meetingTopic = spoken
                isMicMuted = false
                startAgentsSequence(spoken)
            } else {
                Toast.makeText(context, "آواز سنائی نہیں دی، دوبارہ بولیں۔", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun openUrduMic() {
        stopSpeakingTurn()
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "امتیاز صاحب اب اردو میں بولیں…")
        }
        runCatching {
            speechLauncher.launch(intent)
        }.onFailure {
            Toast.makeText(
                context,
                "اس فون میں مائیک سروس دستیاب نہیں۔ نیچے لکھ کر میٹنگ شروع کریں۔",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) openUrduMic()
        else Toast.makeText(context, "بولنے کے لیے مائیک کی اجازت دیں۔", Toast.LENGTH_LONG).show()
    }

    val camLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            ownerBitmap = bmp
            Toast.makeText(context, "امتیاز صاحب کا لائیو کیمرہ فوٹو لگ گیا ✓", Toast.LENGTH_SHORT).show()
        }
    }

    val camPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { camLauncher.launch(null) }.onFailure {
                Toast.makeText(context, "کیمرہ دستیاب نہیں ہے۔", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "کیمرہ کی اجازت درکار ہے۔", Toast.LENGTH_SHORT).show()
        }
    }

    val formattedTime = String.format(Locale.US, "%02d:%02d", callSeconds / 60, callSeconds % 60)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070C14))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // TOP BAR: Back + REC Monthly Team Meeting + Timer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = ObsidianCard,
                modifier = Modifier.border(1.dp, ObsidianBorder, CircleShape)
            ) {
                IconButton(
                    onClick = {
                        stopSpeakingTurn()
                        onEndCall()
                    },
                    modifier = Modifier.testTag("meeting_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF1A1015),
                modifier = Modifier
                    .border(1.dp, CoralAlert.copy(alpha = 0.65f), RoundedCornerShape(50))
                    .testTag("meeting_rec_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .alpha(recAlpha)
                            .clip(CircleShape)
                            .background(Color(0xFFFF2D55))
                    )
                    Text(
                        text = "REC  Monthly Team Meeting",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = ObsidianCard,
                modifier = Modifier.border(1.dp, ObsidianBorder, RoundedCornerShape(50))
            ) {
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
        }

        // Cloud Chat Sync Status Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (currentUser == null) {
                GoogleSignInButton(
                    label = "Sign in to Save Meeting Chats",
                    onAuthSuccess = {
                        currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                        Toast.makeText(context, "میٹنگ چیٹس اب Firebase میں سیو ہوں گی ✓", Toast.LENGTH_SHORT).show()
                    },
                    onAuthError = { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = "Firebase Chats Saved: ${savedChats.size}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldAccent
                )
                TextButton(
                    onClick = { showSavedChatsDialog = true },
                    modifier = Modifier.testTag("meeting_view_history_button")
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Saved Chats", color = GoldBright)
                }
            }
        }

        if (showSavedChatsDialog) {
            AlertDialog(
                onDismissRequest = { showSavedChatsDialog = false },
                containerColor = ObsidianCard,
                title = {
                    Text(
                        "Saved Meeting Chats (${savedChats.size})",
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    if (savedChats.isEmpty()) {
                        Text("Abhi koi meeting chat saved nahi hai.", color = Color.White)
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(savedChats.size) { idx ->
                                val rec = savedChats[idx]
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ObsidianSurface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "${rec.speakerName} (${rec.role})",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (rec.speakerId == "owner") GoldBright else SpeakingBlueGlow
                                            )
                                            Text(
                                                rec.formattedTime(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.LightGray
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            rec.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSavedChatsDialog = false }) {
                        Text("Close", color = EmeraldAccent)
                    }
                }
            )
        }

        // Scrollable video call stage so everything fits comfortably on any phone height
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            // TOP BIG VIDEO OF OWNER IMTIAZ
            item {
                val isOwnerSpeaking = activeSpeakerId == "owner"
                val ownerBorderColor by animateColorAsState(
                    targetValue = if (isOwnerSpeaking) SpeakingBlue else GoldBright.copy(alpha = 0.65f),
                    animationSpec = tween(220),
                    label = "owner_border"
                )
                val ownerRequest = remember(context) {
                    ImageRequest.Builder(context)
                        .data(R.drawable.img_feat_11_owner_1798297324334)
                        .size(720, 440)
                        .allowRgb565(true)
                        .build()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(195.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(if (isOwnerSpeaking) 3.5.dp else 1.5.dp, ownerBorderColor, RoundedCornerShape(22.dp))
                        .background(ObsidianDeep)
                        .testTag("meeting_owner_video_box")
                ) {
                    if (ownerBitmap != null) {
                        Image(
                            bitmap = ownerBitmap!!.asImageBitmap(),
                            contentDescription = "Owner Imtiaz Shar Live Camera",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AsyncImage(
                            model = ownerRequest,
                            contentDescription = "Owner Imtiaz Shar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    // Soft bottom gradient for readable labels
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Transparent,
                                    0.55f to Color.Transparent,
                                    1.0f to Color(0xCC060A12)
                                )
                            )
                    )

                    // Top-left OWNER FREE badge
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldContainer.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = "OWNER • FREE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (isOwnerSpeaking) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SpeakingBlue
                            ) {
                                Text(
                                    text = "SPEAKING",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Top-right Camera Selfie button
                    Surface(
                        shape = CircleShape,
                        color = ObsidianDeep.copy(alpha = 0.8f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    ) {
                        IconButton(
                            onClick = { camPermLauncher.launch(Manifest.permission.CAMERA) },
                            modifier = Modifier.testTag("meeting_camera_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "Capture owner camera view",
                                tint = GoldBright
                            )
                        }
                    }

                    // Bottom owner name bar
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Imtiaz Shar (Host)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = if (ownerBitmap != null) "Live Camera Preview" else "Tap camera icon for live selfie",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (isMicMuted) CoralAlert else SpeakingBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // BELOW: 2×2 GRID OF 4 AI AGENTS
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AgentVideoBox(
                            agent = agents[0],
                            isSpeaking = activeSpeakerId == agents[0].id,
                            pulseScale = pulseScale,
                            onTap = { startAgentsSequence(meetingTopic, listOf(agents[0])) },
                            modifier = Modifier.weight(1f)
                        )
                        AgentVideoBox(
                            agent = agents[1],
                            isSpeaking = activeSpeakerId == agents[1].id,
                            pulseScale = pulseScale,
                            onTap = { startAgentsSequence(meetingTopic, listOf(agents[1])) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AgentVideoBox(
                            agent = agents[2],
                            isSpeaking = activeSpeakerId == agents[2].id,
                            pulseScale = pulseScale,
                            onTap = { startAgentsSequence(meetingTopic, listOf(agents[2])) },
                            modifier = Modifier.weight(1f)
                        )
                        AgentVideoBox(
                            agent = agents[3],
                            isSpeaking = activeSpeakerId == agents[3].id,
                            pulseScale = pulseScale,
                            onTap = { startAgentsSequence(meetingTopic, listOf(agents[3])) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // LIVE SUBTITLE / TRANSCRIPT BOX
            item {
                val activeBorder = if (activeSpeakerId != null) SpeakingBlue else ObsidianBorder
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(if (activeSpeakerId != null) 2.dp else 1.dp, activeBorder, RoundedCornerShape(18.dp))
                        .testTag("meeting_subtitle_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianCard
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeSubtitleName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (activeSpeakerId != null) SpeakingBlueGlow else GoldBright
                            )
                            Text(
                                text = "Urdu Voice • Live Gemini AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldAccent
                            )
                        }
                        Text(
                            text = activeSubtitleText,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                            color = Color.White,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }

            // TYPE MESSAGE & ASK ALL 4 AGENTS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = meetingTopic,
                        onValueChange = { meetingTopic = it },
                        placeholder = { Text("میٹنگ کا موضوع لکھیں یا مائیک دبائیں…") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SpeakingBlue,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedContainerColor = ObsidianCard,
                            unfocusedContainerColor = ObsidianCard
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("meeting_topic_input")
                    )
                    Button(
                        onClick = { startAgentsSequence(meetingTopic) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SpeakingBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("meeting_send_topic_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Ask all 4 agents"
                        )
                    }
                }
            }
        }

        // BOTTOM VIDEO-CALL CONTROLS BAR (Mic / Speaker / Ask Team / Red End Call)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = ObsidianSurface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Big Speak in Urdu Mic Button
                CallControlCircle(
                    icon = Icons.Rounded.Mic,
                    label = "بولیں",
                    bg = SpeakingBlue,
                    tint = Color.White,
                    onClick = { micPermLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                    testTag = "meeting_mic_button"
                )

                // Mute/Unmute Speaker
                CallControlCircle(
                    icon = if (isMutedSpeaker) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    label = if (isMutedSpeaker) "Mute" else "آواز",
                    bg = if (isMutedSpeaker) ObsidianCard else EmeraldAccent.copy(alpha = 0.22f),
                    tint = if (isMutedSpeaker) Color.White else EmeraldAccent,
                    onClick = {
                        isMutedSpeaker = !isMutedSpeaker
                        if (isMutedSpeaker) voiceEngine.stop()
                    },
                    testTag = "meeting_speaker_toggle"
                )

                // Start / Stop 4-Agent Team Turn
                CallControlCircle(
                    icon = if (isRunningTurn) Icons.Rounded.Stop else Icons.Rounded.Groups,
                    label = if (isRunningTurn) "Stop" else "4 Agents",
                    bg = if (isRunningTurn) GoldContainer else GoldContainer.copy(alpha = 0.7f),
                    tint = GoldBright,
                    onClick = {
                        if (isRunningTurn) stopSpeakingTurn()
                        else startAgentsSequence(meetingTopic)
                    },
                    testTag = "meeting_run_all_button"
                )

                // BIG RED END CALL BUTTON
                CallControlCircle(
                    icon = Icons.Rounded.CallEnd,
                    label = "End Call",
                    bg = Color(0xFFEF4444),
                    tint = Color.White,
                    onClick = {
                        stopSpeakingTurn()
                        onEndCall()
                    },
                    testTag = "meeting_end_call_button"
                )
            }
        }
    }
}

@Composable
private fun AgentVideoBox(
    agent: TeamMeetingAgent,
    isSpeaking: Boolean,
    pulseScale: Float,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val borderColor by animateColorAsState(
        targetValue = if (isSpeaking) SpeakingBlue else ObsidianBorder,
        animationSpec = tween(220),
        label = "agent_border_${agent.id}"
    )
    val imageReq = remember(agent.avatarRes, context) {
        ImageRequest.Builder(context)
            .data(agent.avatarRes)
            .size(360, 280)
            .allowRgb565(true)
            .build()
    }

    Box(
        modifier = modifier
            .aspectRatio(1.18f)
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (isSpeaking) 3.5.dp else 1.2.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .background(ObsidianDeep)
            .clickable(onClick = onTap)
            .testTag("meeting_agent_${agent.id}")
    ) {
        AsyncImage(
            model = imageReq,
            contentDescription = "${agent.name} - ${agent.role}",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to if (isSpeaking) SpeakingBlue.copy(alpha = 0.22f) else Color.Transparent,
                        0.5f to Color.Transparent,
                        1.0f to Color(0xDD060A12)
                    )
                )
        )

        // Top speaking waveform indicator in bright blue
        if (isSpeaking) {
            Surface(
                shape = RoundedCornerShape(50),
                color = SpeakingBlue,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(7.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(Modifier.size(width = 3.dp, height = (6 + 8 * pulseScale).dp).background(Color.White, RoundedCornerShape(2.dp)))
                    Box(Modifier.size(width = 3.dp, height = (12 * pulseScale + 4).dp).background(Color.White, RoundedCornerShape(2.dp)))
                    Box(Modifier.size(width = 3.dp, height = (6 + 7 * (1f - pulseScale)).dp).background(Color.White, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "بول رہا ہے",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        color = Color.White
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(ObsidianDeep.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = agent.accentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        // Bottom Agent Name + Role
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 8.dp)
        ) {
            Text(
                text = agent.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isSpeaking) SpeakingBlueGlow else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = agent.role,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CallControlCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    bg: Color,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = bg,
            modifier = Modifier.size(56.dp)
        ) {
            IconButton(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(testTag)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1
        )
    }
}
