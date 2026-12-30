package com.example

import com.example.data.ai.PlaceholderAiRepository
import com.example.data.model.FeatureCatalog
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun featureCatalog_keepsAll100Features() {
        assertEquals(100, FeatureCatalog.allFeatures.size)
        val numbers = FeatureCatalog.allFeatures.map { it.number }.toSet()
        assertEquals((1..100).toSet(), numbers)
    }

    @Test
    fun movieFeature_andKeyword_generateFullStoryWithScenes() = runBlocking {
        val repo = PlaceholderAiRepository()
        val filmFeature = FeatureCatalog.allFeatures.first { it.id == "full_film_script" }
        val filmReply = repo.generateReply("A village hope movie", filmFeature)
        assertTrue(filmReply.contains("ACT 1"))
        assertTrue(filmReply.contains("ACT 2"))
        assertTrue(filmReply.contains("ACT 3"))
        assertTrue(filmReply.contains("Scene 1"))
        assertTrue(filmReply.contains("Scene 8"))

        val voiceFeature = FeatureCatalog.allFeatures.first { it.id == "astra_voice_video_ai" }
        val chatMovieReply = repo.generateReply("mujhe ek film ki kahani do", voiceFeature)
        assertTrue(chatMovieReply.contains("Scene 1"))
        assertTrue(chatMovieReply.contains("آف لائن"))
    }

    @Test
    fun generalChat_andPhotoNote_includeSimpleUrduNotice() = runBlocking {
        val repo = PlaceholderAiRepository()
        val start = System.currentTimeMillis()
        val reply = repo.generateReply("Assalam o alaikum", hasAttachedPhoto = true)
        val elapsedMs = System.currentTimeMillis() - start
        assertTrue("Expected instant reply (<500ms), got ${elapsedMs}ms", elapsedMs < 500L)
        assertTrue(reply.contains("تصویر منسلک ہو گئی"))
        assertTrue(reply.contains("آف لائن"))
    }

    @Test
    fun gameStudio_featuresWired_andGameRepliesWork() = runBlocking {
        val gameCreator = FeatureCatalog.allFeatures.first { it.id == "game_creator" }
        val gameApkGuide = FeatureCatalog.allFeatures.first { it.id == "game_apk_guide" }
        assertEquals(com.example.data.model.FeatureActionType.GAME_STUDIO, gameCreator.actionType)
        assertEquals(com.example.data.model.FeatureActionType.GAME_STUDIO, gameApkGuide.actionType)

        val repo = PlaceholderAiRepository()
        val gameReply = repo.generateReply("GTA style racing game", gameCreator)
        assertTrue(gameReply.contains("Imtiaz City Rush"))

        val speedFeature = FeatureCatalog.allFeatures.first { it.id == "car_speed_video" }
        val speedReply = repo.generateReply("30 meters in 1.5s", speedFeature)
        assertTrue(speedReply.contains("72 km/h"))
    }

    @Test
    fun liveTranslate_featureWired_andDirectionSwapWorks() {
        val translateFeature = FeatureCatalog.allFeatures.first { it.id == "instant_urdu_translator" }
        assertEquals(com.example.data.model.FeatureActionType.LIVE_TRANSLATE, translateFeature.actionType)
        assertEquals(com.example.data.model.FeatureCapability.LIVE_LOCAL, translateFeature.capability)

        val astraTranslate = com.example.data.model.AstraCatalog.modules.first { it.id == "astra_urdu_translate" }
        assertTrue(astraTranslate.isLiveLocal)
        assertEquals(com.example.data.model.AstraModuleType.TRANSLATE_URDU, astraTranslate.type)

        val urToEn = com.example.util.TranslateDirection.URDU_TO_ENGLISH
        val enToUr = urToEn.swapped()
        assertEquals("ur-PK", urToEn.speechLanguageTag)
        assertEquals("en-US", enToUr.speechLanguageTag)
        assertEquals(urToEn, enToUr.swapped())
    }

    @Test
    fun teamMeeting_has4Agents_andUrduReplies() {
        val meetingFeature = FeatureCatalog.allFeatures.first { it.id == "ai_team_meeting" }
        assertEquals(63, meetingFeature.number)
        assertEquals(com.example.data.model.FeatureActionType.AI_TEAM_MEETING, meetingFeature.actionType)

        val agents = com.example.data.model.TeamMeetingCatalog.agents
        assertEquals(4, agents.size)
        assertEquals(setOf("jarvis", "editor", "manager", "munshi"), agents.map { it.id }.toSet())
        agents.forEach { agent ->
            val reply = com.example.data.model.TeamMeetingCatalog.buildAgentUrduReply(agent, "Karachi Clifton truck game")
            assertTrue("Expected non-empty Urdu reply for ${agent.id}", reply.isNotBlank())
        }
    }

    @Test
    fun realGameMaker_parsesEnglishAndUrduPrompts() {
        val gameFeature = FeatureCatalog.allFeatures.first { it.id == "real_game_maker" }
        assertEquals(64, gameFeature.number)
        assertEquals(com.example.data.model.FeatureActionType.REAL_GAME_MAKER, gameFeature.actionType)

        val start = com.example.util.RealGameWorldState()
        val afterTruck = com.example.util.RealGameCommandParser.applyPrompt(start, "add truck")
        assertTrue(afterTruck.updatedState.truckCount > start.truckCount)

        val afterRain = com.example.util.RealGameCommandParser.applyPrompt(afterTruck.updatedState, "rain")
        assertEquals(com.example.util.GameWeather.RAIN, afterRain.updatedState.weather)

        val afterClifton = com.example.util.RealGameCommandParser.applyPrompt(afterRain.updatedState, "Karachi Clifton")
        assertEquals(com.example.util.GameLocationTheme.KARACHI_CLIFTON, afterClifton.updatedState.location)

        val afterUrdu = com.example.util.RealGameCommandParser.applyPrompt(start, "ٹرک بارش کراچی کلفٹن")
        assertTrue(afterUrdu.updatedState.truckCount > start.truckCount)
        assertEquals(com.example.util.GameWeather.RAIN, afterUrdu.updatedState.weather)
        assertEquals(com.example.util.GameLocationTheme.KARACHI_CLIFTON, afterUrdu.updatedState.location)
    }
}
