package com.example.data.ai

import android.graphics.Bitmap
import com.example.data.model.FeatureItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Single AI boundary interface backed by Firebase AI Logic ([FirebaseAiRepository])
 * with [PlaceholderAiRepository] retained for unit tests / offline reference.
 */
interface AiRepository {
    val isLiveAiConnected: Boolean
    suspend fun generateReply(
        prompt: String,
        feature: FeatureItem? = null,
        hasAttachedPhoto: Boolean = false,
        attachedBitmap: Bitmap? = null
    ): String

    fun generateReplyStream(
        prompt: String,
        feature: FeatureItem? = null,
        hasAttachedPhoto: Boolean = false,
        attachedBitmap: Bitmap? = null
    ): Flow<String> = flow {
        emit(generateReply(prompt, feature, hasAttachedPhoto, attachedBitmap))
    }
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false

    override suspend fun generateReply(
        prompt: String,
        feature: FeatureItem?,
        hasAttachedPhoto: Boolean,
        attachedBitmap: Bitmap?
    ): String {
        val cleanPrompt = prompt.trim().ifEmpty { "General request" }
        val lowerPrompt = cleanPrompt.lowercase()
        val isMovieRequest = lowerPrompt.contains("movie") ||
            lowerPrompt.contains("film") ||
            lowerPrompt.contains("drama") ||
            lowerPrompt.contains("script") ||
            lowerPrompt.contains("scene") ||
            lowerPrompt.contains("فلم") ||
            lowerPrompt.contains("مووی") ||
            lowerPrompt.contains("ڈرامہ") ||
            lowerPrompt.contains("کہانی") ||
            lowerPrompt.contains("story")

        val isGameRequest = lowerPrompt.contains("game") ||
            lowerPrompt.contains("gta") ||
            lowerPrompt.contains("racing") ||
            lowerPrompt.contains("گیم") ||
            lowerPrompt.contains("کھیل")

        val isUrduGreeting = lowerPrompt.contains("salam") ||
            lowerPrompt.contains("hello") ||
            lowerPrompt.contains("hi") ||
            lowerPrompt.contains("سلام") ||
            lowerPrompt.contains("kaise") ||
            lowerPrompt.contains("کون")

        val photoNote = if (hasAttachedPhoto) {
            "تصویر منسلک ہو گئی ہے اور اس کا سائز و روشنی چیک کر لی گئی ہے! (Photo ready — لائیو تصویری پہچان کے لیے Firebase AI درکار ہے)\n\n"
        } else {
            ""
        }

        val offlineFooter = "\n\n⚡ فوری آف لائن جواب (Instant Local Mode) • اصل لائیو Gemini AI کے لیے انٹرنیٹ اور Firebase AI Logic ضروری ہے۔"

        val featureId = feature?.id
        val isChatOrNone = featureId == null || featureId == "astra_voice_video_ai"
        val sampleBody = when (featureId) {
            "full_film_script",
            "video_animation_studio",
            "astra_video_script" -> buildFullMovieStory(cleanPrompt)

            "instant_urdu_translator", "board_paper_urdu" -> """
                [Sample Urdu Response — آف لائن موڈ]
                آپ کا پیغام: "$cleanPrompt"

                آپ کا سوال محفوظ کر لیا گیا ہے۔ یہ ایک نمونہ (Sample) جواب ہے تاکہ ایپ کبھی رکے نہیں۔
                لائیو اردو ترجمہ اور بورڈ/کاغذ کی تحریر پڑھنے کے لیے انٹرنیٹ اور Firebase AI Logic فعال کریں۔
            """.trimIndent()

            "building_photo_design" -> """
                [Sample Building Design — آف لائن موڈ]
                پرامپٹ: "$cleanPrompt"

                • Floor Plan Idea: Ground-floor parking + TV lounge + kitchen + 3 bedrooms on first floor.
                • Materials: Brick structure, roof heat insulation, cross-ventilation windows.
                • Urdu Tip: تعمیر سے پہلے پلاٹ کا سائز کسی ماہر انجینئر سے ضرور چیک کروائیں۔
            """.trimIndent()

            "game_creator", "game_apk_guide" -> buildGameBlueprintReply(cleanPrompt)

            "car_speed_video" -> """
                🚗 کار اسپیڈ کیلکولیٹر گائیڈ — آف لائن فوری جواب
                پرامپٹ: "$cleanPrompt"

                • آسان فارمولا: Speed (km/h) = (فاصلہ میٹر ÷ وقت سیکنڈ) × 3.6
                • مثال: اگر گاڑی 30 میٹر فاصلہ 1.5 سیکنڈ میں طے کرے تو (30 ÷ 1.5) × 3.6 = **72 km/h**۔
                • درست نتائج کے لیے 2 فکسڈ کھمبوں یا لائنوں کا فاصلہ ناپیں۔
            """.trimIndent()

            "old_photo_restore" -> """
                🖼️ پرانی تصویر بہتر بنانے کی گائیڈ — آف لائن فوری جواب
                پرامپٹ: "$cleanPrompt"

                • Step 1: تصویر کی اصل روشنی اور کنٹراسٹ چیک کریں (اوپر Live Photo Check میں دکھ رہا ہے)۔
                • Step 2: دھندلی یا پھیکی تصویر کو اچھی روشنی میں دوبارہ اسکین کریں۔
                • Step 3: خودکار AI اسکریچ ریموول اور رنگ بھرنے کے لیے Firebase AI Logic درکار ہے۔
            """.trimIndent()

            "house_interior_design" -> """
                🏠 گھر کے اندرونی ڈیزائن کا منصوبہ — آف لائن فوری جواب
                پرامپٹ: "$cleanPrompt"

                • کلر تھیم: گہرا سبز/ایمرالڈ، کریم دیواریں اور ہلکا سنہری بارڈر۔
                • روشنی: وارم LED سیلنگ اسٹرپس + قدرتی کھڑکیوں کا رخ۔
                • فرنیچر: کمرے کے درمیان چلنے کے لیے کم از کم 3 فٹ جگہ کھلی رکھیں۔
            """.trimIndent()

            "clothes_fashion_design" -> """
                👔 کپڑوں اور فیشن ڈیزائن کا مشورہ — آف لائن فوری جواب
                پرامپٹ: "$cleanPrompt"

                • کلر میچنگ: گہرے کپڑے کے ساتھ ہلکی ایمبرائیڈری یا کنٹراسٹ واسکوٹ خوب جچتی ہے۔
                • موسم کے حساب سے: گرمیوں کے لیے کاٹن/لان اور شادیوں کے لیے سلک/جامعہ وار۔
                • فٹنگ ٹپ: سلائی سے پہلے کندھا اور لمبائی درست ناپیں۔
            """.trimIndent()

            "rain_weather_forecast" -> """
                🌧️ بارش اور موسم کی تیاری — آف لائن فوری جواب
                علاقہ / سوال: "$cleanPrompt"

                • تازہ اور لائیو بارش کے الرٹ کے لیے **PMD (محکمہ موسمیات)** کی سرکاری اپڈیٹ دیکھیں۔
                • بارش سے پہلے: چھت کے پرنالے صاف کریں، باہر کے بجلی سوئچ محفوظ کریں اور فصلوں کے نکاسی آب کا انتظام کریں۔
            """.trimIndent()

            "app_web_code_fixer" -> """
                [Sample Code Guide — آف لائن موڈ]
                طلب: "$cleanPrompt"

                • Step 1: Error message کو الگ کریں اور null/empty checks لگائیں۔
                • Step 2: UI اور logic الگ فایلوں میں رکھیں۔
                • Step 3: لاگ ان اور انٹرنیٹ فیل ہونے پر واضح اردو میسج دکھائیں۔
            """.trimIndent()

            "design_3d_studio" -> """
                [Sample 3D Design Plan — آف لائن موڈ]
                پرامپٹ: "$cleanPrompt"

                • Dimensions: Height, Width, Depth پہلے طے کریں۔
                • Modeling Steps: Base blockout → Bevel edges → Wood/Metal PBR material → Studio lighting.
                • Export: Blender سے `.glb` یا `.obj` فارمیٹ میں ایکسپورٹ کریں۔
            """.trimIndent()

            "deep_research_report" -> """
                [Sample Research Report — آف لائن موڈ]
                موضوع: "$cleanPrompt"

                1. Executive Summary: بازار کی مانگ اور بنیادی لاگت کا جائزہ۔
                2. Pros & Risks: منافع کے مواقع اور ممکنہ خطرات۔
                3. Action Plan: چھوٹے پیمانے سے شروعات کریں، ریکارڈ Shop Accounts میں رکھیں۔
            """.trimIndent()

            "food_recipe_photo" -> """
                [Sample Recipe Template — آف لائن موڈ]
                پرامپٹ: "$cleanPrompt"

                • تیاری: اصل سبزی/گوشت، مصالحہ جات اور آئل کی مقدار چیک کریں۔
                • پکانے کا طریقہ: درمیانی آنچ پر بھونیں اور آخر میں دھنیا/لیموں سے گارنش کریں۔
                • تصویر سے مکمل ترکیب جاننے کے لیے Firebase AI درکار ہے۔
            """.trimIndent()

            "health_photo_info" -> """
                [Sample Health Prep Note — یہ میڈیکل تشخیص نہیں ہے]
                سوال: "$cleanPrompt"

                ڈاکٹر سے پوچھنے کے سوالات:
                1. یہ علامت کب سے ہے اور کیا بڑھ رہی ہے؟
                2. کیا بخار، درد یا سوجن بھی ہے؟
                3. پہلے سے کون سی دوائیاں یا الرجی ہے؟

                براہِ کرم فوراً کسی مستند ڈاکٹر یا اسپتال سے رجوع کریں۔
            """.trimIndent()

            "car_price_estimator" -> """
                [Sample Car Value Checklist — آف لائن موڈ]
                پرامپٹ: "$cleanPrompt"

                پاکستان میں گاڑی کی قیمت ان باتوں پر طے ہوتی ہے:
                • ماڈل کا سال، ویرینٹ اور شہر کی رجسٹریشن
                • حقیقی مائلیج، پینٹ ٹچ اپس اور انجن کی حالت
                • اصل فائل، ٹوکن ٹیکس اور بائیو میٹرک
            """.trimIndent()

            "car_sound_fault", "car_sound_check_ai" -> """
                [Sample Mechanic Checklist — آف لائن موڈ]
                آواز: "$cleanPrompt"

                مکینک کو چیک کروانے کی باتیں:
                • بریک لگانے پر سیٹی کی آواز → بریک پیڈ یا ڈسک
                • کھڈوں میں کھٹ کھٹ → سسپنشن بش یا بال جوائنٹ
                • سٹارٹ پر جھنجھناہٹ → بیلٹ ٹینشنر یا ہیٹ شیلڈ
            """.trimIndent()

            "treasure_map_ai" -> """
                [Sample Heritage Research Note — آف لائن موڈ]
                پرامپٹ: "$cleanPrompt"

                • صرف سرکاری تاریخی نقشوں اور جیولوجیکل ریکارڈز کا مطالعہ کریں۔
                • کسی بھی جگہ کھدائی سے پہلے قانونی اجازت لیں۔
                • AI زمین کے نیچے چھپے خزانے کی جگہ نہیں بتا سکتا۔
            """.trimIndent()

            "rain_alert_pk" -> """
                [Sample Rain Preparedness — آف لائن موڈ]
                علاقہ: "$cleanPrompt"

                • تازہ بارش کے الرٹ کے لیے محکمہ موسمیات (PMD) کی ویب سائٹ/ایپ دیکھیں۔
                • نالیاں صاف رکھیں، باہر کے بجلی سوئچ ڈھانپیں اور بیک اپ لائٹ چارج رکھیں۔
            """.trimIndent()

            "bijli_check_ai" -> """
                [Sample Electricity Safety — آف لائن موڈ]
                مسئلہ: "$cleanPrompt"

                • خبردار: کبھی گیلی حالت یا چلتے کرنٹ میں تاروں کو ہاتھ نہ لگائیں۔
                • چیک کریں: مین بریکر ٹرپ تو نہیں، جلنے کی بو یا زیادہ لوڈ تو نہیں۔
                • فالٹ کے لیے ہمیشہ مستند الیکٹریشن بلائیں۔
            """.trimIndent()

            "mobile_repair_ai" -> """
                [Sample Mobile Repair Checklist — آف لائن موڈ]
                مسئلہ: "$cleanPrompt"

                • چارجنگ مسئلہ: چارجنگ پورٹ نرم لکڑی سے صاف کریں اور دوسری کیبل آزمائیں۔
                • گرم ہونا/بیٹری ڈرین: بیک گراؤنڈ ایپس بند کریں اور برائٹنس کم کریں۔
                • پانی گرنا: فوراً فون بند کریں، چارج پر نہ لگائیں، ٹیکنیشن کو دکھائیں۔
            """.trimIndent()

            "janwar_bimari_ai" -> """
                [Sample Animal Care Prep — یہ ویٹرنری تشخیص نہیں]
                سوال: "$cleanPrompt"

                ویٹرنری ڈاکٹر کو بتانے کے نکات:
                1. جانور کی قسم، عمر اور بیماری کب شروع ہوئی۔
                2. چارہ/پانی کم تو نہیں، بخار یا زخم ہے۔
                3. حالیہ ویکسین یا خوراک کی تبدیلی۔
            """.trimIndent()

            "fasal_bimari_ai" -> """
                [Sample Crop Care Checklist — آف لائن موڈ]
                فصل: "$cleanPrompt"

                • پتوں کے نیچے کیڑوں، سفید مکھی یا زنگ (rust) کے داغ چیک کریں۔
                • پانی کی مقدار متوازن رکھیں تاکہ جڑ نہ سڑے۔
                • اسپرے سے پہلے مقامی محکمہ زراعت کے ماہر سے مقدار پوچھیں۔
            """.trimIndent()

            "bachon_ki_kahani_ai" -> """
                [Sample Kids Story — بچوں کی اخلاقی کہانی]
                موضوع: "$cleanPrompt"

                ایک خوبصورت گاؤں میں علی نام کا ایک سچا بچہ رہتا تھا۔ ایک دن اس نے راستے میں ایک زخمی چڑیا دیکھی۔ وہ اسے گھر لے آیا، پانی پلایا اور اس کے زخم پر مرہم لگایا۔ چند دن بعد چڑیا ٹھیک ہو کر خوشی سے اڑ گئی اور علی کا گھر خوشیوں اور دعاؤں سے بھر گیا۔

                سبق: سچائی اور رحم دلی ہمیشہ برکت لاتی ہے۔
                (اوپر اسپیکر بٹن دبا کر مرد یا عورت کی آواز میں سنیں!)
            """.trimIndent()

            "naat_and_song_ai" -> """
                [Sample Naat / Song Draft — آف لائن موڈ]
                موضوع: "$cleanPrompt"

                • انداز: نرم اردو نعتیہ / مترنم کلام (75–85 BPM)
                • نمونہ شعر:
                  "دل کو سکون مل جاتا ہے
                   جب نامِ نبی ﷺ آتا ہے"
                • اسپیکر بٹن دبا کر آواز میں سنیں۔
            """.trimIndent()

            "astra_eye_tracking_video" -> """
                [Sample Video Inspector — آف لائن موڈ]
                پرامپٹ: "$cleanPrompt"

                • آپ کی ویڈیو کی تفصیل فون ہینگ کیے بغیر لوکل چیک ہو گئی ہے۔
                • لائیو آنکھ/چہرہ ٹریکنگ کے لیے Firebase AI یا Face Mesh ماڈل درکار ہے۔
            """.trimIndent()

            "astra_picture" -> """
                [Sample Picture Vision — آف لائن موڈ]
                پرامپٹ: "$cleanPrompt"

                • تصویر محفوظ طریقے سے منسلک ہو گئی ہے۔
                • تصویر کی چیزیں اور اردو تحریر خودکار پڑھنے کے لیے Firebase AI درکار ہے۔
            """.trimIndent()

            "astra_urdu_translate" -> """
                [Sample Urdu Translation — آف لائن موڈ]
                ان پٹ: "$cleanPrompt"

                آپ کا جملہ محفوظ کر لیا گیا ہے۔ اصل لائیو ترجمے کے لیے انٹرنیٹ اور Firebase AI درکار ہے۔
                (اسپیکر بٹن دبا کر آواز میں سنیں۔)
            """.trimIndent()

            "astra_code_think" -> """
                [Sample Deep Think Plan — آف لائن موڈ]
                ہدف: "$cleanPrompt"

                1. ضروریات اور ان پٹ واضح کریں۔
                2. پہلے سادہ اور تیز کام کرنے والا حصہ بنائیں۔
                3. موبائل پر ٹیسٹ کریں اور یاد رکھنے کے لیے 'Save as Task' دبائیں۔
            """.trimIndent()

            "plant_disease_fix" -> """
                [Sample Plant Care Checklist — آف لائن موڈ]
                پرامپٹ: "$cleanPrompt"

                • پتوں کے نیچے کیڑے یا سفید فنگس چیک کریں۔
                • رات کو پتوں پر پانی نہ دیں، صبح مٹی میں پانی دیں۔
                • گملے کا سوراخ کھلا رکھیں تاکہ پانی جمع نہ ہو۔
            """.trimIndent()

            "ai_teacher" -> """
                [Sample AI Teacher — آف لائن موڈ]
                سوال: "$cleanPrompt"

                1. بنیادی تصور کو ایک سادہ جملے میں سمجھیں۔
                2. روزمرہ زندگی کی ایک آسان مثال دیکھیں۔
                3. ایک چھوٹا سوال حل کر کے اپنی سمجھ پکی کریں۔
            """.trimIndent()

            "songs_music_composer" -> """
                [Sample Song Draft — آف لائن موڈ]
                پرامپٹ: "$cleanPrompt"

                • Tempo: 85 BPM • Mood: نرم اور پر اثر
                • کورس آئیڈیا:
                  "دل کی صدا سن لو ذرا
                   راہِ وفا مل جائے گی"
            """.trimIndent()

            "earn_money_ideas" -> """
                [Sample Income Ideas — آف لائن موڈ]
                پرامپٹ: "$cleanPrompt"

                • مقامی کام: موبائل ریپیئر، سولر سروس، یا ڈلیوری سروس۔
                • ڈیجیٹل سکلز: ویڈیو ایڈیٹنگ، گرافک ڈیزائن، یا آن لائن حساب کتاب۔
                • خبردار: "فوری گارنٹی منافع" والے دھوکوں سے بچیں۔
            """.trimIndent()

            "youtube_title_seo" -> """
                [Sample YouTube Title & SEO — آف لائن موڈ]
                موضوع: "$cleanPrompt"

                • ٹائٹل 1: $cleanPrompt — مکمل اردو گائیڈ (2025)
                • ٹائٹل 2: صرف 5 منٹ میں $cleanPrompt سیکھیں!
                • ٹیگز: #$cleanPrompt #UrduTutorial #Pakistan #ImtiazAI
                • تھمب نیل ٹپ: بڑا اردو فونٹ + چہرے کا صاف تاثر۔
            """.trimIndent()

            "tiktok_reels_hook" -> """
                [Sample TikTok / Reels Hook — آف لائن موڈ]
                موضوع: "$cleanPrompt"

                • 0–3 سیکنڈ ہُک: "رکو! اگر آپ $cleanPrompt نہیں جانتے تو یہ غلطی کر رہے ہو!"
                • 3–20 سیکنڈ: 3 تیز پوائنٹس میں اصل فائدہ دکھائیں۔
                • آخری 5 سیکنڈ CTA: "ویڈیو محفوظ کریں اور کمنٹ میں بتائیں!"
            """.trimIndent()

            "brand_deal_pitch" -> """
                [Sample Brand Deal Pitch — آف لائن موڈ]
                برانڈ / موضوع: "$cleanPrompt"

                السلام علیکم،
                میں امتیاز اے آئی کمیونٹی کے ساتھ کام کرتا ہوں۔ ہم آپ کے برانڈ "$cleanPrompt" کے لیے ایک معیاری اردو ویڈیو ریویو اور ریل پیکج تیار کر سکتے ہیں۔
                • ڈیلیوری ایبلز: 1 مین ویڈیو + 2 شارٹس/ریلز
                • بجٹ اور تاریخ کے لیے رابطہ فرمائیں۔
            """.trimIndent()

            "invoice_bill_maker" -> """
                [Sample Invoice / Bill Draft — آف لائن موڈ]
                تفصیل: "$cleanPrompt"

                • کسٹمر نام: [یہاں لکھیں]
                • تاریخ: آج کی تاریخ
                • آئٹمز / مقدار / ریٹ: $cleanPrompt
                • کل رقم: Shop Accounts میں مستقل محفوظ کریں۔
            """.trimIndent()

            "zakat_calculator_guide" -> """
                [Sample Zakat Guide — آف لائن موڈ]
                سوال: "$cleanPrompt"

                • زکوٰۃ کی شرح: سال گزرنے پر کل قابلِ زکوٰۃ مال کا 2.5%۔
                • شامل کریں: نقد رقم، بینک بیلنس، سونا/چاندی، تجارتی مال۔
                • منہا کریں: واجب الادا قرضے۔
                • مستند فتویٰ یا پیچیدہ حساب کے لیے عالمِ دین سے رجوع کریں۔
            """.trimIndent()

            "solar_panel_estimator" -> """
                [Sample Solar System Estimate — آف لائن موڈ]
                لوڈ کی تفصیل: "$cleanPrompt"

                • 3 kW: 4 پنکھے، لائٹس، 1 فریج اور واشنگ مشین (بجلی بچت شروع)
                • 5 kW: 1 انورٹر AC + گھر کا پورا عام لوڈ
                • 10 kW: 2 AC + موٹر + مکمل گھر یا دکان
                • درست قیمت اور نیٹ میٹرنگ کے لیے مقامی ڈیلر سے سروے کروائیں۔
            """.trimIndent()

            "plot_marla_converter" -> """
                [Sample Plot Area Reference — آف لائن موڈ]
                سوال: "$cleanPrompt"

                • 1 مرلہ = 225 یا 272.25 sq ft (شہر کے حساب سے چیک کریں)
                • 5 مرلہ (272) ≈ 1,361 sq ft • 10 مرلہ ≈ 2,722 sq ft
                • 1 کنال = 20 مرلہ ≈ 5,445 sq ft • 1 ایکڑ = 8 کنال
                • خرید و فروخت سے پہلے پٹواری/ریکارڈ سے تصدیق ضرور کریں۔
            """.trimIndent()

            "scam_fraud_checker" -> """
                [Sample Scam / Fraud Safety Check — آف لائن موڈ]
                میسج: "$cleanPrompt"

                خطرے کی نشانیاں:
                • OTP، پن کوڈ یا CNIC کی تصویر مانگنا → 100% خطرہ!
                • "انعام نکل آیا، پہلے ٹیکس بھیجیں" → دھوکہ ہے، کبھی پیسے نہ بھیجیں۔
                • مشتبہ لنک پر کلک نہ کریں اور شکایت 1991 یا FIA Cyber Crime پر کریں۔
            """.trimIndent()

            else -> when {
                isChatOrNone && isMovieRequest -> buildFullMovieStory(cleanPrompt)
                isChatOrNone && isGameRequest -> buildGameBlueprintReply(cleanPrompt)
                featureId == "astra_voice_video_ai" && isUrduGreeting -> """
                    وعلیکم السلام! میں Imtiaz AI ہوں (آف لائن سیمپل موڈ)۔
                    آپ نے لکھا: "$cleanPrompt"

                    میں یہ کام ابھی کر سکتا ہوں:
                    • مکمل فلم کی کہانی اور سین لکھنا (صرف لکھیں: "movie" یا "فلم")
                    • دکان کا حساب اور ادھار بک
                    • آواز میں پڑھ کر سنانا (اسپیکر بٹن دبائیں)
                    • لائیو انٹرنیٹ اسپیڈ، میٹل ڈٹیکٹر اور زلزلہ میٹر
                """.trimIndent()
                else -> """
                    Imtiaz AI جواب (آف لائن سیمپل موڈ):
                    آپ کا سوال: "$cleanPrompt"

                    آپ کا میسج کامیابی سے مل گیا ہے اور چیٹ بالکل درست کام کر رہی ہے۔
                    مکمل فلم کی کہانی کے لیے لکھیں: "movie" یا "فلم"۔
                    اسپیکر بٹن دبا کر یہ جواب مرد یا عورت کی آواز میں سنیں۔
                """.trimIndent()
            }
        }

        return photoNote + sampleBody + offlineFooter
    }

    private fun buildFullMovieStory(topic: String): String = """
        🎬 مکمل فلم اسٹوری اور سین بائی سین اسکرپٹ (Full Movie Story & Scenes)
        موضوع / Prompt: "$topic"

        ━━━━━━━━━━━━━━━━━━━━
        پراجیکٹ کی تفصیل (Overview)
        • Title: اُمید کا سفر (The Journey of Hope)
        • Genre: Family Drama • Emotion • Inspiration
        • Duration: 25–35 Minutes (3 Acts • 8 Detailed Scenes)
        • Language: Urdu & Roman Urdu

        کردار (Main Characters)
        1. امتیاز (Hero): محنتی نوجوان، سچا اور ہمت والا۔
        2. عائشہ (Support): سمجھدار بہن، ہر مشکل میں حوصلہ دیتی ہے۔
        3. چچا رحیم (Mentor): گاؤں کا بزرگ جو صحیح راستہ دکھاتا ہے۔
        4. سلیم (Antagonist): لالچی تاجر جو رکاوٹیں کھڑی کرتا ہے۔

        ━━━━━━━━━━━━━━━━━━━━
        ACT 1 — آغاز اور مسئلہ (Beginning)
        • Scene 1 (Morning Village — Wide Shot):
          سورج طلوع ہوتا ہے، گاؤں میں زندگی جاگتی ہے۔ امتیاز اپنی چھوٹی دکان کھولتا ہے اور سب کو سلام کرتا ہے۔
          Dialogue: "انسان کی محنت کبھی ضائع نہیں جاتی، بس نیت صاف ہونی چاہیے۔"

        • Scene 2 (The Challenge — Medium Shot):
          سلیم دکان پر آتا ہے اور قرض/کاروبار کے نام پر مشکل شرط رکھتا ہے۔ گھر میں پریشانی پھیل جاتی ہے۔
          Dialogue: عائشہ — "ہم ڈریں گے نہیں، مل کر نیا راستہ نکالیں گے۔"

        • Scene 3 (The Decision — Close-Up):
          چچا رحیم امتیاز کو ایک پرانی ڈائری دیتے ہیں اور ایمانداری سے بڑا منصوبہ شروع کرنے کا مشورہ دیتے ہیں۔

        ━━━━━━━━━━━━━━━━━━━━
        ACT 2 — جدوجہد اور موڑ (Conflict & Turning Point)
        • Scene 4 (Hard Work Montage — Fast Cuts):
          راتوں کی محنت، شہر کا سفر، نئے لوگوں سے ملاقات اور چھوٹے چھوٹے قدموں سے کامیابی کی شروعات۔

        • Scene 5 (The Crisis — Dramatic Rain):
          تیز بارش میں سامان خراب ہونے کا خطرہ ہوتا ہے۔ سارا گاؤں اور دوست امتیاز کا ساتھ دینے آ جاتے ہیں۔
          Dialogue: چچا رحیم — "اکیلے تیز چلا جاتا ہے، لیکن سب کے ساتھ دور تک!"

        • Scene 6 (Truth Revealed — Confrontation):
          ثبوتوں کے سامنے سلیم کا جھوٹ کھل جاتا ہے اور محلے میں ایمانداری جیت جاتی ہے۔

        ━━━━━━━━━━━━━━━━━━━━
        ACT 3 — کلائمکس اور خوبصورت انجام (Climax & Ending)
        • Scene 7 (Grand Opening — Celebration):
          نئی دکان/پراجیکٹ کا افتتاح ہوتا ہے۔ سب خوش ہیں، امتیاز اپنے والدین اور بہن کا شکریہ ادا کرتا ہے۔

        • Scene 8 (Final Sunset Shot — Moral):
          امتیاز آسمان کی طرف دیکھتا ہے اور نئے خوابوں کا آغاز ہوتا ہے۔
          Voiceover: "سچائی، صبر اور محنت سے ہر ناممکن کام ممکن ہو جاتا ہے۔"
          [THE END — اختتام]
    """.trimIndent()

    private fun buildGameBlueprintReply(topic: String): String = """
        🎮 گیم اسٹوڈیو بلیو پرنٹ — Imtiaz AI (آف لائن فوری جواب)
        آپ کا گیم آئیڈیا: "$topic"

        • لائیو کھیلنے کے لیے: اوپر **Imtiaz City Rush** میں **PLAY NOW** دبائیں! (اصلی 60fps سٹی ڈرائیو، سکے، نائٹرو اور پولیس چیس گیم)
        • گیم لوپ: Mission Select → Traffic & Police Chase → Collect Cash → Upgrade Engine & Armor → Leaderboards
        • 3D / APK انجن: ہلکا 2D/3D کے لیے **Godot 4** یا بڑے Open-World کے لیے **Unity / Unreal Engine 5** (کمپیوٹر درکار)
        • ایماندار نوٹ: کوئی بھی موبائل فون خود اپنے اندر GTA 6 جیسی الگ 3D APK کمپائل نہیں کر سکتا۔
    """.trimIndent()
}
