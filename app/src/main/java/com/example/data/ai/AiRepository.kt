package com.example.data.ai

import com.example.data.model.FeatureItem
import kotlinx.coroutines.delay

/**
 * Single AI boundary interface.
 *
 * Firebase setup was declined, so [PlaceholderAiRepository] supplies clearly
 * labeled sample responses without making external REST calls or embedding keys.
 * Enabling Firebase AI Logic later lets a real Gemini implementation plug in here.
 */
interface AiRepository {
    val isLiveAiConnected: Boolean
    suspend fun generateReply(
        prompt: String,
        feature: FeatureItem? = null,
        hasAttachedPhoto: Boolean = false
    ): String
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false

    override suspend fun generateReply(
        prompt: String,
        feature: FeatureItem?,
        hasAttachedPhoto: Boolean
    ): String {
        delay(350) // Short visual transition only
        val cleanPrompt = prompt.trim().ifEmpty { "General request" }
        val photoNote = if (hasAttachedPhoto) {
            "Photo attached locally (ready for vision analysis once Firebase AI Logic is enabled).\n\n"
        } else {
            ""
        }

        val sampleBody = when (feature?.id) {
            "instant_urdu_translator", "board_paper_urdu" -> """
                [Sample Urdu Response — Firebase AI Not Connected]
                Input: "$cleanPrompt"

                آپ کا پیغام موصول ہوا۔ یہ ایک نمونہ (Sample) جواب ہے۔
                لائیو اردو ترجمہ اور بورڈ/کاغذ کی تحریر پڑھنے کے لیے براہِ کرم Firebase AI Logic فعال کریں۔
            """.trimIndent()

            "building_photo_design" -> """
                [Sample Architectural Outline — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Suggested Layout: Ground-floor parking, living lounge, kitchen + 3 bedrooms above.
                • Materials: Brick frame, thermal roof insulation, natural cross-ventilation windows.
                • Next Step: Confirm plot dimensions (marla/sq ft) with a licensed structural engineer before construction.
            """.trimIndent()

            "game_creator", "game_apk_guide" -> """
                [Sample Game Blueprint — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Core Loop: Mission select → physics obstacle run → coin upgrades → leaderboard.
                • Engine Options: Godot (lightweight 2D/3D) or Unity (realistic 3D).
                • APK Note: Compiling a real installable APK requires building on a computer with Android Studio / Unity / Godot SDK.
            """.trimIndent()

            "app_web_code_fixer" -> """
                [Sample Code Outline — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Approach: Define clear state, modularize components, validate user input, and test edge cases.
                • Enable Firebase AI Logic to generate complete runnable Kotlin, HTML/CSS/JS, or Python fixes directly for your snippet.
            """.trimIndent()

            "food_recipe_photo" -> """
                [Sample Recipe Template — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Prep Check: Identify base protein/vegetables, cooking spices, oil level, and garnish.
                • Urdu Summary: کھانے کی تصویر سے اصل اجزاء اور مکمل ترکیب دیکھنے کے لیے Firebase AI فعال کریں۔
            """.trimIndent()

            "health_photo_info" -> """
                [Sample Health Prep Note — NOT A MEDICAL DIAGNOSIS]
                Prompt: "$cleanPrompt"

                Questions to ask your doctor:
                1. When did this symptom first appear and has it changed?
                2. Is there pain, fever, swelling, or itching?
                3. What medicines or allergies should the doctor know about?

                Please consult a qualified physician or clinic immediately for medical advice.
            """.trimIndent()

            "car_price_estimator" -> """
                [Sample Market Checklist — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                Factors affecting used car price in Pakistan:
                • Model year, variant, transmission & registered city
                • Verified mileage, paint touch-ups & engine compression
                • Complete original file, token tax & biometric availability
            """.trimIndent()

            "car_sound_fault", "car_sound_check_ai" -> """
                [Sample Mechanic Checklist — Firebase AI Not Connected]
                Symptom: "$cleanPrompt"

                Common checks to mention to your mechanic:
                • Squeal on braking → brake pad wear or rotor glazing
                • Knocking on bumps → suspension bushings, ball joints, or shock mounts
                • Rattling at idle → heat shield, belt tensioner, or loose pulley
            """.trimIndent()

            "treasure_map_ai" -> """
                [Sample Terrain & Heritage Research Note — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Historical Approach: Research official regional heritage maps, old trade routes, and geological survey records.
                • Safety & Law: Always obtain proper permits before surveying or excavating land.
                • Note: AI cannot guarantee or locate real hidden treasure underground.
            """.trimIndent()

            "rain_alert_pk" -> """
                [Sample Rain Preparedness Note — Firebase AI Not Connected]
                Location/Query: "$cleanPrompt"

                • Check PMD (Pakistan Meteorological Department) official radar for real-time rainfall alerts.
                • Keep drains clear, protect outdoor electrical switches, and charge backup lights before heavy monsoon spells.
            """.trimIndent()

            "bijli_check_ai" -> """
                [Sample Electricity Safety Checklist — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Safety First: NEVER touch live wires, open wet breaker boxes, or bypass a circuit breaker.
                • Common Checks: Verify main MCB trip state, loose neutral smell/discoloration, and appliance load balance.
                • Always call a licensed electrician for wiring faults or burning smells.
            """.trimIndent()

            "mobile_repair_ai" -> """
                [Sample Phone Troubleshooting Checklist — Firebase AI Not Connected]
                Issue: "$cleanPrompt"

                • No Charging: Clean dust from charging port gently with wood/plastic pick, try another certified cable & adapter.
                • Battery Drain / Heat: Check Background Apps in Settings, lower screen brightness, inspect swollen battery carefully.
                • Water Damage: Power OFF immediately — do not charge — visit a trusted repair technician.
            """.trimIndent()

            "janwar_bimari_ai" -> """
                [Sample Animal Care Prep Note — NOT A VETERINARY DIAGNOSIS]
                Query: "$cleanPrompt"

                Helpful details to share with your local veterinarian:
                1. Animal type, age, and when symptoms started.
                2. Eating/drinking changes, temperature, or visible wounds/swelling.
                3. Any recent vaccination or feed change.

                Always consult a qualified veterinary doctor before giving medicines.
            """.trimIndent()

            "fasal_bimari_ai" -> """
                [Sample Crop Care Checklist — Firebase AI Not Connected]
                Crop/Issue: "$cleanPrompt"

                • Check leaf undersides for aphids, whitefly, rust, or blight spots.
                • Review irrigation timing to prevent waterlogging and root rot.
                • Confirm exact pesticide/fungicide dosage with your local Agriculture Extension officer before spraying.
            """.trimIndent()

            "bachon_ki_kahani_ai" -> """
                [Sample Kids Story — Firebase AI Not Connected]
                Topic: "$cleanPrompt"

                ایک گاؤں میں ایک چھوٹا بچہ رہتا تھا جو ہمیشہ سچ بولتا اور سب کی مدد کرتا تھا۔ ایک دن اس نے ایک زخمی پرندے کی دیکھ بھال کی اور گاؤں والوں کو سکھایا کہ رحم دلی سب سے بڑی دولت ہے۔

                سبق: سچائی اور مہربانی ہمیشہ برکت لاتی ہے۔
                (Tap the Speaker button to listen in Male or Female voice!)
            """.trimIndent()

            "naat_and_song_ai" -> """
                [Sample Naat / Song Draft — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Style: Soft Urdu devotional / melodic verse (75–85 BPM)
                • Sample Hook: "Dil ko sukoon mil jaata hai / Jab naam-e-Nabi ﷺ aata hai"
                • Enable Firebase AI Logic to write complete original multi-verse Naat, Hamd, or songs tailored to your topic.
            """.trimIndent()

            "astra_eye_tracking_video" -> """
                [Sample Eye/Video Review Note — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Your video metadata was inspected locally without hanging the device.
                • For real-time gaze/eye-tracking coordinates or frame-by-frame video understanding, connect Firebase AI Logic or a dedicated Face Mesh model.
            """.trimIndent()

            "astra_picture" -> """
                [Sample Picture Vision Reply — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Photo attached cleanly using zero-permission Android Picker / Camera.
                • Enable Firebase AI Logic to analyze objects, read Urdu/English text, and describe details live.
            """.trimIndent()

            "astra_video_script" -> """
                [Sample Video Storyboard — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Scene 1 (0–10s): Strong hook shot introducing the subject clearly.
                • Scene 2 (10–40s): Step-by-step highlight with clear Urdu/English voiceover.
                • Scene 3 (40–60s): Summary and clear call to action.
            """.trimIndent()

            "astra_urdu_translate" -> """
                [Sample Urdu Translation — Firebase AI Not Connected]
                Input: "$cleanPrompt"

                آپ کا جملہ محفوظ کر لیا گیا ہے۔ اصل لائیو اردو ترجمے کے لیے Firebase AI Logic فعال کریں۔
                (Tap Speaker to hear Urdu voice read-aloud.)
            """.trimIndent()

            "astra_code_think" -> """
                [Sample Deep Think Plan — Firebase AI Not Connected]
                Goal: "$cleanPrompt"

                1. Define exact inputs, outputs, and constraints.
                2. Build the smallest fast working version first.
                3. Test on real device edge cases and optimize memory usage.
                (Tip: Tap 'Save as Task' to track this in your Long Task Runner!)
            """.trimIndent()

            "plant_disease_fix" -> """
                [Sample Plant Care Checklist — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Inspect underside of leaves for mites or powdery mildew.
                • Avoid watering leaves at night; water soil directly in the morning.
                • Ensure drainage holes are clear before applying organic neem spray.
            """.trimIndent()

            "ai_teacher" -> """
                [Sample Tutor Outline — Firebase AI Not Connected]
                Question: "$cleanPrompt"

                1. Define the core concept in one simple sentence.
                2. Walk through a real-life everyday example.
                3. Practice one quick review question to lock in understanding.
            """.trimIndent()

            "songs_music_composer" -> """
                [Sample Song Draft — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Tempo: 85 BPM • Mood: Warm & reflective
                • Chorus hook idea: "Dil ki sada sun lo zara / Raah-e-wafa mil jaayegi"
                • Connect Firebase AI Logic for full original multi-verse Urdu/English lyrics.
            """.trimIndent()

            "earn_money_ideas" -> """
                [Sample Income Starter Ideas — Firebase AI Not Connected]
                Prompt: "$cleanPrompt"

                • Local Services: Mobile repair, solar maintenance, or neighborhood delivery.
                • Digital Skills: Short-form video editing, graphic design, or shop ledger management.
                • Always avoid upfront "guaranteed profit" schemes.
            """.trimIndent()

            else -> """
                [Sample AI Response — Firebase AI Not Connected]
                You asked: "$cleanPrompt"

                This preview confirms your prompt flow and voice/read-aloud controls are working. Enable Firebase in AI Studio to connect live Gemini AI answers, real photo understanding, Urdu translation, code generation, and research reports.
            """.trimIndent()
        }

        return photoNote + sampleBody
    }
}
