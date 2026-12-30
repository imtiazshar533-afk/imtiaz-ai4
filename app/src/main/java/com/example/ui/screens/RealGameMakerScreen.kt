package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.credentials.CredentialManager
import com.example.data.cloud.GoogleSignInButton
import com.example.data.cloud.RealGameCloudRepository
import com.example.data.cloud.signOutFromGoogle
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.NoticeCallout
import com.example.ui.components.TabTopBar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SkyInfo
import com.example.util.GameLocationTheme
import com.example.util.GameWeather
import com.example.util.RealGameCommandParser
import com.example.util.RealGameStore
import com.example.util.RealGameWorldState
import com.example.util.VoiceSpeaker
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class WorldVehicleKind { CAR, TRUCK, POLICE, BUS, BIKE }

private class WorldVehicle(
    val kind: WorldVehicleKind,
    var laneOffset: Float, // -0.68..0.68 relative to road half-width
    var z: Float,          // 0.05 (far horizon) .. 1.15 (near camera)
    var speed: Float,      // depth speed
    val bodyColor: Color,
    val comingTowardCamera: Boolean
)

private val quickGamePrompts = listOf(
    "Add Truck • ٹرک",
    "Rain • بارش",
    "Karachi Clifton • کراچی کلفٹن",
    "Police • پولیس",
    "Night • رات",
    "Murree Hills • مری پہاڑ",
    "Snow • برف",
    "Desert • صحرا",
    "Add Bus • بس",
    "Add Cars • گاڑیاں"
)

private val carPalette = listOf(
    Color(0xFF38BDF8),
    Color(0xFFF59E0B),
    Color(0xFFEF4444),
    Color(0xFF10B981),
    Color(0xFFE2E8F0)
)

@Composable
fun RealGameMakerScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember(context) { RealGameStore(context) }
    val cloudRepo = remember(context) { RealGameCloudRepository(context) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(runCatching { Firebase.auth.currentUser }.getOrNull()) }
    var cloudStatus by remember {
        mutableStateOf(
            if (currentUser != null) "Synced Ready" else "Sign in to sync"
        )
    }
    var cloudError by remember { mutableStateOf<String?>(null) }

    var world by remember {
        mutableStateOf(store.load() ?: RealGameWorldState())
    }
    var hasExistingSave by remember { mutableStateOf(store.load()?.hasMeaningfulSave() == true) }
    var isPlaying by remember { mutableStateOf(false) }
    var promptDraft by remember { mutableStateOf("") }
    var statusMessage by remember {
        mutableStateOf(
            if (hasExistingSave) {
                "آپ کی پچھلی گیم محفوظ ہے (${world.formattedSaveDate()})۔ 'Continue Game' دبائیں!"
            } else {
                "کچھ بولیں یا لکھیں — مثلاً: ٹرک، بارش، کراچی کلفٹن!"
            }
        )
    }
    var showResetConfirm by remember { mutableStateOf(false) }

    var walkLeft by remember { mutableStateOf(false) }
    var walkRight by remember { mutableStateOf(false) }
    var walkForward by remember { mutableStateOf(true) }

    var playerX by remember { mutableFloatStateOf(world.playerX) }
    var walkPhase by remember { mutableFloatStateOf(0f) }
    var roadScroll by remember { mutableFloatStateOf(0f) }
    var wheelAngle by remember { mutableFloatStateOf(0f) }
    var weatherTime by remember { mutableFloatStateOf(0f) }
    var sirenFlash by remember { mutableFloatStateOf(0f) }
    var distanceAccum by remember { mutableFloatStateOf(world.distanceMeters) }

    val vehicles = remember { mutableStateListOf<WorldVehicle>() }
    val rainSeeds = remember { List(55) { Offset(Random.nextFloat(), Random.nextFloat()) } }

    val speaker = remember(context) { VoiceSpeaker(context) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        runCatching { Firebase.auth.addAuthStateListener(listener) }
        onDispose {
            runCatching { Firebase.auth.removeAuthStateListener(listener) }
        }
    }

    fun syncCloudSave(stateToSave: RealGameWorldState) {
        if (currentUser == null) return
        cloudStatus = "Syncing…"
        cloudError = null
        scope.launch {
            val result = cloudRepo.saveGame(stateToSave)
            result.onSuccess {
                cloudStatus = "Cloud Saved ✓"
            }.onFailure { err ->
                cloudStatus = "Sync Failed"
                cloudError = err.localizedMessage?.take(120) ?: "Cloud save error"
            }
        }
    }

    fun saveNow(stateToSave: RealGameWorldState, showToast: Boolean = false) {
        val stamped = store.save(
            stateToSave.copy(
                playerX = playerX,
                distanceMeters = distanceAccum
            )
        )
        world = stamped
        hasExistingSave = true
        if (currentUser != null) {
            syncCloudSave(stamped)
        }
        if (showToast) {
            val msg = if (currentUser != null) {
                "گیم فون اور Firebase 'Geems' دونوں میں محفوظ ہو گئی ✓"
            } else {
                "گیم فون میں محفوظ ہو گئی ✓ ('Geems' Cloud ke liye Google Sign-In karein)"
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    fun persistExitAutoSave() {
        val snapshot = store.save(world.copy(playerX = playerX, distanceMeters = distanceAccum))
        if (currentUser != null) {
            CoroutineScope(Dispatchers.IO + NonCancellable).launch {
                cloudRepo.saveGame(snapshot)
            }
        }
    }

    // Sync vehicle pool to match world state counts
    fun syncVehiclesWithState(state: RealGameWorldState) {
        val desired = mutableListOf<WorldVehicleKind>()
        repeat(state.carCount) { desired.add(WorldVehicleKind.CAR) }
        repeat(state.truckCount) { desired.add(WorldVehicleKind.TRUCK) }
        repeat(state.policeCount) { desired.add(WorldVehicleKind.POLICE) }
        repeat(state.busCount) { desired.add(WorldVehicleKind.BUS) }
        repeat(state.bikeCount) { desired.add(WorldVehicleKind.BIKE) }

        // Keep existing matching kinds smoothly, add any newly requested ones immediately in mid-view!
        val kept = mutableListOf<WorldVehicle>()
        val remaining = desired.toMutableList()
        vehicles.forEach { v ->
            if (remaining.remove(v.kind)) kept.add(v)
        }
        remaining.forEachIndexed { idx, kind ->
            val laneChoices = listOf(-0.62f, -0.22f, 0.24f, 0.62f)
            val lane = laneChoices[(kept.size + idx) % laneChoices.size]
            val zStart = if (kind == WorldVehicleKind.TRUCK || kind == WorldVehicleKind.POLICE) {
                0.38f + (idx * 0.14f) % 0.35f // immediately visible!
            } else {
                0.12f + (idx * 0.22f) % 0.78f
            }
            val color = when (kind) {
                WorldVehicleKind.TRUCK -> Color(0xFF0EA5E9)
                WorldVehicleKind.POLICE -> Color(0xFF1E293B)
                WorldVehicleKind.BUS -> Color(0xFF10B981)
                WorldVehicleKind.BIKE -> Color(0xFFF97316)
                WorldVehicleKind.CAR -> carPalette.random()
            }
            kept.add(
                WorldVehicle(
                    kind = kind,
                    laneOffset = lane,
                    z = zStart,
                    speed = when (kind) {
                        WorldVehicleKind.TRUCK -> 0.19f
                        WorldVehicleKind.BUS -> 0.20f
                        WorldVehicleKind.POLICE -> 0.34f
                        WorldVehicleKind.BIKE -> 0.38f
                        WorldVehicleKind.CAR -> 0.26f + Random.nextFloat() * 0.10f
                    },
                    bodyColor = color,
                    comingTowardCamera = lane < 0f
                )
            )
        }
        vehicles.clear()
        vehicles.addAll(kept)
    }

    LaunchedEffect(Unit) {
        syncVehiclesWithState(world)
    }

    // Load saved game from Firebase 'Geems' automatically when signed in with Google
    LaunchedEffect(currentUser?.uid) {
        val uid = currentUser?.uid ?: return@LaunchedEffect
        cloudStatus = "Loading Geems…"
        cloudRepo.loadGame().onSuccess { remote ->
            if (remote != null && remote.lastSavedMillis >= world.lastSavedMillis) {
                world = store.save(remote)
                playerX = remote.playerX
                distanceAccum = remote.distanceMeters
                syncVehiclesWithState(remote)
                hasExistingSave = true
                cloudStatus = "Geems Loaded ✓"
                statusMessage = "Firebase 'Geems' سے محفوظ گیم واپس لوڈ ہو گئی (${remote.formattedSaveDate()})!"
            } else {
                // Keep local save authoritative & immediately back it up to Geems
                cloudRepo.saveGame(world.copy(playerX = playerX, distanceMeters = distanceAccum))
                cloudStatus = "Geems Synced ✓"
            }
        }.onFailure { err ->
            cloudStatus = "Sync Error"
            cloudError = err.localizedMessage?.take(120) ?: "Could not load Geems save ($uid)"
        }
    }

    // Automatic periodic cloud save to 'Geems' every 8 seconds during play
    LaunchedEffect(isPlaying, currentUser?.uid) {
        if (!isPlaying || currentUser == null) return@LaunchedEffect
        while (true) {
            delay(8_000L)
            val snapshot = store.save(world.copy(playerX = playerX, distanceMeters = distanceAccum))
            world = snapshot
            hasExistingSave = true
            cloudRepo.saveGame(snapshot).onSuccess {
                cloudStatus = "Geems Auto-Saved ✓"
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            // Auto-save to both phone and Geems on exit so game never disappears
            persistExitAutoSave()
            speaker.release()
        }
    }

    BackHandler {
        persistExitAutoSave()
        onBack()
    }

    fun applyPromptCommand(raw: String) {
        if (raw.isBlank()) return
        val outcome = RealGameCommandParser.applyPrompt(
            world.copy(playerX = playerX, distanceMeters = distanceAccum),
            raw
        )
        world = outcome.updatedState
        syncVehiclesWithState(world)
        saveNow(world, showToast = true)
        statusMessage = outcome.summaryUrdu
        promptDraft = ""
        isPlaying = true
        speaker.speak(outcome.summaryUrdu, isFemale = false, preferUrdu = true)
    }

    // 60fps 3rd-person animation loop
    LaunchedEffect(isPlaying, world.trafficSpeedMultiplier) {
        var lastNanos = 0L
        var saveTimer = 0f
        while (true) {
            withFrameNanos { frameNanos ->
                val rawDt = if (lastNanos == 0L) 0.016f else (frameNanos - lastNanos) / 1_000_000_000f
                lastNanos = frameNanos
                val dt = rawDt.coerceIn(0.001f, 0.05f)

                val moveActive = isPlaying && walkForward
                if (moveActive) {
                    walkPhase += dt * 7.5f
                    roadScroll = (roadScroll + dt * 0.85f) % 1f
                    distanceAccum += dt * 3.8f
                } else if (!isPlaying) {
                    // Gentle ambient world preview even on Continue screen!
                    walkPhase += dt * 3.2f
                    roadScroll = (roadScroll + dt * 0.35f) % 1f
                }

                if (isPlaying) {
                    if (walkLeft) playerX -= dt * 1.15f
                    if (walkRight) playerX += dt * 1.15f
                    playerX = playerX.coerceIn(-0.82f, 0.82f)
                }

                // Always drive cars & rotate wheels smoothly!
                val trafficMult = world.trafficSpeedMultiplier
                wheelAngle = (wheelAngle + dt * 8.5f * trafficMult) % (2f * PI.toFloat())
                weatherTime = (weatherTime + dt * 1.8f) % 100f
                sirenFlash = (sirenFlash + dt * 7f) % 2f

                vehicles.forEach { v ->
                    val step = v.speed * trafficMult * dt * (if (v.comingTowardCamera) 1.0f else -0.65f)
                    v.z += step
                    if (v.z > 1.12f) {
                        v.z = 0.06f
                    } else if (v.z < 0.04f) {
                        v.z = 1.05f
                    }
                }

                if (isPlaying) {
                    saveTimer += dt
                    if (saveTimer >= 5f) {
                        saveTimer = 0f
                        world = store.save(world.copy(playerX = playerX, distanceMeters = distanceAccum))
                        hasExistingSave = true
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
                applyPromptCommand(spoken)
            } else {
                Toast.makeText(context, "آواز سنائی نہیں دی، دوبارہ بولیں۔", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "بولیں: ٹرک، بارش، کراچی کلفٹن…")
            }
            runCatching { speechLauncher.launch(intent) }.onFailure {
                Toast.makeText(context, "مائیک سروس دستیاب نہیں۔ نیچے لکھ کر تبدیل کریں۔", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(context, "بولنے کے لیے مائیک کی اجازت دیں۔", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TabTopBar(
            title = "Real Game Maker",
            subtitle = "${world.location.titleEnglish} • Saved Permanently",
            onBack = {
                saveNow(world)
                onBack()
            },
            backTag = "real_game_back_button",
            trailing = {
                IconButton(
                    onClick = { saveNow(world, showToast = true) },
                    modifier = Modifier.testTag("real_game_save_icon_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = "Save Game", tint = EmeraldAccent)
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 18.dp)
        ) {
            // Save Status Banner (Permanent Phone Storage + Real Firebase Cloud Save via Google Sign-In)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldContainer.copy(alpha = 0.72f),
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, EmeraldAccent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                                Column {
                                    Text("Phone Save ✓", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldAccent)
                                    Text("Saved #${world.saveCount}", style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
                                }
                            }
                        }
                        val isCloudSignedIn = currentUser != null
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCloudSignedIn) EmeraldContainer.copy(alpha = 0.72f) else AmberContainer.copy(alpha = 0.65f),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    1.dp,
                                    if (isCloudSignedIn) EmeraldAccent.copy(alpha = 0.55f) else AmberWarning.copy(alpha = 0.5f),
                                    RoundedCornerShape(14.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCloudSignedIn) Icons.Rounded.Verified else Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    tint = if (isCloudSignedIn) EmeraldAccent else AmberWarning,
                                    modifier = Modifier.size(16.dp)
                                )
                                Column {
                                    Text(
                                        "Firebase 'Geems'",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isCloudSignedIn) EmeraldAccent else AmberWarning
                                    )
                                    Text(
                                        cloudStatus,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    if (currentUser == null) {
                        GoogleSignInButton(
                            label = "Sign in with Google for Cloud Save",
                            onAuthSuccess = {
                                currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                                cloudError = null
                                Toast.makeText(context, "Google Sign-In کامیاب! Cloud Save آن ہو گیا ✓", Toast.LENGTH_SHORT).show()
                            },
                            onAuthError = { msg ->
                                cloudError = msg
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Cloud Account: ${currentUser?.email ?: currentUser?.uid.orEmpty()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldAccent,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    signOutFromGoogle(credentialManager, scope) {
                                        currentUser = null
                                        cloudStatus = "Sign in to sync"
                                    }
                                }
                            ) {
                                Text("Sign Out", color = AmberWarning)
                            }
                        }
                    }
                    cloudError?.let { err ->
                        NoticeCallout(text = "Cloud Sync: $err", isWarning = true)
                    }
                }
            }

            // BIG 3rd-Person Low-Camera Behind-Man Game Viewport
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(2.dp, GoldBright.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                        .background(ObsidianDeep)
                        .testTag("real_game_canvas_container")
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawThirdPersonWorld(
                            state = world,
                            playerX = playerX,
                            walkPhase = walkPhase,
                            roadScroll = roadScroll,
                            wheelAngle = wheelAngle,
                            weatherTime = weatherTime,
                            sirenFlash = sirenFlash,
                            vehicles = vehicles,
                            rainSeeds = rainSeeds
                        )
                    }

                    // Top-left live HUD overlay
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xB809111B),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "${world.location.titleUrdu} • ${world.weather.titleUrdu}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    // Top-right counts HUD
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xB809111B),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "${distanceAccum.toInt()}m • 🚗${world.carCount} 🚚${world.truckCount}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    // Continue Game Overlay before pressing Start
                    if (!isPlaying) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x99060B12)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Text(
                                    text = if (hasExistingSave) "CONTINUE SAVED GAME" else "IMTIAZ REAL WORLD",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GoldBright,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (hasExistingSave) {
                                        "${world.location.titleUrdu} • ${world.weather.titleUrdu} • ٹرک: ${world.truckCount} • گاڑیاں: ${world.carCount}\nSaved: ${world.formattedSaveDate()}"
                                    } else {
                                        "نیچے بولیں یا لکھیں: ٹرک، بارش، کراچی کلفٹن!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = {
                                        if (currentUser != null) {
                                            scope.launch {
                                                cloudStatus = "Loading Geems…"
                                                cloudRepo.loadGame().onSuccess { remote ->
                                                    if (remote != null && remote.lastSavedMillis >= world.lastSavedMillis) {
                                                        world = store.save(remote)
                                                        playerX = remote.playerX
                                                        distanceAccum = remote.distanceMeters
                                                        syncVehiclesWithState(remote)
                                                        hasExistingSave = true
                                                        cloudStatus = "Geems Loaded ✓"
                                                    }
                                                }
                                                isPlaying = true
                                            }
                                        } else {
                                            isPlaying = true
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldAccent,
                                        contentColor = ObsidianDeep
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .heightIn(min = 54.dp)
                                        .testTag("real_game_continue_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (hasExistingSave) "Continue Game (Geems سے جاری رکھیں)" else "Start Game (شروع کریں)",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Walking controls (LEFT / WALK-STOP / RIGHT)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameHoldButton(
                        label = "LEFT",
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        active = walkLeft,
                        tint = GoldBright,
                        onPress = { walkLeft = it; if (it) isPlaying = true },
                        modifier = Modifier.weight(1f).testTag("real_game_left_button")
                    )
                    Button(
                        onClick = {
                            isPlaying = true
                            walkForward = !walkForward
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (walkForward && isPlaying) EmeraldAccent else ObsidianCard,
                            contentColor = if (walkForward && isPlaying) ObsidianDeep else Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .heightIn(min = 54.dp)
                            .testTag("real_game_walk_toggle")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (walkForward && isPlaying) "چل رہا ہے" else "چلائیں",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    GameHoldButton(
                        label = "RIGHT",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        active = walkRight,
                        tint = GoldBright,
                        onPress = { walkRight = it; if (it) isPlaying = true },
                        modifier = Modifier.weight(1f).testTag("real_game_right_button")
                    )
                }
            }

            // Speak / Prompt Controls to Transform the Game Live
            item {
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldBright)
                            Text(
                                text = "اردو میں بولیں یا لکھیں — گیم فوراً بدلے گی!",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright
                            )
                        }

                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldAccent
                        )

                        Button(
                            onClick = { micPermLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBright,
                                contentColor = ObsidianDeep
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("real_game_mic_button")
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Speak Urdu game command", modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "بولیں: ٹرک • بارش • کراچی کلفٹن",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = promptDraft,
                                onValueChange = { promptDraft = it },
                                placeholder = { Text("Example: add truck, rain, Karachi Clifton") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmeraldAccent,
                                    unfocusedBorderColor = ObsidianBorder,
                                    focusedContainerColor = ObsidianDeep,
                                    unfocusedContainerColor = ObsidianDeep
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("real_game_prompt_input")
                            )
                            Button(
                                onClick = { applyPromptCommand(promptDraft) },
                                enabled = promptDraft.isNotBlank(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .testTag("real_game_apply_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Apply command")
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickGamePrompts) { chip ->
                                FilterChip(
                                    selected = false,
                                    onClick = { applyPromptCommand(chip) },
                                    label = { Text(chip, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = ObsidianDeep
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Explicit Save & Safe Reset Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { saveNow(world, showToast = true) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = ObsidianDeep
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("real_game_save_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Save Game (محفوظ)", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("real_game_reset_button")
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset world", tint = CoralAlert)
                        Spacer(Modifier.width(4.dp))
                        Text("Reset", color = CoralAlert)
                    }
                }
            }

            item {
                NoticeCallout(
                    text = "ایماندار نوٹ: آپ کی گیم فون میں دو جگہ مستقل محفوظ ہوتی ہے (ایپ بند ہونے کے بعد بھی نہیں مٹے گی)۔ چونکہ Firebase سیٹ اپ مسترد ہوا تھا، اس لیے ابھی کلاؤڈ Firebase سنک فعال نہیں ہے — Firebase منظور کرنے پر یہی گیم کلاؤڈ میں بھی خودکار سیو ہو جائے گی۔",
                    isWarning = false
                )
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ObsidianCard,
            title = { Text("Reset Saved World?") },
            text = { Text("آپ کی گیم خودکار کبھی نہیں مٹتی۔ کیا آپ واقعی نئی دنیا شروع کرنا چاہتے ہیں؟") },
            confirmButton = {
                Button(
                    onClick = {
                        val fresh = store.resetExplicitly()
                        world = fresh
                        playerX = 0f
                        distanceAccum = 0f
                        syncVehiclesWithState(fresh)
                        statusMessage = "نئی گیم شروع ہو گئی اور محفوظ کر دی گئی۔"
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralAlert, contentColor = Color.White)
                ) {
                    Text("Yes, Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Keep My Game") }
            }
        )
    }
}

@Composable
private fun GameHoldButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    tint: Color,
    onPress: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) tint.copy(alpha = 0.35f) else ObsidianCard,
        modifier = modifier
            .heightIn(min = 54.dp)
            .border(1.dp, if (active) tint else ObsidianBorder, RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onPress(true)
                        try {
                            awaitRelease()
                        } finally {
                            onPress(false)
                        }
                    }
                )
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
        }
    }
}

private fun DrawScope.drawThirdPersonWorld(
    state: RealGameWorldState,
    playerX: Float,
    walkPhase: Float,
    roadScroll: Float,
    wheelAngle: Float,
    weatherTime: Float,
    sirenFlash: Float,
    vehicles: List<WorldVehicle>,
    rainSeeds: List<Offset>
) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.40f
    val vanishX = w * 0.5f - playerX * w * 0.08f
    val isNight = state.isNightMode
    val isRain = state.weather == GameWeather.RAIN
    val isSnow = state.weather == GameWeather.SNOW
    val isFog = state.weather == GameWeather.FOG
    val isSunset = state.weather == GameWeather.SUNSET || state.location == GameLocationTheme.KARACHI_CLIFTON

    // 1. SKY
    val skyColors = when {
        isRain -> listOf(Color(0xFF0F172A), Color(0xFF28374A))
        isSnow -> listOf(Color(0xFF334155), Color(0xFF94A3B8))
        state.location == GameLocationTheme.KARACHI_CLIFTON && !isNight -> listOf(Color(0xFF1E3A5F), Color(0xFFEA580C), Color(0xFFFCD34D))
        isSunset && !isNight -> listOf(Color(0xFF312E81), Color(0xFFDB2777), Color(0xFFFBBF24))
        state.location == GameLocationTheme.DESERT_HIGHWAY && !isNight -> listOf(Color(0xFF0284C7), Color(0xFFFDE68A))
        isNight -> listOf(Color(0xFF040914), Color(0xFF12233E))
        else -> listOf(Color(0xFF0284C7), Color(0xFFBAE6FD))
    }
    drawRect(
        brush = Brush.verticalGradient(colors = skyColors, startY = 0f, endY = horizonY + 12f),
        size = Size(w, horizonY + 12f)
    )

    // Sun / Moon / Stars
    if (isNight) {
        for (i in 0..18) {
            val sx = ((i * 73) % 100) / 100f * w
            val sy = ((i * 41) % 34) / 100f * h
            drawCircle(Color.White.copy(alpha = 0.65f), radius = 1.6f, center = Offset(sx, sy))
        }
        drawCircle(Color(0xFFF8FAFC), radius = 18f, center = Offset(w * 0.80f, h * 0.14f))
    } else if (!isRain) {
        val sunColor = if (isSunset) Color(0xFFFDE047) else Color(0xFFFFF7B2)
        val sunY = if (isSunset) horizonY - 12f else h * 0.15f
        drawCircle(sunColor.copy(alpha = 0.25f), radius = 40f, center = Offset(w * 0.24f, sunY))
        drawCircle(sunColor, radius = 22f, center = Offset(w * 0.24f, sunY))
    }

    // 2. GROUND BASE (Left & Right of road)
    val groundColor = when {
        isSnow -> Color(0xFFCBD5E1)
        state.location == GameLocationTheme.KARACHI_CLIFTON -> Color(0xFFD6B57A) // warm Clifton beach sand
        state.location == GameLocationTheme.DESERT_HIGHWAY -> Color(0xFFD9A660)
        state.location == GameLocationTheme.MURREE_HILLS -> Color(0xFF14532D)
        isNight -> Color(0xFF0B1F1C)
        else -> Color(0xFF1E5631)
    }
    drawRect(color = groundColor, topLeft = Offset(0f, horizonY), size = Size(w, h - horizonY))

    // Location-specific horizon scenery
    when (state.location) {
        GameLocationTheme.KARACHI_CLIFTON -> {
            // Arabian Sea shimmering on left side!
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0369A1), Color(0xFF0E7490))),
                topLeft = Offset(0f, horizonY),
                size = Size(w * 0.34f, h - horizonY)
            )
            // White wave lines
            for (i in 0..7) {
                val wy = horizonY + 12f + i * 24f + sin(weatherTime + i) * 3f
                drawLine(
                    color = Color.White.copy(alpha = 0.45f),
                    start = Offset(8f, wy),
                    end = Offset(w * (0.28f - i * 0.01f), wy),
                    strokeWidth = 2.5f
                )
            }
        }

        GameLocationTheme.MURREE_HILLS -> {
            // Layered green/snowy peaks
            val peakPath = Path().apply {
                moveTo(0f, horizonY)
                lineTo(w * 0.18f, horizonY - 68f)
                lineTo(w * 0.38f, horizonY - 12f)
                lineTo(w * 0.56f, horizonY - 82f)
                lineTo(w * 0.78f, horizonY - 22f)
                lineTo(w * 0.92f, horizonY - 64f)
                lineTo(w, horizonY)
                close()
            }
            drawPath(peakPath, color = if (isNight) Color(0xFF1E293B) else Color(0xFF334155))
        }

        GameLocationTheme.DESERT_HIGHWAY -> {
            val dunePath = Path().apply {
                moveTo(0f, horizonY)
                quadraticTo(w * 0.25f, horizonY - 32f, w * 0.5f, horizonY - 8f)
                quadraticTo(w * 0.75f, horizonY - 38f, w, horizonY - 6f)
                lineTo(w, horizonY)
                close()
            }
            drawPath(dunePath, color = Color(0xFFC28E45))
        }

        else -> {
            // Distant city skyline
            val count = 8 + state.buildingDensity * 2
            val bw = w / count
            for (i in 0 until count) {
                val bh = 28f + ((i * 37) % 58) * (0.7f + state.buildingDensity * 0.12f)
                val bx = i * bw
                drawRect(
                    color = if (isNight) Color(0xFF0F172A) else Color(0xFF334155),
                    topLeft = Offset(bx + 1f, horizonY - bh),
                    size = Size(bw - 3f, bh)
                )
                if (isNight || isSunset) {
                    var wy = horizonY - bh + 8f
                    while (wy < horizonY - 8f) {
                        drawRect(
                            color = if ((i + wy.toInt()) % 3 == 0) GoldBright.copy(alpha = 0.7f) else SkyInfo.copy(alpha = 0.4f),
                            topLeft = Offset(bx + 5f, wy),
                            size = Size((bw - 14f).coerceAtLeast(3f), 4f)
                        )
                        wy += 11f
                    }
                }
            }
        }
    }

    // 3. PERSPECTIVE 3D ROAD (low camera vanishing point!)
    val roadTopHalf = w * 0.055f
    val roadBotHalf = w * 0.48f
    val roadPath = Path().apply {
        moveTo(vanishX - roadTopHalf, horizonY)
        lineTo(vanishX + roadTopHalf, horizonY)
        lineTo(vanishX + roadBotHalf, h)
        lineTo(vanishX - roadBotHalf, h)
        close()
    }
    drawPath(
        path = roadPath,
        brush = Brush.verticalGradient(
            colors = if (isRain) listOf(Color(0xFF1E293B), Color(0xFF0B1220))
            else listOf(Color(0xFF334155), Color(0xFF181E27)),
            startY = horizonY,
            endY = h
        )
    )

    // Glowing curbs
    drawLine(GoldBright.copy(alpha = 0.8f), Offset(vanishX - roadTopHalf, horizonY), Offset(vanishX - roadBotHalf, h), strokeWidth = 4f)
    drawLine(EmeraldAccent.copy(alpha = 0.8f), Offset(vanishX + roadTopHalf, horizonY), Offset(vanishX + roadBotHalf, h), strokeWidth = 4f)

    // Scrolling perspective dashes
    for (i in 0..8) {
        val t1 = ((i / 9f + roadScroll * 0.25f) % 1f)
        val t2 = (t1 + 0.055f).coerceAtMost(1f)
        val p1 = t1 * t1
        val p2 = t2 * t2
        val y1 = horizonY + (h - horizonY) * p1
        val y2 = horizonY + (h - horizonY) * p2
        val lx1 = vanishX + (vanishX - vanishX) * p1
        drawLine(
            color = Color.White.copy(alpha = 0.65f * p2),
            start = Offset(lx1, y1),
            end = Offset(lx1, y2),
            strokeWidth = (2f + 5f * p2),
            cap = StrokeCap.Round
        )
    }

    // Wet rain reflection shimmer on road
    if (isRain) {
        drawRect(
            brush = Brush.verticalGradient(listOf(Color.Transparent, SkyInfo.copy(alpha = 0.14f), Color.Transparent)),
            topLeft = Offset(vanishX - roadBotHalf * 0.6f, horizonY + 18f),
            size = Size(roadBotHalf * 1.2f, h - horizonY)
        )
    }

    // 4. PERSPECTIVE TREES / PALM TREES & STREET LAMPS
    val treeCount = state.treeDensity + 2
    for (i in 0 until treeCount) {
        val rawT = (i.toFloat() / treeCount + roadScroll * 0.22f) % 1f
        val p = rawT * rawT
        val ty = horizonY + (h - horizonY) * p
        val roadHalfAtY = roadTopHalf + (roadBotHalf - roadTopHalf) * p
        val scale = (0.25f + p * 1.15f)
        // Right side tree
        drawPerspectiveTree(
            x = vanishX + roadHalfAtY + 26f * scale,
            y = ty,
            scale = scale,
            isPalm = state.location == GameLocationTheme.KARACHI_CLIFTON || state.location == GameLocationTheme.DESERT_HIGHWAY
        )
        // Left side tree (skip right inside Clifton sea water, place on promenade)
        if (state.location != GameLocationTheme.KARACHI_CLIFTON || i % 2 == 0) {
            drawPerspectiveTree(
                x = vanishX - roadHalfAtY - 24f * scale,
                y = ty,
                scale = scale,
                isPalm = state.location == GameLocationTheme.KARACHI_CLIFTON || state.location == GameLocationTheme.DESERT_HIGHWAY
            )
        }
    }

    // 5. SORTED PERSPECTIVE VEHICLES WITH REAL ROTATING WHEELS!
    vehicles.sortedBy { it.z }.forEach { v ->
        val p = (v.z * v.z).coerceIn(0.01f, 1.3f)
        val vy = horizonY + (h - horizonY) * p
        val roadHalfAtY = roadTopHalf + (roadBotHalf - roadTopHalf) * p
        val vx = vanishX + v.laneOffset * roadHalfAtY
        val s = (0.22f + p * 1.1f)
        drawPerspectiveVehicle(
            v = v,
            cx = vx,
            baseY = vy,
            scale = s,
            wheelAngle = wheelAngle,
            sirenFlash = sirenFlash,
            headlightsOn = state.headlightsOn || isNight || isRain || isFog
        )
    }

    // 6. LOW-CAMERA 3RD-PERSON WALKING MAN (Right in foreground!)
    val manScreenX = w * 0.5f + playerX * w * 0.28f
    val manBaseY = h * 0.90f
    drawWalkingManRearView(
        cx = manScreenX,
        footY = manBaseY,
        walkPhase = walkPhase
    )

    // 7. WEATHER PARTICLES (RAIN / SNOW / FOG)
    when {
        isRain -> {
            rainSeeds.forEachIndexed { idx, seed ->
                val rx = ((seed.x + weatherTime * 0.08f) % 1f) * w
                val ry = ((seed.y + weatherTime * (0.95f + (idx % 3) * 0.1f)) % 1f) * h
                drawLine(
                    color = Color(0xCCBAE6FD),
                    start = Offset(rx, ry),
                    end = Offset(rx - 6f, ry + 18f),
                    strokeWidth = 2f
                )
            }
        }

        isSnow -> {
            rainSeeds.forEachIndexed { idx, seed ->
                val sx = ((seed.x + sin(weatherTime + idx) * 0.03f + 1f) % 1f) * w
                val sy = ((seed.y + weatherTime * 0.22f) % 1f) * h
                drawCircle(Color.White.copy(alpha = 0.85f), radius = (2f + (idx % 3)), center = Offset(sx, sy))
            }
        }

        isFog -> {
            drawRect(Color(0x66CBD5E1), topLeft = Offset(0f, horizonY - 24f), size = Size(w, h - horizonY + 24f))
        }
    }
}

private fun DrawScope.drawPerspectiveTree(x: Float, y: Float, scale: Float, isPalm: Boolean) {
    val trunkW = 6f * scale
    val trunkH = 38f * scale
    drawRect(Color(0xFF5C4033), topLeft = Offset(x - trunkW / 2f, y - trunkH), size = Size(trunkW, trunkH))
    if (isPalm) {
        val top = Offset(x, y - trunkH)
        for (angleDeg in listOf(-150f, -110f, -45f, -10f, 20f)) {
            val rad = angleDeg * (PI / 180.0).toFloat()
            drawLine(
                color = Color(0xFF15803D),
                start = top,
                end = Offset(top.x + cos(rad) * 28f * scale, top.y + sin(rad) * 18f * scale),
                strokeWidth = 5f * scale,
                cap = StrokeCap.Round
            )
        }
    } else {
        drawCircle(Color(0xFF166534), radius = 19f * scale, center = Offset(x, y - trunkH - 8f * scale))
        drawCircle(Color(0xFF22C55E).copy(alpha = 0.7f), radius = 12f * scale, center = Offset(x - 5f * scale, y - trunkH - 12f * scale))
    }
}

private fun DrawScope.drawPerspectiveVehicle(
    v: WorldVehicle,
    cx: Float,
    baseY: Float,
    scale: Float,
    wheelAngle: Float,
    sirenFlash: Float,
    headlightsOn: Boolean
) {
    val (vw, vh) = when (v.kind) {
        WorldVehicleKind.TRUCK -> 62f * scale to 50f * scale
        WorldVehicleKind.BUS -> 58f * scale to 46f * scale
        WorldVehicleKind.BIKE -> 22f * scale to 26f * scale
        else -> 46f * scale to 28f * scale
    }
    val wheelR = (if (v.kind == WorldVehicleKind.TRUCK || v.kind == WorldVehicleKind.BUS) 9.5f else 7f) * scale
    val bodyBottom = baseY - wheelR * 0.55f

    // Contact shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(cx - vw * 0.58f, baseY - 4f * scale),
        size = Size(vw * 1.16f, 8f * scale)
    )

    // Headlight glow for approaching cars
    if (headlightsOn && v.comingTowardCamera) {
        drawCircle(Color(0x55FFF7B2), radius = 18f * scale, center = Offset(cx - vw * 0.28f, bodyBottom - 8f * scale))
        drawCircle(Color(0x55FFF7B2), radius = 18f * scale, center = Offset(cx + vw * 0.28f, bodyBottom - 8f * scale))
    }

    // Body
    drawRoundRect(
        color = v.bodyColor,
        topLeft = Offset(cx - vw / 2f, bodyBottom - vh),
        size = Size(vw, vh),
        cornerRadius = CornerRadius(6f * scale, 6f * scale)
    )

    // Pakistani Truck Art decorative stripe!
    if (v.kind == WorldVehicleKind.TRUCK) {
        drawRect(GoldBright, topLeft = Offset(cx - vw / 2f, bodyBottom - vh * 0.65f), size = Size(vw, 6f * scale))
        drawRect(Color(0xFFEC4899), topLeft = Offset(cx - vw / 2f, bodyBottom - vh * 0.45f), size = Size(vw, 5f * scale))
        drawRect(EmeraldAccent, topLeft = Offset(cx - vw / 2f, bodyBottom - vh * 0.28f), size = Size(vw, 4f * scale))
    }

    // Windshield / Cabin
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(cx - vw * 0.36f, bodyBottom - vh * 0.88f),
        size = Size(vw * 0.72f, vh * 0.36f),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )

    // Police flashing rooftop siren
    if (v.kind == WorldVehicleKind.POLICE) {
        val redLeft = sirenFlash < 1f
        drawRect(if (redLeft) CoralAlert else SkyInfo, Offset(cx - vw * 0.28f, bodyBottom - vh - 6f * scale), Size(vw * 0.26f, 6f * scale))
        drawRect(if (redLeft) SkyInfo else CoralAlert, Offset(cx + vw * 0.02f, bodyBottom - vh - 6f * scale), Size(vw * 0.26f, 6f * scale))
    }

    // Lights
    val lightColor = if (v.comingTowardCamera) Color(0xFFFFF7B2) else CoralAlert
    drawCircle(lightColor, radius = 3.6f * scale, center = Offset(cx - vw * 0.30f, bodyBottom - 8f * scale))
    drawCircle(lightColor, radius = 3.6f * scale, center = Offset(cx + vw * 0.30f, bodyBottom - 8f * scale))

    // Real Rotating Wheels with Spinning Spokes!
    val leftWheelX = cx - vw * 0.38f
    val rightWheelX = cx + vw * 0.38f
    for (wx in listOf(leftWheelX, rightWheelX)) {
        val wy = baseY - wheelR * 0.65f
        drawCircle(Color(0xFF090D16), radius = wheelR, center = Offset(wx, wy))
        drawCircle(Color(0xFF94A3B8), radius = wheelR * 0.55f, center = Offset(wx, wy), style = Stroke(width = 1.6f * scale))
        // 3 spinning spokes showing rotation clearly
        for (k in 0..2) {
            val ang = wheelAngle + k * (PI.toFloat() * 2f / 3f)
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(wx, wy),
                end = Offset(wx + cos(ang) * wheelR * 0.78f, wy + sin(ang) * wheelR * 0.78f),
                strokeWidth = 1.4f * scale
            )
        }
    }
}

private fun DrawScope.drawWalkingManRearView(
    cx: Float,
    footY: Float,
    walkPhase: Float
) {
    val bob = kotlin.math.abs(sin(walkPhase)) * 4f
    val legSwing = sin(walkPhase) * 9f
    val armSwing = -sin(walkPhase) * 8f

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.55f),
        topLeft = Offset(cx - 22f, footY - 4f),
        size = Size(44f, 10f)
    )

    // Left & Right Walking Legs
    drawLine(
        color = Color(0xFF1E293B),
        start = Offset(cx - 7f, footY - 26f - bob),
        end = Offset(cx - 8f, footY - 2f + legSwing * 0.55f),
        strokeWidth = 8.5f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF0F172A),
        start = Offset(cx + 7f, footY - 26f - bob),
        end = Offset(cx + 8f, footY - 2f - legSwing * 0.55f),
        strokeWidth = 8.5f,
        cap = StrokeCap.Round
    )

    // Shoes
    drawCircle(Color(0xFFF59E0B), radius = 4.2f, center = Offset(cx - 8f, footY - 1f + legSwing * 0.55f))
    drawCircle(Color(0xFFF59E0B), radius = 4.2f, center = Offset(cx + 8f, footY - 1f - legSwing * 0.55f))

    // Swinging Arms
    drawLine(
        color = Color(0xFFE5B58B),
        start = Offset(cx - 14f, footY - 52f - bob),
        end = Offset(cx - 19f, footY - 30f - bob + armSwing * 0.6f),
        strokeWidth = 6f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFE5B58B),
        start = Offset(cx + 14f, footY - 52f - bob),
        end = Offset(cx + 19f, footY - 30f - bob - armSwing * 0.6f),
        strokeWidth = 6f,
        cap = StrokeCap.Round
    )

    // Torso Jacket (Gold & Emerald hero look!)
    drawRoundRect(
        color = EmeraldAccent,
        topLeft = Offset(cx - 14f, footY - 56f - bob),
        size = Size(28f, 32f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRect(
        color = GoldBright,
        topLeft = Offset(cx - 3f, footY - 54f - bob),
        size = Size(6f, 28f)
    )

    // Head (rear view with dark hair)
    drawCircle(Color(0xFFD9A077), radius = 11.5f, center = Offset(cx, footY - 67f - bob))
    drawCircle(Color(0xFF1E1B18), radius = 11f, center = Offset(cx, footY - 69.5f - bob))
}
