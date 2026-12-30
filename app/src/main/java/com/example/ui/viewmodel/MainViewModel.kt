package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.example.data.ai.AiRepository
import com.example.data.ai.FirebaseAiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import com.example.data.local.AppDatabase
import com.example.data.local.AppProfileEntity
import com.example.data.local.AstraMemoryEntity
import com.example.data.local.AutonomousTask
import com.example.data.local.ChatMessageEntity
import com.example.data.local.LocalDataRepository
import com.example.data.local.ShopEntry
import com.example.data.local.UdharEntry
import com.example.data.model.AstraFeatureItem
import com.example.data.model.FeatureCategory
import com.example.data.model.FeatureCatalog
import com.example.data.model.FeatureCapability
import com.example.data.model.FeatureActionType
import com.example.data.model.FeatureItem
import com.example.util.NetworkInspector
import com.example.util.NetworkSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    HOME, VOICE, SHOP, TASKS, ACCOUNT
}

data class ShopSummary(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netProfit: Double = 0.0,
    val entryCount: Int = 0
)

data class UdharSummary(
    val totalPending: Double = 0.0,
    val totalSettled: Double = 0.0,
    val pendingCount: Int = 0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LocalDataRepository(AppDatabase.getInstance(application))
    private val aiRepository: AiRepository = FirebaseAiRepository()

    val isLiveAiConnected: Boolean = aiRepository.isLiveAiConnected

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _activeFeature = MutableStateFlow<FeatureItem?>(null)
    val activeFeature: StateFlow<FeatureItem?> = _activeFeature.asStateFlow()

    private val _isAstraHubOpen = MutableStateFlow(false)
    val isAstraHubOpen: StateFlow<Boolean> = _isAstraHubOpen.asStateFlow()

    private val _activeAstraModule = MutableStateFlow<AstraFeatureItem?>(null)
    val activeAstraModule: StateFlow<AstraFeatureItem?> = _activeAstraModule.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(FeatureCategory.ALL)
    val selectedCategory: StateFlow<FeatureCategory> = _selectedCategory.asStateFlow()

    val filteredFeatures: StateFlow<List<FeatureItem>> = combine(
        _searchQuery,
        _selectedCategory
    ) { query, category ->
        FeatureCatalog.allFeatures.filter { item ->
            val matchesCat = category == FeatureCategory.ALL || item.category == category
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.subtitle.contains(q, ignoreCase = true) ||
                item.number.toString() == q
            matchesCat && matchesQuery
        }
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FeatureCatalog.allFeatures
    )

    val profile: StateFlow<AppProfileEntity> = repository.profile
        .map { it ?: AppProfileEntity() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppProfileEntity()
        )

    val shopEntries: StateFlow<List<ShopEntry>> = repository.shopEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val shopSummary: StateFlow<ShopSummary> = shopEntries.map { list ->
        val income = list.filter { it.isIncome }.sumOf { it.amountPkr }
        val expense = list.filter { !it.isIncome }.sumOf { it.amountPkr }
        ShopSummary(
            totalIncome = income,
            totalExpense = expense,
            netProfit = income - expense,
            entryCount = list.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShopSummary()
    )

    val tasks: StateFlow<List<AutonomousTask>> = repository.tasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val udharEntries: StateFlow<List<UdharEntry>> = repository.udharEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val udharSummary: StateFlow<UdharSummary> = udharEntries.map { list ->
        val pending = list.filter { !it.isSettled }
        UdharSummary(
            totalPending = pending.sumOf { it.amountPkr },
            totalSettled = list.filter { it.isSettled }.sumOf { it.amountPkr },
            pendingCount = pending.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UdharSummary()
    )

    val astraMemories: StateFlow<List<AstraMemoryEntity>> = repository.astraMemories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val voiceMessages: StateFlow<List<ChatMessageEntity>> = repository.observeMessages("voice_hub")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _featureOutput = MutableStateFlow<String?>(null)
    val featureOutput: StateFlow<String?> = _featureOutput.asStateFlow()

    private val _featureError = MutableStateFlow<String?>(null)
    val featureError: StateFlow<String?> = _featureError.asStateFlow()

    private val _attachedBitmap = MutableStateFlow<Bitmap?>(null)
    val attachedBitmap: StateFlow<Bitmap?> = _attachedBitmap.asStateFlow()

    private val _networkSnapshot = MutableStateFlow(NetworkInspector.inspect(application))
    val networkSnapshot: StateFlow<NetworkSnapshot> = _networkSnapshot.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultProfile()
        }
    }

    fun selectTab(tab: AppTab) {
        _activeFeature.value = null
        _isAstraHubOpen.value = false
        _activeAstraModule.value = null
        _selectedTab.value = tab
    }

    fun openAstraHub() {
        _activeFeature.value = null
        _activeAstraModule.value = null
        _featureOutput.value = null
        _featureError.value = null
        _attachedBitmap.value = null
        _isAstraHubOpen.value = true
    }

    fun closeAstraHub() {
        _activeAstraModule.value = null
        _isAstraHubOpen.value = false
        _featureOutput.value = null
        _featureError.value = null
        _attachedBitmap.value = null
    }

    fun openAstraModule(module: AstraFeatureItem) {
        _featureOutput.value = null
        _featureError.value = null
        _attachedBitmap.value = null
        _activeAstraModule.value = module
    }

    fun closeAstraModule() {
        _activeAstraModule.value = null
        _featureOutput.value = null
        _featureError.value = null
        _attachedBitmap.value = null
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: FeatureCategory) {
        _selectedCategory.value = category
    }

    fun openFeature(item: FeatureItem) {
        _featureOutput.value = null
        _featureError.value = null
        _attachedBitmap.value = null
        when (item.actionType) {
            com.example.data.model.FeatureActionType.OPEN_VOICE -> selectTab(AppTab.VOICE)
            com.example.data.model.FeatureActionType.OPEN_SHOP -> selectTab(AppTab.SHOP)
            com.example.data.model.FeatureActionType.OPEN_TASKS -> selectTab(AppTab.TASKS)
            com.example.data.model.FeatureActionType.OPEN_ACCOUNT -> selectTab(AppTab.ACCOUNT)
            else -> {
                if (item.actionType == com.example.data.model.FeatureActionType.NETWORK_CHECK) {
                    refreshNetwork()
                }
                _activeFeature.value = item
            }
        }
    }

    fun closeFeature() {
        _activeFeature.value = null
        _featureOutput.value = null
        _featureError.value = null
        _attachedBitmap.value = null
    }

    fun setAttachedBitmap(bitmap: Bitmap?) {
        _attachedBitmap.value = bitmap
    }

    fun refreshNetwork() {
        _networkSnapshot.value = NetworkInspector.inspect(getApplication())
    }

    fun sendVoiceMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _isAiLoading.value) return
        viewModelScope.launch {
            _isAiLoading.value = true
            try {
                repository.addMessage(
                    ChatMessageEntity(
                        role = "user",
                        content = trimmed,
                        featureId = "voice_hub"
                    )
                )
                val currentProfile = profile.value
                if (!currentProfile.isOwnerMode && currentProfile.creditsRemaining > 0) {
                    repository.saveProfile(currentProfile.copy(creditsRemaining = currentProfile.creditsRemaining - 1))
                }
                val reply = aiRepository.generateReply(
                    prompt = trimmed,
                    feature = FeatureCatalog.allFeatures.firstOrNull { it.id == "astra_voice_video_ai" }
                )
                repository.addMessage(
                    ChatMessageEntity(
                        role = "assistant",
                        content = reply,
                        featureId = "voice_hub"
                    )
                )
            } catch (e: TimeoutCancellationException) {
                Log.e("MainViewModel", "Voice AI request timed out", e)
                runCatching {
                    repository.addMessage(
                        ChatMessageEntity(
                            role = "assistant",
                            content = "جواب میں زیادہ وقت لگ گیا۔ براہِ کرم انٹرنیٹ چیک کر کے دوبارہ کوشش کریں۔",
                            featureId = "voice_hub"
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainViewModel", "Voice AI failed", e)
                val errText = e.localizedMessage?.take(180) ?: "AI service error."
                runCatching {
                    repository.addMessage(
                        ChatMessageEntity(
                            role = "assistant",
                            content = "لائیو AI جواب نہیں آ سکا: $errText",
                            featureId = "voice_hub"
                        )
                    )
                }
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    fun clearVoiceHistory() {
        viewModelScope.launch {
            repository.clearMessages("voice_hub")
        }
    }

    fun runFeaturePrompt(prompt: String, feature: FeatureItem, hasPhoto: Boolean) {
        if (_isAiLoading.value) return
        val currentProfile = profile.value
        if (!currentProfile.isOwnerMode && currentProfile.creditsRemaining <= 0) {
            _featureError.value = "مفت کریڈٹس ختم ہو گئے ہیں (0 باقی)۔ مالک امتیاز شر کے لیے ایپ مفت ہے۔ (Pro Plan: 20,000 PKR/mo)"
            return
        }
        val bitmapToSend = if (hasPhoto) _attachedBitmap.value else null
        viewModelScope.launch {
            _isAiLoading.value = true
            _featureError.value = null
            _featureOutput.value = null
            try {
                if (!currentProfile.isOwnerMode) {
                    repository.saveProfile(currentProfile.copy(creditsRemaining = (currentProfile.creditsRemaining - 1).coerceAtLeast(0)))
                }
                aiRepository.generateReplyStream(
                    prompt = prompt,
                    feature = feature,
                    hasAttachedPhoto = hasPhoto || bitmapToSend != null,
                    attachedBitmap = bitmapToSend
                ).collect { partialText ->
                    _featureOutput.value = partialText
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("MainViewModel", "Feature AI timed out for ${feature.id}", e)
                _featureError.value = "جواب میں زیادہ وقت لگ گیا۔ دوبارہ کوشش کریں۔"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainViewModel", "Feature AI failed for ${feature.id}", e)
                val detail = e.localizedMessage?.take(200) ?: "Unknown Firebase AI error."
                _featureError.value = "لائیو AI ایرر: $detail"
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    fun addShopEntry(title: String, amountPkr: Double, isIncome: Boolean, category: String, note: String) {
        if (title.isBlank() || amountPkr <= 0.0) return
        viewModelScope.launch {
            repository.addShopEntry(
                ShopEntry(
                    title = title.trim(),
                    amountPkr = amountPkr,
                    isIncome = isIncome,
                    category = category.ifBlank { if (isIncome) "Sales" else "Expense" },
                    note = note.trim()
                )
            )
        }
    }

    fun deleteShopEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteShopEntry(id)
        }
    }

    fun addTask(title: String, goal: String, totalSteps: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addTask(
                AutonomousTask(
                    title = title.trim(),
                    goal = goal.trim(),
                    currentStep = 1,
                    totalSteps = totalSteps.coerceIn(2, 20),
                    status = "Active"
                )
            )
        }
    }

    fun advanceTask(task: AutonomousTask) {
        viewModelScope.launch {
            val nextStep = (task.currentStep + 1).coerceAtMost(task.totalSteps)
            val newStatus = if (nextStep >= task.totalSteps) "Completed" else "Active"
            repository.updateTask(
                task.copy(
                    currentStep = nextStep,
                    status = newStatus,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleTaskPause(task: AutonomousTask) {
        viewModelScope.launch {
            val nextStatus = if (task.status == "Paused") "Active" else if (task.status == "Completed") "Completed" else "Paused"
            repository.updateTask(task.copy(status = nextStatus, updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }

    fun setVoiceGender(gender: String) {
        viewModelScope.launch {
            repository.saveProfile(profile.value.copy(voiceGender = gender))
        }
    }

    fun setOwnerMode(isOwner: Boolean) {
        viewModelScope.launch {
            val current = profile.value
            repository.saveProfile(
                current.copy(
                    isOwnerMode = isOwner,
                    displayName = if (isOwner) "Imtiaz Shar" else "Guest User",
                    email = if (isOwner) "imtiazshar533@gmail.com" else "guest@device.local",
                    creditsRemaining = if (isOwner) current.creditsRemaining else 50
                )
            )
        }
    }

    fun addUdharEntry(customerName: String, phone: String, amountPkr: Double, note: String) {
        if (customerName.isBlank() || amountPkr <= 0.0) return
        viewModelScope.launch {
            repository.addUdharEntry(
                UdharEntry(
                    customerName = customerName.trim(),
                    phone = phone.trim(),
                    amountPkr = amountPkr,
                    isSettled = false,
                    note = note.trim()
                )
            )
        }
    }

    fun toggleUdharSettled(entry: UdharEntry) {
        viewModelScope.launch {
            repository.updateUdharEntry(entry.copy(isSettled = !entry.isSettled))
        }
    }

    fun deleteUdharEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteUdharEntry(id)
        }
    }

    fun saveOwnerPin(pin: String) {
        val clean = pin.trim()
        if (clean.length !in 4..6 || !clean.all { it.isDigit() }) return
        viewModelScope.launch {
            repository.saveProfile(profile.value.copy(ownerPin = clean))
        }
    }

    fun clearOwnerPin() {
        viewModelScope.launch {
            repository.saveProfile(profile.value.copy(ownerPin = ""))
        }
    }

    fun addAstraMemory(title: String, content: String, tag: String) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            repository.addAstraMemory(
                AstraMemoryEntity(
                    title = title.trim().ifBlank { content.trim().take(36) },
                    content = content.trim(),
                    tag = tag.ifBlank { "General" },
                    isPinned = false
                )
            )
        }
    }

    fun toggleAstraMemoryPin(memory: AstraMemoryEntity) {
        viewModelScope.launch {
            repository.updateAstraMemory(
                memory.copy(
                    isPinned = !memory.isPinned,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteAstraMemory(id: Long) {
        viewModelScope.launch {
            repository.deleteAstraMemory(id)
        }
    }

    fun runAstraPrompt(prompt: String, module: AstraFeatureItem, hasPhoto: Boolean) {
        val adapter = FeatureItem(
            number = 63,
            id = module.id,
            title = module.title,
            subtitle = module.subtitle,
            category = FeatureCategory.VOICE_AI,
            capability = if (module.isLiveLocal) FeatureCapability.LIVE_LOCAL else FeatureCapability.AI_SAMPLE,
            actionType = FeatureActionType.PROMPT_AI,
            icon = module.icon,
            imageRes = module.imageRes,
            detailDescription = module.description,
            promptHint = module.promptHint
        )
        runFeaturePrompt(prompt, adapter, hasPhoto)
    }
}
