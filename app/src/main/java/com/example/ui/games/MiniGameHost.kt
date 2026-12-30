package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.MiniGameConfig
import com.example.ui.components.TactileButton
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookPurpleDark
import com.example.ui.theme.InkDark
import com.example.ui.theme.SoftBorder

enum class MiniGameType(val wireName: String) {
    DRAG_DROP("drag_drop"),
    TAP_PICTURE("tap_correct"),
    MATCHING("matching_pairs"),
    MEMORY_CARDS("memory_cards"),
    LETTER_TRACING("letter_tracing"),
    WORD_BUILDER("word_builder"),
    LISTEN_CHOOSE("listen_choose"),
    COUNTING("counting_objects"),
    NUMBER_TRAIN("number_train"),
    BALLOON_POP("balloon_pop"),
    SHOP_ADDITION("danook_shop"),
    SENTENCE_BUILDER("sentence_builder"),
    LOGIC_PUZZLE("logic_puzzle"),
    MISTAKE_DETECTION("mistake_detection"),
    SCIENCE_DISCOVERY("science_discovery"),
    TREASURE_HUNT("treasure_hunt"),
    TIMED_CHALLENGE("timed_challenge"),
    CHARACTER_RESCUE("character_rescue"),
    LAB_SIM("lab_sim"),
    TIMELINE_MAP("timeline_map");

    companion object {
        fun fromConfigType(raw: String): MiniGameType = when (raw.lowercase()) {
            "drag_drop" -> DRAG_DROP
            "tap_correct", "tap_picture" -> TAP_PICTURE
            "matching_pairs", "matching" -> MATCHING
            "memory_cards" -> MEMORY_CARDS
            "letter_tracing" -> LETTER_TRACING
            "word_builder" -> WORD_BUILDER
            "listen_choose" -> LISTEN_CHOOSE
            "counting_objects", "counting" -> COUNTING
            "number_train" -> NUMBER_TRAIN
            "balloon_pop" -> BALLOON_POP
            "danook_shop", "shop_addition" -> SHOP_ADDITION
            "sentence_builder" -> SENTENCE_BUILDER
            "logic_puzzle" -> LOGIC_PUZZLE
            "mistake_detection" -> MISTAKE_DETECTION
            "science_discovery" -> SCIENCE_DISCOVERY
            "treasure_hunt" -> TREASURE_HUNT
            "timed_challenge" -> TIMED_CHALLENGE
            "character_rescue" -> CHARACTER_RESCUE
            "lab_sim" -> LAB_SIM
            "timeline_map" -> TIMELINE_MAP
            else -> TAP_PICTURE
        }
    }
}

@Composable
fun MiniGameHost(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    when (MiniGameType.fromConfigType(config.type)) {
        MiniGameType.DRAG_DROP -> DragAndDropGame(config, callbacks)
        MiniGameType.TAP_PICTURE -> TapCorrectPictureGame(config, callbacks)
        MiniGameType.MATCHING -> MatchingPairsGame(config, callbacks)
        MiniGameType.MEMORY_CARDS -> MemoryCardsGame(config, callbacks)
        MiniGameType.LETTER_TRACING -> LetterTracingGame(config, callbacks)
        MiniGameType.WORD_BUILDER -> WordBuilderGame(config, callbacks)
        MiniGameType.LISTEN_CHOOSE -> ListenAndChooseGame(config, callbacks)
        MiniGameType.COUNTING -> CountingObjectsGame(config, callbacks)
        MiniGameType.NUMBER_TRAIN -> NumberTrainGame(config, callbacks)
        MiniGameType.BALLOON_POP -> BalloonPopGame(config, callbacks)
        MiniGameType.SHOP_ADDITION -> DanookShopGame(config, callbacks)
        MiniGameType.SENTENCE_BUILDER -> SentenceBuilderGame(config, callbacks)
        MiniGameType.LOGIC_PUZZLE -> LogicPuzzleGame(config, callbacks)
        MiniGameType.MISTAKE_DETECTION -> MistakeDetectionGame(config, callbacks)
        MiniGameType.SCIENCE_DISCOVERY -> ScienceDiscoveryGame(config, callbacks)
        MiniGameType.TREASURE_HUNT -> TreasureHuntGame(config, callbacks)
        MiniGameType.TIMED_CHALLENGE -> TimedChallengeGame(config, callbacks)
        MiniGameType.CHARACTER_RESCUE -> CharacterRescueGame(config, callbacks)
        MiniGameType.LAB_SIM -> ComingSoonAdvancedModule(
            title = "آزمایشگاه و شبیه‌سازی علوم (به‌زودی)",
            description = config.instruction.ifBlank { "این ماژول تعاملی برای پایه‌های چهارم تا ششم در نسخه بعدی فعال می‌شود." },
            onContinue = callbacks::onGameWon
        )
        MiniGameType.TIMELINE_MAP -> ComingSoonAdvancedModule(
            title = "نقشه جغرافیا و خط زمان (به‌زودی)",
            description = config.instruction.ifBlank { "این ماژول تعاملی برای پایه‌های چهارم تا ششم در نسخه بعدی فعال می‌شود." },
            onContinue = callbacks::onGameWon
        )
    }
}

@Composable
private fun ComingSoonAdvancedModule(
    title: String,
    description: String,
    onContinue: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = Color.White,
        border = BorderStroke(2.dp, SoftBorder)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = DanookPurple, textAlign = TextAlign.Center)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = InkDark, textAlign = TextAlign.Center)
            TactileButton(
                onClick = onContinue,
                backgroundColor = DanookPurple,
                borderColor = DanookPurpleDark,
                minHeight = 56.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("بازگشت و ادامه", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
