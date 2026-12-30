package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SkyInfo
import java.util.Locale

data class TeamMeetingAgent(
    val id: String,
    val name: String,
    val role: String,
    val roleUrdu: String,
    @DrawableRes val avatarRes: Int,
    val accentColor: Color,
    val pitch: Float,
    val speechRate: Float,
    val isFemaleVoice: Boolean
)

object TeamMeetingCatalog {
    val agents: List<TeamMeetingAgent> = listOf(
        TeamMeetingAgent(
            id = "jarvis",
            name = "Jarvis",
            role = "Personal Assistant",
            roleUrdu = "ذاتی اسسٹنٹ",
            avatarRes = R.drawable.img_feat_05_voiceai_1798297308114,
            accentColor = SkyInfo,
            pitch = 0.90f,
            speechRate = 0.98f,
            isFemaleVoice = false
        ),
        TeamMeetingAgent(
            id = "editor",
            name = "Editor",
            role = "Video Editor",
            roleUrdu = "ویڈیو ایڈیٹر",
            avatarRes = R.drawable.img_feat_08_video_1798297323319,
            accentColor = Color(0xFFA78BFA),
            pitch = 1.06f,
            speechRate = 1.02f,
            isFemaleVoice = false
        ),
        TeamMeetingAgent(
            id = "manager",
            name = "Manager",
            role = "Brand Deals",
            roleUrdu = "برانڈ ڈیلز مینیجر",
            avatarRes = R.drawable.img_feat_30_earnmoney_1798297408953,
            accentColor = GoldBright,
            pitch = 1.18f,
            speechRate = 0.99f,
            isFemaleVoice = true
        ),
        TeamMeetingAgent(
            id = "munshi",
            name = "Munshi",
            role = "Finance",
            roleUrdu = "فنانس اور حساب منشی",
            avatarRes = R.drawable.img_feat_58_dukanhisab_1798298604280,
            accentColor = EmeraldAccent,
            pitch = 0.80f,
            speechRate = 0.92f,
            isFemaleVoice = false
        )
    )

    fun buildAgentUrduReply(agent: TeamMeetingAgent, topic: String): String {
        val clean = topic.trim().ifEmpty { "ماہانہ منصوبہ" }
        val lower = clean.lowercase(Locale.ROOT)
        val hasVideo = lower.contains("video") || lower.contains("edit") || lower.contains("ویڈیو") || lower.contains("یوٹیوب") || lower.contains("youtube")
        val hasMoney = lower.contains("money") || lower.contains("paisa") || lower.contains("budget") || lower.contains("پیسہ") || lower.contains("بجٹ") || lower.contains("کمائی") || lower.contains("deal") || lower.contains("ڈیل")
        val hasGame = lower.contains("game") || lower.contains("گیم") || lower.contains("karachi") || lower.contains("کراچی")

        return when (agent.id) {
            "jarvis" -> when {
                hasGame -> "السلام علیکم امتیاز صاحب! میں جاروس ہوں۔ آپ کا گیم آئیڈیا نوٹ کر لیا ہے، اسے آج کے ٹاسک میں شامل کر رہا ہوں۔"
                hasVideo -> "جی امتیاز صاحب! میں نے ویڈیو شیڈول تیار کر دیا ہے، شوٹنگ اور اپلوڈ کی یاد دہانی سیٹ کر دوں گا۔"
                hasMoney -> "جی باس! میں آپ کی تمام میٹنگز اور برانڈ فالو اپ کا ریکارڈ ترتیب دے رہا ہوں تاکہ کوئی موقع ضائع نہ ہو۔"
                else -> "السلام علیکم امتیاز صاحب! میں جاروس ہوں۔ آپ کا پیغام سن لیا: '$clean'۔ میں نے اہم نکات نوٹ کر لیے ہیں۔"
            }

            "editor" -> when {
                hasGame -> "باس میں ایڈیٹر ہوں! گیم کی ریل اور ٹریلر کے لیے تیز کٹس، کلوز اپ شاٹس اور زبردست بیک گراؤنڈ میوزک تیار کریں گے۔"
                hasVideo -> "جی امتیاز! ویڈیو کے پہلے 3 سیکنڈ میں مضبوط ہُک، صاف اردو سب ٹائٹلز اور تیز کلر گریڈنگ لگائیں گے۔"
                hasMoney -> "ویڈیو کوالٹی بہتر رکھنے کے لیے برانڈ شاٹس صاف روشنی اور کلین آڈیو میں ایڈٹ کروں گا۔"
                else -> "میں ایڈیٹر ہوں۔ '$clean' کے لیے شارٹس اور مکمل ویڈیو کا اسٹوری بورڈ تیار کر سکتا ہوں۔"
            }

            "manager" -> when {
                hasGame -> "ہیلو امتیاز! میں برانڈ مینیجر ہوں۔ آپ کے گیم پر گیمنگ کمپنیوں اور موبائل برانڈز سے اسپانسرشپ ڈیلز نکال سکتے ہیں۔"
                hasVideo -> "اچھی ویڈیو ریچ سے ہم تین بڑے برانڈز کو پیچ بھیج سکتے ہیں تاکہ آپ کو مستقل اسپانسرشپ ملے۔"
                hasMoney -> "ڈیل فائنل کرتے وقت ریٹ کارڈ اور ادائیگی کا تحریری معاہدہ ضروری ہے۔ میں برانڈ آفرز کی تیاری شروع کر رہی ہوں۔"
                else -> "میں مینیجر ہوں۔ '$clean' پر برانڈ ڈیلز اور اسپانسرشپ کے نئے مواقع تلاش کرنے کے لیے پلان تیار ہے۔"
            }

            else -> when {
                hasGame -> "جی مالک! میں منشی ہوں۔ گیم کے بجٹ، کمائی اور سرور اخراجات کا پورا کھاتہ صاف اور الگ رکھیں گے۔"
                hasVideo -> "میں منشی ہوں۔ ہر ویڈیو پر ہونے والا خرچ اور اس سے آنے والی کمائی کا ماہانہ حساب دکان لیجر میں محفوظ رکھیں۔"
                hasMoney -> "باس! بچت کا اصول یہ ہے کہ کمائی کا تیس فیصد محفوظ رکھیں اور ہر برانڈ پیمنٹ کی تاریخ لکھیں۔"
                else -> "السلام علیکم امتیاز! میں منشی ہوں۔ '$clean' کے حساب کتاب اور بجٹ کی تفصیل آپ کی دکان بک میں نوٹ کر لی جائے گی۔"
            }
        }
    }
}
