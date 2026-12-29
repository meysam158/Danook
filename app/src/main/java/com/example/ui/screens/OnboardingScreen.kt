package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.DanookMascot
import com.example.ui.components.DanookMood
import com.example.ui.components.TactileButton
import com.example.ui.components.accessoryTintFromId
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPinkDark
import com.example.ui.theme.DanookPinkSoft
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseSoft
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SoftBorder
import com.example.util.toPersianDigits

@Composable
fun OnboardingScreen(
    canCancel: Boolean = false,
    onCancel: () -> Unit = {},
    onCreateProfile: (nickname: String, grade: Int, accessoryId: String, accessoryColorId: String) -> Unit
) {
    var nickname by remember { mutableStateOf("") }
    var selectedGrade by remember { mutableIntStateOf(1) }
    var selectedAccessory by remember { mutableStateOf("crown") }
    var selectedColor by remember { mutableStateOf("yellow") }

    val accessories = listOf(
        "crown" to "تاج",
        "bow" to "پاپیون",
        "cap" to "کلاه"
    )
    val colors = listOf("yellow", "pink", "turquoise", "purple", "orange")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "دوست خوبم، خودت رو معرفی کن!",
            style = MaterialTheme.typography.headlineLarge,
            color = DanookPink
        )

        DanookMascot(
            mood = DanookMood.HAPPY,
            accessoryId = selectedAccessory,
            accessoryColorId = selectedColor,
            size = 148.dp
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            border = BorderStroke(2.dp, SoftBorder),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("اسمت چیه؟ (یا یک نام دوست‌داشتنی)", style = MaterialTheme.typography.titleSmall, color = InkDark)
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { if (it.length <= 16) nickname = it },
                    placeholder = { Text("مثلاً: سارا، امیرعلی، دانا...") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DanookPink,
                        unfocusedBorderColor = SoftBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_nickname_input")
                )

                Text("کلاس چندمی؟", style = MaterialTheme.typography.titleSmall, color = InkDark)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..6).forEach { g ->
                        val active = g == selectedGrade
                        Surface(
                            onClick = { selectedGrade = g },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("grade_pick_$g"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) DanookTurquoise else DanookTurquoiseSoft,
                            border = BorderStroke(2.dp, if (active) DanookTurquoise else Color.Transparent)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = g.toPersianDigits(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (active) Color.White else InkDark
                                )
                            }
                        }
                    }
                }

                Text("کلاه یا تاج دانوک رو انتخاب کن:", style = MaterialTheme.typography.titleSmall, color = InkDark)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    accessories.forEach { (id, label) ->
                        val active = id == selectedAccessory
                        Surface(
                            onClick = { selectedAccessory = id },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("accessory_pick_$id"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) DanookPinkSoft else Color.White,
                            border = BorderStroke(if (active) 3.dp else 1.5.dp, if (active) DanookPink else SoftBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(label, style = MaterialTheme.typography.labelLarge, color = InkDark)
                            }
                        }
                    }
                }

                Text("رنگ مورد علاقه‌ت:", style = MaterialTheme.typography.titleSmall, color = InkDark)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    colors.forEach { colorId ->
                        val active = colorId == selectedColor
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (active) InkDark else Color.Transparent)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(accessoryTintFromId(colorId))
                                .clickable { selectedColor = colorId }
                                .testTag("color_pick_$colorId")
                        )
                    }
                }
            }
        }

        TactileButton(
            onClick = {
                onCreateProfile(
                    nickname.ifBlank { "قهرمان کوچولو" },
                    selectedGrade,
                    selectedAccessory,
                    selectedColor
                )
            },
            backgroundColor = DanookPink,
            borderColor = DanookPinkDark,
            minHeight = 62.dp,
            modifier = Modifier.fillMaxWidth(),
            testTag = "start_adventure_button"
        ) {
            Text("بزن بریم ماجراجویی!", style = MaterialTheme.typography.headlineMedium)
        }

        if (canCancel) {
            Surface(
                onClick = onCancel,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    Text("انصراف", style = MaterialTheme.typography.titleSmall, color = InkMuted)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
