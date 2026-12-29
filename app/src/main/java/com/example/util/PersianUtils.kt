package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun Int.toPersianDigits(): String = toString().toPersianDigits()

fun Long.toPersianDigits(): String = toString().toPersianDigits()

fun String.toPersianDigits(): String = buildString(length) {
    for (ch in this@toPersianDigits) {
        when (ch) {
            in '0'..'9' -> append(PERSIAN_DIGITS[ch - '0'])
            else -> append(ch)
        }
    }
}

fun String.toEnglishDigits(): String = buildString(length) {
    for (ch in this@toEnglishDigits) {
        when (ch) {
            in '۰'..'۹' -> append(('0' + (ch - '۰')))
            in '٠'..'٩' -> append(('0' + (ch - '٠')))
            else -> append(ch)
        }
    }
}

fun Int.toPersianNumberWord(): String = when (this) {
    0 -> "صفر"
    1 -> "یک"
    2 -> "دو"
    3 -> "سه"
    4 -> "چهار"
    5 -> "پنج"
    6 -> "شش"
    7 -> "هفت"
    8 -> "هشت"
    9 -> "نه"
    10 -> "ده"
    11 -> "یازده"
    12 -> "دوازده"
    else -> this.toPersianDigits()
}

fun Int.toPersianGradeTitle(): String = when (this) {
    1 -> "پایه اول"
    2 -> "پایه دوم"
    3 -> "پایه سوم"
    4 -> "پایه چهارم"
    5 -> "پایه پنجم"
    6 -> "پایه ششم"
    else -> "پایه ${this.toPersianDigits()}"
}

fun Int.toPersianLandTitle(): String = when (this) {
    1 -> "سرزمین اول: باغ دانه‌ها"
    2 -> "سرزمین دوم: دشت رنگین‌کمان"
    3 -> "سرزمین سوم: جنگل قصه‌ها"
    4 -> "سرزمین چهارم: کوهستان علم"
    5 -> "سرزمین پنجم: شهر ستاره‌ها"
    6 -> "سرزمین ششم: قلعه قهرمانان"
    else -> "سرزمین ${this.toPersianDigits()}"
}

fun currentDayKey(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date())
}

data class ParentalGateQuestion(
    val promptPersian: String,
    val answer: Int,
    val options: List<Int>
)

fun generateParentalGateQuestion(): ParentalGateQuestion {
    val kind = Random.nextInt(3)
    val (prompt, answer) = when (kind) {
        0 -> {
            val a = Random.nextInt(3, 10)
            val b = Random.nextInt(3, 10)
            "حاصل ضرب ${a.toPersianDigits()} در ${b.toPersianDigits()} چند می‌شود؟" to (a * b)
        }
        1 -> {
            val a = Random.nextInt(12, 29)
            val b = Random.nextInt(6, 18)
            "${a.toPersianDigits()} به علاوه ${b.toPersianDigits()} چند می‌شود؟" to (a + b)
        }
        else -> {
            val a = Random.nextInt(25, 48)
            val b = Random.nextInt(7, 17)
            "${a.toPersianDigits()} منهای ${b.toPersianDigits()} چند می‌شود؟" to (a - b)
        }
    }
    val wrongs = mutableSetOf<Int>()
    while (wrongs.size < 3) {
        val delta = Random.nextInt(-9, 10)
        val candidate = answer + delta
        if (candidate != answer && candidate > 0) wrongs.add(candidate)
    }
    val options = (wrongs + answer).shuffled()
    return ParentalGateQuestion(prompt, answer, options)
}

/**
 * Returns the streak after an activity on [today].
 * A missed calendar day resets the streak instead of extending it forever.
 */
fun calculateNextStreak(
    currentStreak: Int,
    lastActiveDay: String,
    today: String = currentDayKey()
): Int {
    if (lastActiveDay == today) return currentStreak.coerceAtLeast(1)

    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
    }
    val todayDate = runCatching { formatter.parse(today) }.getOrNull() ?: return 1
    val yesterdayKey = Calendar.getInstance().apply {
        time = todayDate
        add(Calendar.DAY_OF_YEAR, -1)
    }.let { formatter.format(it.time) }

    return if (lastActiveDay == yesterdayKey) currentStreak.coerceAtLeast(1) + 1 else 1
}

/**
 * Coins are granted only on the first successful completion of a level.
 * Replaying a level cannot be used to farm unlimited coins.
 */
fun completionCoinReward(alreadyCompleted: Boolean, rewardCoins: Int): Int =
    if (alreadyCompleted) 0 else rewardCoins.coerceAtLeast(0)

