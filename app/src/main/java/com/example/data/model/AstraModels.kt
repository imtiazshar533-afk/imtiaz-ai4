package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class AstraModuleType {
    EYE_VIDEO,
    VOICE,
    PICTURE,
    SEARCH,
    MEMORY,
    VIDEO_SCRIPT,
    TRANSLATE_URDU,
    CODE_THINK
}

data class AstraFeatureItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val isLiveLocal: Boolean,
    val type: AstraModuleType,
    val icon: ImageVector,
    @DrawableRes val imageRes: Int,
    val description: String,
    val promptHint: String = ""
)

object AstraCatalog {
    val modules: List<AstraFeatureItem> = listOf(
        AstraFeatureItem(
            id = "astra_eye_tracking_video",
            title = "Eye Tracking (Video)",
            subtitle = "Video clip check & gaze guide",
            badge = "Video Tool • Honest",
            isLiveLocal = true,
            type = AstraModuleType.EYE_VIDEO,
            icon = Icons.Rounded.Visibility,
            imageRes = R.drawable.img_astra_eyetrack_1798353702139,
            description = "Pick any video to inspect real local clip details (duration, resolution, frame size) on-device, or attach a camera snapshot. Real-time iris/gaze tracking needs dedicated ML Kit Face Mesh models or Firebase cloud vision — no fake gaze dots are shown.",
            promptHint = "Example: Summarize focus points to review in this video."
        ),
        AstraFeatureItem(
            id = "astra_voice",
            title = "Voice (Talk & Listen)",
            subtitle = "Mic + Male / Female TTS",
            badge = "Live On-Device",
            isLiveLocal = true,
            type = AstraModuleType.VOICE,
            icon = Icons.Rounded.Mic,
            imageRes = R.drawable.img_feat_36_talkingmic_1798297427734,
            description = "Real SpeechRecognizer microphone and Text-to-Speech in Urdu or English with Male and Female voice options right inside Imtiaz Shar AI."
        ),
        AstraFeatureItem(
            id = "astra_picture",
            title = "Picture (Vision & Camera)",
            subtitle = "Photo picker & camera scan",
            badge = "AI • Needs Firebase",
            isLiveLocal = false,
            type = AstraModuleType.PICTURE,
            icon = Icons.Rounded.Image,
            imageRes = R.drawable.img_feat_41_boardurdu_1798297445939,
            description = "Choose a photo from Gallery or snap with Camera to describe objects, read signs/text in Urdu, or prepare questions — runs fast with zero broad storage permissions.",
            promptHint = "Example: Read this photo and explain what is inside in Urdu."
        ),
        AstraFeatureItem(
            id = "astra_search",
            title = "Search (Tools, Memory & Web)",
            subtitle = "Instant local + Google search",
            badge = "Live On-Device",
            isLiveLocal = true,
            type = AstraModuleType.SEARCH,
            icon = Icons.Rounded.Search,
            imageRes = R.drawable.img_feat_10_research_1798297323504,
            description = "Light, instant search across all 100 Imtiaz Shar AI tools, your saved Astra Memories, and one-tap Google Web search."
        ),
        AstraFeatureItem(
            id = "astra_memory",
            title = "Memory (Saved Vault)",
            subtitle = "Persistent offline Room notes",
            badge = "Live On-Device",
            isLiveLocal = true,
            type = AstraModuleType.MEMORY,
            icon = Icons.Rounded.Memory,
            imageRes = R.drawable.img_feat_06_tasks_1798297307619,
            description = "Save, pin, search, and manage facts, shop rules, Urdu phrases, and personal preferences locally on your phone so nothing is lost."
        ),
        AstraFeatureItem(
            id = "astra_video_script",
            title = "Video & Animation",
            subtitle = "Clip inspector & storyboard",
            badge = "AI • Needs Firebase",
            isLiveLocal = false,
            type = AstraModuleType.VIDEO_SCRIPT,
            icon = Icons.Rounded.MovieCreation,
            imageRes = R.drawable.img_feat_08_video_1798297323319,
            description = "Inspect a local video clip or draft fast scenes, camera angles, and voiceover scripts with read-aloud support.",
            promptHint = "Example: Plan a 60-second product promo video script."
        ),
        AstraFeatureItem(
            id = "astra_urdu_translate",
            title = "Live Translate (Urdu)",
            subtitle = "Real Urdu ↔ English Voice",
            badge = "Live On-Device",
            isLiveLocal = true,
            type = AstraModuleType.TRANSLATE_URDU,
            icon = Icons.Rounded.Translate,
            imageRes = R.drawable.img_feat_17_urduvoice_1798297341505,
            description = "Real ML Kit Urdu ↔ English translator with Mic input, Male/Female Speaker playback, offline pack support, and Firebase config status.",
            promptHint = "Speak or type Urdu / English to translate instantly."
        ),
        AstraFeatureItem(
            id = "astra_code_think",
            title = "Deep Think & Code",
            subtitle = "Step plan & save to Tasks",
            badge = "AI • Needs Firebase",
            isLiveLocal = false,
            type = AstraModuleType.CODE_THINK,
            icon = Icons.Rounded.Code,
            imageRes = R.drawable.img_feat_07_code_1798297323591,
            description = "Break down tough coding, math, or business questions step by step — and save any goal straight to your Long Task Runner.",
            promptHint = "Example: Plan steps to build a lightweight shop billing app."
        )
    )
}
