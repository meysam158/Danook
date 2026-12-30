package com.example.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.MiniGameConfig
import com.example.ui.components.DanookMood
import com.example.ui.components.ListenButton
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookGreenSoft
import com.example.ui.theme.DanookOrange
import com.example.ui.theme.DanookYellowSoft
import com.example.ui.theme.InkDark

interface MiniGameCallbacks {
    fun onSpeak(text: String, audioId: String = "")
    fun onCorrectAttempt()
    fun onGentleMistake(hint: String)
    fun onGameWon()
    fun onMoodChange(mood: DanookMood, message: String)
}

@Composable
fun GameInstructionHeader(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks,
    modifier: Modifier = Modifier
) {
    // Read the instruction aloud so children who cannot read yet can play
    LaunchedEffect(config.id) {
        delay(400)
        callbacks.onSpeak(config.instruction, config.audioId)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(2.dp, Color(0xFFEDE2D2)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = config.instruction,
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
                textAlign = TextAlign.Center
            )
            ListenButton(
                onClick = { callbacks.onSpeak(config.instruction, config.audioId) },
                label = "گوش کن"
            )
        }
    }
}

@Composable
fun GentleFeedbackBanner(
    hintMessage: String?,
    successMessage: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = hintMessage != null || successMessage != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val isSuccess = successMessage != null
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = if (isSuccess) DanookGreenSoft else DanookYellowSoft,
            border = BorderStroke(2.dp, if (isSuccess) DanookGreen else DanookOrange)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = if (isSuccess) DanookGreen else DanookOrange
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = successMessage ?: hintMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkDark,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
