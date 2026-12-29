package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class GradeCurriculum(
    val grade: Int,
    val title: String,
    val landTitle: String,
    val status: String = "verified", // "verified", "needs_review", "coming_soon"
    val sourceRef: String = "",
    val subjects: List<SubjectCurriculum> = emptyList()
)

@Serializable
data class SubjectCurriculum(
    val id: String, // "farsi", "math", "science", "quran"
    val title: String,
    val iconMediaId: String,
    val colorKey: String,
    val status: String = "verified",
    val sourceRef: String = "",
    val units: List<UnitCurriculum> = emptyList()
)

@Serializable
data class UnitCurriculum(
    val id: String,
    val unitNumber: Int,
    val title: String,
    val isFree: Boolean = true,
    val isPlayable: Boolean = false,
    val status: String = "verified", // "verified", "needs_review", "coming_soon"
    val sourceRef: String = "",
    val levels: List<LevelCurriculum> = emptyList()
)

@Serializable
data class LevelCurriculum(
    val id: String,
    val levelNumber: Int,
    val title: String,
    val learningGoal: String,
    val isPlayable: Boolean = false,
    val status: String = "verified",
    val sourceRef: String = "",
    val rewardCoins: Int = 25,
    val storySlides: List<StorySlide> = emptyList(),
    val teachingCard: TeachingCard? = null,
    val miniGames: List<MiniGameConfig> = emptyList(),
    val finalChallenge: MiniGameConfig? = null,
    val explanation: String = "",
    val mediaIds: List<String> = emptyList()
)

@Serializable
data class StorySlide(
    val id: String,
    val text: String,
    val audioId: String,
    val mediaId: String,
    val mood: String = "HAPPY"
)

@Serializable
data class TeachingCard(
    val title: String,
    val subtitle: String,
    val audioId: String,
    val items: List<TeachingItem> = emptyList()
)

@Serializable
data class TeachingItem(
    val label: String,
    val subLabel: String = "",
    val mediaId: String,
    val audioId: String
)

@Serializable
data class MiniGameConfig(
    val id: String,
    val type: String, // 11 types mapped in MiniGameHost
    val instruction: String,
    val hint: String = "دوباره دقت کن، تو می‌تونی!",
    val audioId: String,
    val targetValue: String = "",
    val targetNumber: Int = 0,
    val options: List<GameOption> = emptyList(),
    val pairs: List<GamePair> = emptyList(),
    val baskets: List<BasketTarget> = emptyList(),
    val letters: List<String> = emptyList(),
    val numbers: List<Int> = emptyList(),
    val ascending: Boolean = true,
    val shopCoins: List<Int> = emptyList(),
    val mediaId: String = ""
)

@Serializable
data class GameOption(
    val id: String,
    val label: String,
    val mediaId: String = "",
    val audioId: String = "",
    val isCorrect: Boolean = false,
    val basketId: String = "",
    val numberValue: Int = 0
)

@Serializable
data class GamePair(
    val id: String,
    val leftLabel: String,
    val leftMediaId: String,
    val rightLabel: String,
    val rightMediaId: String
)

@Serializable
data class BasketTarget(
    val id: String,
    val label: String,
    val mediaId: String
)

data class RoomShopItem(
    val id: String,
    val category: String, // "hat", "glasses", "scarf", "bg", "toy"
    val title: String,
    val price: Int,
    val mediaId: String,
    val previewColorKey: String = "yellow",
    val isDefaultFree: Boolean = false
)

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val colorKey: String
)

object DanookCatalog {
    val roomItems: List<RoomShopItem> = listOf(
        // Hats / Accessories
        RoomShopItem("crown", "hat", "تاج طلایی", 0, "hat_crown", "yellow", isDefaultFree = true),
        RoomShopItem("bow", "hat", "پاپیون شاد", 0, "hat_bow", "pink", isDefaultFree = true),
        RoomShopItem("cap", "hat", "کلاه آفتابی", 0, "hat_cap", "turquoise", isDefaultFree = true),
        RoomShopItem("wizard", "hat", "کلاه جادویی", 45, "hat_wizard", "purple"),
        RoomShopItem("party", "hat", "کلاه جشن", 35, "hat_party", "orange"),
        // Glasses
        RoomShopItem("glasses_none", "glasses", "بدون عینک", 0, "smile", "blue", isDefaultFree = true),
        RoomShopItem("glasses_round", "glasses", "عینک گرد", 30, "glasses_round", "blue"),
        RoomShopItem("glasses_star", "glasses", "عینک ستاره‌ای", 55, "glasses_star", "yellow"),
        // Scarves
        RoomShopItem("scarf_none", "scarf", "بدون شال", 0, "smile", "pink", isDefaultFree = true),
        RoomShopItem("scarf_teal", "scarf", "شال فیروزه‌ای", 25, "scarf_teal", "turquoise"),
        RoomShopItem("scarf_purple", "scarf", "شال بنفش", 40, "scarf_purple", "purple"),
        RoomShopItem("scarf_red", "scarf", "شال توت‌فرنگی", 40, "scarf_red", "pink"),
        // Backgrounds
        RoomShopItem("bg_sunny", "bg", "اتاق آفتابی", 0, "sun", "yellow", isDefaultFree = true),
        RoomShopItem("bg_sky", "bg", "آسمان ابری", 30, "cloud", "blue"),
        RoomShopItem("bg_forest", "bg", "باغ سرسبز", 45, "tree", "green"),
        RoomShopItem("bg_lavender", "bg", "قصر بنفش", 60, "star", "purple"),
        RoomShopItem("bg_sunset", "bg", "غروب صورتی", 60, "flower", "pink"),
        // Toys
        RoomShopItem("toy_none", "toy", "بدون اسباب‌بازی", 0, "smile", "yellow", isDefaultFree = true),
        RoomShopItem("toy_ball", "toy", "توپ رنگارنگ", 20, "ball", "pink"),
        RoomShopItem("toy_teddy", "toy", "خرس مهربان", 50, "teddy", "orange"),
        RoomShopItem("toy_car", "toy", "ماشین قرمز", 40, "toy_car", "blue")
    )

    val badges: List<BadgeDefinition> = listOf(
        BadgeDefinition("first_lesson", "اولین قدم!", "تکمیل اولین درس ماجراجویی", "star", "yellow"),
        BadgeDefinition("farsi_starter", "دوست‌دار فارسی", "تکمیل ۳ درس نگاره‌های فارسی", "book", "pink"),
        BadgeDefinition("math_starter", "قهرمان شمارش", "تکمیل ۳ درس ریاضی اول", "number_3", "turquoise"),
        BadgeDefinition("three_star_hero", "ستاره طلایی", "گرفتن ۳ ستاره کامل در یک درس", "crown", "yellow"),
        BadgeDefinition("coin_collector", "کیسه پر از سکه", "جمع‌آوری بیش از ۱۰۰ سکه", "coin", "orange"),
        BadgeDefinition("room_decorator", "طراح اتاق دانوک", "خرید اولین وسیله برای اتاق دانوک", "flower", "purple"),
        BadgeDefinition("daily_explorer", "ماجراجوی امروز", "تکمیل یک ماموریت روزانه", "trophy", "green")
    )
}
