package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PhonelinkErase
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import com.example.data.local.AppProfileEntity
import com.example.data.local.UdharEntry
import com.example.data.model.FeatureActionType
import com.example.data.model.FeatureItem
import com.example.ui.viewmodel.UdharSummary
import com.example.ui.components.CapabilityBadge
import com.example.ui.components.FirebaseSampleBanner
import com.example.ui.components.NoticeCallout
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
import com.example.util.ExternalIntents
import com.example.util.NetworkSnapshot
import com.example.util.PhotoAnalysisSummary
import com.example.util.PhotoInspector
import com.example.util.VoiceSpeaker
import java.util.Locale

@Composable
fun FeatureDetailScreen(
    feature: FeatureItem,
    profile: AppProfileEntity,
    networkSnapshot: NetworkSnapshot,
    udharEntries: List<UdharEntry>,
    udharSummary: UdharSummary,
    attachedBitmap: Bitmap?,
    outputText: String?,
    errorText: String?,
    isLoading: Boolean,
    onBack: () -> Unit,
    onBitmapPicked: (Bitmap?) -> Unit,
    onRunPrompt: (String, FeatureItem, Boolean) -> Unit,
    onRefreshNetwork: () -> Unit,
    onAddUdhar: (String, String, Double, String) -> Unit,
    onToggleUdharSettled: (UdharEntry) -> Unit,
    onDeleteUdhar: (Long) -> Unit,
    onSaveOwnerPin: (String) -> Unit,
    onClearOwnerPin: () -> Unit,
    onSetOwnerMode: (Boolean) -> Unit,
    onVoiceGenderChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    if (feature.actionType == FeatureActionType.AI_TEAM_MEETING) {
        AiTeamMeetingScreen(
            onEndCall = onBack,
            modifier = modifier
        )
        return
    }

    if (feature.actionType == FeatureActionType.REAL_GAME_MAKER) {
        RealGameMakerScreen(
            onBack = onBack,
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var promptText by remember(feature.id) { mutableStateOf("") }
    var destinationText by remember { mutableStateOf("") }
    var isSpeaking by remember { mutableStateOf(false) }
    var showAddUdharDialog by remember { mutableStateOf(false) }
    var photoInfo by remember(attachedBitmap) { mutableStateOf<PhotoAnalysisSummary?>(null) }
    val udharDateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }
    val isFemale = profile.voiceGender == "FEMALE"

    LaunchedEffect(attachedBitmap) {
        photoInfo = if (attachedBitmap != null) {
            PhotoInspector.inspect(attachedBitmap)
        } else {
            null
        }
    }

    val speaker = remember {
        VoiceSpeaker(context) { active -> isSpeaking = active }
    }
    DisposableEffect(Unit) {
        onDispose { speaker.release() }
    }

    // Zero-permission Photo Picker decoded off the main thread with safe downsampling (max 1024px)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    decodeSampledBitmap(context, uri, maxDimPx = 1024)
                }
                if (decoded != null) {
                    onBitmapPicked(decoded)
                    Toast.makeText(
                        context,
                        "تصویر منتخب ہو گئی! (Photo ready)",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        "تصویر نہیں کھل سکی۔ کوئی اور تصویر منتخب کریں۔",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            onBitmapPicked(bitmap)
            Toast.makeText(
                context,
                "کیمرہ تصویر آ گئی! (Camera photo captured)",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { cameraLauncher.launch(null) }.onFailure {
                Toast.makeText(
                    context,
                    "کیمرہ دستیاب نہیں ہے۔ گیلری سے تصویر چنیں۔",
                    Toast.LENGTH_LONG
                ).show()
            }
        } else {
            Toast.makeText(
                context,
                "کیمرہ کی اجازت نہیں ملی۔ گیلری سے تصویر منتخب کریں۔",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                promptText = if (promptText.isBlank()) spoken else "$promptText $spoken"
            } else {
                Toast.makeText(context, "آواز نہیں سنی گئی۔ دوبارہ بولیں۔", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "اب بولیں • Speak your prompt")
            }
            runCatching { speechLauncher.launch(intent) }.onFailure {
                Toast.makeText(
                    context,
                    "وائس سروس دستیاب نہیں ہے۔ ٹائپ کر کے لکھیں۔",
                    Toast.LENGTH_LONG
                ).show()
            }
        } else {
            Toast.makeText(
                context,
                "مائیک کی اجازت درکار ہے۔ (Mic permission needed)",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard,
                modifier = Modifier.border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("feature_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Home",
                        tint = GoldBright
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "#${feature.number} • ${feature.title}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    text = feature.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Summary Card with large real photo
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(feature.imageRes)
                } else {
                    null
                }
                val headerImageRequest = remember(feature.imageRes, context) {
                    ImageRequest.Builder(context)
                        .data(feature.imageRes)
                        .size(720, 405)
                        .allowRgb565(true)
                        .crossfade(false)
                        .build()
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianCard
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .background(ObsidianDeep)
                        ) {
                            AsyncImage(
                                model = headerImageRequest,
                                contentDescription = feature.title,
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Transparent,
                                            0.6f to Color.Transparent,
                                            1.0f to ObsidianCard.copy(alpha = 0.92f)
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                CapabilityBadge(capability = feature.capability)
                            }
                        }
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = feature.creditCostNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = feature.detailDescription,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Special Notice / Medical Disclaimer / Hardware Limit Callout
            feature.specialNotice?.let { notice ->
                item {
                    NoticeCallout(
                        text = notice,
                        isWarning = true
                    )
                }
            }

            // Render Action Specific Section
            when (feature.actionType) {
                FeatureActionType.NETWORK_CHECK -> {
                    item {
                        NetworkDiagnosticsCard(
                            snapshot = networkSnapshot,
                            onRefresh = onRefreshNetwork
                        )
                    }
                }

                FeatureActionType.MAGNETIC_METER -> {
                    item { MagneticMeterPanel() }
                }

                FeatureActionType.EARTHQUAKE_SENSOR -> {
                    item { EarthquakeSensorPanel() }
                }

                FeatureActionType.UDHAR_BOOK -> {
                    item {
                        UdharSummaryHeader(
                            summary = udharSummary,
                            onAddClick = { showAddUdharDialog = true }
                        )
                    }
                    if (udharEntries.isEmpty()) {
                        item { UdharEmptyCard() }
                    } else {
                        items(udharEntries, key = { "udhar_${it.id}" }, contentType = { "udhar_entry" }) { entry ->
                            UdharEntryCard(
                                entry = entry,
                                dateFormat = udharDateFormat,
                                onToggleSettled = onToggleUdharSettled,
                                onDeleteEntry = onDeleteUdhar
                            )
                        }
                    }
                }

                FeatureActionType.OWNER_LOCK -> {
                    item {
                        OwnerLockPanel(
                            profile = profile,
                            onSavePin = onSaveOwnerPin,
                            onClearPin = onClearOwnerPin,
                            onSetOwnerMode = onSetOwnerMode
                        )
                    }
                }

                FeatureActionType.MAPS_ROUTE -> {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
                            shape = RoundedCornerShape(18.dp),
                            color = ObsidianCard
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = destinationText,
                                    onValueChange = { destinationText = it },
                                    label = { Text("Destination (optional)") },
                                    placeholder = { Text("e.g., Saddar Karachi or Mall Road Lahore") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { ExternalIntents.openMapsTraffic(context, destinationText) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("open_maps_route_button")
                                ) {
                                    Icon(Icons.Rounded.Map, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Open Live Maps & Alternate Route")
                                }
                            }
                        }
                    }
                }

                FeatureActionType.EMERGENCY_ALERT -> {
                    item {
                        EmergencyDialCard(
                            onDial = { number -> ExternalIntents.dialNumber(context, number) }
                        )
                    }
                }

                FeatureActionType.FIND_MOBILE -> {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
                            shape = RoundedCornerShape(18.dp),
                            color = ObsidianCard
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "How to locate a missing Android phone",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "1. Open Google Find My Device and sign in with the Google account on the lost phone.\n2. If the phone is online with Location enabled, you can ring, lock, or locate it.\n3. If it is offline or switched off, contact your mobile network provider to block the IMEI.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { ExternalIntents.openFindMyDevice(context) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("open_find_my_device_button")
                                ) {
                                    Icon(Icons.Rounded.PhonelinkErase, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Open Google Find My Device")
                                }
                            }
                        }
                    }
                }

                FeatureActionType.HARDWARE_GUIDE -> {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CoralAlert.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
                            shape = RoundedCornerShape(18.dp),
                            color = CoralContainer.copy(alpha = 0.35f)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Hardware,
                                    contentDescription = null,
                                    tint = CoralAlert,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = stringResource(R.string.hardware_limit_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "Because this app values honesty and safety, it will never display fake sensor readings, simulated X-rays, invented gold signals, or fake lie percentages. Please use real certified hardware or licensed professionals for this task.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                FeatureActionType.LIVE_TRANSLATE -> {
                    item {
                        LiveTranslatePanel(
                            profile = profile,
                            onVoiceGenderChange = onVoiceGenderChange
                        )
                    }
                }

                FeatureActionType.AI_TEAM_MEETING,
                FeatureActionType.REAL_GAME_MAKER -> Unit

                FeatureActionType.GAME_STUDIO,
                FeatureActionType.PHOTO_AI,
                FeatureActionType.PROMPT_AI,
                FeatureActionType.AUDIO_AI -> {
                    if (feature.actionType == FeatureActionType.GAME_STUDIO) {
                        item { ImtiazCityGamePanel() }
                    }
                    item { FirebaseSampleBanner() }

                    if (feature.actionType == FeatureActionType.PHOTO_AI) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
                                shape = RoundedCornerShape(18.dp),
                                color = ObsidianCard
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (attachedBitmap != null) {
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            Image(
                                                bitmap = attachedBitmap.asImageBitmap(),
                                                contentDescription = "Selected photo preview",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(4f / 3f)
                                                    .clip(RoundedCornerShape(14.dp))
                                            )
                                            Surface(
                                                shape = CircleShape,
                                                color = ObsidianDeep.copy(alpha = 0.85f),
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(8.dp)
                                            ) {
                                                IconButton(
                                                    onClick = { onBitmapPicked(null) },
                                                    modifier = Modifier.testTag("remove_photo_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Remove photo",
                                                        tint = CoralAlert
                                                    )
                                                }
                                            }
                                        }
                                        photoInfo?.let { info ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(EmeraldContainer.copy(alpha = 0.72f))
                                                    .border(1.dp, EmeraldAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Live Photo Check: ${info.toDisplayLine()}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = EmeraldAccent
                                                )
                                            }
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(140.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(MaterialTheme.colorScheme.surface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PhotoLibrary,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(34.dp)
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "Attach a photo using Gallery or Camera",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("pick_photo_button")
                                        ) {
                                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(stringResource(R.string.pick_photo))
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("open_camera_button")
                                        ) {
                                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(stringResource(R.string.take_photo))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
                            shape = RoundedCornerShape(18.dp),
                            color = ObsidianCard
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = promptText,
                                    onValueChange = { promptText = it },
                                    label = { Text("Your Prompt or Details") },
                                    placeholder = { Text(feature.promptHint.ifBlank { "Describe what you need…" }) },
                                    minLines = 3,
                                    maxLines = 6,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = ObsidianBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("feature_prompt_input")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .heightIn(min = 52.dp)
                                            .testTag("feature_mic_prompt_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Mic,
                                            contentDescription = "Speak prompt",
                                            tint = GoldBright
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            onRunPrompt(
                                                promptText.ifBlank { feature.promptHint.ifBlank { feature.title } },
                                                feature,
                                                attachedBitmap != null
                                            )
                                        },
                                        enabled = !isLoading,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .testTag("feature_run_button")
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("جواب بن رہا ہے…")
                                        } else {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                if (feature.actionType == FeatureActionType.PHOTO_AI) stringResource(R.string.analyze_with_ai)
                                                else stringResource(R.string.run_prompt)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!errorText.isNullOrBlank()) {
                        item {
                            NoticeCallout(text = errorText, isWarning = true)
                        }
                    }

                    if (!outputText.isNullOrBlank()) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, EmeraldAccent.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                                shape = RoundedCornerShape(18.dp),
                                color = ObsidianCard
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Output • Sample Mode",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = EmeraldAccent
                                        )
                                        IconButton(
                                            onClick = {
                                                if (isSpeaking) speaker.stop()
                                                else speaker.speak(outputText, isFemale = isFemale)
                                            },
                                            modifier = Modifier.testTag("feature_speak_output_button")
                                        ) {
                                            Icon(
                                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = if (isSpeaking) "Stop reading" else "Read aloud",
                                                tint = EmeraldAccent
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = outputText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    item {
                        NoticeCallout(
                            text = "یہ ٹول ہوم اسکرین کے بٹن سے براہِ راست کھلتا ہے۔ واپس جانے کے لیے اوپر Back بٹن دبائیں۔",
                            isWarning = false
                        )
                    }
                }
            }
        }
    }

    if (showAddUdharDialog) {
        AddUdharDialog(
            onDismiss = { showAddUdharDialog = false },
            onSave = { name, phone, amount, note ->
                onAddUdhar(name, phone, amount, note)
                showAddUdharDialog = false
            }
        )
    }
}

private fun decodeSampledBitmap(
    context: android.content.Context,
    uri: android.net.Uri,
    maxDimPx: Int
): Bitmap? = runCatching {
    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, boundsOpts)
    }
    var sampleSize = 1
    while (boundsOpts.outHeight / sampleSize > maxDimPx || boundsOpts.outWidth / sampleSize > maxDimPx) {
        sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.RGB_565
    }
    context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOpts)
    }
}.getOrNull()

@Composable
private fun NetworkDiagnosticsCard(
    snapshot: NetworkSnapshot,
    onRefresh: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SkyInfo.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(SkyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NetworkCheck,
                            contentDescription = "Network check",
                            tint = SkyInfo
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = snapshot.qualityLabel,
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (snapshot.isConnected) EmeraldAccent else CoralAlert
                        )
                        Text(
                            text = "${snapshot.transportLabel} • ${if (snapshot.isMetered) "Metered" else "Unmetered"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("refresh_network_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh network check",
                        tint = SkyInfo
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricBox(
                    label = "Downlink Est.",
                    value = "${String.format(Locale.US, "%.1f", snapshot.downMbpsEstimate)} Mbps",
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "Uplink Est.",
                    value = "${String.format(Locale.US, "%.1f", snapshot.upMbpsEstimate)} Mbps",
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "These readings come directly from Android NetworkCapabilities. Walk to different rooms and tap refresh to see where your signal is faster or slower.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun EmergencyDialCard(onDial: (String) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CoralAlert.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Emergency, contentDescription = null, tint = CoralAlert)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Emergency Quick Dial (Pakistan)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "In case of fire, smoke, injury, or immediate danger, evacuate first and dial emergency services directly:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            EmergencyDialButton("Rescue 1122", "1122", onDial)
            EmergencyDialButton("Fire Brigade 16", "16", onDial)
            EmergencyDialButton("Police 15", "15", onDial)
            NoticeCallout(
                text = "Smartphone cameras cannot replace certified smoke or carbon monoxide detectors for continuous 24/7 fire protection.",
                isWarning = true
            )
        }
    }
}

@Composable
private fun EmergencyDialButton(label: String, number: String, onDial: (String) -> Unit) {
    Button(
        onClick = { onDial(number) },
        colors = ButtonDefaults.buttonColors(
            containerColor = CoralContainer,
            contentColor = CoralAlert
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .testTag("dial_$number")
    ) {
        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
    }
}
