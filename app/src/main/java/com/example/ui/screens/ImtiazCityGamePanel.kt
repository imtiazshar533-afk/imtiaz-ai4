package com.example.ui.screens

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.NoticeCallout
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
import com.example.ui.theme.SkyInfo
import kotlin.math.abs
import kotlin.random.Random

private enum class GameMode { READY, PLAYING, PAUSED, GAME_OVER }
private enum class RoadObjectType { TRAFFIC, POLICE, COIN, NITRO_PICKUP }

private class RoadObject(
    var xLane: Float, // 0f..3f continuous lane coordinate
    var yNorm: Float, // -0.15f (top) .. 1.15f (bottom)
    val type: RoadObjectType,
    val speedFactor: Float,
    val color: Color
)

private val trafficColors = listOf(
    Color(0xFF38BDF8),
    Color(0xFFF59E0B),
    Color(0xFF10B981),
    Color(0xFFE2E8F0),
    Color(0xFFA78BFA)
)

@Composable
fun ImtiazCityGamePanel(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("imtiaz_city_game", Context.MODE_PRIVATE)
    }

    var mode by remember { mutableStateOf(GameMode.READY) }
    var score by remember { mutableIntStateOf(0) }
    var cash by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(prefs.getInt("best_score", 0)) }
    var health by remember { mutableIntStateOf(3) }
    var heatStars by remember { mutableIntStateOf(1) }
    var nitroEnergy by remember { mutableFloatStateOf(1f) }
    var speedKmh by remember { mutableIntStateOf(95) }
    var soundEnabled by remember { mutableStateOf(true) }

    var playerLaneX by remember { mutableFloatStateOf(1.5f) } // 0..3
    var steeringLeft by remember { mutableStateOf(false) }
    var steeringRight by remember { mutableStateOf(false) }
    var boosting by remember { mutableStateOf(false) }
    var braking by remember { mutableStateOf(false) }
    var roadScroll by remember { mutableFloatStateOf(0f) }
    var sirenFlash by remember { mutableFloatStateOf(0f) }
    var hitCooldown by remember { mutableFloatStateOf(0f) }

    val roadObjects = remember { mutableStateListOf<RoadObject>() }
    val toneRef = remember { mutableStateOf<ToneGenerator?>(null) }

    fun playTone(tone: Int, durationMs: Int) {
        if (!soundEnabled) return
        runCatching {
            val gen = toneRef.value ?: ToneGenerator(AudioManager.STREAM_MUSIC, 42).also {
                toneRef.value = it
            }
            gen.startTone(tone, durationMs)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { toneRef.value?.release() }
            toneRef.value = null
        }
    }

    fun resetGame() {
        score = 0
        cash = 0
        health = 3
        heatStars = 1
        nitroEnergy = 1f
        speedKmh = 100
        playerLaneX = 1.5f
        hitCooldown = 0f
        roadObjects.clear()
        steeringLeft = false
        steeringRight = false
        boosting = false
        braking = false
        mode = GameMode.PLAYING
        playTone(ToneGenerator.TONE_PROP_BEEP, 80)
    }

    LaunchedEffect(mode) {
        if (mode != GameMode.PLAYING) return@LaunchedEffect
        var lastNanos = 0L
        var spawnTimer = 0.35f
        var coinTimer = 0.25f
        var scoreAccum = 0f

        while (mode == GameMode.PLAYING) {
            withFrameNanos { frameNanos ->
                val rawDt = if (lastNanos == 0L) 0.016f else (frameNanos - lastNanos) / 1_000_000_000f
                lastNanos = frameNanos
                val dt = rawDt.coerceIn(0.001f, 0.05f)

                val activeBoost = boosting && nitroEnergy > 0.05f
                if (activeBoost) {
                    nitroEnergy = (nitroEnergy - dt * 0.42f).coerceAtLeast(0f)
                } else {
                    nitroEnergy = (nitroEnergy + dt * 0.14f).coerceAtMost(1f)
                }

                heatStars = (1 + (cash / 150)).coerceIn(1, 5)
                val baseSpeed = 0.56f + (heatStars - 1) * 0.09f
                val effectiveSpeed = when {
                    activeBoost -> baseSpeed * 1.65f
                    braking -> baseSpeed * 0.55f
                    else -> baseSpeed
                }
                speedKmh = (effectiveSpeed * 195f).toInt().coerceIn(55, 320)

                val steerSpeed = 3.1f
                if (steeringLeft) playerLaneX -= steerSpeed * dt
                if (steeringRight) playerLaneX += steerSpeed * dt
                playerLaneX = playerLaneX.coerceIn(0.08f, 2.92f)

                roadScroll = (roadScroll + effectiveSpeed * dt * 2.2f) % 1f
                sirenFlash = (sirenFlash + dt * 8f) % 2f
                if (hitCooldown > 0f) hitCooldown = (hitCooldown - dt).coerceAtLeast(0f)

                scoreAccum += dt * (speedKmh * 0.22f)
                if (scoreAccum >= 1f) {
                    val add = scoreAccum.toInt()
                    score += add
                    scoreAccum -= add
                }

                // Spawn traffic or police cars
                spawnTimer -= dt
                if (spawnTimer <= 0f) {
                    val lane = Random.nextInt(0, 4).toFloat()
                    val isPolice = Random.nextFloat() < (0.14f + heatStars * 0.07f)
                    if (roadObjects.none { it.yNorm < 0.2f && abs(it.xLane - lane) < 0.7f }) {
                        roadObjects.add(
                            RoadObject(
                                xLane = lane,
                                yNorm = -0.14f,
                                type = if (isPolice) RoadObjectType.POLICE else RoadObjectType.TRAFFIC,
                                speedFactor = if (isPolice) 0.78f else Random.nextFloat() * 0.35f + 0.45f,
                                color = if (isPolice) Color(0xFF1E293B) else trafficColors.random()
                            )
                        )
                    }
                    spawnTimer = (0.98f - heatStars * 0.09f).coerceAtLeast(0.42f)
                }

                // Spawn cash coins or nitro pickups
                coinTimer -= dt
                if (coinTimer <= 0f) {
                    val lane = Random.nextInt(0, 4).toFloat()
                    val isNitro = Random.nextFloat() < 0.22f
                    roadObjects.add(
                        RoadObject(
                            xLane = lane,
                            yNorm = -0.10f,
                            type = if (isNitro) RoadObjectType.NITRO_PICKUP else RoadObjectType.COIN,
                            speedFactor = 0.85f,
                            color = if (isNitro) EmeraldAccent else GoldBright
                        )
                    )
                    coinTimer = 0.72f
                }

                // Move & check collisions
                val playerY = 0.78f
                val iter = roadObjects.listIterator()
                while (iter.hasNext()) {
                    val obj = iter.next()
                    obj.yNorm += effectiveSpeed * obj.speedFactor * dt
                    if (obj.yNorm > 1.18f) {
                        iter.remove()
                        continue
                    }

                    val dx = abs(obj.xLane - playerLaneX)
                    val dy = abs(obj.yNorm - playerY)
                    when (obj.type) {
                        RoadObjectType.COIN -> {
                            if (dx < 0.56f && dy < 0.07f) {
                                cash += 25
                                score += 50
                                iter.remove()
                                playTone(ToneGenerator.TONE_PROP_ACK, 55)
                            }
                        }

                        RoadObjectType.NITRO_PICKUP -> {
                            if (dx < 0.56f && dy < 0.07f) {
                                nitroEnergy = 1f
                                score += 40
                                if (health < 3 && cash % 100 == 0) health += 1
                                iter.remove()
                                playTone(ToneGenerator.TONE_PROP_BEEP2, 70)
                            }
                        }

                        RoadObjectType.TRAFFIC, RoadObjectType.POLICE -> {
                            if (dx < 0.52f && dy < 0.085f && hitCooldown <= 0f) {
                                hitCooldown = 1.25f
                                health -= 1
                                iter.remove()
                                playTone(ToneGenerator.TONE_SUP_ERROR, 180)
                                if (health <= 0) {
                                    if (score > bestScore) {
                                        bestScore = score
                                        prefs.edit().putInt("best_score", bestScore).apply()
                                    }
                                    mode = GameMode.GAME_OVER
                                    return@withFrameNanos
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier.fillMaxWidth()) {
        // Header + sound/pause bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GoldBright.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = ObsidianCard
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GoldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsCar,
                                contentDescription = "Imtiaz City Rush",
                                tint = GoldBright
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Imtiaz City Rush",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright
                            )
                            Text(
                                text = "لائیو سٹی ڈرائیو اور پولیس چیس گیم • Best: $bestScore",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { soundEnabled = !soundEnabled },
                            modifier = Modifier.testTag("game_sound_toggle")
                        ) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = if (soundEnabled) "Mute sound" else "Enable sound",
                                tint = SkyInfo
                            )
                        }
                        if (mode == GameMode.PLAYING || mode == GameMode.PAUSED) {
                            IconButton(
                                onClick = {
                                    mode = if (mode == GameMode.PLAYING) GameMode.PAUSED else GameMode.PLAYING
                                },
                                modifier = Modifier.testTag("game_pause_toggle")
                            ) {
                                Icon(
                                    imageVector = if (mode == GameMode.PLAYING) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Pause or resume game",
                                    tint = GoldBright
                                )
                            }
                        }
                    }
                }

                // HUD Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HudStatChip("SCORE", "$score", GoldBright, Modifier.weight(1f))
                    HudStatChip("CASH", "\$$cash", EmeraldAccent, Modifier.weight(1f))
                    HudStatChip("SPEED", "$speedKmh km/h", SkyInfo, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("HP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        repeat(3) { idx ->
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = if (idx < health) CoralAlert else ObsidianBorder,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Rounded.LocalPolice, contentDescription = null, tint = SkyInfo, modifier = Modifier.size(15.dp))
                        repeat(5) { idx ->
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (idx < heatStars) AmberWarning else ObsidianBorder,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                // Game Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.5.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                        .background(ObsidianDeep)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val shoulder = w * 0.14f
                        val roadLeft = shoulder
                        val roadWidth = w - shoulder * 2f
                        val laneWidth = roadWidth / 4f

                        // Night city sidewalks & glowing skyline buildings
                        drawRect(color = Color(0xFF0A1922), size = size)
                        val bSpacing = h / 6f
                        for (i in -1..6) {
                            val by = ((i * bSpacing) + roadScroll * bSpacing)
                            // Left building block
                            drawRoundRect(
                                color = if (i % 2 == 0) Color(0xFF132C38) else Color(0xFF10242E),
                                topLeft = Offset(4f, by),
                                size = Size(shoulder - 10f, bSpacing - 12f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            drawRect(
                                color = GoldBright.copy(alpha = 0.55f),
                                topLeft = Offset(10f, by + 10f),
                                size = Size((shoulder - 24f).coerceAtLeast(6f), 6f)
                            )
                            // Right building block
                            drawRoundRect(
                                color = if (i % 2 == 0) Color(0xFF10242E) else Color(0xFF163240),
                                topLeft = Offset(w - shoulder + 6f, by),
                                size = Size(shoulder - 10f, bSpacing - 12f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            drawRect(
                                color = EmeraldAccent.copy(alpha = 0.45f),
                                topLeft = Offset(w - shoulder + 12f, by + 12f),
                                size = Size((shoulder - 24f).coerceAtLeast(6f), 6f)
                            )
                        }

                        // Asphalt road surface
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFF1B242B), Color(0xFF11171C))
                            ),
                            topLeft = Offset(roadLeft, 0f),
                            size = Size(roadWidth, h)
                        )

                        // Glowing neon curbs
                        drawRect(
                            color = GoldBright.copy(alpha = 0.7f),
                            topLeft = Offset(roadLeft - 3f, 0f),
                            size = Size(4f, h)
                        )
                        drawRect(
                            color = EmeraldAccent.copy(alpha = 0.7f),
                            topLeft = Offset(roadLeft + roadWidth - 1f, 0f),
                            size = Size(4f, h)
                        )

                        // Dashed lane markers
                        val dashH = 38f
                        val dashGap = 42f
                        val totalDash = dashH + dashGap
                        val offset = roadScroll * totalDash
                        for (lane in 1..3) {
                            val lx = roadLeft + lane * laneWidth
                            var dy = -totalDash + offset
                            while (dy < h) {
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.42f),
                                    topLeft = Offset(lx - 2f, dy),
                                    size = Size(4f, dashH),
                                    cornerRadius = CornerRadius(2f, 2f)
                                )
                                dy += totalDash
                            }
                        }

                        // Road objects (traffic, police, coins, nitro)
                        roadObjects.forEach { obj ->
                            val cx = roadLeft + (obj.xLane + 0.5f) * laneWidth
                            val cy = obj.yNorm * h
                            when (obj.type) {
                                RoadObjectType.COIN -> {
                                    drawCircle(
                                        color = GoldBright.copy(alpha = 0.35f),
                                        radius = 19f,
                                        center = Offset(cx, cy)
                                    )
                                    drawCircle(
                                        color = GoldBright,
                                        radius = 13f,
                                        center = Offset(cx, cy)
                                    )
                                    drawCircle(
                                        color = Color(0xFF8C6B00),
                                        radius = 7f,
                                        center = Offset(cx, cy)
                                    )
                                }

                                RoadObjectType.NITRO_PICKUP -> {
                                    drawCircle(
                                        color = EmeraldAccent.copy(alpha = 0.32f),
                                        radius = 20f,
                                        center = Offset(cx, cy)
                                    )
                                    drawRoundRect(
                                        color = EmeraldAccent,
                                        topLeft = Offset(cx - 10f, cy - 14f),
                                        size = Size(20f, 28f),
                                        cornerRadius = CornerRadius(6f, 6f)
                                    )
                                }

                                RoadObjectType.TRAFFIC, RoadObjectType.POLICE -> {
                                    val carW = (laneWidth * 0.62f).coerceIn(28f, 48f)
                                    val carH = carW * 1.62f
                                    drawRoundRect(
                                        color = obj.color,
                                        topLeft = Offset(cx - carW / 2f, cy - carH / 2f),
                                        size = Size(carW, carH),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                    // Windshield
                                    drawRoundRect(
                                        color = Color(0xFF0F172A),
                                        topLeft = Offset(cx - carW * 0.36f, cy - carH * 0.24f),
                                        size = Size(carW * 0.72f, carH * 0.32f),
                                        cornerRadius = CornerRadius(5f, 5f)
                                    )
                                    // Headlights (facing downward)
                                    drawCircle(
                                        color = Color(0xFFFFF7B2),
                                        radius = 4f,
                                        center = Offset(cx - carW * 0.28f, cy + carH * 0.43f)
                                    )
                                    drawCircle(
                                        color = Color(0xFFFFF7B2),
                                        radius = 4f,
                                        center = Offset(cx + carW * 0.28f, cy + carH * 0.43f)
                                    )
                                    if (obj.type == RoadObjectType.POLICE) {
                                        val isRedLeft = sirenFlash < 1f
                                        drawRect(
                                            color = if (isRedLeft) CoralAlert else SkyInfo,
                                            topLeft = Offset(cx - carW * 0.32f, cy - 5f),
                                            size = Size(carW * 0.30f, 9f)
                                        )
                                        drawRect(
                                            color = if (isRedLeft) SkyInfo else CoralAlert,
                                            topLeft = Offset(cx + carW * 0.02f, cy - 5f),
                                            size = Size(carW * 0.30f, 9f)
                                        )
                                    }
                                }
                            }
                        }

                        // Player Car (Gold & Obsidian Supercar)
                        val px = roadLeft + (playerLaneX + 0.5f) * laneWidth
                        val py = h * 0.78f
                        val pCarW = (laneWidth * 0.66f).coerceIn(32f, 52f)
                        val pCarH = pCarW * 1.66f
                        val visible = hitCooldown <= 0f || ((hitCooldown * 12f).toInt() % 2 == 0)
                        if (visible) {
                            // Headlight beams forward
                            drawRect(
                                brush = Brush.verticalGradient(
                                    listOf(Color.Transparent, GoldBright.copy(alpha = 0.22f))
                                ),
                                topLeft = Offset(px - pCarW * 0.5f, py - pCarH * 1.45f),
                                size = Size(pCarW, pCarH * 1.0f)
                            )
                            // Nitro flames
                            if (boosting && nitroEnergy > 0.05f && mode == GameMode.PLAYING) {
                                drawRoundRect(
                                    color = SkyInfo,
                                    topLeft = Offset(px - pCarW * 0.28f, py + pCarH * 0.45f),
                                    size = Size(pCarW * 0.2f, 26f),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                                drawRoundRect(
                                    color = EmeraldAccent,
                                    topLeft = Offset(px + pCarW * 0.08f, py + pCarH * 0.45f),
                                    size = Size(pCarW * 0.2f, 26f),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                            // Car body
                            drawRoundRect(
                                color = GoldBright,
                                topLeft = Offset(px - pCarW / 2f, py - pCarH / 2f),
                                size = Size(pCarW, pCarH),
                                cornerRadius = CornerRadius(11f, 11f)
                            )
                            // Racing stripe
                            drawRect(
                                color = ObsidianDeep,
                                topLeft = Offset(px - 4f, py - pCarH / 2f + 2f),
                                size = Size(8f, pCarH - 4f)
                            )
                            // Windshield
                            drawRoundRect(
                                color = Color(0xFF0A2430),
                                topLeft = Offset(px - pCarW * 0.36f, py - pCarH * 0.26f),
                                size = Size(pCarW * 0.72f, pCarH * 0.34f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            // Brake tail lights
                            drawCircle(
                                color = if (braking) Color(0xFFFF3B30) else CoralAlert.copy(alpha = 0.7f),
                                radius = if (braking) 6f else 4f,
                                center = Offset(px - pCarW * 0.30f, py + pCarH * 0.42f)
                            )
                            drawCircle(
                                color = if (braking) Color(0xFFFF3B30) else CoralAlert.copy(alpha = 0.7f),
                                radius = if (braking) 6f else 4f,
                                center = Offset(px + pCarW * 0.30f, py + pCarH * 0.42f)
                            )
                        }
                    }

                    // Overlay for READY / PAUSED / GAME_OVER
                    if (mode != GameMode.PLAYING) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianDeep.copy(alpha = 0.76f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Text(
                                    text = when (mode) {
                                        GameMode.READY -> "IMTIAZ CITY RUSH"
                                        GameMode.PAUSED -> "PAUSED"
                                        GameMode.GAME_OVER -> "BUSTED / GAME OVER"
                                        GameMode.PLAYING -> ""
                                    },
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (mode == GameMode.GAME_OVER) CoralAlert else GoldBright,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = when (mode) {
                                        GameMode.READY -> "سکے جمع کریں، پولیس کی گاڑیوں سے بچیں اور Nitro دبائیں!"
                                        GameMode.PAUSED -> "کھیل رکا ہوا ہے — جاری رکھنے کے لیے بٹن دبائیں"
                                        GameMode.GAME_OVER -> "Score: $score • Cash: \$$cash • Best: $bestScore"
                                        GameMode.PLAYING -> ""
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = {
                                        if (mode == GameMode.PAUSED) mode = GameMode.PLAYING else resetGame()
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .heightIn(min = 52.dp)
                                        .testTag("game_start_button")
                                ) {
                                    Icon(
                                        imageVector = if (mode == GameMode.GAME_OVER) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        when (mode) {
                                            GameMode.READY -> "PLAY NOW"
                                            GameMode.PAUSED -> "RESUME"
                                            GameMode.GAME_OVER -> "PLAY AGAIN"
                                            GameMode.PLAYING -> ""
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }

                // Touch Drive Controls (Left / Brake / Nitro / Right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HoldControlPad(
                        label = "LEFT",
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        active = steeringLeft,
                        tint = GoldBright,
                        container = GoldContainer,
                        onPressChange = { steeringLeft = it },
                        modifier = Modifier.weight(1f).testTag("game_left_button")
                    )
                    HoldControlPad(
                        label = "BRAKE",
                        icon = Icons.Rounded.Pause,
                        active = braking,
                        tint = CoralAlert,
                        container = CoralContainer,
                        onPressChange = { braking = it },
                        modifier = Modifier.weight(0.9f).testTag("game_brake_button")
                    )
                    HoldControlPad(
                        label = "NITRO ${(nitroEnergy * 100).toInt()}%",
                        icon = Icons.Rounded.Bolt,
                        active = boosting,
                        tint = EmeraldAccent,
                        container = EmeraldContainer,
                        onPressChange = { boosting = it },
                        modifier = Modifier.weight(1.1f).testTag("game_nitro_button")
                    )
                    HoldControlPad(
                        label = "RIGHT",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        active = steeringRight,
                        tint = GoldBright,
                        container = GoldContainer,
                        onPressChange = { steeringRight = it },
                        modifier = Modifier.weight(1f).testTag("game_right_button")
                    )
                }
            }
        }

        NoticeCallout(
            text = "ایماندار نوٹ: یہ ایپ کے اندر کھیلنے والی لائیو 2.5D سٹی ڈرائیو اور پولیس چیس گیم ہے۔ موبائل فون کے اندر GTA 6 جیسی الگ 3D AAA APK کمپائل کرنا ممکن نہیں (اس کے لیے کمپیوٹر اور Unreal/Unity انجن درکار ہوتا ہے)۔ نیچے سے آپ نئی گیم کا مکمل بلیو پرنٹ اور آئیڈیا بھی بنا سکتے ہیں۔",
            isWarning = false
        )
    }
}

@Composable
private fun HudStatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianDeep)
            .border(1.dp, ObsidianBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1
        )
    }
}

@Composable
private fun HoldControlPad(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    tint: Color,
    container: Color,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) tint.copy(alpha = 0.35f) else container,
        modifier = modifier
            .heightIn(min = 56.dp)
            .border(1.dp, if (active) tint else ObsidianBorder, RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onPressChange(true)
                        try {
                            awaitRelease()
                        } finally {
                            onPressChange(false)
                        }
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }
    }
}
