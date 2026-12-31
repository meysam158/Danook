package com.example.ui.games

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.MiniGameConfig
import com.example.ui.components.DanookMood
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookGreenSoft
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.InkDark
import kotlinx.coroutines.delay

private enum class ChoiceStyle(val icon: String, val opened: String, val title: String, val accent: Color) {
    BALLOONS("🎈", "🎉", "بادکنک درست را بترکان!", DanookPink),
    GIFTS("🎁", "🏆", "جعبه‌ی جایزه را پیدا کن!", DanookPurple),
    ROCKETS("🚀", "🌟", "موشک درست را پرتاب کن!", DanookTurquoise)
}

/** Single-answer questions shown as different games, with options in shuffled order. */
@Composable
fun VariedChoiceGame(config: MiniGameConfig, callbacks: MiniGameCallbacks) {
    val style = ChoiceStyle.entries[Math.floorMod(config.id.hashCode(), ChoiceStyle.entries.size)]
    val options = remember(config.id) { config.options.shuffled() }
    var winnerId by remember(config.id) { mutableStateOf<String?>(null) }
    var hint by remember(config.id) { mutableStateOf<String?>(null) }
    val drift by rememberInfiniteTransition(label = "float").animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "drift"
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)
        Text(style.title, style = MaterialTheme.typography.headlineMedium, color = style.accent)

        options.forEachIndexed { index, opt ->
            val isWinner = winnerId == opt.id
            Surface(
                onClick = {
                    if (winnerId != null) return@Surface
                    callbacks.onSpeak(opt.label, opt.audioId)
                    if (opt.isCorrect) {
                        winnerId = opt.id
                        hint = null
                        callbacks.onCorrectAttempt()
                        callbacks.onMoodChange(DanookMood.HAPPY, "آفرین! درست بود!")
                    } else {
                        hint = config.hint
                        callbacks.onGentleMistake(config.hint)
                        callbacks.onMoodChange(DanookMood.ENCOURAGING, "نزدیک بود! دوباره امتحان کن")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 84.dp)
                    .graphicsLayer { translationX = if (index % 2 == 0) drift else -drift }
                    .testTag("tap_option_${opt.id}"),
                shape = RoundedCornerShape(28.dp),
                color = if (isWinner) DanookGreenSoft else Color.White,
                border = BorderStroke(3.dp, if (isWinner) DanookGreen else style.accent),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(if (isWinner) style.opened else style.icon, style = MaterialTheme.typography.displaySmall)
                    Text(opt.label, style = MaterialTheme.typography.titleMedium, color = InkDark, modifier = Modifier.weight(1f))
                }
            }
        }

        GentleFeedbackBanner(
            hintMessage = hint,
            successMessage = if (winnerId != null) "عالی بود قهرمان!" else null
        )
    }

    LaunchedEffect(winnerId) {
        if (winnerId != null) {
            delay(850)
            callbacks.onGameWon()
        }
    }
}
