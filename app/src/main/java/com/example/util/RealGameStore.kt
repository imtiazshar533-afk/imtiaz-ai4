package com.example.util

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class GameLocationTheme(
    val id: String,
    val titleUrdu: String,
    val titleEnglish: String
) {
    CITY_NIGHT("city_night", "شہرِ رات (Neon City)", "Neon City"),
    KARACHI_CLIFTON("karachi_clifton", "کراچی کلفٹن (ساحلِ سمندر)", "Karachi Clifton"),
    LAHORE_MALL("lahore_mall", "لاہور مال روڈ", "Lahore Mall Road"),
    MURREE_HILLS("murree_hills", "مری کے پہاڑ", "Murree Hills"),
    DESERT_HIGHWAY("desert_highway", "تھر صحرا ہائی وے", "Thar Desert Highway"),
    CITY_DAY("city_day", "روشن دن (Sunny City)", "Sunny City");

    companion object {
        fun fromId(id: String): GameLocationTheme =
            entries.firstOrNull { it.id == id } ?: CITY_NIGHT
    }
}

enum class GameWeather(
    val id: String,
    val titleUrdu: String
) {
    CLEAR("clear", "صاف موسم"),
    RAIN("rain", "بارش"),
    SNOW("snow", "برف باری"),
    FOG("fog", "دھند"),
    SUNSET("sunset", "غروبِ آفتاب");

    companion object {
        fun fromId(id: String): GameWeather =
            entries.firstOrNull { it.id == id } ?: CLEAR
    }
}

data class RealGameWorldState(
    val worldName: String = "Imtiaz World",
    val location: GameLocationTheme = GameLocationTheme.CITY_NIGHT,
    val weather: GameWeather = GameWeather.CLEAR,
    val carCount: Int = 3,
    val truckCount: Int = 0,
    val bikeCount: Int = 1,
    val policeCount: Int = 0,
    val busCount: Int = 0,
    val treeDensity: Int = 2, // 1..4
    val buildingDensity: Int = 3, // 1..4
    val trafficSpeedMultiplier: Float = 1.0f,
    val playerX: Float = 0f, // -1f..1f across street width
    val distanceMeters: Float = 0f,
    val coinsCollected: Int = 0,
    val isNightMode: Boolean = true,
    val headlightsOn: Boolean = true,
    val lastCommand: String = "",
    val commandHistory: List<String> = emptyList(),
    val saveCount: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val lastSavedMillis: Long = 0L
) {
    fun hasMeaningfulSave(): Boolean =
        lastSavedMillis > 0L || saveCount > 0 || commandHistory.isNotEmpty() || distanceMeters > 1f

    fun formattedSaveDate(): String {
        if (lastSavedMillis <= 0L) return "Not saved yet"
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(lastSavedMillis))
    }

    fun toJson(): String {
        val obj = JSONObject()
        obj.put("worldName", worldName)
        obj.put("location", location.id)
        obj.put("weather", weather.id)
        obj.put("carCount", carCount)
        obj.put("truckCount", truckCount)
        obj.put("bikeCount", bikeCount)
        obj.put("policeCount", policeCount)
        obj.put("busCount", busCount)
        obj.put("treeDensity", treeDensity)
        obj.put("buildingDensity", buildingDensity)
        obj.put("trafficSpeedMultiplier", trafficSpeedMultiplier.toDouble())
        obj.put("playerX", playerX.toDouble())
        obj.put("distanceMeters", distanceMeters.toDouble())
        obj.put("coinsCollected", coinsCollected)
        obj.put("isNightMode", isNightMode)
        obj.put("headlightsOn", headlightsOn)
        obj.put("lastCommand", lastCommand)
        val arr = JSONArray()
        commandHistory.takeLast(20).forEach { arr.put(it) }
        obj.put("commandHistory", arr)
        obj.put("saveCount", saveCount)
        obj.put("createdAtMillis", createdAtMillis)
        obj.put("lastSavedMillis", lastSavedMillis)
        return obj.toString()
    }

    companion object {
        fun fromJson(json: String): RealGameWorldState? = runCatching {
            val obj = JSONObject(json)
            val historyList = mutableListOf<String>()
            val arr = obj.optJSONArray("commandHistory")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    historyList.add(arr.optString(i))
                }
            }
            RealGameWorldState(
                worldName = obj.optString("worldName", "Imtiaz World"),
                location = GameLocationTheme.fromId(obj.optString("location", "city_night")),
                weather = GameWeather.fromId(obj.optString("weather", "clear")),
                carCount = obj.optInt("carCount", 3).coerceIn(0, 8),
                truckCount = obj.optInt("truckCount", 0).coerceIn(0, 6),
                bikeCount = obj.optInt("bikeCount", 1).coerceIn(0, 6),
                policeCount = obj.optInt("policeCount", 0).coerceIn(0, 4),
                busCount = obj.optInt("busCount", 0).coerceIn(0, 4),
                treeDensity = obj.optInt("treeDensity", 2).coerceIn(1, 4),
                buildingDensity = obj.optInt("buildingDensity", 3).coerceIn(1, 4),
                trafficSpeedMultiplier = obj.optDouble("trafficSpeedMultiplier", 1.0).toFloat().coerceIn(0.4f, 2.2f),
                playerX = obj.optDouble("playerX", 0.0).toFloat().coerceIn(-0.92f, 0.92f),
                distanceMeters = obj.optDouble("distanceMeters", 0.0).toFloat().coerceAtLeast(0f),
                coinsCollected = obj.optInt("coinsCollected", 0).coerceAtLeast(0),
                isNightMode = obj.optBoolean("isNightMode", true),
                headlightsOn = obj.optBoolean("headlightsOn", true),
                lastCommand = obj.optString("lastCommand", ""),
                commandHistory = historyList,
                saveCount = obj.optInt("saveCount", 0),
                createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                lastSavedMillis = obj.optLong("lastSavedMillis", 0L)
            )
        }.getOrNull()
    }
}

data class GameCommandOutcome(
    val updatedState: RealGameWorldState,
    val summaryUrdu: String,
    val appliedChanges: List<String>
)

/**
 * Instant, deterministic Urdu / Roman Urdu / English prompt parser for Real Game Maker.
 * Transforms vehicles, weather, locations, lighting, speed, and scenery in real time.
 */
object RealGameCommandParser {
    fun applyPrompt(current: RealGameWorldState, rawPrompt: String): GameCommandOutcome {
        val clean = rawPrompt.trim()
        val p = clean.lowercase(Locale.ROOT)
        var s = current
        val changes = mutableListOf<String>()

        fun hasAny(vararg words: String): Boolean = words.any { p.contains(it) }

        val removing = hasAny("remove", "delete", "hide", "stop", "clear", "off", "ہٹا", "بند", "ختم", "band", "hata")

        // Locations
        when {
            hasAny("clifton", "karachi", "sea", "beach", "seaview", "کراچی", "کلفٹن", "سمندر", "ساحل") -> {
                s = s.copy(
                    location = GameLocationTheme.KARACHI_CLIFTON,
                    isNightMode = false,
                    weather = if (s.weather == GameWeather.SNOW) GameWeather.SUNSET else s.weather,
                    treeDensity = 3
                )
                changes.add("جگہ کراچی کلفٹن ساحل ہو گئی")
            }

            hasAny("lahore", "mall road", "لاہور", "مال روڈ") -> {
                s = s.copy(location = GameLocationTheme.LAHORE_MALL, treeDensity = 3, buildingDensity = 4)
                changes.add("جگہ لاہور مال روڈ ہو گئی")
            }

            hasAny("murree", "mountain", "hill", "hills", "پہاڑ", "مری") -> {
                s = s.copy(location = GameLocationTheme.MURREE_HILLS, treeDensity = 4, buildingDensity = 2)
                changes.add("جگہ مری کے پہاڑ ہو گئی")
            }

            hasAny("desert", "thar", "sand", "صحرا", "تھر", "ریت") -> {
                s = s.copy(
                    location = GameLocationTheme.DESERT_HIGHWAY,
                    isNightMode = false,
                    treeDensity = 1,
                    buildingDensity = 1
                )
                changes.add("جگہ تھر صحرا ہائی وے ہو گئی")
            }

            hasAny("neon", "night city", "downtown", "city night") -> {
                s = s.copy(location = GameLocationTheme.CITY_NIGHT, isNightMode = true, headlightsOn = true)
                changes.add("جگہ نائٹ سٹی ہو گئی")
            }

            hasAny("sunny", "day city") -> {
                s = s.copy(location = GameLocationTheme.CITY_DAY, isNightMode = false)
                changes.add("جگہ روشن دن کا شہر ہو گئی")
            }
        }

        // Weather
        if (hasAny("rain", "barish", "baarish", "storm", "بارش", "طوفان")) {
            if (removing) {
                s = s.copy(weather = GameWeather.CLEAR)
                changes.add("بارش بند ہو گئی")
            } else {
                s = s.copy(weather = GameWeather.RAIN, headlightsOn = true)
                changes.add("بارش شروع ہو گئی")
            }
        }
        if (hasAny("snow", "barf", "برف")) {
            if (removing) {
                s = s.copy(weather = GameWeather.CLEAR)
                changes.add("برف باری بند ہو گئی")
            } else {
                s = s.copy(weather = GameWeather.SNOW)
                changes.add("برف باری شروع ہو گئی")
            }
        }
        if (hasAny("fog", "dhund", "دھند")) {
            if (removing) {
                s = s.copy(weather = GameWeather.CLEAR)
                changes.add("دھند ختم ہو گئی")
            } else {
                s = s.copy(weather = GameWeather.FOG, headlightsOn = true)
                changes.add("دھند چھا گئی")
            }
        }
        if (hasAny("clear", "صاف", "saaf") && !hasAny("rain", "barish", "snow", "fog")) {
            s = s.copy(weather = GameWeather.CLEAR)
            changes.add("موسم صاف ہو گیا")
        }

        // Time / lighting
        if (hasAny("sunset", "evening", "shaam", "شام", "غروب")) {
            s = s.copy(weather = GameWeather.SUNSET, isNightMode = false)
            changes.add("خوبصورت شام کا منظر آ گیا")
        } else if (hasAny("night", "raat", "رات", "dark", "اندھیرا")) {
            s = s.copy(isNightMode = true, headlightsOn = true)
            changes.add("رات کا وقت اور ہیڈلائٹس آن ہو گئیں")
        } else if (hasAny("day", "morning", "din", "subah", "دن", "صبح", "دھوپ")) {
            s = s.copy(isNightMode = false)
            changes.add("دن کی روشنی آ گئی")
        }

        // Vehicles
        if (hasAny("truck", "lorry", "ٹرک", "ٹرك", "ٹرالر")) {
            if (removing) {
                s = s.copy(truckCount = (s.truckCount - 1).coerceAtLeast(0))
                changes.add("ایک ٹرک ہٹا دیا")
            } else {
                val next = (s.truckCount + 1).coerceIn(1, 6)
                s = s.copy(truckCount = next)
                changes.add("ٹرک آ گیا (کل ٹرک: $next)")
            }
        }
        if (hasAny("police", "cop", "siren", "پولیس")) {
            if (removing) {
                s = s.copy(policeCount = (s.policeCount - 1).coerceAtLeast(0))
                changes.add("پولیس گاڑی ہٹا دی")
            } else {
                val next = (s.policeCount + 1).coerceIn(1, 4)
                s = s.copy(policeCount = next)
                changes.add("سائرن والی پولیس گاڑی آ گئی (کل: $next)")
            }
        }
        if (hasAny("bus", "coach", "بس", "کوچ")) {
            if (removing) {
                s = s.copy(busCount = (s.busCount - 1).coerceAtLeast(0))
                changes.add("بس ہٹا دی")
            } else {
                val next = (s.busCount + 1).coerceIn(1, 4)
                s = s.copy(busCount = next)
                changes.add("بس سڑک پر آ گئی (کل: $next)")
            }
        }
        if (hasAny("bike", "motorcycle", "موٹرسائیکل", "بائیک")) {
            if (removing) {
                s = s.copy(bikeCount = (s.bikeCount - 1).coerceAtLeast(0))
                changes.add("موٹرسائیکل ہٹا دی")
            } else {
                val next = (s.bikeCount + 1).coerceIn(1, 6)
                s = s.copy(bikeCount = next)
                changes.add("موٹرسائیکل شامل ہو گئی (کل: $next)")
            }
        }
        if (hasAny("car", "cars", "gaari", "gari", "گاڑی", "کار", "traffic", "ٹریفک")) {
            if (removing) {
                s = s.copy(carCount = (s.carCount - 1).coerceAtLeast(0))
                changes.add("گاڑی کم کر دی")
            } else {
                val next = (s.carCount + 2).coerceIn(1, 8)
                s = s.copy(carCount = next)
                changes.add("مزید گاڑیاں شامل ہو گئیں (کل: $next)")
            }
        }

        // Scenery & Speed
        if (hasAny("tree", "trees", "palm", "garden", "درخت", "پودے", "باغ")) {
            s = s.copy(treeDensity = if (removing) 1 else (s.treeDensity + 1).coerceAtMost(4))
            changes.add("درختوں کا منظر اپڈیٹ ہو گیا")
        }
        if (hasAny("building", "buildings", "tower", "city", "عمارت", "بلڈنگ")) {
            s = s.copy(buildingDensity = if (removing) 1 else (s.buildingDensity + 1).coerceAtMost(4))
            changes.add("عمارتوں کا منظر بڑا کر دیا گیا")
        }
        if (hasAny("fast", "speed", "tez", "تیز", "زیادہ تیز")) {
            s = s.copy(trafficSpeedMultiplier = (s.trafficSpeedMultiplier + 0.35f).coerceAtMost(2.2f))
            changes.add("ٹریفک تیز ہو گئی")
        }
        if (hasAny("slow", "ahista", "آہستہ", "دھیمے")) {
            s = s.copy(trafficSpeedMultiplier = (s.trafficSpeedMultiplier - 0.3f).coerceAtLeast(0.45f))
            changes.add("ٹریفک آہستہ ہو گئی")
        }

        if (changes.isEmpty()) {
            // Even for free-form prompts, enrich the world gently & save command history
            s = s.copy(
                carCount = (s.carCount + 1).coerceAtMost(8),
                buildingDensity = (s.buildingDensity).coerceAtLeast(3)
            )
            changes.add("آپ کا آئیڈیا محفوظ ہو گیا اور شہر مزید زندہ کر دیا گیا")
        }

        val updatedHistory = (s.commandHistory + clean).takeLast(20)
        val finalState = s.copy(
            lastCommand = clean,
            commandHistory = updatedHistory
        )

        val summaryUrdu = "جی امتیاز! " + changes.joinToString(" • ") + "۔ گیم فون میں محفوظ کر دی گئی ہے۔"
        return GameCommandOutcome(
            updatedState = finalState,
            summaryUrdu = summaryUrdu,
            appliedChanges = changes
        )
    }
}

/**
 * Dual permanent on-device persistence (SharedPreferences with synchronous commit + internal JSON file).
 * Never auto-deletes when app closes or restarts.
 */
class RealGameStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val backupFile = File(appContext.filesDir, FILE_NAME)

    fun load(): RealGameWorldState? {
        val fromPrefs = prefs.getString(KEY_STATE, null)
        if (!fromPrefs.isNullOrBlank()) {
            RealGameWorldState.fromJson(fromPrefs)?.let { return it }
        }
        if (backupFile.exists()) {
            val fromFile = runCatching { backupFile.readText() }.getOrNull()
            if (!fromFile.isNullOrBlank()) {
                RealGameWorldState.fromJson(fromFile)?.let { return it }
            }
        }
        return null
    }

    fun save(state: RealGameWorldState): RealGameWorldState {
        val stamped = state.copy(
            saveCount = state.saveCount + 1,
            lastSavedMillis = System.currentTimeMillis()
        )
        val json = stamped.toJson()
        prefs.edit().putString(KEY_STATE, json).commit()
        runCatching {
            backupFile.writeText(json)
        }
        return stamped
    }

    fun resetExplicitly(): RealGameWorldState {
        val fresh = RealGameWorldState(
            saveCount = 1,
            createdAtMillis = System.currentTimeMillis(),
            lastSavedMillis = System.currentTimeMillis()
        )
        val json = fresh.toJson()
        prefs.edit().putString(KEY_STATE, json).commit()
        runCatching {
            backupFile.writeText(json)
        }
        return fresh
    }

    companion object {
        private const val PREFS_NAME = "imtiaz_real_game_save_v1"
        private const val KEY_STATE = "saved_world_json"
        private const val FILE_NAME = "imtiaz_real_game_save.json"
    }
}
