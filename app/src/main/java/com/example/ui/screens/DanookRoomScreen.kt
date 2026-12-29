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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.db.ChildProfileEntity
import com.example.data.db.RoomItemPurchaseEntity
import com.example.data.model.DanookCatalog
import com.example.ui.components.DanookMascot
import com.example.ui.components.DanookMood
import com.example.ui.components.MediaSlot
import com.example.ui.components.StatPill
import com.example.ui.components.TactileButton
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookGreenDark
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPinkDark
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseDark
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.DanookYellowDark
import com.example.ui.theme.InkDark
import com.example.ui.theme.RoomBgForest
import com.example.ui.theme.RoomBgLavender
import com.example.ui.theme.RoomBgSky
import com.example.ui.theme.RoomBgSunny
import com.example.ui.theme.RoomBgSunset
import com.example.ui.theme.SoftBorder
import com.example.util.toPersianDigits

@Composable
fun DanookRoomScreen(
    profile: ChildProfileEntity?,
    purchasedItems: List<RoomItemPurchaseEntity>,
    onRoomOpened: () -> Unit,
    onBuyOrEquip: (String, (Boolean) -> Unit) -> Unit
) {
    LaunchedEffect(Unit) { onRoomOpened() }

    val categories = listOf(
        "hat" to "کلاه و تاج",
        "glasses" to "عینک",
        "scarf" to "شال‌گردن",
        "bg" to "پس‌زمینه",
        "toy" to "اسباب‌بازی"
    )
    var selectedCategory by remember { mutableStateOf("hat") }
    var feedback by remember { mutableStateOf<String?>(null) }
    var mood by remember { mutableStateOf(DanookMood.HAPPY) }

    val ownedIds = remember(purchasedItems) { purchasedItems.map { it.itemId }.toSet() }
    val itemsInCat = remember(selectedCategory) { DanookCatalog.roomItems.filter { it.category == selectedCategory } }

    val roomBgColor = when (profile?.equippedRoomBgId) {
        "bg_sky" -> RoomBgSky
        "bg_forest" -> RoomBgForest
        "bg_lavender" -> RoomBgLavender
        "bg_sunset" -> RoomBgSunset
        else -> RoomBgSunny
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("اتاق دانوک", style = MaterialTheme.typography.headlineLarge, color = DanookPink)
            StatPill(value = profile?.coins ?: 0, iconColor = DanookYellow, isCoin = true)
        }

        // Interactive Room Stage
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(210.dp),
            shape = RoundedCornerShape(30.dp),
            color = roomBgColor,
            border = BorderStroke(3.dp, Color.White),
            shadowElevation = 4.dp
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Floor stripe
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(Color(0xFFE8CFA8).copy(alpha = 0.65f))
                )
                // Equipped Toy
                val toyId = profile?.equippedToyId ?: "none"
                if (toyId != "none" && toyId != "toy_none") {
                    val toyMedia = DanookCatalog.roomItems.firstOrNull { it.id == toyId }?.mediaId ?: "ball"
                    MediaSlot(
                        mediaId = toyMedia,
                        contentDescription = "اسباب‌بازی اتاق",
                        size = 70.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 28.dp, bottom = 22.dp)
                    )
                }
                // Danook Mascot wearing all equipped items
                DanookMascot(
                    mood = mood,
                    accessoryId = profile?.accessoryId ?: "crown",
                    accessoryColorId = profile?.accessoryColorId ?: "yellow",
                    glassesId = profile?.equippedGlassesId ?: "none",
                    scarfId = profile?.equippedScarfId ?: "none",
                    size = 152.dp,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp)
                )
                feedback?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, DanookTurquoise),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            msg,
                            style = MaterialTheme.typography.labelMedium,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Category tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { (id, label) ->
                val active = id == selectedCategory
                Surface(
                    onClick = { selectedCategory = id },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("room_cat_$id"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (active) DanookPurple else Color.White,
                    border = BorderStroke(2.dp, DanookPurple)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else InkDark)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Shop Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(itemsInCat, key = { it.id }) { item ->
                val isOwned = item.isDefaultFree || item.id in ownedIds
                val isEquipped = when (item.category) {
                    "hat" -> profile?.accessoryId == item.id
                    "glasses" -> profile?.equippedGlassesId == item.id || (item.id == "glasses_none" && profile?.equippedGlassesId == "none")
                    "scarf" -> profile?.equippedScarfId == item.id || (item.id == "scarf_none" && profile?.equippedScarfId == "none")
                    "bg" -> profile?.equippedRoomBgId == item.id
                    "toy" -> profile?.equippedToyId == item.id || (item.id == "toy_none" && profile?.equippedToyId == "none")
                    else -> false
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(
                        if (isEquipped) 3.5.dp else 2.dp,
                        if (isEquipped) DanookGreen else SoftBorder
                    ),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MediaSlot(item.mediaId, item.title, size = 68.dp)
                        Text(
                            item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark,
                            textAlign = TextAlign.Center
                        )
                        TactileButton(
                            onClick = {
                                onBuyOrEquip(item.id) { ok ->
                                    if (ok) {
                                        mood = DanookMood.VICTORY_DANCE
                                        feedback = if (isOwned) "پوشیدم!" else "مبارک باشه!"
                                    } else {
                                        mood = DanookMood.ENCOURAGING
                                        feedback = "سکه بیشتر جمع کن!"
                                    }
                                }
                            },
                            backgroundColor = when {
                                isEquipped -> DanookGreen
                                isOwned -> DanookTurquoise
                                else -> DanookYellow
                            },
                            borderColor = when {
                                isEquipped -> DanookGreenDark
                                isOwned -> DanookTurquoiseDark
                                else -> DanookYellowDark
                            },
                            contentColor = if (!isOwned) InkDark else Color.White,
                            minHeight = 48.dp,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "room_item_${item.id}"
                        ) {
                            Text(
                                text = when {
                                    isEquipped -> "پوشیده ✓"
                                    isOwned -> "بپوش"
                                    else -> "${item.price.toPersianDigits()} سکه"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
