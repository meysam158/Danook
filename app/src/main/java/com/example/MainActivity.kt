package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.system.configureAppCheck
import com.example.ui.screens.AdventureMapScreen
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.BadgesScreen
import com.example.ui.screens.DanookRoomScreen
import com.example.ui.screens.LevelFlowScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ParentAreaScreen
import com.example.ui.screens.SleepReminderScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPinkSoft
import com.example.ui.theme.DanookTheme
import com.example.ui.theme.InkMuted
import com.example.ui.viewmodel.DanookViewModel

private enum class MainTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    MAP("map", "نقشه", Icons.Rounded.Map),
    TUTOR("tutor", "معلم", Icons.Rounded.AutoAwesome),
    ROOM("room", "اتاق", Icons.Rounded.Home),
    BADGES("badges", "افتخار", Icons.Rounded.EmojiEvents),
    PARENTS("parents", "والدین", Icons.Rounded.Shield)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // STEP 1: Configure Firebase App Check with launch intent before Compose UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val vm: DanookViewModel = viewModel()
            val grade by vm.selectedGrade.collectAsStateWithLifecycle()
            DanookTheme(senior = grade >= 4) {
                DanookApp(vm)
            }
        }
    }
}

@Composable
private fun DanookApp(vm: DanookViewModel = viewModel()) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val profiles by vm.profiles.collectAsStateWithLifecycle()
    val activeProfile by vm.activeProfile.collectAsStateWithLifecycle()
    val levelProgress by vm.levelProgress.collectAsStateWithLifecycle()
    val purchasedItems by vm.purchasedItems.collectAsStateWithLifecycle()
    val earnedBadges by vm.earnedBadges.collectAsStateWithLifecycle()
    val dailyMissions by vm.dailyMissions.collectAsStateWithLifecycle()
    val ttsStatus by vm.ttsStatus.collectAsStateWithLifecycle()
    val playbackState by vm.playbackState.collectAsStateWithLifecycle()
    val activeVoiceSource by vm.activeVoiceSource.collectAsStateWithLifecycle()
    val speechRate by vm.speechRate.collectAsStateWithLifecycle()
    val selectedGrade by vm.selectedGrade.collectAsStateWithLifecycle()
    val selectedSubjectId by vm.selectedSubjectId.collectAsStateWithLifecycle()
    val billingNotice by vm.billingNotice.collectAsStateWithLifecycle()
    val elapsedSeconds by vm.elapsedSeconds.collectAsStateWithLifecycle()
    val sleepDismissed by vm.sleepScreenDismissed.collectAsStateWithLifecycle()
    val activeLevel by vm.activeLevel.collectAsStateWithLifecycle()
    val tutorMessages by vm.tutorMessages.collectAsStateWithLifecycle()
    val tutorState by vm.tutorState.collectAsStateWithLifecycle()
    val practiceQuestion by vm.practiceQuestion.collectAsStateWithLifecycle()
    val practiceLoading by vm.practiceLoading.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(true) }
    var showCreateProfile by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf(MainTab.MAP) }

    val timeLimitReached = settings.dailyLimitMinutes > 0 &&
        elapsedSeconds >= settings.dailyLimitMinutes * 60 &&
        !sleepDismissed &&
        !showSplash &&
        activeProfile != null

    when {
        showSplash -> {
            SplashScreen(onFinished = { showSplash = false })
        }

        profiles.isEmpty() || showCreateProfile -> {
            OnboardingScreen(
                canCancel = profiles.isNotEmpty(),
                onCancel = { showCreateProfile = false },
                onCreateProfile = { nickname, grade, accessoryId, colorId ->
                    vm.createProfile(nickname, grade, accessoryId, colorId) {
                        showCreateProfile = false
                        currentTab = MainTab.MAP
                    }
                }
            )
        }

        timeLimitReached -> {
            SleepReminderScreen(
                nickname = activeProfile?.nickname ?: "دوست خوبم",
                onContinueLater = { vm.dismissSleepScreen() }
            )
        }

        activeLevel != null -> {
            val (subjId, level) = activeLevel!!
            LevelFlowScreen(
                subjectId = subjId,
                // Grades 4-6 play at most two games, then the final challenge.
                level = if (selectedGrade >= 4) level.copy(miniGames = level.miniGames.takeLast(2)) else level,
                profile = activeProfile,
                audioManager = vm.audioManager,
                hapticHelper = vm.hapticHelper,
                effectsEnabled = settings.effectsEnabled,
                onComplete = { stars, score -> vm.completeLevel(subjId, level, stars, score) },
                onExit = { vm.closeLevel() }
            )
        }

        else -> {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = CreamBackground,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 6.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(25.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DanookPink,
                                    selectedTextColor = DanookPink,
                                    indicatorColor = DanookPinkSoft,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentTab) {
                        MainTab.MAP -> AdventureMapScreen(
                            profile = activeProfile,
                            allCurriculums = vm.allCurriculums,
                            selectedGrade = selectedGrade,
                            selectedSubjectId = selectedSubjectId,
                            levelProgress = levelProgress,
                            isVipUnlocked = settings.isVipUnlocked,
                            onSelectGrade = vm::selectGrade,
                            onSelectSubject = vm::selectSubject,
                            onStartLevel = vm::openLevel
                        )

                        MainTab.TUTOR -> AiTutorScreen(
                            profile = activeProfile,
                            messages = tutorMessages,
                            tutorState = tutorState,
                            practiceQuestion = practiceQuestion,
                            practiceLoading = practiceLoading,
                            audioManager = vm.audioManager,
                            playbackState = playbackState,
                            voiceSource = activeVoiceSource,
                            speechRate = speechRate,
                            onSendMessage = vm::sendTutorQuestion,
                            onGeneratePractice = vm::generatePracticeQuestion,
                            onPracticeAnsweredCorrect = vm::onPracticeAnsweredCorrect,
                            onDismissPractice = vm::dismissPractice
                        )

                        MainTab.ROOM -> DanookRoomScreen(
                            profile = activeProfile,
                            purchasedItems = purchasedItems,
                            onRoomOpened = vm::onRoomOpened,
                            onBuyOrEquip = vm::buyOrEquipItem
                        )

                        MainTab.BADGES -> BadgesScreen(
                            profile = activeProfile,
                            levelProgress = levelProgress,
                            earnedBadges = earnedBadges,
                            dailyMissions = dailyMissions,
                            onClaimMission = vm::claimMission,
                            onClaimDailyReward = vm::claimDailyReward
                        )

                        MainTab.PARENTS -> ParentAreaScreen(
                            settings = settings,
                            profiles = profiles,
                            activeProfile = activeProfile,
                            levelProgress = levelProgress,
                            ttsStatus = ttsStatus,
                            cachedVoiceCount = vm.audioManager.getCachedAudioCount(),
                            billingNotice = billingNotice,
                            onToggleSound = vm::toggleSound,
                            onToggleNeuralVoice = vm::toggleNeuralVoice,
                            onToggleHaptics = vm::toggleHaptics,
                            onToggleEffects = vm::toggleEffects,
                            onSetDailyLimit = vm::setDailyLimitMinutes,
                            onSelectStore = vm::selectBillingStore,
                            onSwitchProfile = vm::switchProfile,
                            onDeleteProfile = vm::deleteProfile,
                            onAddNewProfile = { showCreateProfile = true },
                            onPurchaseVip = vm::requestVipPurchase,
                            onRestorePurchases = vm::requestRestorePurchases,
                            onDismissBillingNotice = vm::clearBillingNotice
                        )
                    }
                }
            }
        }
    }
}
