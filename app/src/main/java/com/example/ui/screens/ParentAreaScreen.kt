package com.example.ui.screens

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.billing.BillingStore
import com.example.data.billing.defaultDanookVipProducts
import com.example.data.db.AppSettingsEntity
import com.example.data.db.ChildProfileEntity
import com.example.data.db.LevelProgressEntity
import com.example.system.TtsStatus
import com.example.ui.components.TactileButton
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookOrange
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPinkDark
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookPurpleDark
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseDark
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.DanookYellowSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SoftBorder
import com.example.util.generateParentalGateQuestion
import com.example.util.toPersianDigits
import com.example.util.toPersianGradeTitle

@Composable
fun ParentAreaScreen(
    settings: AppSettingsEntity,
    profiles: List<ChildProfileEntity>,
    activeProfile: ChildProfileEntity?,
    levelProgress: List<LevelProgressEntity>,
    ttsStatus: TtsStatus,
    cachedVoiceCount: Int,
    billingNotice: String?,
    onToggleSound: (Boolean) -> Unit,
    onToggleNeuralVoice: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleEffects: (Boolean) -> Unit,
    onSetDailyLimit: (Int) -> Unit,
    onSelectStore: (BillingStore) -> Unit,
    onSwitchProfile: (Long) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onAddNewProfile: () -> Unit,
    onPurchaseVip: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismissBillingNotice: () -> Unit
) {
    var gateUnlocked by remember { mutableStateOf(false) }
    var profilePendingDeletion by remember { mutableStateOf<ChildProfileEntity?>(null) }
    var gateQuestion by remember { mutableStateOf(generateParentalGateQuestion()) }
    var gateError by remember { mutableStateOf(false) }

    if (!gateUnlocked) {
        // Randomized Persian Math Parental Gate
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamBackground)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = Color.White,
                border = BorderStroke(3.dp, DanookPurple),
                shadowElevation = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        Icons.Rounded.Lock,
                        contentDescription = "قفل والدین",
                        tint = DanookPurple,
                        modifier = Modifier.size(48.dp)
                    )
                    Text("بخش ویژه والدین", style = MaterialTheme.typography.headlineLarge, color = DanookPurple)
                    Text(
                        "لطفاً برای ورود، به این سوال پاسخ دهید:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = gateQuestion.promptPersian,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkDark,
                        textAlign = TextAlign.Center
                    )
                    if (gateError) {
                        Text(
                            "پاسخ درست نبود؛ یک سوال جدید امتحان کنید!",
                            style = MaterialTheme.typography.bodySmall,
                            color = DanookPinkDark
                        )
                    }
                    gateQuestion.options.chunked(2).forEach { rowOpts ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowOpts.forEach { num ->
                                TactileButton(
                                    onClick = {
                                        if (num == gateQuestion.answer) {
                                            gateUnlocked = true
                                            gateError = false
                                        } else {
                                            gateError = true
                                            gateQuestion = generateParentalGateQuestion()
                                        }
                                    },
                                    backgroundColor = DanookTurquoise,
                                    borderColor = DanookTurquoiseDark,
                                    minHeight = 56.dp,
                                    modifier = Modifier.weight(1f),
                                    testTag = "parent_gate_opt_$num"
                                ) {
                                    Text(num.toPersianDigits(), style = MaterialTheme.typography.headlineMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val farsiDone = levelProgress.count { it.subjectId == "farsi" && it.stars > 0 }
    val mathDone = levelProgress.count { it.subjectId == "math" && it.stars > 0 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("تنظیمات و گزارش والدین", style = MaterialTheme.typography.headlineLarge, color = DanookPurple)
                TextButton(onClick = { gateUnlocked = false }) {
                    Text("قفل کردن", style = MaterialTheme.typography.labelLarge, color = DanookPinkDark)
                }
            }
        }

        // Voice engine & local neural cache status banner
        item {
            val isHealthy = ttsStatus == TtsStatus.PERSIAN_READY || ttsStatus == TtsStatus.NEURAL_AND_DEVICE_READY
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = if (isHealthy) Color(0xFFE3FCEF) else DanookYellowSoft,
                border = BorderStroke(2.dp, if (isHealthy) DanookGreen else DanookOrange)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = if (isHealthy) DanookGreen else DanookOrange
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = buildString {
                            if (settings.neuralVoiceEnabled) {
                                append("صدای طبیعی خانم معلم دانا فعال است. ")
                            } else {
                                append("صدای هوشمند خاموش است؛ از گوینده فارسی گوشی استفاده می‌شود. ")
                            }
                            if (!isHealthy) {
                                append("موتور گوینده فارسی آفلاین (TTS) روی دستگاه آماده نیست. ")
                            }
                            append("فایل‌های صوتی ذخیره‌شده در حافظه: ${cachedVoiceCount.toPersianDigits()} مورد.")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkDark
                    )
                }
            }
        }

        // Progress Report Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(2.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "گزارش پیشرفت: ${activeProfile?.nickname ?: "—"} (${(activeProfile?.grade ?: 1).toPersianGradeTitle()})",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark
                    )
                    ProgressLine("فارسی اول (نگاره‌ها)", farsiDone, 4, DanookPink)
                    ProgressLine("ریاضی اول (عدد ۱ تا ۵)", mathDone, 4, DanookTurquoise)
                    Text(
                        "مجموع ستاره‌ها: ${(activeProfile?.totalStars ?: 0).toPersianDigits()} • سکه‌ها: ${(activeProfile?.coins ?: 0).toPersianDigits()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }
        }

        // Child Profiles Switcher
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(2.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("پروفایل‌های کودکان (کاملاً آفلاین)", style = MaterialTheme.typography.titleMedium, color = InkDark)
                    Text(
                        "حذف پروفایل فقط در همین بخش والدین ممکن است و پیشرفت، ستاره‌ها، سکه‌ها و نشان‌های آن کودک را برای همیشه از گوشی پاک می‌کند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    profiles.forEach { p ->
                        val isCurrent = p.id == activeProfile?.id
                        Surface(
                            onClick = { onSwitchProfile(p.id) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isCurrent) Color(0xFFF3EBFE) else CreamBackground,
                            border = BorderStroke(if (isCurrent) 2.5.dp else 1.dp, if (isCurrent) DanookPurple else SoftBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${p.nickname} — ${p.grade.toPersianGradeTitle()}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkDark
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isCurrent) Text("فعال", style = MaterialTheme.typography.labelLarge, color = DanookPurple)
                                    TextButton(
                                        onClick = { profilePendingDeletion = p },
                                        modifier = Modifier.testTag("delete_profile_${p.id}")
                                    ) {
                                        Icon(
                                            Icons.Rounded.DeleteForever,
                                            contentDescription = "حذف پروفایل ${p.nickname}",
                                            tint = DanookPinkDark,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("حذف", style = MaterialTheme.typography.labelLarge, color = DanookPinkDark)
                                    }
                                }
                            }
                        }
                    }
                    TactileButton(
                        onClick = onAddNewProfile,
                        backgroundColor = DanookTurquoise,
                        borderColor = DanookTurquoiseDark,
                        minHeight = 52.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("افزودن کودک جدید", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Settings Toggles
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(2.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("تنظیمات صدا و جلوه‌ها", style = MaterialTheme.typography.titleMedium, color = InkDark)
                    
                    SettingToggleRow("موسیقی و افکت‌های صوتی", settings.soundEnabled, onToggleSound)
                    SettingToggleRow("لرزش ملایم (هپتیک)", settings.hapticsEnabled, onToggleHaptics)
                    SettingToggleRow("جلوه‌های تصویری و ستاره‌ها", settings.effectsEnabled, onToggleEffects)
                }
            }
        }

        // Daily Play-time Reminder
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(2.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("یادآور استراحت در هر نوبت", style = MaterialTheme.typography.titleMedium, color = InkDark)
                    Text(
                        "پس از این مدت در هر نوبت، دانوک به خواب می‌رود و به کودک یادآوری می‌کند کمی استراحت کند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(10, 20, 30, 0).forEach { min ->
                            val active = settings.dailyLimitMinutes == min
                            Surface(
                                onClick = { onSetDailyLimit(min) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) DanookPurple else CreamBackground,
                                border = BorderStroke(1.5.dp, if (active) DanookPurpleDark else SoftBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (min == 0) "بدون حد" else "${min.toPersianDigits()} د",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) Color.White else InkDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // VIP Unlock / Store Section (Strictly honest: never fakes purchases!)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(2.5.dp, DanookYellow)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = DanookOrange, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("نسخه کامل (VIP)", style = MaterialTheme.typography.titleMedium, color = InkDark)
                    }
                    Text(
                        "فصل ۱ هر درس همیشه رایگان است. فصل‌های ۲ به بعد در نسخه کامل باز می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        BillingStore.entries.forEach { store ->
                            val active = settings.selectedBillingStore == store.id
                            Surface(
                                onClick = { onSelectStore(store) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) DanookTurquoise else CreamBackground,
                                border = BorderStroke(1.5.dp, if (active) DanookTurquoiseDark else SoftBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        store.labelPersian,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) Color.White else InkDark
                                    )
                                }
                            }
                        }
                    }

                    defaultDanookVipProducts.forEach { prod ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = DanookYellowSoft,
                            border = BorderStroke(1.5.dp, SoftBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(prod.titlePersian, style = MaterialTheme.typography.titleSmall, color = InkDark)
                                Text(prod.descriptionPersian, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                TactileButton(
                                    onClick = { onPurchaseVip(prod.sku) },
                                    backgroundColor = DanookPink,
                                    borderColor = DanookPinkDark,
                                    minHeight = 50.dp,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "vip_buy_${prod.sku}"
                                ) {
                                    Text("خرید از ${if (settings.selectedBillingStore == "myket") "مایکت" else "کافه‌بازار"}", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    TextButton(onClick = onRestorePurchases, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text("بازیابی خریدهای قبلی", style = MaterialTheme.typography.labelLarge, color = DanookPurple)
                    }
                }
            }
        }

        // Offline Privacy Notice
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFE3FCEF),
                border = BorderStroke(1.5.dp, DanookGreen)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = DanookGreen)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "اطلاعات پروفایل و پیشرفت کودک روی گوشی ذخیره می‌شود (بدون تبلیغات و بدون ردیابی). بخش «خانم معلم هوشمند» و «صدای طبیعی» برای پاسخ‌گویی به اینترنت و سرویس ابری Firebase AI نیاز دارند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkDark
                    )
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }

    profilePendingDeletion?.let { profile ->
        AlertDialog(
            onDismissRequest = { profilePendingDeletion = null },
            containerColor = Color.White,
            title = {
                Text(
                    "حذف پروفایل ${profile.nickname}؟",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DanookPinkDark
                )
            },
            text = {
                Text(
                    "همه اطلاعات این کودک روی گوشی حذف می‌شود: پیشرفت درس‌ها، ستاره‌ها، سکه‌ها، نشان‌ها و وسایل اتاق. این کار برگشت‌پذیر نیست.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkDark
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProfile(profile.id)
                        profilePendingDeletion = null
                    },
                    modifier = Modifier.testTag("confirm_delete_profile")
                ) {
                    Text("بله، برای همیشه حذف کن", style = MaterialTheme.typography.labelLarge, color = DanookPinkDark)
                }
            },
            dismissButton = {
                TextButton(onClick = { profilePendingDeletion = null }) {
                    Text("انصراف", style = MaterialTheme.typography.labelLarge, color = DanookTurquoiseDark)
                }
            }
        )
    }

    billingNotice?.let { msg ->
        AlertDialog(
            onDismissRequest = onDismissBillingNotice,
            containerColor = Color.White,
            title = { Text("وضعیت پرداخت", style = MaterialTheme.typography.headlineMedium, color = DanookPurple) },
            text = { Text(msg, style = MaterialTheme.typography.bodyMedium, color = InkDark) },
            confirmButton = {
                TextButton(onClick = onDismissBillingNotice) {
                    Text("متوجه شدم", style = MaterialTheme.typography.labelLarge, color = DanookTurquoiseDark)
                }
            }
        )
    }
}

@Composable
private fun ProgressLine(label: String, done: Int, total: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = InkDark)
            Text(
                "${done.toPersianDigits()} از ${total.toPersianDigits()} درس",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(SoftBorder, RoundedCornerShape(6.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((done.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f))
                    .height(10.dp)
                    .background(color, RoundedCornerShape(6.dp))
            )
        }
    }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkDark)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = DanookTurquoise)
        )
    }
}
