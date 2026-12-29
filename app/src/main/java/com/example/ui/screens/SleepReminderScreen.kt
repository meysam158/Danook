package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.DanookMascot
import com.example.ui.components.DanookMood
import com.example.ui.components.TactileButton
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookPurpleDark
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted

@Composable
fun SleepReminderScreen(
    nickname: String,
    onContinueLater: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFFEBE4FF), Color(0xFFFFF5E8)))
            )
            .safeDrawingPadding()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DanookMascot(
            mood = DanookMood.SLEEPING,
            accessoryId = "none",
            size = 190.dp
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = "وقت استراحته، $nickname!",
            style = MaterialTheme.typography.displaySmall,
            color = DanookPurple,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "امروز کلی بازی کردی و یاد گرفتی! دانوک خوابش اومده؛ الان چشمات استراحت کنن تا فردا دوباره با هم ماجراجویی کنیم. ز... ز...",
            style = MaterialTheme.typography.titleMedium,
            color = InkDark,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        TactileButton(
            onClick = onContinueLater,
            backgroundColor = DanookPurple,
            borderColor = DanookPurpleDark,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("ادامه با اجازه والدین", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "زمان بازی از بخش والدین قابل تغییر است.",
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted
        )
    }
}
