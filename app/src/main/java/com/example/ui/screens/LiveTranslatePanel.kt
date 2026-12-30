package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppProfileEntity
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyInfo
import com.example.util.FirebaseConfigInspector
import com.example.util.LiveUrduTranslator
import com.example.util.NetworkInspector
import com.example.util.TranslateDirection
import com.example.util.TranslateResult
import com.example.util.VoiceSpeaker
import kotlinx.coroutines.launch

private data class TranslateHistoryItem(
    val id: Long,
    val original: String,
    val translated: String,
    val direction: TranslateDirection,
    val durationMs: Long
)

private val urduQuickPhrases = listOf(
    "السلام علیکم، آپ کیسے ہیں؟",
    "میری دکان کھلی ہے، تشریف لائیں۔",
    "اس کی قیمت کتنی ہے؟",
    "براہ کرم میری مدد کریں۔"
)

private val englishQuickPhrases = listOf(
    "Assalam o Alaikum, how are you?",
    "Thank you for visiting my shop.",
    "How much does this cost?",
    "Please help me with this."
)

@Composable
fun LiveTranslatePanel(
    profile: AppProfileEntity,
    onVoiceGenderChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var direction by remember { mutableStateOf(TranslateDirection.URDU_TO_ENGLISH) }
    var inputText by remember { mutableStateOf("") }
    var lastOriginal by remember { mutableStateOf<String?>(null) }
    var lastTranslated by remember { mutableStateOf<String?>(null) }
    var lastDurationMs by remember { mutableStateOf<Long?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isOfflineError by remember { mutableStateOf(false) }
    var modelsReady by remember { mutableStateOf(false) }
    var autoSpeak by remember { mutableStateOf(true) }
    var isSpeaking by remember { mutableStateOf(false) }
    var isNetworkOnline by remember { mutableStateOf(NetworkInspector.inspect(context).isConnected) }
    val history = remember { mutableStateListOf<TranslateHistoryItem>() }
    val firebaseInfo = remember(context) { FirebaseConfigInspector.inspect(context) }

    val isFemaleVoice = profile.voiceGender == "FEMALE"

    val translator = remember(context) { LiveUrduTranslator(context) }
    val speaker = remember(context) {
        VoiceSpeaker(context) { active -> isSpeaking = active }
    }

    DisposableEffect(Unit) {
        onDispose {
            speaker.release()
            translator.release()
        }
    }

    LaunchedEffect(Unit) {
        modelsReady = translator.areModelsReady()
        isNetworkOnline = NetworkInspector.inspect(context).isConnected
    }

    fun copyToClipboard(label: String, text: String, toastMessage: String) {
        runCatching {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cb?.setPrimaryClip(ClipData.newPlainText(label, text))
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
        }
    }

    fun runTranslation(textToTranslate: String, activeDirection: TranslateDirection = direction) {
        val clean = textToTranslate.trim()
        if (clean.isEmpty()) {
            errorMessage = if (activeDirection == TranslateDirection.URDU_TO_ENGLISH) {
                "پہلے کچھ اردو میں بولیں یا لکھیں۔"
            } else {
                "Please speak or type English first."
            }
            isOfflineError = false
            return
        }
        if (isLoading) return

        isNetworkOnline = NetworkInspector.inspect(context).isConnected
        isLoading = true
        errorMessage = null
        isOfflineError = false

        scope.launch {
            val result = translator.translate(clean, activeDirection)
            isLoading = false
            when (result) {
                is TranslateResult.Success -> {
                    modelsReady = result.isOfflineModelReady
                    lastOriginal = result.originalText
                    lastTranslated = result.translatedText
                    lastDurationMs = result.durationMs
                    history.add(
                        0,
                        TranslateHistoryItem(
                            id = System.currentTimeMillis(),
                            original = result.originalText,
                            translated = result.translatedText,
                            direction = result.direction,
                            durationMs = result.durationMs
                        )
                    )
                    if (history.size > 15) {
                        history.removeAt(history.lastIndex)
                    }
                    if (autoSpeak) {
                        speaker.speak(
                            text = result.translatedText,
                            isFemale = isFemaleVoice,
                            preferUrdu = result.direction == TranslateDirection.ENGLISH_TO_URDU,
                            targetLocale = result.direction.speakerLocale
                        )
                    }
                }

                is TranslateResult.Error -> {
                    isOfflineError = result.isOffline
                    errorMessage = result.message
                    if (result.isOffline) {
                        Toast.makeText(context, "Internet nahi chal raha", Toast.LENGTH_LONG).show()
                    }
                }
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
                inputText = spoken
                runTranslation(spoken, direction)
            } else {
                Toast.makeText(
                    context,
                    "آواز سنائی نہیں دی، دوبارہ بولیں۔",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun launchMic() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, direction.speechLanguageTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, direction.speechLanguageTag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, direction.micPrompt)
        }
        runCatching {
            speechLauncher.launch(intent)
        }.onFailure {
            Toast.makeText(
                context,
                "اس فون میں مائیک کی سروس دستیاب نہیں ہے۔ نیچے لکھ کر ترجمہ کریں۔",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchMic()
        } else {
            Toast.makeText(
                context,
                "بولنے کے لیے مائیک کی اجازت دیں۔ (Mic permission needed)",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Real Translator Status Header (NO Sample Mode!)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, EmeraldAccent.copy(alpha = 0.55f), RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = EmeraldContainer.copy(alpha = 0.55f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Real Live Translator Active",
                    tint = EmeraldAccent,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "اصلی اردو ↔ انگریزی مترجم (Real Live Translator)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldAccent
                    )
                    Text(
                        text = when {
                            modelsReady -> "Offline Ready ✓ • 1 سیکنڈ سے کم میں ترجمہ"
                            isNetworkOnline -> "پہلی بار انٹرنیٹ سے ماڈل آئے گا، پھر آف لائن بھی تیز چلے گا"
                            else -> "Internet nahi chal raha • پہلی بار ماڈل کے لیے انٹرنیٹ چاہیے"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Offline Banner right at the top when phone internet is OFF and models aren't downloaded
        AnimatedVisibility(visible = !isNetworkOnline && !modelsReady) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, CoralAlert.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .testTag("translate_offline_banner"),
                shape = RoundedCornerShape(16.dp),
                color = CoralContainer.copy(alpha = 0.85f)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WifiOff,
                        contentDescription = "No internet",
                        tint = CoralAlert,
                        modifier = Modifier.size(26.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Internet nahi chal raha",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CoralAlert
                        )
                        Text(
                            text = "انٹرنیٹ نہیں چل رہا۔ Wi-Fi یا موبائل ڈیٹا آن کر کے دوبارہ چیک کریں۔",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = {
                            isNetworkOnline = NetworkInspector.inspect(context).isConnected
                            Toast.makeText(
                                context,
                                if (isNetworkOnline) "انٹرنیٹ چل رہا ہے ✓" else "Internet nahi chal raha",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.testTag("translate_recheck_net_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Recheck internet",
                            tint = CoralAlert
                        )
                    }
                }
            }
        }

        // BIG Language Direction Buttons + Swap Button
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = ObsidianCard
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "زبان منتخب کریں (Choose Direction)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldBright
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            direction = TranslateDirection.URDU_TO_ENGLISH
                            errorMessage = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (direction == TranslateDirection.URDU_TO_ENGLISH) GoldBright else ObsidianDeep,
                            contentColor = if (direction == TranslateDirection.URDU_TO_ENGLISH) ObsidianDeep else MaterialTheme.colorScheme.onBackground
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 60.dp)
                            .testTag("translate_mode_ur_to_en")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "اردو → انگلش",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                            Text(
                                text = "Urdu to English",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = SkyContainer,
                        modifier = Modifier.border(1.dp, SkyInfo.copy(alpha = 0.6f), CircleShape)
                    ) {
                        IconButton(
                            onClick = {
                                direction = direction.swapped()
                                val prevTranslated = lastTranslated
                                if (!prevTranslated.isNullOrBlank()) {
                                    inputText = prevTranslated
                                }
                                errorMessage = null
                            },
                            modifier = Modifier.testTag("translate_swap_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Swap languages",
                                tint = SkyInfo
                            )
                        }
                    }

                    Button(
                        onClick = {
                            direction = TranslateDirection.ENGLISH_TO_URDU
                            errorMessage = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (direction == TranslateDirection.ENGLISH_TO_URDU) EmeraldAccent else ObsidianDeep,
                            contentColor = if (direction == TranslateDirection.ENGLISH_TO_URDU) ObsidianDeep else MaterialTheme.colorScheme.onBackground
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 60.dp)
                            .testTag("translate_mode_en_to_ur")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "انگلش → اردو",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                            Text(
                                text = "English to Urdu",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Voice gender + Auto-Speak controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !isFemaleVoice,
                            onClick = { onVoiceGenderChange("MALE") },
                            label = { Text("مردانہ آواز") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldBright
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("translate_male_voice_chip")
                        )
                        FilterChip(
                            selected = isFemaleVoice,
                            onClick = { onVoiceGenderChange("FEMALE") },
                            label = { Text("زنانہ آواز") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = EmeraldAccent
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("translate_female_voice_chip")
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "خود سنیں",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Switch(
                            checked = autoSpeak,
                            onCheckedChange = { autoSpeak = it },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = EmeraldAccent.copy(alpha = 0.7f),
                                checkedThumbColor = Color.White
                            ),
                            modifier = Modifier.testTag("translate_auto_speak_switch")
                        )
                    }
                }
            }
        }

        // HUGE Primary Microphone Button
        Button(
            onClick = {
                isNetworkOnline = NetworkInspector.inspect(context).isConnected
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            },
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (direction == TranslateDirection.URDU_TO_ENGLISH) GoldBright else EmeraldAccent,
                contentColor = ObsidianDeep
            ),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .testTag("translate_big_mic_button")
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ObsidianDeep.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Speak with microphone",
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = if (direction == TranslateDirection.URDU_TO_ENGLISH) {
                        "مائیک دبائیں اور اردو میں بولیں"
                    } else {
                        "مائیک دبائیں اور English بولیں"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                )
                Text(
                    text = if (direction == TranslateDirection.URDU_TO_ENGLISH) {
                        "آپ بولیں گے، ایپ فوراً انگریزی ترجمہ سنائے گی"
                    } else {
                        "Speak English — instant Urdu translation & voice"
                    },
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        // Typing Box + Big Translate Button
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = ObsidianCard
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = {
                        inputText = it
                        errorMessage = null
                    },
                    label = { Text(direction.urduTitle) },
                    placeholder = { Text(direction.inputHint) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldBright,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianDeep,
                        unfocusedContainerColor = ObsidianDeep
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("translate_text_input")
                )

                // Quick phrases for one-tap testing
                val quickPhrases = if (direction == TranslateDirection.URDU_TO_ENGLISH) {
                    urduQuickPhrases
                } else {
                    englishQuickPhrases
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickPhrases) { phrase ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                inputText = phrase
                                runTranslation(phrase, direction)
                            },
                            label = { Text(phrase, maxLines = 1) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { runTranslation(inputText, direction) },
                        enabled = !isLoading && inputText.isNotBlank(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .testTag("translate_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ترجمہ کریں (Translate)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    if (inputText.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                inputText = ""
                                errorMessage = null
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .heightIn(min = 56.dp)
                                .testTag("translate_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Clear text"
                            )
                        }
                    }
                }
            }
        }

        // Loading State — EXACT text requested: "Soch raha hai..."
        AnimatedVisibility(visible = isLoading) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, GoldBright.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                    .testTag("translate_loading_card"),
                shape = RoundedCornerShape(18.dp),
                color = GoldContainer.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = GoldBright,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Soch raha hai...",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = GoldBright
                        )
                        Text(
                            text = if (!modelsReady) "پہلی بار زبان ماڈل ڈاؤن لوڈ ہو رہا ہے…" else "سوچ رہا ہے… بس 1–2 سیکنڈ!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // Error State — shows "Internet nahi chal raha" when offline
        if (!errorMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, CoralAlert.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                    .testTag("translate_error_card"),
                shape = RoundedCornerShape(18.dp),
                color = CoralContainer.copy(alpha = 0.78f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isOfflineError) Icons.Rounded.WifiOff else Icons.Rounded.CloudOff,
                            contentDescription = null,
                            tint = CoralAlert,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Button(
                        onClick = { runTranslation(inputText, direction) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralAlert,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("translate_retry_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("دوبارہ کوشش کریں (Retry)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Translation Output Card + BIG Speaker Button
        if (!lastTranslated.isNullOrBlank()) {
            val outText = lastTranslated.orEmpty()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, EmeraldAccent.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                    .testTag("translate_result_card"),
                shape = RoundedCornerShape(20.dp),
                color = ObsidianCard
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ترجمہ تیار ہے ✓",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldAccent
                        )
                        lastDurationMs?.let { ms ->
                            Text(
                                text = "${ms} ms • Real ML Kit",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                        }
                    }

                    if (!lastOriginal.isNullOrBlank()) {
                        Text(
                            text = lastOriginal.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianDeep,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                    ) {
                        Text(
                            text = outText,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 34.sp
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }

                    // BIG Speaker & Copy Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isSpeaking) {
                                    speaker.stop()
                                } else {
                                    speaker.speak(
                                        text = outText,
                                        isFemale = isFemaleVoice,
                                        preferUrdu = direction == TranslateDirection.ENGLISH_TO_URDU,
                                        targetLocale = direction.speakerLocale
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSpeaking) CoralAlert else EmeraldAccent,
                                contentColor = ObsidianDeep
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .testTag("translate_big_speaker_button")
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isSpeaking) "Stop speaker" else "Listen with speaker",
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isSpeaking) "بند کریں (Stop)" else "اسپیکر سے سنیں (Listen)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                copyToClipboard("Translation", outText, "ترجمہ کاپی ہو گیا! ✓")
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .heightIn(min = 56.dp)
                                .testTag("translate_copy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy translation"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("کاپی")
                        }
                    }
                }
            }
        }

        // Recent Translation History
        if (history.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = ObsidianCard
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "پچھلے ترجمے (History)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldBright
                        )
                        IconButton(
                            onClick = { history.clear() },
                            modifier = Modifier.testTag("translate_clear_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Clear history",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    history.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianDeep)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.direction.shortLabel} • ${item.durationMs}ms",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldAccent
                                )
                                Text(
                                    text = item.original,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = item.translated,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                            IconButton(
                                onClick = {
                                    speaker.speak(
                                        text = item.translated,
                                        isFemale = isFemaleVoice,
                                        preferUrdu = item.direction == TranslateDirection.ENGLISH_TO_URDU,
                                        targetLocale = item.direction.speakerLocale
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Play history translation",
                                    tint = EmeraldAccent
                                )
                            }
                        }
                    }
                }
            }
        }

        // Clear Firebase Config Card (exact google-services.json location!)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (firebaseInfo.isConfigured) EmeraldAccent.copy(alpha = 0.6f)
                    else AmberWarning.copy(alpha = 0.6f),
                    RoundedCornerShape(20.dp)
                )
                .testTag("firebase_config_card"),
            shape = RoundedCornerShape(20.dp),
            color = if (firebaseInfo.isConfigured) {
                EmeraldContainer.copy(alpha = 0.35f)
            } else {
                AmberContainer.copy(alpha = 0.4f)
            }
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (firebaseInfo.isConfigured) Icons.Rounded.CheckCircle else Icons.Rounded.FolderOpen,
                        contentDescription = "Firebase config location",
                        tint = if (firebaseInfo.isConfigured) EmeraldAccent else AmberWarning,
                        modifier = Modifier.size(26.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (firebaseInfo.isConfigured) {
                                "Firebase جڑا ہوا ہے ✓ (${firebaseInfo.projectId})"
                            } else {
                                "Firebase فائل کہاں ڈالیں؟ (google-services.json)"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (firebaseInfo.isConfigured) EmeraldAccent else AmberWarning
                        )
                        Text(
                            text = if (firebaseInfo.isConfigured) {
                                "آپ کی google-services.json فائل مل گئی ہے۔"
                            } else {
                                "یہ Live Translate ابھی بھی بغیر Firebase کے اصلی کام کر رہا ہے۔ باقی کلاؤڈ AI ٹولز کے لیے نیچے دی گئی جگہ پر فائل رکھیں:"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                // Exact File Path Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianDeep,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "فائل کی جگہ (Folder Path):",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = firebaseInfo.expectedPath,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(
                                    "Firebase Path",
                                    firebaseInfo.expectedPath,
                                    "Path کاپی ہو گیا: app/google-services.json"
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("copy_firebase_path_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("کاپی")
                        }
                    }
                }

                // Package Name Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianDeep,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ایپ Package Name (Firebase میں یہی لکھیں):",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = firebaseInfo.packageName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = SkyInfo
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(
                                    "Package Name",
                                    firebaseInfo.packageName,
                                    "Package Name کاپی ہو گیا ✓"
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("copy_package_name_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("کاپی")
                        }
                    }
                }

                Text(
                    text = "آسان طریقہ:\n" +
                        "1. Firebase Console میں جائیں اور نیا Android App بنائیں۔\n" +
                        "2. Package name میں اوپر والا نام پیسٹ کریں اور google-services.json ڈاؤن لوڈ کریں۔\n" +
                        "3. اس فائل کو سیدھا app/google-services.json کے نام سے رکھ دیں۔",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}
