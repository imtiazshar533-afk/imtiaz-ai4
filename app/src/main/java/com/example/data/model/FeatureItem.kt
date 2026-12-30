package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CarRepair
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhonelinkErase
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class FeatureCategory(val label: String) {
    ALL("All 100"),
    VOICE_AI("Voice & Urdu"),
    VISION("Photo & Scan"),
    CREATE("Create & Code"),
    BUSINESS("Shop & Plans"),
    SAFETY("Tools & Safety"),
    REALITY_CHECK("Hardware Limits")
}

enum class FeatureCapability(val badge: String) {
    LIVE_LOCAL("Live On-Device"),
    AI_SAMPLE("AI • Needs Firebase"),
    DEVICE_LINK("Live System Tool"),
    HARDWARE_LIMIT("Hardware Limit")
}

enum class FeatureActionType {
    OPEN_VOICE,
    OPEN_SHOP,
    OPEN_TASKS,
    OPEN_ACCOUNT,
    NETWORK_CHECK,
    MAGNETIC_METER,
    EARTHQUAKE_SENSOR,
    UDHAR_BOOK,
    OWNER_LOCK,
    PHOTO_AI,
    PROMPT_AI,
    AUDIO_AI,
    MAPS_ROUTE,
    EMERGENCY_ALERT,
    FIND_MOBILE,
    GAME_STUDIO,
    LIVE_TRANSLATE,
    AI_TEAM_MEETING,
    REAL_GAME_MAKER,
    HARDWARE_GUIDE
}

data class FeatureItem(
    val number: Int,
    val id: String,
    val title: String,
    val subtitle: String,
    val category: FeatureCategory,
    val capability: FeatureCapability,
    val actionType: FeatureActionType,
    val icon: ImageVector,
    @DrawableRes val imageRes: Int,
    val detailDescription: String,
    val promptHint: String = "",
    val specialNotice: String? = null,
    val creditCostNote: String = "Owner: Free • Standard: 1 credit"
)

object FeatureCatalog {
    val allFeatures: List<FeatureItem> = listOf(
        FeatureItem(
            number = 1,
            id = "underground_gold",
            title = "Underground Gold & 1km Scan",
            subtitle = "Ground scan reality guide",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.Terrain,
            imageRes = R.drawable.img_feat_01_gold_1798297307671,
            detailDescription = "Standard smartphones do not contain ground-penetrating radar, seismic arrays, or mineral sensors capable of detecting gold or objects 1 km underground. To search underground legally and accurately, geologists use Ground-Penetrating Radar (GPR), resistivity meters, magnetometers, and licensed mineral surveys.",
            specialNotice = "No fake gold beep or simulated underground radar is shown. Real mineral exploration requires specialized geological instruments."
        ),
        FeatureItem(
            number = 2,
            id = "building_photo_design",
            title = "Building Design from Photo",
            subtitle = "Place photo → building concept",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.HomeWork,
            imageRes = R.drawable.img_feat_02_building_1798297305715,
            detailDescription = "Select or capture a photo of an empty plot or street corner to generate architectural style suggestions, floor layout ideas, and estimated material notes.",
            promptHint = "Example: Suggest a 2-story modern house with parking for this plot."
        ),
        FeatureItem(
            number = 3,
            id = "camera_network_speed",
            title = "Live Network Speed Check",
            subtitle = "Real Wi-Fi / 4G / 5G signal test",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.NETWORK_CHECK,
            icon = Icons.Rounded.NetworkCheck,
            imageRes = R.drawable.img_feat_03_netspeed_1798297305961,
            detailDescription = "Inspect your phone's real active connection type, estimated downstream/upstream bandwidth from Android NetworkCapabilities, and metered status right now."
        ),
        FeatureItem(
            number = 4,
            id = "game_creator",
            title = "Imtiaz City Game Studio",
            subtitle = "Play live city game + AI builder",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.GAME_STUDIO,
            icon = Icons.Rounded.SportsEsports,
            imageRes = R.drawable.img_feat_04_game_1798297306599,
            detailDescription = "Play the built-in Imtiaz City Rush driving & police chase game right now (smooth 60fps controls, nitro, cash coins, police heat stars, saved high score) AND draft new game blueprints below.",
            promptHint = "Example: Create a realistic desert rally racing game design with levels.",
            specialNotice = "Honest note: No phone app can compile a separate AAA GTA-6-scale 3D APK inside the phone itself. Enjoy the real built-in Imtiaz City Rush game above!",
            creditCostNote = "Owner: Free • Built-in game: Free for all"
        ),
        FeatureItem(
            number = 5,
            id = "astra_voice_video_ai",
            title = "Imtiaz Shar Voice & Video AI",
            subtitle = "Listen, talk & understand",
            category = FeatureCategory.VOICE_AI,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.OPEN_VOICE,
            icon = Icons.Rounded.Psychology,
            imageRes = R.drawable.img_feat_05_voiceai_1798297308114,
            detailDescription = "Talk naturally using the microphone button below the typing box, hear replies in a Male or Female voice, and send prompts in Urdu or English."
        ),
        FeatureItem(
            number = 6,
            id = "long_running_tasks",
            title = "Long Task Runner & Queue",
            subtitle = "Track multi-step projects",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_TASKS,
            icon = Icons.Rounded.Schedule,
            imageRes = R.drawable.img_feat_06_tasks_1798297307619,
            detailDescription = "Queue big research, coding, or business tasks locally in Room and step through persistent milestones with notes — never lose track of your progress."
        ),
        FeatureItem(
            number = 7,
            id = "app_web_code_fixer",
            title = "App, Web & Game Code Fixer",
            subtitle = "Write & debug code",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Code,
            imageRes = R.drawable.img_feat_07_code_1798297323591,
            detailDescription = "Paste your Android, HTML/CSS/JS, Python, or game code error and describe what you want built or fixed.",
            promptHint = "Example: Build a responsive shop billing web page or fix a Kotlin crash."
        ),
        FeatureItem(
            number = 8,
            id = "video_animation_studio",
            title = "Video & Animation Script",
            subtitle = "Storyboard & scene planner",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.MovieCreation,
            imageRes = R.drawable.img_feat_08_video_1798297323319,
            detailDescription = "Turn your prompt into detailed video scenes, camera angles, voiceover scripts, and animation timelines.",
            promptHint = "Example: 60-second animated commercial for a mobile repair shop.",
            creditCostNote = "Owner: Free • Standard: Max 5-min draft in 50 free credits"
        ),
        FeatureItem(
            number = 9,
            id = "design_3d_studio",
            title = "3D Design Blueprint",
            subtitle = "Dimensions & modeling plan",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.ViewInAr,
            imageRes = R.drawable.img_feat_09_3d_1798297323579,
            detailDescription = "Draft 3D object specifications, dimensions, Blender/CAD steps, materials, and lighting plans from a text prompt.",
            promptHint = "Example: Modern wooden reception desk with LED strip dimensions."
        ),
        FeatureItem(
            number = 10,
            id = "deep_research_report",
            title = "Long Research Report",
            subtitle = "Structured multi-section report",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.FindInPage,
            imageRes = R.drawable.img_feat_10_research_1798297323504,
            detailDescription = "Generate executive summaries, market comparisons, pros/cons, and action checklists saved right to your workspace.",
            promptHint = "Example: Solar panel business profit & cost report for Pakistan."
        ),
        FeatureItem(
            number = 11,
            id = "owner_free_access",
            title = "Owner Free Access",
            subtitle = "Imtiaz Shar • Admin Profile",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_ACCOUNT,
            icon = Icons.Rounded.VerifiedUser,
            imageRes = R.drawable.img_feat_11_owner_1798297324334,
            detailDescription = "Owner & Admin profile for Imtiaz Shar (imtiazshar533@gmail.com). Marked always FREE locally; full verified owner access across devices requires Google Sign-In with Firebase."
        ),
        FeatureItem(
            number = 12,
            id = "monthly_plan_20k",
            title = "Monthly Plan (20,000 PKR)",
            subtitle = "Subscription rules & tiers",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_ACCOUNT,
            icon = Icons.Rounded.AccountBalanceWallet,
            imageRes = R.drawable.img_feat_12_plan_clean_1798297339173,
            detailDescription = "View membership rules: Owner Imtiaz Shar is always free. Standard users get 50 free credits (up to 5-min video drafts; no big games). Pro membership is listed at 20,000 PKR/month."
        ),
        FeatureItem(
            number = 13,
            id = "zoom_40km",
            title = "40km Ultra Clear Zoom",
            subtitle = "Optical physics reality guide",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.ZoomIn,
            imageRes = R.drawable.img_feat_13_zoom_1798297339879,
            detailDescription = "No phone lens can resolve clear detail 40 kilometers away due to sensor optics, diffraction limits, atmospheric haze, and Earth curvature. Real long-distance viewing requires high-aperture spotting scopes, DSLR telephoto lenses (600mm+), or astronomical telescopes.",
            specialNotice = "Digital zoom only crops pixels; it cannot invent real detail lost across 40 km."
        ),
        FeatureItem(
            number = 14,
            id = "car_speed_video",
            title = "Car Speed Estimation Guide",
            subtitle = "Video reference calculator",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.Speed,
            imageRes = R.drawable.img_feat_14_carspeed_1798297340077,
            detailDescription = "Attach a road photo/frame and provide the known distance between two landmarks plus elapsed seconds to estimate approximate speed (Distance ÷ Time).",
            promptHint = "Example: Car crossed 30 meters in 1.5 seconds — calculate km/h."
        ),
        FeatureItem(
            number = 15,
            id = "lie_detector_check",
            title = "Lie Detector Check",
            subtitle = "Scientific accuracy notice",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.GppMaybe,
            imageRes = R.drawable.img_feat_15_liecheck_1798297340685,
            detailDescription = "A smartphone voice or video app cannot reliably detect whether someone is lying. Even clinical polygraphs have high false-positive rates and cannot prove deception from speech tone or facial video alone.",
            specialNotice = "This app will never falsely accuse a real person of lying using guessed percentages."
        ),
        FeatureItem(
            number = 16,
            id = "find_lost_person_photo",
            title = "Find Lost Person or Item",
            subtitle = "Safety & search guide",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.PersonSearch,
            imageRes = R.drawable.img_feat_16_lostperson_1798297341852,
            detailDescription = "This app does not have access to CCTV networks, live satellite tracking, or public facial-recognition databases to track lost people or items globally. If someone is missing, contact local police (15), Rescue 1122, or official missing-person registries immediately.",
            specialNotice = "For privacy and technical reality, global tracking from a single photo is not available."
        ),
        FeatureItem(
            number = 17,
            id = "instant_urdu_translator",
            title = "Live Translate Urdu",
            subtitle = "Urdu ↔ English Voice (Real)",
            category = FeatureCategory.VOICE_AI,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.LIVE_TRANSLATE,
            icon = Icons.Rounded.Translate,
            imageRes = R.drawable.img_feat_17_urduvoice_1798297341505,
            detailDescription = "Real on-device Urdu ↔ English translator (ML Kit). Speak with Mic, hear Male/Female Speaker, works fast with no Sample Mode. Needs internet once to download language pack."
        ),
        FeatureItem(
            number = 18,
            id = "old_photo_restore",
            title = "Old & Blurry Photo Restore",
            subtitle = "Photo clarity workflow",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.AutoFixHigh,
            imageRes = R.drawable.img_feat_18_restorephoto_1798297341809,
            detailDescription = "Select an old or faded photo to review restoration tips, contrast/lighting notes, and prepare for AI enhancement once Firebase AI Logic is enabled.",
            promptHint = "Example: Suggest how to repair scratches and fade on this old portrait."
        ),
        FeatureItem(
            number = 19,
            id = "rain_weather_forecast",
            title = "Rain & Weather Outlook",
            subtitle = "Local rain checklist & forecast",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.WaterDrop,
            imageRes = R.drawable.img_feat_19_rain_1798297357591,
            detailDescription = "Enter your city or region for seasonal rain preparation notes. For live radar alerts right now, check your official meteorological department (e.g., PMD Weather).",
            promptHint = "Example: Rain preparedness and monsoon timing for Lahore or Karachi."
        ),
        FeatureItem(
            number = 20,
            id = "full_film_script",
            title = "20–40 Min Film Maker",
            subtitle = "Full screenplay & act outline",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.AutoAwesome,
            imageRes = R.drawable.img_feat_20_film_1798297357764,
            detailDescription = "Generate a complete 20 to 40 minute film treatment, character list, act-by-act breakdown, and scene dialogue from a single prompt.",
            promptHint = "Example: 30-minute dramatic short film set in rural Sindh.",
            creditCostNote = "Owner: Free • Standard: Pro Credits required"
        ),
        FeatureItem(
            number = 21,
            id = "health_photo_info",
            title = "Health & Symptom Photo Info",
            subtitle = "General info • Not a diagnosis",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.MedicalInformation,
            imageRes = R.drawable.img_feat_21_health_1798297358117,
            detailDescription = "Attach a photo and ask general health questions to prepare questions for your doctor. This tool does NOT diagnose disease or replace medical care.",
            promptHint = "Example: What questions should I ask a doctor about this skin rash?",
            specialNotice = "IMPORTANT: An AI app cannot diagnose illness. Always visit a qualified doctor or hospital for medical conditions."
        ),
        FeatureItem(
            number = 22,
            id = "food_recipe_photo",
            title = "Food Photo → Recipe",
            subtitle = "Ingredients & Urdu steps",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.Restaurant,
            imageRes = R.drawable.img_feat_22_food_1798297359682,
            detailDescription = "Pick a photo of any dish to get likely ingredients, cooking steps, prep time, and tips in English or Urdu.",
            promptHint = "Example: How do I cook this dish step-by-step in Urdu?"
        ),
        FeatureItem(
            number = 23,
            id = "ai_teacher",
            title = "AI Teacher & Tutor",
            subtitle = "Explain every question clearly",
            category = FeatureCategory.VOICE_AI,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.School,
            imageRes = R.drawable.img_feat_23_teacher_1798297386618,
            detailDescription = "Ask any Math, Science, English, Islamiyat, or Computer question for a calm, step-by-step explanation in English or Urdu.",
            promptHint = "Example: Explain Newton's 3 laws simply with Urdu examples."
        ),
        FeatureItem(
            number = 24,
            id = "shop_accounts",
            title = "Shop Accounts & Ledger",
            subtitle = "Real income, expense & profit",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_SHOP,
            icon = Icons.Rounded.Storefront,
            imageRes = R.drawable.img_feat_24_shop_1798297386189,
            detailDescription = "Record every shop sale and expense locally on your device using Room SQLite. Automatically tracks total earned, expenses, and net profit in PKR."
        ),
        FeatureItem(
            number = 25,
            id = "house_interior_design",
            title = "House Interior Design",
            subtitle = "Room photo → layout ideas",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.Architecture,
            imageRes = R.drawable.img_feat_25_interior_1798297408731,
            detailDescription = "Upload a photo of a bedroom, TV lounge, or kitchen to receive color palettes, furniture placement, lighting, and decor ideas.",
            promptHint = "Example: Give a modern emerald & gold TV lounge redesign."
        ),
        FeatureItem(
            number = 26,
            id = "songs_music_composer",
            title = "Songs & Music Lyrics",
            subtitle = "Poetry, Urdu lyrics & chords",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.MusicNote,
            imageRes = R.drawable.img_feat_26_music_1798297410291,
            detailDescription = "Write original Urdu, Punjabi, Sindhi, or English song lyrics, chorus hooks, mood direction, and tempo notes.",
            promptHint = "Example: Write a soulful Urdu friendship song chorus at 85 BPM."
        ),
        FeatureItem(
            number = 27,
            id = "road_closed_route",
            title = "Road Closure & Live Route",
            subtitle = "Open real Maps traffic view",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.DEVICE_LINK,
            actionType = FeatureActionType.MAPS_ROUTE,
            icon = Icons.Rounded.Route,
            imageRes = R.drawable.img_feat_27_roadroute_1798297408944,
            detailDescription = "Open Google Maps directly to view live traffic, road closures, and real alternate routes around your destination."
        ),
        FeatureItem(
            number = 28,
            id = "fire_danger_alert",
            title = "Fire & Emergency Alert",
            subtitle = "Quick dial 1122 / 15 / 16",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.DEVICE_LINK,
            actionType = FeatureActionType.EMERGENCY_ALERT,
            icon = Icons.Rounded.Emergency,
            imageRes = R.drawable.img_feat_28_firealert_1798297409916,
            detailDescription = "Immediate emergency dial shortcuts for Rescue 1122, Fire Brigade 16, and Police 15, plus calm safety checklists. Note: Always rely on certified smoke alarms for 24/7 fire detection."
        ),
        FeatureItem(
            number = 29,
            id = "clothes_fashion_design",
            title = "Clothes Fashion Designer",
            subtitle = "Shalwar Kameez & modern ideas",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.Checkroom,
            imageRes = R.drawable.img_feat_29_clothes_1798297409836,
            detailDescription = "Upload a fabric photo or describe a style to plan seasonal outfits, embroidery themes, color combinations, and tailoring measurements.",
            promptHint = "Example: Design a festive men's waistcoat with this fabric color."
        ),
        FeatureItem(
            number = 30,
            id = "earn_money_ideas",
            title = "Ways to Earn Money",
            subtitle = "Honest skill & business plans",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.MonetizationOn,
            imageRes = R.drawable.img_feat_30_earnmoney_1798297408953,
            detailDescription = "Explore practical local and online income ideas matched to your budget, city, and skills — without scams or fake guarantees.",
            promptHint = "Example: Practical small business ideas with 100,000 PKR capital."
        ),
        FeatureItem(
            number = 31,
            id = "xray_bones_skin",
            title = "X-Ray Bones Through Skin",
            subtitle = "Medical imaging reality guide",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.Science,
            imageRes = R.drawable.img_feat_31_xray_1798297428515,
            detailDescription = "A smartphone camera captures only visible surface light and cannot penetrate skin to show bones or detect fractures. Detecting a broken bone requires a real hospital X-ray machine interpreted by a radiologist or doctor.",
            specialNotice = "Never rely on a phone app for bone fractures. Visit a clinic or hospital X-ray department immediately."
        ),
        FeatureItem(
            number = 32,
            id = "car_price_estimator",
            title = "Car Price from Photo",
            subtitle = "Model ID & PKR estimate notes",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.DirectionsCar,
            imageRes = R.drawable.img_feat_32_carprice_1798297428118,
            detailDescription = "Select a car photo and add year, mileage, and city to prepare a fair market value breakdown and inspection checklist.",
            promptHint = "Example: Estimate 2019 Toyota Corolla Altis price in Karachi."
        ),
        FeatureItem(
            number = 33,
            id = "free_credits_50",
            title = "50 Free Credits Wallet",
            subtitle = "Track credit balance & limits",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_ACCOUNT,
            icon = Icons.Rounded.BusinessCenter,
            imageRes = R.drawable.img_feat_33_credits_1798297428027,
            detailDescription = "Standard users receive 50 starter credits (enough for short prompts & up to a 5-minute video draft; no large games). Owner Imtiaz Shar is unlimited free."
        ),
        FeatureItem(
            number = 34,
            id = "game_apk_guide",
            title = "Game APK Export Guide",
            subtitle = "Play game + real APK build steps",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.GAME_STUDIO,
            icon = Icons.Rounded.SystemUpdate,
            imageRes = R.drawable.img_feat_34_gameapk_1798297428406,
            detailDescription = "Play the real built-in Imtiaz City Rush game directly inside this APK, and learn how standalone 3D game APKs are compiled using Android Studio, Godot, or Unity on a computer.",
            promptHint = "Example: Steps to export a 2D Android game project to APK."
        ),
        FeatureItem(
            number = 35,
            id = "buy_credits_20k",
            title = "Buy Credits / Pro Tier",
            subtitle = "PKR 20,000 monthly plan info",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_ACCOUNT,
            icon = Icons.Rounded.Explore,
            imageRes = R.drawable.img_feat_35_buycredits_1798297428177,
            detailDescription = "Review credit rules for large tasks, game code blueprints, and video drafts. Note: In-app payment processing is not connected in this offline build."
        ),
        FeatureItem(
            number = 36,
            id = "talking_mic_voice",
            title = "Talking Mic (Man / Woman)",
            subtitle = "Real TTS + Speech Recognition",
            category = FeatureCategory.VOICE_AI,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_VOICE,
            icon = Icons.Rounded.Mic,
            imageRes = R.drawable.img_feat_36_talkingmic_1798297427734,
            detailDescription = "Real on-device Text-to-Speech with Male and Female voice tuning, plus a dedicated Mic button positioned directly below the typing input box."
        ),
        FeatureItem(
            number = 37,
            id = "home_all_features",
            title = "All Features on Home Screen",
            subtitle = "Zero hidden menus • 1–100 visible",
            category = FeatureCategory.VOICE_AI,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_ACCOUNT,
            icon = Icons.Rounded.Visibility,
            imageRes = R.drawable.img_feat_37_allhome_1798297444583,
            detailDescription = "Every single requested feature from #1 to #100 is visibly listed right on the Home Screen with instant search and category filters — nothing buried inside nested settings."
        ),
        FeatureItem(
            number = 38,
            id = "car_sound_fault",
            title = "Car Sound Fault Diagnosis",
            subtitle = "Engine noise checklist & tips",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.AUDIO_AI,
            icon = Icons.Rounded.CarRepair,
            imageRes = R.drawable.img_feat_38_carsound_1798297445110,
            detailDescription = "Describe or speak the knocking, squealing, or rattling sound your car makes (cold start, braking, idle, turning) to get likely causes to discuss with a mechanic.",
            promptHint = "Example: High-pitched squealing sound only when pressing brakes."
        ),
        FeatureItem(
            number = 39,
            id = "closed_box_vision",
            title = "See Inside Closed Box",
            subtitle = "Optical scan reality guide",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.Inventory2,
            imageRes = R.drawable.img_feat_39_closedbox_1798297445172,
            detailDescription = "Visible-light cameras cannot see through solid cardboard, wood, metal, or sealed parcels. Real inspection of closed containers requires airport X-ray, millimeter-wave, or industrial CT scanners.",
            specialNotice = "No fake transparent X-ray overlay is applied to closed box photos."
        ),
        FeatureItem(
            number = 40,
            id = "plant_disease_fix",
            title = "Plant Disease & Care Fix",
            subtitle = "Leaf photo → treatment tips",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.LocalFlorist,
            imageRes = R.drawable.img_feat_40_plant_1798297444977,
            detailDescription = "Take or choose a leaf photo to review watering, sunlight, fungus, and pest treatment guidance for crops and garden plants.",
            promptHint = "Example: Yellow spots on tomato leaves — organic treatment?"
        ),
        FeatureItem(
            number = 41,
            id = "board_paper_urdu",
            title = "Read Board or Paper in Urdu",
            subtitle = "Signboard photo → Urdu reading",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.DocumentScanner,
            imageRes = R.drawable.img_feat_41_boardurdu_1798297445939,
            detailDescription = "Snap a signboard, letter, or printed page to extract text and translate it into clear Urdu — with Male or Female voice read-aloud.",
            promptHint = "Example: Read this English signboard and explain it in Urdu."
        ),
        FeatureItem(
            number = 42,
            id = "find_lost_mobile",
            title = "Find Lost Mobile",
            subtitle = "Open Google Find My Device",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.DEVICE_LINK,
            actionType = FeatureActionType.FIND_MOBILE,
            icon = Icons.Rounded.PhonelinkErase,
            imageRes = R.drawable.img_feat_42_findmobile_1798297446571,
            detailDescription = "Launch Google's official Find My Device service to ring, lock, or locate a missing Android phone linked to your Google Account — plus safety checklist steps."
        ),
        FeatureItem(
            number = 43,
            id = "gold_detector_40ft",
            title = "Gold Detector",
            subtitle = "40 ft scan reality guide",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.Terrain,
            imageRes = R.drawable.img_feat_43_golddet_1798298558357,
            detailDescription = "Smartphones cannot detect non-magnetic gold 40 feet away or produce real proximity beep tones ('tunt tunt') when approaching gold. Real gold prospecting requires dedicated Pulse Induction (PI) or VLF metal detector coils calibrated for mineralized soil.",
            specialNotice = "No fake gold beep, radar sweep, or 'gold found' popup is shown. For real short-range iron/steel detection, use #47 Metal Detector."
        ),
        FeatureItem(
            number = 44,
            id = "silver_detector",
            title = "Silver Detector",
            subtitle = "Silver coil reality guide",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.Terrain,
            imageRes = R.drawable.img_feat_44_silverdet_1798298560295,
            detailDescription = "Silver is non-ferromagnetic, so a phone's built-in magnetic compass sensor cannot detect buried silver items or jewelry. Real silver detection requires a multi-frequency VLF metal detector coil or certified XRF purity testing at a jeweler.",
            specialNotice = "No simulated silver signal is displayed. Use professional metal detection equipment for real searches."
        ),
        FeatureItem(
            number = 45,
            id = "water_underground_detector",
            title = "Water Underground Detector",
            subtitle = "Aquifer survey reality guide",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.WaterDrop,
            imageRes = R.drawable.img_feat_45_waterdet_1798298559445,
            detailDescription = "Phones cannot sense underground water tables or bore depths. Finding groundwater accurately requires hydrogeological electrical resistivity surveys (VES), borehole logs, and advice from local water-well engineers.",
            specialNotice = "No fake water depth numbers or underground water radar are shown."
        ),
        FeatureItem(
            number = 46,
            id = "treasure_map_ai",
            title = "Treasure Map AI",
            subtitle = "Heritage & terrain research",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Map,
            imageRes = R.drawable.img_feat_46_treasuremap_1798298560303,
            detailDescription = "Organize historical research notes, old trade routes, and legal site-survey checklists for heritage or geography study.",
            promptHint = "Example: How to research historic routes in Sindh legally.",
            specialNotice = "AI cannot predict or reveal real buried treasure coordinates. Always obey local archaeology & property laws."
        ),
        FeatureItem(
            number = 47,
            id = "metal_detector",
            title = "Metal Detector",
            subtitle = "Live phone magnetometer (µT)",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.MAGNETIC_METER,
            icon = Icons.Rounded.Sensors,
            imageRes = R.drawable.img_feat_47_metaldet_1798298563613,
            detailDescription = "Reads your phone's real built-in magnetic field sensor (microtesla µT) with X/Y/Z axis meters, baseline calibration, and an optional real beep when an actual magnetic spike occurs.",
            specialNotice = "Honest limit: Detects iron, steel, or magnets within a few centimeters ONLY. Cannot detect gold, silver, diamonds, or objects 40 feet away."
        ),
        FeatureItem(
            number = 48,
            id = "diamond_detector",
            title = "Diamond Detector",
            subtitle = "Gem testing reality guide",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.Diamond,
            imageRes = R.drawable.img_feat_48_diamonddet_1798298560588,
            detailDescription = "Smartphone cameras and magnetic sensors cannot distinguish real diamonds from glass or moissanite. Real testing requires a gemologist's thermal/electrical conductivity diamond tester and certified lab grading (e.g., GIA).",
            specialNotice = "No fake diamond verification score is shown."
        ),
        FeatureItem(
            number = 49,
            id = "old_coin_detector",
            title = "Old Coin Detector",
            subtitle = "Coin scan reality guide",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.MonetizationOn,
            imageRes = R.drawable.img_feat_49_oldcoin_1798298560627,
            detailDescription = "Smartphones cannot scan underground to locate buried antique coins. To search soil safely and legally, use a dedicated VLF detector coil and verify any surface coin find with a qualified numismatist.",
            specialNotice = "No simulated coin-burial radar is shown."
        ),
        FeatureItem(
            number = 50,
            id = "tunnel_detector",
            title = "Tunnel Detector",
            subtitle = "Subsurface void reality guide",
            category = FeatureCategory.REALITY_CHECK,
            capability = FeatureCapability.HARDWARE_LIMIT,
            actionType = FeatureActionType.HARDWARE_GUIDE,
            icon = Icons.Rounded.Terrain,
            imageRes = R.drawable.img_feat_50_tunnel_1798298581630,
            detailDescription = "Phones cannot see or echo-locate hollow tunnels or caves underground. Detecting subsurface voids requires ground-penetrating radar (GPR), microgravity, or seismic refraction surveys performed by civil engineers.",
            specialNotice = "No fake underground tunnel scan is displayed."
        ),
        FeatureItem(
            number = 51,
            id = "earthquake_alert",
            title = "Earthquake Alert",
            subtitle = "Live shake meter & safety",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.EARTHQUAKE_SENSOR,
            icon = Icons.Rounded.Vibration,
            imageRes = R.drawable.img_feat_51_earthquake_1798298582378,
            detailDescription = "Monitors your phone's real accelerometer for sudden local shaking/vibration (g-force delta) alongside Drop-Cover-Hold emergency safety steps and Rescue 1122 quick dial.",
            specialNotice = "Honest limit: Measures local phone vibration only — it is NOT a regional early-warning seismic alert network."
        ),
        FeatureItem(
            number = 52,
            id = "rain_alert_pk",
            title = "Rain Alert",
            subtitle = "Rain prep & PMD guidance",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.WaterDrop,
            imageRes = R.drawable.img_feat_52_rainalert_1798298582086,
            detailDescription = "Get quick rainfall preparedness checklists for your city and farm. Check Pakistan Meteorological Department (PMD) official radar for live storm warnings.",
            promptHint = "Example: Heavy rain safety tips for crops and home wiring in Sukkur."
        ),
        FeatureItem(
            number = 53,
            id = "bijli_check_ai",
            title = "Bijli Check AI",
            subtitle = "Breaker, bill & wiring guide",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.Bolt,
            imageRes = R.drawable.img_feat_53_bijli_1798298584410,
            detailDescription = "Attach a photo of an electricity bill, meter display, or breaker label to review load-saving tips and fault questions for your electrician.",
            promptHint = "Example: Why is my main MCB tripping when AC starts?",
            specialNotice = "DANGER: Never touch live wires or open wet distribution boards. Always call a licensed electrician."
        ),
        FeatureItem(
            number = 54,
            id = "mobile_repair_ai",
            title = "Mobile Repair AI",
            subtitle = "Phone fault & repair guide",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.Build,
            imageRes = R.drawable.img_feat_54_mobilerepair_1798298583984,
            detailDescription = "Select a photo of a damaged screen, charging port, or symptom note to get troubleshooting steps before visiting a repair shop.",
            promptHint = "Example: Phone shows charging icon but percentage does not rise."
        ),
        FeatureItem(
            number = 55,
            id = "car_sound_check_ai",
            title = "Car Sound Check AI",
            subtitle = "Engine & brake noise guide",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.AUDIO_AI,
            icon = Icons.Rounded.CarRepair,
            imageRes = R.drawable.img_feat_55_carsound_1798298584792,
            detailDescription = "Describe your car's knocking, ticking, whining, or squealing sound to prepare a clear inspection checklist for your mechanic.",
            promptHint = "Example: Belt chirping sound during cold morning startup."
        ),
        FeatureItem(
            number = 56,
            id = "janwar_bimari_ai",
            title = "Janwar Bimari AI",
            subtitle = "Livestock health prep notes",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.Pets,
            imageRes = R.drawable.img_feat_56_janwar_1798298583286,
            detailDescription = "Prepare observations and symptom questions for your veterinary doctor regarding cows, buffaloes, goats, sheep, or pets.",
            promptHint = "Example: Goat stopped eating green fodder since yesterday.",
            specialNotice = "IMPORTANT: Not a veterinary diagnosis. Contact a licensed vet immediately for sick or injured animals."
        ),
        FeatureItem(
            number = 57,
            id = "fasal_bimari_ai",
            title = "Fasal Bimari AI",
            subtitle = "Crop disease & care tips",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PHOTO_AI,
            icon = Icons.Rounded.Agriculture,
            imageRes = R.drawable.img_feat_57_fasal_1798298605383,
            detailDescription = "Take a photo of wheat, cotton, rice, or sugarcane leaves to organize pest checks, irrigation advice, and Agriculture Extension questions.",
            promptHint = "Example: Brown rust spots appearing on wheat leaves."
        ),
        FeatureItem(
            number = 58,
            id = "dukan_hisab_ai",
            title = "Dukan Hisab AI",
            subtitle = "Open real PKR shop ledger",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_SHOP,
            icon = Icons.Rounded.Storefront,
            imageRes = R.drawable.img_feat_58_dukanhisab_1798298604280,
            detailDescription = "Opens your real on-device Shop Accounts ledger to log daily sales, expenses, and automatic net profit in PKR saved in Room SQLite."
        ),
        FeatureItem(
            number = 59,
            id = "udhar_book_ai",
            title = "Udhar Book AI",
            subtitle = "Real customer credit ledger",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.UDHAR_BOOK,
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            imageRes = R.drawable.img_feat_59_udharbook_1798298607011,
            detailDescription = "Real Room SQLite customer credit book (Khata/Udhar). Add customer name, phone, PKR amount, notes, and mark entries Paid or Pending anytime offline."
        ),
        FeatureItem(
            number = 60,
            id = "bachon_ki_kahani_ai",
            title = "Bachon ki Kahani AI",
            subtitle = "Moral Urdu kids stories",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            imageRes = R.drawable.img_feat_60_kahani_1798298606763,
            detailDescription = "Generate gentle bedtime and moral stories for children in Urdu or English, with Male or Female voice read-aloud built right in.",
            promptHint = "Example: Tell a short Urdu moral story about honesty."
        ),
        FeatureItem(
            number = 61,
            id = "naat_and_song_ai",
            title = "Naat and Song AI",
            subtitle = "Urdu Naat, Hamd & lyrics",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.MusicNote,
            imageRes = R.drawable.img_feat_61_naat_1798298608603,
            detailDescription = "Draft original Urdu Naat, Hamd, or song verses, mood cues, and rhythm suggestions — and listen aloud using Male or Female TTS voice.",
            promptHint = "Example: Write a short respectful Urdu Hamd about gratitude."
        ),
        FeatureItem(
            number = 62,
            id = "owner_special_lock",
            title = "Owner Imtiaz Shar Special Lock",
            subtitle = "Local Owner PIN protection",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OWNER_LOCK,
            icon = Icons.Rounded.Lock,
            imageRes = R.drawable.img_feat_62_ownerlock_1798298607990,
            detailDescription = "Protect Imtiaz Shar's Owner Mode with a real local 4–6 digit PIN stored in Room SQLite on this device. Prevents guests from casually switching into Owner Mode.",
            specialNotice = "Local device lock only. Cloud-verified owner security across devices requires enabling Firebase Google Sign-In."
        ),
        FeatureItem(
            number = 63,
            id = "ai_team_meeting",
            title = "AI Team Meeting (Video Call)",
            subtitle = "Jarvis • Editor • Manager • Munshi",
            category = FeatureCategory.VOICE_AI,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.AI_TEAM_MEETING,
            icon = Icons.Rounded.Mic,
            imageRes = R.drawable.img_feat_11_owner_1798297324334,
            detailDescription = "Video-call style Monthly Team Meeting with Owner Imtiaz on top and 4 AI agents below (Jarvis Personal Assistant, Editor Video Editor, Manager Brand Deals, Munshi Finance). All 4 talk in Urdu voice one by one with a glowing blue border on whoever is speaking."
        ),
        FeatureItem(
            number = 64,
            id = "real_game_maker",
            title = "Real Game Maker (Save World)",
            subtitle = "Prompt/Urdu → Live 3D-style world",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.REAL_GAME_MAKER,
            icon = Icons.Rounded.SportsEsports,
            imageRes = R.drawable.img_feat_04_game_1798297306599,
            detailDescription = "Low-camera 3rd-person walking man & driving cars with rotating wheels. Speak or type in Urdu (add truck, rain, Karachi Clifton, snow, police, night) to change the world live! Saves permanently on phone storage with Continue Game button."
        ),
        FeatureItem(
            number = 65,
            id = "youtube_title_seo",
            title = "YouTube Title & Hashtags",
            subtitle = "Viral Urdu & English titles",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.MovieCreation,
            imageRes = R.drawable.img_feat_08_video_1798297323319,
            detailDescription = "Generate clickable YouTube video titles, descriptions, tags, and hashtags tailored for Pakistani and global audiences.",
            promptHint = "Example: Video about Karachi Clifton night street food."
        ),
        FeatureItem(
            number = 66,
            id = "tiktok_reels_hook",
            title = "TikTok & Reels Hook Writer",
            subtitle = "First 3-second viral hooks",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.AutoAwesome,
            imageRes = R.drawable.img_feat_20_film_1798297357764,
            detailDescription = "Write punchy opening hooks for TikTok, Instagram Reels, and YouTube Shorts in Urdu and Roman Urdu.",
            promptHint = "Example: Give 5 hooks for a mobile battery saving tip."
        ),
        FeatureItem(
            number = 67,
            id = "thumbnail_idea_studio",
            title = "Thumbnail Idea Studio",
            subtitle = "High-CTR colors & text layout",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.ViewInAr,
            imageRes = R.drawable.img_feat_09_3d_1798297323579,
            detailDescription = "Plan bold thumbnail text (2–4 words), facial expressions, contrast colors, and composition before editing.",
            promptHint = "Example: Thumbnail concept for my new Imtiaz AI app."
        ),
        FeatureItem(
            number = 68,
            id = "brand_deal_pitch",
            title = "Brand Deal Pitch Email",
            subtitle = "Sponsor outreach & rates",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.BusinessCenter,
            imageRes = R.drawable.img_feat_30_earnmoney_1798297408953,
            detailDescription = "Draft professional sponsorship pitch emails and WhatsApp messages to close paid brand deals faster.",
            promptHint = "Example: Pitch a mobile shop for a 1-minute sponsored review."
        ),
        FeatureItem(
            number = 69,
            id = "monthly_budget_planner",
            title = "Monthly Budget Planner",
            subtitle = "Income, bills & savings plan",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_SHOP,
            icon = Icons.Rounded.AccountBalanceWallet,
            imageRes = R.drawable.img_feat_58_dukanhisab_1798298604280,
            detailDescription = "Opens your live Shop & Budget Ledger to record income, expenses, and automatic savings profit in PKR."
        ),
        FeatureItem(
            number = 70,
            id = "invoice_bill_maker",
            title = "Shop Invoice & Receipt Text",
            subtitle = "Clean WhatsApp bill drafts",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Storefront,
            imageRes = R.drawable.img_feat_24_shop_1798297386189,
            detailDescription = "Generate neat itemized customer bills in Urdu or English ready to copy and send on WhatsApp.",
            promptHint = "Example: Bill for 2 chargers (Rs 1200) and 1 cable (Rs 400)."
        ),
        FeatureItem(
            number = 71,
            id = "whatsapp_business_reply",
            title = "WhatsApp Customer Replies",
            subtitle = "Polite Urdu auto-reply drafts",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Mic,
            imageRes = R.drawable.img_feat_36_talkingmic_1798297427734,
            detailDescription = "Create respectful, clear Urdu replies for customer price inquiries, order confirmations, and delivery updates.",
            promptHint = "Example: Customer asked if cash on delivery is available."
        ),
        FeatureItem(
            number = 72,
            id = "zakat_calculator_guide",
            title = "Zakat Calculation Guide",
            subtitle = "2.5% annual Zakat worksheet",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.MonetizationOn,
            imageRes = R.drawable.img_feat_33_credits_1798297428027,
            detailDescription = "Step-by-step Zakat checklist (cash, gold, silver, stock minus liabilities at 2.5%). Confirm final Nisab with a qualified scholar.",
            promptHint = "Example: Explain how to calculate 2.5% Zakat on shop stock."
        ),
        FeatureItem(
            number = 73,
            id = "urdu_poetry_shayari",
            title = "Urdu Poetry & Shayari",
            subtitle = "Original Ghazals & couplets",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            imageRes = R.drawable.img_feat_61_naat_1798298608603,
            detailDescription = "Compose heartfelt Urdu couplets, motivational poetry, and status lines with Male or Female voice read-aloud.",
            promptHint = "Example: Write a 2-line Urdu poem about hard work and dreams."
        ),
        FeatureItem(
            number = 74,
            id = "cv_resume_builder",
            title = "CV & Resume Writer",
            subtitle = "Job-ready clean resumes",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.DocumentScanner,
            imageRes = R.drawable.img_feat_10_research_1798297323504,
            detailDescription = "Draft structured CVs, summaries, and job skills for local or overseas employment applications.",
            promptHint = "Example: CV summary for an experienced driver in Gulf countries."
        ),
        FeatureItem(
            number = 75,
            id = "interview_coach_pk",
            title = "Job Interview Coach",
            subtitle = "Practice Q&A with voice",
            category = FeatureCategory.VOICE_AI,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.School,
            imageRes = R.drawable.img_feat_23_teacher_1798297386618,
            detailDescription = "Prepare confident answers for common job interviews in English and Urdu, then listen aloud to practice.",
            promptHint = "Example: How to answer 'Tell me about yourself' simply?"
        ),
        FeatureItem(
            number = 76,
            id = "english_speaking_coach",
            title = "Daily English Speaking Coach",
            subtitle = "Easy Urdu → Spoken English",
            category = FeatureCategory.VOICE_AI,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.LIVE_TRANSLATE,
            icon = Icons.Rounded.Translate,
            imageRes = R.drawable.img_feat_17_urduvoice_1798297341505,
            detailDescription = "Opens the real on-device Urdu ↔ English Live Translator so you can speak Urdu and hear instant English pronunciation."
        ),
        FeatureItem(
            number = 77,
            id = "math_homework_helper",
            title = "Math Homework Helper",
            subtitle = "Step-by-step easy solutions",
            category = FeatureCategory.VOICE_AI,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Science,
            imageRes = R.drawable.img_feat_23_teacher_1798297386618,
            detailDescription = "Break down algebra, percentages, area/plot sizes, and profit/loss math into simple Urdu steps.",
            promptHint = "Example: How to find 15% discount on Rs 4,000?"
        ),
        FeatureItem(
            number = 78,
            id = "essay_application_writer",
            title = "Urdu/English Application Writer",
            subtitle = "Leave, bank & school letters",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            imageRes = R.drawable.img_feat_41_boardurdu_1798297445939,
            detailDescription = "Draft formal Urdu or English school leave requests, job applications, and bank inquiry letters.",
            promptHint = "Example: Two-day sick leave application for school principal."
        ),
        FeatureItem(
            number = 79,
            id = "quran_dua_reminder",
            title = "Daily Routine & Prayer Tasks",
            subtitle = "Schedule daily good habits",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_TASKS,
            icon = Icons.Rounded.Schedule,
            imageRes = R.drawable.img_feat_06_tasks_1798297307619,
            detailDescription = "Use the persistent Task Runner to track daily prayer times, charity reminders, reading goals, and family tasks."
        ),
        FeatureItem(
            number = 80,
            id = "solar_panel_estimator",
            title = "Solar Panel Load Estimator",
            subtitle = "Fans, lights & inverter guide",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Bolt,
            imageRes = R.drawable.img_feat_53_bijli_1798298584410,
            detailDescription = "Estimate basic wattage and panel/battery sizing for home fans, LED lights, fridge, and water pump.",
            promptHint = "Example: Solar setup for 4 fans, 6 lights, and 1 fridge."
        ),
        FeatureItem(
            number = 81,
            id = "electricity_bill_saver",
            title = "Electricity Bill Saver Tips",
            subtitle = "Cut monthly WAPDA/KE units",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Bolt,
            imageRes = R.drawable.img_feat_53_bijli_1798298584410,
            detailDescription = "Practical unit-saving tips for AC temperature, peak hours, fridge seals, and standby appliances.",
            promptHint = "Example: How to reduce summer electricity bill by 30%?"
        ),
        FeatureItem(
            number = 82,
            id = "fuel_trip_calculator",
            title = "Fuel & Trip Cost Guide",
            subtitle = "Petrol km/L & route budget",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Speed,
            imageRes = R.drawable.img_feat_14_carspeed_1798297340077,
            detailDescription = "Quick checklist to calculate petrol needed for road trips between Karachi, Hyderabad, Lahore, and Islamabad.",
            promptHint = "Example: Fuel needed for 160 km at 14 km/L average."
        ),
        FeatureItem(
            number = 83,
            id = "karachi_travel_guide",
            title = "Karachi & Pakistan Travel Map",
            subtitle = "Clifton, Lahore & Northern maps",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.DEVICE_LINK,
            actionType = FeatureActionType.MAPS_ROUTE,
            icon = Icons.Rounded.Map,
            imageRes = R.drawable.img_feat_27_roadroute_1798297408944,
            detailDescription = "Open live routes to Karachi Clifton, Lahore Mall Road, Murree Hills, or anywhere in Pakistan directly in Google Maps."
        ),
        FeatureItem(
            number = 84,
            id = "first_aid_checklist",
            title = "First Aid Safety Checklist",
            subtitle = "Calm prep steps before doctor",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.EMERGENCY_ALERT,
            icon = Icons.Rounded.MedicalInformation,
            imageRes = R.drawable.img_feat_21_health_1798297358117,
            detailDescription = "Direct access to Rescue 1122, Police 15, and Fire Brigade 16 plus calm safety reminders during emergencies."
        ),
        FeatureItem(
            number = 85,
            id = "fitness_walk_planner",
            title = "Daily Walk & Fitness Plan",
            subtitle = "Simple steps & stretching",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.VerifiedUser,
            imageRes = R.drawable.img_feat_21_health_1798297358117,
            detailDescription = "Build realistic daily walking, hydration, and home exercise routines tailored for beginners.",
            promptHint = "Example: Easy 20-minute morning walk and stretch routine."
        ),
        FeatureItem(
            number = 86,
            id = "diet_meal_planner_pk",
            title = "Pakistani Meal & Diet Planner",
            subtitle = "Balanced roti, daal & protein",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Restaurant,
            imageRes = R.drawable.img_feat_22_food_1798297359682,
            detailDescription = "Plan affordable, healthy weekly desi breakfasts, lunches, and dinners using everyday kitchen items.",
            promptHint = "Example: Simple weekly healthy meal plan on a low budget."
        ),
        FeatureItem(
            number = 87,
            id = "wedding_budget_planner",
            title = "Shadi & Event Budget Plan",
            subtitle = "Hall, food & dress checklists",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Inventory2,
            imageRes = R.drawable.img_feat_25_interior_1798297408731,
            detailDescription = "Organize guest counts, catering costs, photography, and event timelines without going over budget.",
            promptHint = "Example: Budget checklist for a 200-guest family dinner."
        ),
        FeatureItem(
            number = 88,
            id = "plot_marla_converter",
            title = "Plot Marla / Sq Ft Guide",
            subtitle = "Marla, Kanal & Sq Yard math",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Architecture,
            imageRes = R.drawable.img_feat_02_building_1798297305715,
            detailDescription = "Convert 5-Marla, 10-Marla, 1-Kanal, and Sq Yard plot sizes for Pakistan house construction.",
            promptHint = "Example: Convert 120 square yards plot into square feet."
        ),
        FeatureItem(
            number = 89,
            id = "paint_tile_estimator",
            title = "Paint & Tile Cost Estimator",
            subtitle = "Wall area & bucket planning",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.HomeWork,
            imageRes = R.drawable.img_feat_25_interior_1798297408731,
            detailDescription = "Estimate paint drums, primer, and floor tile boxes before buying materials from the market.",
            promptHint = "Example: How much paint for a 12x14 feet bedroom?"
        ),
        FeatureItem(
            number = 90,
            id = "tailor_measurement_notes",
            title = "Tailor & Suit Style Guide",
            subtitle = "Shalwar Kameez & waistcoat",
            category = FeatureCategory.VISION,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Checkroom,
            imageRes = R.drawable.img_feat_29_clothes_1798297409836,
            detailDescription = "Pick seasonal fabric colors, Eid collar styles, and save complete measurement checklists.",
            promptHint = "Example: Suggest dark emerald Eid waistcoat color pairing."
        ),
        FeatureItem(
            number = 91,
            id = "bike_maintenance_guide",
            title = "Bike Maintenance Guide",
            subtitle = "Oil, chain & tuning checklist",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.CarRepair,
            imageRes = R.drawable.img_feat_38_carsound_1798297445110,
            detailDescription = "Track oil changes, spark plug checks, brake shoes, and air filter cleaning for 70cc/125cc bikes.",
            promptHint = "Example: Monthly maintenance checklist for a 125cc motorcycle."
        ),
        FeatureItem(
            number = 92,
            id = "used_phone_check_list",
            title = "Used Phone Buy Checklist",
            subtitle = "PTA, battery & display test",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.SystemUpdate,
            imageRes = R.drawable.img_feat_54_mobilerepair_1798298583984,
            detailDescription = "Smart buyer checklist before paying for a second-hand mobile phone (IMEI, PTA, touch, speakers, cameras).",
            promptHint = "Example: What to test before buying a used Android phone?"
        ),
        FeatureItem(
            number = 93,
            id = "scam_fraud_checker",
            title = "Online Scam & Fraud Checker",
            subtitle = "Spot fake links & OTP traps",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.GppMaybe,
            imageRes = R.drawable.img_feat_62_ownerlock_1798298607990,
            detailDescription = "Paste suspicious SMS or WhatsApp lottery messages to review red flags and protect your JazzCash/EasyPaisa/bank account.",
            promptHint = "Example: Message claims I won a prize and asks for OTP."
        ),
        FeatureItem(
            number = 94,
            id = "wifi_speed_optimizer",
            title = "Wi-Fi & Data Speed Check",
            subtitle = "Live connection inspector",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.NETWORK_CHECK,
            icon = Icons.Rounded.NetworkCheck,
            imageRes = R.drawable.img_feat_03_netspeed_1798297305961,
            detailDescription = "Check real Wi-Fi/Mobile Data connectivity, metered status, and link bandwidth estimate instantly on device."
        ),
        FeatureItem(
            number = 95,
            id = "tractor_farming_tips",
            title = "Tractor & Irrigation Planner",
            subtitle = "Wheat, cotton & rice seasons",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Agriculture,
            imageRes = R.drawable.img_feat_57_fasal_1798298605383,
            detailDescription = "Seasonal soil preparation, watering schedule, and fertilizer timing reminders for Pakistani farmers.",
            promptHint = "Example: Best watering timing for wheat crop in winter."
        ),
        FeatureItem(
            number = 96,
            id = "dairy_cattle_feed_plan",
            title = "Dairy & Goat Feed Guide",
            subtitle = "Healthy milk & fodder routine",
            category = FeatureCategory.SAFETY,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.Pets,
            imageRes = R.drawable.img_feat_56_janwar_1798298583286,
            detailDescription = "Balanced dry/green fodder checklists and clean water reminders for buffaloes, cows, and goats.",
            promptHint = "Example: Daily clean feed schedule for a milking buffalo."
        ),
        FeatureItem(
            number = 97,
            id = "urdu_social_captions",
            title = "Urdu Captions & Status Maker",
            subtitle = "Facebook, Insta & WhatsApp",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.AutoAwesome,
            imageRes = R.drawable.img_feat_60_kahani_1798298606763,
            detailDescription = "Write crisp, attractive Urdu captions for photos, business posts, Eid wishes, and Jumma Mubarak.",
            promptHint = "Example: Write a warm Jumma Mubarak status in Urdu."
        ),
        FeatureItem(
            number = 98,
            id = "podcast_script_writer",
            title = "Podcast & Voiceover Script",
            subtitle = "Intro, questions & outro",
            category = FeatureCategory.CREATE,
            capability = FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = Icons.Rounded.MusicNote,
            imageRes = R.drawable.img_feat_26_music_1798297410291,
            detailDescription = "Outline engaging interview questions, intro lines, and audio pacing for podcasts and voiceovers.",
            promptHint = "Example: 5 podcast questions for a young tech founder."
        ),
        FeatureItem(
            number = 99,
            id = "daily_notes_tasks",
            title = "Daily Notes & Long Goals",
            subtitle = "Persistent offline goal tracker",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_TASKS,
            icon = Icons.Rounded.Schedule,
            imageRes = R.drawable.img_feat_06_tasks_1798297307619,
            detailDescription = "Track multi-step business goals, shooting lists, and daily checklists saved permanently on your phone."
        ),
        FeatureItem(
            number = 100,
            id = "owner_vip_dashboard",
            title = "Owner Imtiaz FREE VIP Status",
            subtitle = "Always free • 100 features unlocked",
            category = FeatureCategory.BUSINESS,
            capability = FeatureCapability.LIVE_LOCAL,
            actionType = FeatureActionType.OPEN_ACCOUNT,
            icon = Icons.Rounded.VerifiedUser,
            imageRes = R.drawable.img_feat_12_plan_clean_1798297339173,
            detailDescription = "Owner Imtiaz Shar (imtiazshar533@gmail.com) is always FREE across all 100 features, AI Team Meeting, and Real Game Maker. Standard guest plan remains Rs 20,000/mo with 50 free credits."
        )
    )
}
