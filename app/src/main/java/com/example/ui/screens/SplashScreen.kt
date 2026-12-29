package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.components.DanookMascot
import com.example.ui.components.DanookMood
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseSoft
import com.example.ui.theme.DanookYellowSoft
import com.example.ui.theme.InkMuted
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "splash_bounce")
    val titleScale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "title_scale"
    )

    LaunchedEffect(Unit) {
        delay(2000L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DanookTurquoiseSoft, DanookYellowSoft, Color(0xFFFFE6EE))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            DanookMascot(
                mood = DanookMood.WAVE,
                accessoryId = "crown",
                accessoryColorId = "yellow",
                size = 200.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "دانوک",
                style = MaterialTheme.typography.displayLarge,
                color = DanookPink,
                modifier = Modifier.scale(titleScale)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.85f)
            ) {
                Text(
                    text = "بیا با هم بازی کنیم و یاد بگیریم!",
                    style = MaterialTheme.typography.titleMedium,
                    color = DanookTurquoise,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "کاملاً آفلاین • ویژه دبستانی‌های ایران",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
        }
    }
}
