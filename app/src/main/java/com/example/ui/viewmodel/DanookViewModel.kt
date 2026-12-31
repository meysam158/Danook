package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.billing.BillingRepository
import com.example.data.billing.BillingResult
import com.example.data.billing.BillingStore
import com.example.data.billing.CafeBazaarBillingImpl
import com.example.data.billing.MyketBillingImpl
import com.example.data.db.AppDatabase
import com.example.data.db.AppSettingsEntity
import com.example.data.db.ChildProfileEntity
import com.example.data.db.DailyMissionEntity
import com.example.data.db.EarnedBadgeEntity
import com.example.data.db.LevelProgressEntity
import com.example.data.db.RoomItemPurchaseEntity
import com.example.data.model.GradeCurriculum
import com.example.data.model.LevelCurriculum
import com.example.data.repository.DanookRepository
import com.example.system.AiTutorService
import com.example.system.AudioManager
import com.example.system.GeneratedPracticeQuestion
import com.example.system.HapticHelper
import com.example.system.SoundEffect
import com.example.system.TtsStatus
import com.example.system.VoicePlaybackState
import com.example.system.VoiceSource
import com.example.ui.screens.TutorChatMessage
import com.example.ui.screens.TutorUiState
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val VM_TAG = "DanookViewModel"

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DanookViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    val repository = DanookRepository(application, db.danookDao())
    val audioManager = AudioManager(application)

    init {
        // Spoken greeting: also confirms that this build has the bundled voice
        audioManager.speak("سلام! من دانوک هستم. بیا بازی کنیم!")
    }
    val hapticHelper = HapticHelper(application)
    private val aiTutorService = AiTutorService()

    private val bazaarBilling: BillingRepository = CafeBazaarBillingImpl()
    private val myketBilling: BillingRepository = MyketBillingImpl()

    val settings: StateFlow<AppSettingsEntity> = repository.observeSettings()
        .flatMapLatest { s -> flowOf(s ?: AppSettingsEntity()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsEntity())

    val profiles: StateFlow<List<ChildProfileEntity>> = repository.observeProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProfile: StateFlow<ChildProfileEntity?> = settings
        .flatMapLatest { s ->
            if (s.activeProfileId > 0L) repository.observeProfile(s.activeProfileId)
            else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val levelProgress: StateFlow<List<LevelProgressEntity>> = settings
        .flatMapLatest { s ->
            if (s.activeProfileId > 0L) repository.observeLevelProgress(s.activeProfileId)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val purchasedItems: StateFlow<List<RoomItemPurchaseEntity>> = settings
        .flatMapLatest { s ->
            if (s.activeProfileId > 0L) repository.observePurchasedItems(s.activeProfileId)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val earnedBadges: StateFlow<List<EarnedBadgeEntity>> = settings
        .flatMapLatest { s ->
            if (s.activeProfileId > 0L) repository.observeBadges(s.activeProfileId)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyMissions: StateFlow<List<DailyMissionEntity>> = settings
        .flatMapLatest { s ->
            if (s.activeProfileId > 0L) repository.observeDailyMissions(s.activeProfileId)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ttsStatus: StateFlow<TtsStatus> = audioManager.ttsStatus
    val playbackState: StateFlow<VoicePlaybackState> = audioManager.playbackState
    val activeVoiceSource: StateFlow<VoiceSource> = audioManager.activeVoiceSource
    val speechRate: StateFlow<Float> = audioManager.speechRate

    val allCurriculums: List<GradeCurriculum> = repository.loadAllCurriculums()

    private val _selectedGrade = MutableStateFlow(1)
    val selectedGrade: StateFlow<Int> = _selectedGrade.asStateFlow()

    private val _selectedSubjectId = MutableStateFlow("farsi")
    val selectedSubjectId: StateFlow<String> = _selectedSubjectId.asStateFlow()

    private val _billingNotice = MutableStateFlow<String?>(null)
    val billingNotice: StateFlow<String?> = _billingNotice.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds.asStateFlow()

    private val _sleepScreenDismissed = MutableStateFlow(false)
    val sleepScreenDismissed: StateFlow<Boolean> = _sleepScreenDismissed.asStateFlow()

    private val _activeLevel = MutableStateFlow<Pair<String, LevelCurriculum>?>(null)
    val activeLevel: StateFlow<Pair<String, LevelCurriculum>?> = _activeLevel.asStateFlow()

    // AI Tutor state
    private val aiHistory = mutableListOf<Content>()
    private val _tutorMessages = MutableStateFlow(
        listOf(
            TutorChatMessage(
                id = "welcome",
                isUser = false,
                text = "سلام دوست عزیز من! من خانم معلم دانا هستم. هر سوالی از کتاب‌های درسی‌ت داری ازم بپرس یا دکمه «تمرین جدید» رو بزن تا با هم بازی و تمرین کنیم!"
            )
        )
    )
    val tutorMessages: StateFlow<List<TutorChatMessage>> = _tutorMessages.asStateFlow()

    private val _tutorState = MutableStateFlow<TutorUiState>(TutorUiState.Idle)
    val tutorState: StateFlow<TutorUiState> = _tutorState.asStateFlow()

    private val _practiceQuestion = MutableStateFlow<GeneratedPracticeQuestion?>(null)
    val practiceQuestion: StateFlow<GeneratedPracticeQuestion?> = _practiceQuestion.asStateFlow()

    private val _practiceLoading = MutableStateFlow(false)
    val practiceLoading: StateFlow<Boolean> = _practiceLoading.asStateFlow()

    init {
        viewModelScope.launch {
            val s = repository.getOrCreateSettings()
            audioManager.soundEnabled = s.soundEnabled
            audioManager.neuralVoiceEnabled = s.neuralVoiceEnabled
            hapticHelper.hapticsEnabled = s.hapticsEnabled
            if (s.activeProfileId > 0L) {
                repository.ensureDailyMissions(s.activeProfileId)
                repository.getProfileOnce(s.activeProfileId)?.let { profile ->
                    _selectedGrade.value = profile.grade
                }
            }
        }
        viewModelScope.launch {
            settings.collect { s ->
                audioManager.soundEnabled = s.soundEnabled
                audioManager.neuralVoiceEnabled = s.neuralVoiceEnabled
                hapticHelper.hapticsEnabled = s.hapticsEnabled
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _elapsedSeconds.value += 1
            }
        }
    }

    fun selectGrade(grade: Int) {
        _selectedGrade.value = grade.coerceIn(1, 6)
        hapticHelper.lightTap()
        audioManager.playSfx(SoundEffect.TAP)
    }

    fun selectSubject(subjectId: String) {
        _selectedSubjectId.value = subjectId
        hapticHelper.lightTap()
        audioManager.playSfx(SoundEffect.TAP)
    }

    fun openLevel(subjectId: String, level: LevelCurriculum) {
        _activeLevel.value = subjectId to level
        hapticHelper.lightTap()
        audioManager.playSfx(SoundEffect.POP)
    }

    fun closeLevel() {
        _activeLevel.value = null
    }

    fun createProfile(
        nickname: String,
        grade: Int,
        accessoryId: String,
        accessoryColorId: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repository.createProfile(nickname, grade, accessoryId, accessoryColorId)
            _selectedGrade.value = grade
            hapticHelper.success()
            audioManager.playSfx(SoundEffect.CELEBRATION)
            onDone()
        }
    }

    /** Parent-gated (Parent Area) irreversible profile + data deletion. */
    fun deleteProfile(profileId: Long) {
        viewModelScope.launch {
            val deleted = repository.deleteProfile(profileId)
            if (deleted) {
                val nextActiveId = repository.getOrCreateSettings().activeProfileId
                if (nextActiveId > 0L) {
                    repository.getProfileOnce(nextActiveId)?.let { profile ->
                        _selectedGrade.value = profile.grade
                    }
                }
                hapticHelper.lightTap()
            }
        }
    }

    fun switchProfile(profileId: Long) {
        viewModelScope.launch {
            repository.switchActiveProfile(profileId)
            repository.getProfileOnce(profileId)?.let { profile ->
                _selectedGrade.value = profile.grade
            }
            hapticHelper.lightTap()
        }
    }

    fun completeLevel(
        subjectId: String,
        level: LevelCurriculum,
        starsEarned: Int,
        scorePercent: Int
    ) {
        val profileId = settings.value.activeProfileId
        if (profileId <= 0L) return
        viewModelScope.launch {
            repository.recordLessonCompletion(
                profileId = profileId,
                levelId = level.id,
                subjectId = subjectId,
                grade = _selectedGrade.value,
                starsEarned = starsEarned,
                scorePercent = scorePercent,
                rewardCoins = level.rewardCoins
            )
            audioManager.playSfx(SoundEffect.CELEBRATION)
            hapticHelper.success()
        }
    }

    fun onRoomOpened() {
        val profileId = settings.value.activeProfileId
        if (profileId <= 0L) return
        viewModelScope.launch { repository.markRoomVisited(profileId) }
    }

    fun buyOrEquipItem(itemId: String, onResult: (Boolean) -> Unit) {
        val profileId = settings.value.activeProfileId
        if (profileId <= 0L) return
        viewModelScope.launch {
            val ok = repository.purchaseAndEquipRoomItem(profileId, itemId)
            if (ok) {
                audioManager.playSfx(SoundEffect.COIN)
                hapticHelper.success()
            } else {
                audioManager.playSfx(SoundEffect.WRONG_GENTLE)
                hapticHelper.gentleHint()
            }
            onResult(ok)
        }
    }

    fun claimMission(missionId: String) {
        val profileId = settings.value.activeProfileId
        if (profileId <= 0L) return
        viewModelScope.launch {
            repository.claimMissionReward(profileId, missionId)
            audioManager.playSfx(SoundEffect.COIN)
            hapticHelper.success()
        }
    }

    fun claimDailyReward() {
        val profileId = settings.value.activeProfileId
        if (profileId <= 0L) return
        viewModelScope.launch {
            val granted = repository.claimDailyReward(profileId)
            if (granted) {
                audioManager.playSfx(SoundEffect.CELEBRATION)
                hapticHelper.success()
            }
        }
    }

    // AI Tutor methods
    fun sendTutorQuestion(question: String) {
        val clean = question.trim()
        if (clean.isEmpty()) return
        _tutorMessages.value = _tutorMessages.value + TutorChatMessage(UUID.randomUUID().toString(), true, clean)
        _tutorState.value = TutorUiState.Loading

        val grade = activeProfile.value?.grade ?: 1
        val weakLessons = levelProgress.value.filter { it.stars in 1..2 }.joinToString("، ") { it.levelId }

        viewModelScope.launch {
            try {
                val reply = aiTutorService.sendTutorMessageStreaming(
                    history = aiHistory.toList(),
                    userQuestion = clean,
                    studentGrade = grade,
                    weakAreasHint = weakLessons,
                    onPartialText = { partial ->
                        _tutorState.value = TutorUiState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    aiHistory.add(content("user") { text(clean) })
                    aiHistory.add(content("model") { text(reply) })
                    _tutorMessages.value = _tutorMessages.value + TutorChatMessage(UUID.randomUUID().toString(), false, reply)
                    _tutorState.value = TutorUiState.Idle
                    // Speak warm reply aloud using natural female Persian voice!
                    audioManager.speak(reply)
                } else {
                    _tutorState.value = TutorUiState.Error("پاسخی دریافت نشد. لطفاً دوباره تلاش کنید.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "AI tutor timed out", e)
                _tutorState.value = TutorUiState.Error("پاسخ‌دهی طولانی شد. لطفاً اتصال اینترنت را بررسی کرده و دوباره بپرسید.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "AI tutor error", e)
                _tutorState.value = TutorUiState.Error(
                    e.localizedMessage ?: "ارتباط با خانم معلم هوشمند برقرار نشد."
                )
            }
        }
    }

    fun generatePracticeQuestion(subjectTitle: String, topic: String) {
        val grade = activeProfile.value?.grade ?: 1
        _practiceLoading.value = true
        _practiceQuestion.value = null
        viewModelScope.launch {
            try {
                val q = aiTutorService.generatePracticeQuestion(grade, subjectTitle, topic)
                _practiceQuestion.value = q
                _practiceLoading.value = false
                audioManager.speak(q.question)
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "Practice generation timed out", e)
                _practiceLoading.value = false
                _tutorState.value = TutorUiState.Error("ساخت تمرین طولانی شد. لطفاً دوباره امتحان کنید.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Practice generation failed", e)
                _practiceLoading.value = false
                _tutorState.value = TutorUiState.Error(e.localizedMessage ?: "خطا در ساخت تمرین جدید.")
            }
        }
    }

    fun onPracticeAnsweredCorrect() {
        val profileId = settings.value.activeProfileId
        if (profileId <= 0L) return
        viewModelScope.launch {
            repository.awardPracticeBonus(profileId, coinsBonus = 10, xpBonus = 20)
            audioManager.playSfx(SoundEffect.COIN)
            hapticHelper.success()
        }
    }

    fun dismissPractice() {
        _practiceQuestion.value = null
    }

    fun toggleSound(enabled: Boolean) = updateSettings { it.copy(soundEnabled = enabled) }
    fun toggleNeuralVoice(enabled: Boolean) = updateSettings { it.copy(neuralVoiceEnabled = enabled) }
    fun toggleHaptics(enabled: Boolean) = updateSettings { it.copy(hapticsEnabled = enabled) }
    fun toggleEffects(enabled: Boolean) = updateSettings { it.copy(effectsEnabled = enabled) }
    fun setDailyLimitMinutes(minutes: Int) {
        _sleepScreenDismissed.value = false
        updateSettings { it.copy(dailyLimitMinutes = minutes) }
    }
    fun selectBillingStore(store: BillingStore) = updateSettings { it.copy(selectedBillingStore = store.id) }

    fun dismissSleepScreen() {
        _sleepScreenDismissed.value = true
        _elapsedSeconds.value = 0
    }

    private fun updateSettings(transform: (AppSettingsEntity) -> AppSettingsEntity) {
        viewModelScope.launch {
            val current = repository.getOrCreateSettings()
            repository.updateSettings(transform(current))
        }
    }

    fun currentBillingRepository(): BillingRepository =
        if (settings.value.selectedBillingStore == BillingStore.MYKET.id) myketBilling else bazaarBilling

    fun requestVipPurchase(sku: String) {
        viewModelScope.launch {
            val result = currentBillingRepository().purchaseVip(sku)
            if (result is BillingResult.Success || result is BillingResult.AlreadyOwned) {
                // Only a verified store success may unlock VIP.
                val current = repository.getOrCreateSettings()
                repository.updateSettings(current.copy(isVipUnlocked = true))
            }
            _billingNotice.value = when (result) {
                is BillingResult.GatewayNotActive -> result.messagePersian
                is BillingResult.Error -> result.messagePersian
                BillingResult.AlreadyOwned -> "این بسته قبلاً خریداری شده است."
                BillingResult.Success -> "خرید موفق بود."
            }
        }
    }

    fun requestRestorePurchases() {
        viewModelScope.launch {
            val result = currentBillingRepository().restorePurchases()
            if (result is BillingResult.Success || result is BillingResult.AlreadyOwned) {
                val current = repository.getOrCreateSettings()
                repository.updateSettings(current.copy(isVipUnlocked = true))
            }
            _billingNotice.value = when (result) {
                is BillingResult.GatewayNotActive -> result.messagePersian
                is BillingResult.Error -> result.messagePersian
                BillingResult.AlreadyOwned -> "خریدها بازیابی شدند."
                BillingResult.Success -> "خریدها بازیابی شدند."
            }
        }
    }

    fun clearBillingNotice() {
        _billingNotice.value = null
    }

    override fun onCleared() {
        audioManager.release()
        super.onCleared()
    }
}
