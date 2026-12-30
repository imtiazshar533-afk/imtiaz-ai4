package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import coil.Coil
import coil.ImageLoader
import coil.memory.MemoryCache
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.FeatureCatalog
import com.example.ui.screens.AccountPlansScreen
import com.example.ui.screens.AstraHubScreen
import com.example.ui.screens.FeatureDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ShopAccountsScreen
import com.example.ui.screens.TaskRunnerScreen
import com.example.ui.screens.VoiceChatScreen
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ImtiazSharTheme
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.MainViewModel
import com.example.util.configureAppCheck

private data class NavItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val navItems = listOf(
    NavItem(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItem(AppTab.VOICE, R.string.nav_voice, Icons.Rounded.Mic, Icons.Outlined.Mic, "nav_voice"),
    NavItem(AppTab.SHOP, R.string.nav_shop, Icons.Rounded.Storefront, Icons.Outlined.Storefront, "nav_shop"),
    NavItem(AppTab.TASKS, R.string.nav_tasks, Icons.Rounded.Schedule, Icons.Outlined.Schedule, "nav_tasks"),
    NavItem(AppTab.ACCOUNT, R.string.nav_account, Icons.Rounded.Person, Icons.Outlined.Person, "nav_account")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must run before setContent, ViewModels, or any Firebase operation.
        configureAppCheck(this, intent)
        configureLightweightImageLoader()
        enableEdgeToEdge()

        setContent {
            ImtiazSharTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ObsidianDeep
                ) {
                    ImtiazSharApp()
                }
            }
        }
    }

    private fun configureLightweightImageLoader() {
        val loader = ImageLoader.Builder(applicationContext)
            .memoryCache {
                MemoryCache.Builder(applicationContext)
                    .maxSizePercent(0.14)
                    .build()
            }
            .allowRgb565(true)
            .crossfade(false)
            .respectCacheHeaders(false)
            .build()
        Coil.setImageLoader(loader)
    }
}

@Composable
private fun ImtiazSharApp(viewModel: MainViewModel = viewModel()) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeFeature by viewModel.activeFeature.collectAsStateWithLifecycle()
    val isAstraHubOpen by viewModel.isAstraHubOpen.collectAsStateWithLifecycle()
    val activeAstraModule by viewModel.activeAstraModule.collectAsStateWithLifecycle()
    val features by viewModel.filteredFeatures.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val shopEntries by viewModel.shopEntries.collectAsStateWithLifecycle()
    val shopSummary by viewModel.shopSummary.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val udharEntries by viewModel.udharEntries.collectAsStateWithLifecycle()
    val udharSummary by viewModel.udharSummary.collectAsStateWithLifecycle()
    val astraMemories by viewModel.astraMemories.collectAsStateWithLifecycle()
    val voiceMessages by viewModel.voiceMessages.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val featureOutput by viewModel.featureOutput.collectAsStateWithLifecycle()
    val featureError by viewModel.featureError.collectAsStateWithLifecycle()
    val attachedBitmap by viewModel.attachedBitmap.collectAsStateWithLifecycle()
    val networkSnapshot by viewModel.networkSnapshot.collectAsStateWithLifecycle()

    val showChrome = activeFeature == null && !isAstraHubOpen

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            containerColor = ObsidianDeep,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && showChrome) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        tonalElevation = 2.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            val label = stringResource(item.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && showChrome) {
                    NavigationRail(
                        containerColor = ObsidianSurface
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            val label = stringResource(item.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = GoldContainer
                                ),
                                modifier = Modifier.testTag("${item.tag}_rail")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    val targetKey = when {
                        activeFeature != null -> Triple(activeFeature, isAstraHubOpen, selectedTab)
                        isAstraHubOpen -> Triple(null, true, selectedTab)
                        else -> Triple(null, false, selectedTab)
                    }
                    AnimatedContent(
                        targetState = targetKey,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(180)) togetherWith
                                fadeOut(animationSpec = tween(140))
                        },
                        label = "screen_transition"
                    ) { (detail, astraOpen, tab) ->
                        if (detail != null) {
                            FeatureDetailScreen(
                                feature = detail,
                                profile = profile,
                                networkSnapshot = networkSnapshot,
                                udharEntries = udharEntries,
                                udharSummary = udharSummary,
                                attachedBitmap = attachedBitmap,
                                outputText = featureOutput,
                                errorText = featureError,
                                isLoading = isAiLoading,
                                onBack = { viewModel.closeFeature() },
                                onBitmapPicked = { viewModel.setAttachedBitmap(it) },
                                onRunPrompt = { prompt, feature, hasPhoto ->
                                    viewModel.runFeaturePrompt(prompt, feature, hasPhoto)
                                },
                                onRefreshNetwork = { viewModel.refreshNetwork() },
                                onAddUdhar = { name, phone, amount, note ->
                                    viewModel.addUdharEntry(name, phone, amount, note)
                                },
                                onToggleUdharSettled = { viewModel.toggleUdharSettled(it) },
                                onDeleteUdhar = { viewModel.deleteUdharEntry(it) },
                                onSaveOwnerPin = { viewModel.saveOwnerPin(it) },
                                onClearOwnerPin = { viewModel.clearOwnerPin() },
                                onSetOwnerMode = { viewModel.setOwnerMode(it) },
                                onVoiceGenderChange = { viewModel.setVoiceGender(it) }
                            )
                        } else if (astraOpen) {
                            AstraHubScreen(
                                activeModule = activeAstraModule,
                                profile = profile,
                                memories = astraMemories,
                                attachedBitmap = attachedBitmap,
                                outputText = featureOutput,
                                errorText = featureError,
                                isLoading = isAiLoading,
                                onBackToTools = { viewModel.closeAstraHub() },
                                onOpenModule = { viewModel.openAstraModule(it) },
                                onCloseModule = { viewModel.closeAstraModule() },
                                onOpenTool = { tool ->
                                    viewModel.closeAstraHub()
                                    viewModel.openFeature(tool)
                                },
                                onOpenVoiceHub = { viewModel.selectTab(AppTab.VOICE) },
                                onVoiceGenderChange = { viewModel.setVoiceGender(it) },
                                onBitmapPicked = { viewModel.setAttachedBitmap(it) },
                                onRunPrompt = { prompt, module, hasPhoto ->
                                    viewModel.runAstraPrompt(prompt, module, hasPhoto)
                                },
                                onAddMemory = { title, content, tag ->
                                    viewModel.addAstraMemory(title, content, tag)
                                },
                                onTogglePinMemory = { viewModel.toggleAstraMemoryPin(it) },
                                onDeleteMemory = { viewModel.deleteAstraMemory(it) },
                                onSaveAsTask = { title, goal ->
                                    viewModel.addTask(title, goal, 4)
                                }
                            )
                        } else {
                            when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    features = features,
                                    searchQuery = searchQuery,
                                    selectedCategory = selectedCategory,
                                    profile = profile,
                                    shopSummary = shopSummary,
                                    onSearchChange = { viewModel.updateSearch(it) },
                                    onCategorySelect = { viewModel.selectCategory(it) },
                                    onFeatureClick = { viewModel.openFeature(it) },
                                    onQuickTab = { viewModel.selectTab(it) },
                                    onQuickNetwork = {
                                        FeatureCatalog.allFeatures.firstOrNull { it.id == "camera_network_speed" }
                                            ?.let { viewModel.openFeature(it) }
                                    },
                                    onQuickGame = {
                                        FeatureCatalog.allFeatures.firstOrNull { it.id == "game_creator" }
                                            ?.let { viewModel.openFeature(it) }
                                    },
                                    onQuickTranslate = {
                                        FeatureCatalog.allFeatures.firstOrNull { it.id == "instant_urdu_translator" }
                                            ?.let { viewModel.openFeature(it) }
                                    },
                                    onQuickTeamMeeting = {
                                        FeatureCatalog.allFeatures.firstOrNull { it.id == "ai_team_meeting" }
                                            ?.let { viewModel.openFeature(it) }
                                    },
                                    onQuickRealGame = {
                                        FeatureCatalog.allFeatures.firstOrNull { it.id == "real_game_maker" }
                                            ?.let { viewModel.openFeature(it) }
                                    },
                                    onOpenAstraHub = { viewModel.openAstraHub() }
                                )

                                AppTab.VOICE -> VoiceChatScreen(
                                    messages = voiceMessages,
                                    profile = profile,
                                    isLoading = isAiLoading,
                                    onBack = { viewModel.selectTab(AppTab.HOME) },
                                    onSendMessage = { viewModel.sendVoiceMessage(it) },
                                    onClearHistory = { viewModel.clearVoiceHistory() },
                                    onVoiceGenderChange = { viewModel.setVoiceGender(it) },
                                    onOpenLiveTranslate = {
                                        FeatureCatalog.allFeatures.firstOrNull { it.id == "instant_urdu_translator" }
                                            ?.let { viewModel.openFeature(it) }
                                    }
                                )

                                AppTab.SHOP -> ShopAccountsScreen(
                                    entries = shopEntries,
                                    summary = shopSummary,
                                    onBack = { viewModel.selectTab(AppTab.HOME) },
                                    onAddEntry = { title, amount, isIncome, category, note ->
                                        viewModel.addShopEntry(title, amount, isIncome, category, note)
                                    },
                                    onDeleteEntry = { viewModel.deleteShopEntry(it) }
                                )

                                AppTab.TASKS -> TaskRunnerScreen(
                                    tasks = tasks,
                                    onBack = { viewModel.selectTab(AppTab.HOME) },
                                    onAddTask = { title, goal, steps -> viewModel.addTask(title, goal, steps) },
                                    onAdvanceTask = { viewModel.advanceTask(it) },
                                    onTogglePause = { viewModel.toggleTaskPause(it) },
                                    onDeleteTask = { viewModel.deleteTask(it) }
                                )

                                AppTab.ACCOUNT -> AccountPlansScreen(
                                    profile = profile,
                                    onBack = { viewModel.selectTab(AppTab.HOME) },
                                    onOwnerModeToggle = { viewModel.setOwnerMode(it) },
                                    onVoiceGenderChange = { viewModel.setVoiceGender(it) },
                                    onOpenOwnerLock = {
                                        FeatureCatalog.allFeatures.firstOrNull { it.id == "owner_special_lock" }
                                            ?.let { viewModel.openFeature(it) }
                                    },
                                    onOpenUdharBook = {
                                        FeatureCatalog.allFeatures.firstOrNull { it.id == "udhar_book_ai" }
                                            ?.let { viewModel.openFeature(it) }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
