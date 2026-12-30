package com.example.ui.viewmodel

import android.app.Application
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
import com.example.system.AudioManager
import com.example.system.HapticHelper
import com.example.system.SoundEffect
import com.example.system.TtsStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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

    init {
        viewModelScope.launch {
            val s = repository.getOrCreateSettings()
            audioManager.soundEnabled = s.soundEnabled
            hapticHelper.hapticsEnabled = s.hapticsEnabled
            if (s.activeProfileId > 0L) {
                repository.ensureDailyMissions(s.activeProfileId)
                repository.getProfileOnce(s.activeProfileId)?.let { profile ->
                    _selectedGrade.value = profile.grade
                }
            }
        }
        // Sync toggles to audio/haptic controllers
        viewModelScope.launch {
            settings.collect { s ->
                audioManager.soundEnabled = s.soundEnabled
                hapticHelper.hapticsEnabled = s.hapticsEnabled
            }
        }
        // Gentle play-time session counter (ticks every second)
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
        viewModelScope.launch {
            repository.markRoomVisited(profileId)
        }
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

    fun toggleSound(enabled: Boolean) = updateSettings { it.copy(soundEnabled = enabled) }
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
