package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.db.ChildProfileEntity
import com.example.system.AudioManager
import com.example.system.GeneratedPracticeQuestion
import com.example.system.VoicePlaybackState
import com.example.system.VoiceSource
import com.example.ui.components.TactileButton
import com.example.ui.components.TeacherCharacter
import com.example.ui.components.TeacherMood
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookGreenDark
import com.example.ui.theme.DanookGreenSoft
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPinkDark
import com.example.ui.theme.DanookPinkSoft
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookPurpleDark
import com.example.ui.theme.DanookPurpleSoft
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseDark
import com.example.ui.theme.DanookTurquoiseSoft
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.DanookYellowDark
import com.example.ui.theme.DanookYellowSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SoftBorder
import com.example.util.toPersianDigits
import com.example.util.toPersianGradeTitle

data class TutorChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)

sealed interface TutorUiState {
    data object Idle : TutorUiState
    data object Loading : TutorUiState
    data class Streaming(val partial: String) : TutorUiState
    data class Error(val message: String) : TutorUiState
}

@Composable
fun AiTutorScreen(
    profile: ChildProfileEntity?,
    messages: List<TutorChatMessage>,
    tutorState: TutorUiState,
    practiceQuestion: GeneratedPracticeQuestion?,
    practiceLoading: Boolean,
    audioManager: AudioManager,
    playbackState: VoicePlaybackState,
    voiceSource: VoiceSource,
    speechRate: Float,
    onSendMessage: (String) -> Unit,
    onGeneratePractice: (subjectTitle: String, topic: String) -> Unit,
    onPracticeAnsweredCorrect: () -> Unit,
    onDismissPractice: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var selectedPracticeIdx by remember(practiceQuestion) { mutableStateOf<Int?>(null) }

    val teacherMood = when {
        playbackState == VoicePlaybackState.PLAYING -> TeacherMood.TALKING
        tutorState is TutorUiState.Loading || tutorState is TutorUiState.Streaming || practiceLoading -> TeacherMood.THINKING
        selectedPracticeIdx != null && selectedPracticeIdx == practiceQuestion?.correctIndex -> TeacherMood.HAPPY
        else -> TeacherMood.IDLE
    }

    val quickPrompts = listOf(
        "یک قصه کوتاه با کلمه آب بگو",
        "جمع ۳ و ۲ را ساده توضیح بده",
        "چرا برگ درخت‌ها سبزند؟",
        "چطور حرف ب را بنویسم؟"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        // Header with animated female teacher character
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    TeacherCharacter(mood = teacherMood, size = 68.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("خانم معلم دانا", style = MaterialTheme.typography.headlineMedium, color = DanookPurple)
                        Text(
                            "دستیار هوشمند ${(profile?.grade ?: 1).toPersianGradeTitle()} • صدای طبیعی",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                    }
                }
                TactileButton(
                    onClick = {
                        onGeneratePractice(
                            "ریاضی و فارسی",
                            "مفاهیم اصلی ${(profile?.grade ?: 1).toPersianGradeTitle()}"
                        )
                    },
                    enabled = !practiceLoading,
                    backgroundColor = DanookYellow,
                    borderColor = DanookYellowDark,
                    contentColor = InkDark,
                    minHeight = 48.dp,
                    testTag = "ai_generate_practice_btn"
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تمرین جدید", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Voice Playback Controls Bar (Play / Pause / Replay / Speed)
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            shape = RoundedCornerShape(18.dp),
            color = DanookTurquoiseSoft,
            border = BorderStroke(1.5.dp, DanookTurquoise)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            when (playbackState) {
                                VoicePlaybackState.PLAYING -> audioManager.pause()
                                VoicePlaybackState.PAUSED -> audioManager.resume()
                                else -> audioManager.replay()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (playbackState == VoicePlaybackState.PLAYING) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "پخش یا توقف",
                            tint = DanookTurquoiseDark
                        )
                    }
                    IconButton(onClick = { audioManager.replay() }) {
                        Icon(Icons.Rounded.Replay, contentDescription = "پخش مجدد", tint = DanookTurquoiseDark)
                    }
                    if (playbackState == VoicePlaybackState.LOADING) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = DanookTurquoiseDark)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = when (voiceSource) {
                            VoiceSource.NEURAL_FEMALE_AI -> "صدای طبیعی"
                            VoiceSource.CACHED_NEURAL -> "صدای کش‌شده"
                            VoiceSource.RAW_ASSET -> "ضبط‌شده"
                            VoiceSource.DEVICE_TTS -> "گوینده گوشی"
                            VoiceSource.NONE -> "آماده پخش"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = InkDark
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(0.75f to "کند", 0.85f to "ملایم", 1.0f to "عادی").forEach { (rate, label) ->
                        val active = kotlin.math.abs(speechRate - rate) < 0.04f
                        Surface(
                            onClick = { audioManager.setSpeechRate(rate) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) DanookTurquoise else Color.White,
                            modifier = Modifier.heightIn(min = 36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else InkDark)
                            }
                        }
                    }
                }
            }
        }

        // Chat + Generated Practice Card
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (practiceLoading) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = DanookYellowSoft,
                        border = BorderStroke(2.dp, DanookYellowDark)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = DanookPurple)
                            Spacer(Modifier.width(10.dp))
                            Text("خانم معلم داره برات یک تمرین جدید می‌سازه...", style = MaterialTheme.typography.bodyMedium, color = InkDark)
                        }
                    }
                }
            }

            practiceQuestion?.let { pq ->
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        border = BorderStroke(3.dp, DanookYellowDark),
                        shadowElevation = 3.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("تمرین هوشمند جدید", style = MaterialTheme.typography.headlineMedium, color = DanookPurple)
                                IconButton(onClick = { audioManager.speak(pq.question) }) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "بخوان", tint = DanookTurquoiseDark)
                                }
                            }
                            Text(pq.question, style = MaterialTheme.typography.titleMedium, color = InkDark)
                            pq.options.forEachIndexed { idx, optText ->
                                val isPicked = selectedPracticeIdx == idx
                                val isCorrect = idx == pq.correctIndex
                                Surface(
                                    onClick = {
                                        if (selectedPracticeIdx == pq.correctIndex) return@Surface
                                        selectedPracticeIdx = idx
                                        if (isCorrect) {
                                            audioManager.speak("${pq.encouragement} ${pq.explanation}")
                                            onPracticeAnsweredCorrect()
                                        } else {
                                            audioManager.speak("اشکالی نداره، دوباره فکر کن! ${pq.explanation}")
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    color = when {
                                        isPicked && isCorrect -> DanookGreenSoft
                                        isPicked && !isCorrect -> DanookPinkSoft
                                        else -> CreamBackground
                                    },
                                    border = BorderStroke(
                                        2.dp,
                                        when {
                                            isPicked && isCorrect -> DanookGreen
                                            isPicked && !isCorrect -> DanookPink
                                            else -> SoftBorder
                                        }
                                    )
                                ) {
                                    Text(
                                        text = "${(idx + 1).toPersianDigits()}. $optText",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkDark,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                    )
                                }
                            }
                            if (selectedPracticeIdx != null) {
                                Text(
                                    text = pq.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DanookGreenDark
                                )
                                TactileButton(
                                    onClick = onDismissPractice,
                                    backgroundColor = DanookTurquoise,
                                    borderColor = DanookTurquoiseDark,
                                    minHeight = 48.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("بستن تمرین", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.Start else Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (msg.isUser) DanookPinkSoft else Color.White,
                        border = BorderStroke(1.5.dp, if (msg.isUser) DanookPink else SoftBorder),
                        modifier = Modifier.fillMaxWidth(0.86f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkDark
                            )
                            if (!msg.isUser) {
                                Surface(
                                    onClick = { audioManager.speak(msg.text) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = DanookTurquoiseSoft
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = DanookTurquoiseDark, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("گوش کن با صدای خانم معلم", style = MaterialTheme.typography.labelSmall, color = DanookTurquoiseDark)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (tutorState is TutorUiState.Streaming) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = DanookPurpleSoft,
                        border = BorderStroke(1.5.dp, DanookPurple),
                        modifier = Modifier.fillMaxWidth(0.88f)
                    ) {
                        Text(
                            text = tutorState.partial,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkDark,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else if (tutorState is TutorUiState.Loading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DanookPurple)
                        Spacer(Modifier.width(8.dp))
                        Text("خانم معلم در حال فکر کردن است...", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                }
            } else if (tutorState is TutorUiState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DanookPinkSoft,
                        border = BorderStroke(1.5.dp, DanookPinkDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tutorState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Quick suggested prompts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPrompts.forEach { q ->
                Surface(
                    onClick = {
                        onSendMessage(q)
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, DanookPurple.copy(alpha = 0.5f)),
                    modifier = Modifier.heightIn(min = 42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(q, style = MaterialTheme.typography.labelSmall, color = DanookPurpleDark)
                    }
                }
            }
        }

        // Message input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("سوالت را از خانم معلم بپرس...") },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DanookPurple,
                    unfocusedBorderColor = SoftBorder
                ),
                modifier = Modifier.weight(1f).testTag("ai_tutor_input")
            )
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(if (draft.isNotBlank()) DanookPink else SoftBorder)
                    .testTag("ai_tutor_send"),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    enabled = draft.isNotBlank() && tutorState !is TutorUiState.Loading,
                    onClick = {
                        val text = draft.trim()
                        if (text.isNotEmpty()) {
                            onSendMessage(text)
                            draft = ""
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "ارسال سوال", tint = Color.White)
                }
            }
        }
    }
}
