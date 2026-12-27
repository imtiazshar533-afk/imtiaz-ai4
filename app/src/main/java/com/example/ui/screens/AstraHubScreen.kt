package com.example.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.AppProfileEntity
import com.example.data.local.AstraMemoryEntity
import com.example.data.model.AstraCatalog
import com.example.data.model.AstraFeatureItem
import com.example.data.model.AstraModuleType
import com.example.data.model.FeatureItem
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.util.VoiceSpeaker

@Composable
fun AstraHubScreen(
    activeModule: AstraFeatureItem?,
    profile: AppProfileEntity,
    memories: List<AstraMemoryEntity>,
    attachedBitmap: Bitmap?,
    outputText: String?,
    errorText: String?,
    isLoading: Boolean,
    onBackToTools: () -> Unit,
    onOpenModule: (AstraFeatureItem) -> Unit,
    onCloseModule: () -> Unit,
    onOpenTool: (FeatureItem) -> Unit,
    onOpenVoiceHub: () -> Unit,
    onVoiceGenderChange: (String) -> Unit,
    onBitmapPicked: (Bitmap?) -> Unit,
    onRunPrompt: (String, AstraFeatureItem, Boolean) -> Unit,
    onAddMemory: (String, String, String) -> Unit,
    onTogglePinMemory: (AstraMemoryEntity) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onSaveAsTask: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        if (activeModule != null) onCloseModule() else onBackToTools()
    }

    val context = LocalContext.current
    var isSpeaking by remember { mutableStateOf(false) }
    val isFemale = profile.voiceGender == "FEMALE"
    val speaker = remember {
        VoiceSpeaker(context) { active -> isSpeaking = active }
    }
    DisposableEffect(Unit) {
        onDispose { speaker.release() }
    }

    val speakToggle: (String) -> Unit = { text ->
        if (isSpeaking) speaker.stop()
        else speaker.speak(text, isFemale = isFemale)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Clean Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { if (activeModule != null) onCloseModule() else onBackToTools() },
                modifier = Modifier.testTag("astra_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activeModule?.title ?: "ChatGPT 6.3 Astra Features",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (activeModule != null) "ChatGPT 6.3 Astra • Imtiaz AI"
                    else "Inside Tools • Fast & Light • Imtiaz AI",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (activeModule == null) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_astra_hub_banner_1798353700607)
            } else {
                null
            }
            val bannerRequest = remember(context) {
                ImageRequest.Builder(context)
                    .data(R.drawable.img_astra_hub_banner_1798353700607)
                    .size(720, 405)
                    .allowRgb565(true)
                    .crossfade(false)
                    .build()
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 158.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("astra_modules_grid"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hub Hero Banner
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, GoldBright.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    ) {
                        AsyncImage(
                            model = bannerRequest,
                            contentDescription = "ChatGPT 6.3 Astra Features banner",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            ObsidianDeep.copy(alpha = 0.94f),
                                            ObsidianDeep.copy(alpha = 0.72f),
                                            ObsidianDeep.copy(alpha = 0.28f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(GoldContainer.copy(alpha = 0.92f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldBright, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "8 MODULES • LIGHT & FAST",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GoldBright
                                )
                            }
                            Column {
                                Text(
                                    text = "ChatGPT 6.3 Astra",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Eye Video • Voice • Picture • Search • Memory • Urdu",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                items(
                    items = AstraCatalog.modules,
                    key = { it.id },
                    contentType = { "astra_card" }
                ) { module ->
                    AstraModuleCard(
                        module = module,
                        onClick = { onOpenModule(module) }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(activeModule.imageRes)
                    } else {
                        null
                    }
                    val moduleHeaderReq = remember(activeModule.imageRes, context) {
                        ImageRequest.Builder(context)
                            .data(activeModule.imageRes)
                            .size(720, 405)
                            .allowRgb565(true)
                            .crossfade(false)
                            .build()
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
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
                                    model = moduleHeaderReq,
                                    contentDescription = activeModule.title,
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
                                                0.55f to Color.Transparent,
                                                1.0f to ObsidianCard.copy(alpha = 0.92f)
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp)
                                ) {
                                    AstraBadge(text = activeModule.badge, isLive = activeModule.isLiveLocal)
                                }
                            }
                            Text(
                                text = activeModule.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                item {
                    when (activeModule.type) {
                        AstraModuleType.EYE_VIDEO -> AstraEyeVideoPanel(
                            module = activeModule,
                            attachedBitmap = attachedBitmap,
                            outputText = outputText,
                            errorText = errorText,
                            isLoading = isLoading,
                            isSpeaking = isSpeaking,
                            onBitmapPicked = onBitmapPicked,
                            onRunPrompt = onRunPrompt,
                            onSpeakToggle = speakToggle
                        )

                        AstraModuleType.VOICE -> AstraVoiceQuickPanel(
                            profile = profile,
                            onVoiceGenderChange = onVoiceGenderChange,
                            onOpenFullVoiceHub = onOpenVoiceHub,
                            onSpeakSample = { sample -> speakToggle(sample) }
                        )

                        AstraModuleType.PICTURE -> AstraPictureVisionPanel(
                            module = activeModule,
                            attachedBitmap = attachedBitmap,
                            outputText = outputText,
                            errorText = errorText,
                            isLoading = isLoading,
                            isSpeaking = isSpeaking,
                            onBitmapPicked = onBitmapPicked,
                            onRunPrompt = onRunPrompt,
                            onSpeakToggle = speakToggle
                        )

                        AstraModuleType.SEARCH -> AstraSearchPanel(
                            memories = memories,
                            onOpenTool = onOpenTool
                        )

                        AstraModuleType.MEMORY -> AstraMemoryPanel(
                            memories = memories,
                            onAddMemory = onAddMemory,
                            onTogglePin = onTogglePinMemory,
                            onDeleteMemory = onDeleteMemory
                        )

                        AstraModuleType.VIDEO_SCRIPT -> AstraEyeVideoPanel(
                            module = activeModule,
                            attachedBitmap = attachedBitmap,
                            outputText = outputText,
                            errorText = errorText,
                            isLoading = isLoading,
                            isSpeaking = isSpeaking,
                            onBitmapPicked = onBitmapPicked,
                            onRunPrompt = onRunPrompt,
                            onSpeakToggle = speakToggle
                        )

                        AstraModuleType.TRANSLATE_URDU -> AstraPromptBox(
                            module = activeModule,
                            hasAttachment = false,
                            outputText = outputText,
                            errorText = errorText,
                            isLoading = isLoading,
                            isSpeaking = isSpeaking,
                            onRunPrompt = onRunPrompt,
                            onSpeakToggle = speakToggle
                        )

                        AstraModuleType.CODE_THINK -> AstraPromptBox(
                            module = activeModule,
                            hasAttachment = false,
                            outputText = outputText,
                            errorText = errorText,
                            isLoading = isLoading,
                            isSpeaking = isSpeaking,
                            onRunPrompt = onRunPrompt,
                            onSpeakToggle = speakToggle,
                            onSaveAsTask = { title, goal ->
                                onSaveAsTask(title, goal)
                                Toast.makeText(context, "Saved to Long Task Runner!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AstraModuleCard(
    module: AstraFeatureItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(module.imageRes)
    } else {
        null
    }
    val cardImageReq = remember(module.imageRes, context) {
        ImageRequest.Builder(context)
            .data(module.imageRes)
            .size(560, 420)
            .allowRgb565(true)
            .crossfade(false)
            .build()
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, ObsidianBorder.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("astra_card_${module.id}"),
        color = ObsidianCard,
        tonalElevation = 3.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(ObsidianDeep)
            ) {
                AsyncImage(
                    model = cardImageReq,
                    contentDescription = module.title,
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
                                1.0f to ObsidianCard.copy(alpha = 0.90f)
                            )
                        )
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                AstraBadge(text = module.badge, isLive = module.isLiveLocal)
            }
        }
    }
}

@Composable
private fun AstraBadge(text: String, isLive: Boolean) {
    val bg = if (isLive) EmeraldContainer else GoldContainer
    val fg = if (isLive) EmeraldAccent else GoldBright
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg.copy(alpha = 0.92f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (isLive) Icons.Rounded.Verified else Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(11.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
