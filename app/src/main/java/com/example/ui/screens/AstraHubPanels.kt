package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppProfileEntity
import com.example.data.local.AstraMemoryEntity
import com.example.data.model.AstraFeatureItem
import com.example.data.model.FeatureCatalog
import com.example.data.model.FeatureItem
import com.example.ui.components.FirebaseSampleBanner
import com.example.ui.components.NoticeCallout
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyInfo
import com.example.util.ExternalIntents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class LocalVideoInfo(
    val displayName: String,
    val durationSec: Long,
    val width: Int,
    val height: Int,
    val sizeKb: Long
)

private fun readVideoInfoSafely(context: Context, uri: Uri): LocalVideoInfo? {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
        val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0

        var name = "Selected video"
        var sizeBytes = 0L
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) cursor.getString(nameIdx)?.let { name = it }
                if (sizeIdx >= 0) sizeBytes = cursor.getLong(sizeIdx)
            }
        }
        LocalVideoInfo(
            displayName = name,
            durationSec = (durationMs / 1000L).coerceAtLeast(0L),
            width = width,
            height = height,
            sizeKb = (sizeBytes / 1024L).coerceAtLeast(0L)
        )
    } catch (_: Exception) {
        null
    } finally {
        runCatching { retriever.release() }
    }
}

@Composable
fun AstraEyeVideoPanel(
    module: AstraFeatureItem,
    attachedBitmap: Bitmap?,
    outputText: String?,
    errorText: String?,
    isLoading: Boolean,
    isSpeaking: Boolean,
    onBitmapPicked: (Bitmap?) -> Unit,
    onRunPrompt: (String, AstraFeatureItem, Boolean) -> Unit,
    onSpeakToggle: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var videoInfo by remember(module.id) { mutableStateOf<LocalVideoInfo?>(null) }
    var readingMeta by remember { mutableStateOf(false) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            readingMeta = true
            scope.launch {
                val info = withContext(Dispatchers.IO) { readVideoInfoSafely(context, uri) }
                videoInfo = info
                readingMeta = false
                if (info == null) {
                    Toast.makeText(context, "Could not read video details.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            onBitmapPicked(bitmap)
            Toast.makeText(context, "تصویر آ گئی! (Frame captured)", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { cameraLauncher.launch(null) }.onFailure {
                Toast.makeText(context, "کیمرہ دستیاب نہیں ہے۔ ویڈیو یا گیلری استعمال کریں۔", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(context, "کیمرہ کی اجازت نہیں ملی۔", Toast.LENGTH_LONG).show()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = ObsidianCard
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SkyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, tint = SkyInfo)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Lightweight Video Inspector",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Fast metadata read — won't hang your phone",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (readingMeta) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Inspecting clip…", style = MaterialTheme.typography.bodySmall)
                    }
                } else if (videoInfo != null) {
                    val info = videoInfo!!
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(info.displayName, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = EmeraldAccent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Duration: ${info.durationSec}s • Resolution: ${info.width}×${info.height}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        if (info.sizeKb > 0) {
                            Text("Size: ${String.format(Locale.US, "%.2f", info.sizeKb / 1024.0)} MB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                if (attachedBitmap != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            bitmap = attachedBitmap.asImageBitmap(),
                            contentDescription = "Captured preview frame",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                        ) {
                            IconButton(
                                onClick = { onBitmapPicked(null) },
                                modifier = Modifier.testTag("astra_remove_eye_photo")
                            ) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Remove frame", tint = CoralAlert)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("astra_pick_video_button")
                    ) {
                        Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick Video")
                    }
                    OutlinedButton(
                        onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("astra_snap_eye_button")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Snap Frame")
                    }
                }

                NoticeCallout(
                    text = "Honest note: Live iris/gaze eye-tracking inside video requires heavy ML Kit Face Mesh models or Firebase cloud vision. To keep your phone fast and avoid fake results, no simulated gaze dots or invented focus scores are drawn.",
                    isWarning = true
                )
            }
        }

        AstraPromptBox(
            module = module,
            hasAttachment = attachedBitmap != null || videoInfo != null,
            outputText = outputText,
            errorText = errorText,
            isLoading = isLoading,
            isSpeaking = isSpeaking,
            onRunPrompt = onRunPrompt,
            onSpeakToggle = onSpeakToggle
        )
    }
}

@Composable
fun AstraVoiceQuickPanel(
    profile: AppProfileEntity,
    onVoiceGenderChange: (String) -> Unit,
    onOpenFullVoiceHub: () -> Unit,
    onSpeakSample: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GoldBright.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GoldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, tint = GoldBright)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Live Voice (Urdu & English)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Real SpeechRecognizer + Male/Female TTS",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = profile.voiceGender == "MALE",
                    onClick = { onVoiceGenderChange("MALE") },
                    label = { Text("Male Voice") },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("astra_voice_male")
                )
                FilterChip(
                    selected = profile.voiceGender == "FEMALE",
                    onClick = { onVoiceGenderChange("FEMALE") },
                    label = { Text("Female Voice") },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("astra_voice_female")
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenFullVoiceHub,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("astra_open_voice_hub")
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Talking Mic")
                }
                OutlinedButton(
                    onClick = {
                        onSpeakSample("Assalam-o-Alaikum Imtiaz Shar! Voice mode is ready and fast.")
                    },
                    modifier = Modifier
                        .heightIn(min = 50.dp)
                        .testTag("astra_test_voice_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Test")
                }
            }
        }
    }
}

@Composable
fun AstraPictureVisionPanel(
    module: AstraFeatureItem,
    attachedBitmap: Bitmap?,
    outputText: String?,
    errorText: String?,
    isLoading: Boolean,
    isSpeaking: Boolean,
    onBitmapPicked: (Bitmap?) -> Unit,
    onRunPrompt: (String, AstraFeatureItem, Boolean) -> Unit,
    onSpeakToggle: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    runCatching {
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        context.contentResolver.openInputStream(uri)?.use {
                            BitmapFactory.decodeStream(it, null, bounds)
                        }
                        var sampleSize = 1
                        while (bounds.outHeight / sampleSize > 1024 || bounds.outWidth / sampleSize > 1024) {
                            sampleSize *= 2
                        }
                        val opts = BitmapFactory.Options().apply {
                            inSampleSize = sampleSize
                            inPreferredConfig = Bitmap.Config.RGB_565
                        }
                        context.contentResolver.openInputStream(uri)?.use {
                            BitmapFactory.decodeStream(it, null, opts)
                        }
                    }.getOrNull()
                }
                if (decoded != null) {
                    onBitmapPicked(decoded)
                    Toast.makeText(context, "تصویر منتخب ہو گئی! (Photo ready)", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "تصویر نہیں کھل سکی۔ کوئی اور تصویر چنیں۔", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            onBitmapPicked(bitmap)
            Toast.makeText(context, "کیمرہ تصویر آ گئی! (Photo captured)", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPerm = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { cameraLauncher.launch(null) }.onFailure {
                Toast.makeText(context, "کیمرہ دستیاب نہیں ہے۔ گیلری سے تصویر چنیں۔", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(context, "کیمرہ کی اجازت نہیں ملی۔ گیلری سے تصویر چنیں۔", Toast.LENGTH_LONG).show()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = ObsidianCard
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (attachedBitmap != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            bitmap = attachedBitmap.asImageBitmap(),
                            contentDescription = "Selected picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                        ) {
                            IconButton(
                                onClick = { onBitmapPicked(null) },
                                modifier = Modifier.testTag("astra_remove_photo")
                            ) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Remove photo", tint = CoralAlert)
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(128.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Choose a photo or open Camera", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("astra_pick_photo_button")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gallery")
                    }
                    OutlinedButton(
                        onClick = { cameraPerm.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("astra_camera_button")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Camera")
                    }
                }
            }
        }

        AstraPromptBox(
            module = module,
            hasAttachment = attachedBitmap != null,
            outputText = outputText,
            errorText = errorText,
            isLoading = isLoading,
            isSpeaking = isSpeaking,
            onRunPrompt = onRunPrompt,
            onSpeakToggle = onSpeakToggle
        )
    }
}

@Composable
fun AstraSearchPanel(
    memories: List<AstraMemoryEntity>,
    onOpenTool: (FeatureItem) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }

    val matchingTools = remember(query) {
        val q = query.trim()
        if (q.isEmpty()) FeatureCatalog.allFeatures.take(6)
        else FeatureCatalog.allFeatures.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.subtitle.contains(q, ignoreCase = true) ||
                it.number.toString() == q
        }.take(12)
    }

    val matchingMemories = remember(query, memories) {
        val q = query.trim()
        if (q.isEmpty()) memories.take(4)
        else memories.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.content.contains(q, ignoreCase = true) ||
                it.tag.contains(q, ignoreCase = true)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search 100 tools, saved memories, or web…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = ObsidianBorder,
                focusedContainerColor = ObsidianCard,
                unfocusedContainerColor = ObsidianCard
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("astra_search_input")
        )

        Button(
            onClick = { ExternalIntents.openWebSearch(context, query.ifBlank { "Imtiaz Shar AI" }) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("astra_web_search_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (query.isBlank()) "Search Google Web" else "Search Google for \"$query\"")
        }

        if (matchingMemories.isNotEmpty()) {
            Text(
                text = "Saved Memories (${matchingMemories.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = GoldBright
            )
            matchingMemories.forEach { mem ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GoldBright.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCard
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(mem.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                        Text(mem.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        Text(
            text = if (query.isBlank()) "Quick Tools (${FeatureCatalog.allFeatures.size} total)" else "Matching Tools (${matchingTools.size})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = EmeraldAccent
        )
        matchingTools.forEach { item ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                    .clickable { onOpenTool(item) },
                color = ObsidianCard
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("#${item.number}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldAccent)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
fun AstraMemoryPanel(
    memories: List<AstraMemoryEntity>,
    onAddMemory: (String, String, String) -> Unit,
    onTogglePin: (AstraMemoryEntity) -> Unit,
    onDeleteMemory: (Long) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GoldBright.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = ObsidianCard
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Memory, contentDescription = null, tint = GoldBright)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Offline Memory Vault", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                        Text("${memories.size} saved • Stored fast in Room", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Button(
                    onClick = { showAdd = true },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("astra_add_memory_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save")
                }
            }
        }

        if (memories.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianCard
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(34.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("No memories saved yet", style = MaterialTheme.typography.titleSmall)
                    Text("Tap Save to store facts, shop rules, or Urdu notes offline.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            memories.forEach { mem ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (mem.isPinned) GoldBright.copy(alpha = 0.5f) else ObsidianBorder,
                            RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianCard
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(mem.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(EmeraldContainer)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(mem.tag, style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                                }
                            }
                            if (mem.content.isNotBlank()) {
                                Text(mem.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(dateFormat.format(Date(mem.updatedAt)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        }
                        IconButton(
                            onClick = { onTogglePin(mem) },
                            modifier = Modifier.testTag("astra_pin_memory_${mem.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = if (mem.isPinned) "Unpin memory" else "Pin memory",
                                tint = if (mem.isPinned) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onDeleteMemory(mem.id) },
                            modifier = Modifier.testTag("astra_delete_memory_${mem.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete memory", tint = CoralAlert)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        val tags = listOf("General", "Personal", "Shop", "Study", "Urdu")
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var selectedTag by remember { mutableStateOf("General") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = ObsidianCard,
            title = { Text("Save New Memory") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Short Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("astra_memory_title_input")
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("What should I remember?") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("astra_memory_content_input")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(tags) { tag ->
                            FilterChip(
                                selected = selectedTag == tag,
                                onClick = { selectedTag = tag },
                                label = { Text(tag) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddMemory(title, content, selectedTag)
                        showAdd = false
                    },
                    enabled = title.isNotBlank() || content.isNotBlank(),
                    modifier = Modifier.testTag("astra_memory_save_confirm")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AstraPromptBox(
    module: AstraFeatureItem,
    hasAttachment: Boolean,
    outputText: String?,
    errorText: String?,
    isLoading: Boolean,
    isSpeaking: Boolean,
    onRunPrompt: (String, AstraFeatureItem, Boolean) -> Unit,
    onSpeakToggle: (String) -> Unit,
    onSaveAsTask: ((String, String) -> Unit)? = null
) {
    var prompt by remember(module.id) { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FirebaseSampleBanner()

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = ObsidianCard
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Ask ${module.title}") },
                    placeholder = { Text(module.promptHint.ifBlank { "Type your prompt…" }) },
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("astra_prompt_input")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            onRunPrompt(prompt.ifBlank { module.promptHint.ifBlank { module.title } }, module, hasAttachment)
                        },
                        enabled = !isLoading,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("astra_run_prompt_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Running…")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Run (Sample AI)")
                        }
                    }

                    if (onSaveAsTask != null) {
                        OutlinedButton(
                            onClick = {
                                val text = prompt.trim().ifBlank { module.title }
                                onSaveAsTask(text.take(40), text)
                            },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("astra_save_task_button")
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = "Save as Task", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        if (!errorText.isNullOrBlank()) {
            NoticeCallout(text = errorText, isWarning = true)
        }

        if (!outputText.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, EmeraldAccent.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = ObsidianCard
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Output • Sample Mode", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldAccent)
                        IconButton(onClick = { onSpeakToggle(outputText) }, modifier = Modifier.testTag("astra_speak_output_button")) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isSpeaking) "Stop" else "Read aloud",
                                tint = EmeraldAccent
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(outputText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
