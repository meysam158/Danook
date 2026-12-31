package com.example

import com.example.ui.games.MiniGameType
import com.example.util.generateParentalGateQuestion
import com.example.util.toEnglishDigits
import com.example.util.toPersianDigits
import com.example.util.toPersianGradeTitle
import com.example.util.toPersianLandTitle
import com.example.util.toPersianNumberWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DanookUnitTest {

    @Test
    fun `persian digits conversion works for ints longs and mixed strings`() {
        assertEquals("۰۱۲۳۴۵۶۷۸۹", "0123456789".toPersianDigits())
        assertEquals("۱۲۵", 125.toPersianDigits())
        assertEquals("۹۸۷۶۵۴۳۲۱۰", 9876543210L.toPersianDigits())
        assertEquals("درس ۳ از ۴", "درس 3 از 4".toPersianDigits())
    }

    @Test
    fun `english digits conversion handles persian and arabic numerals`() {
        assertEquals("0123456789", "۰۱۲۳۴۵۶۷۸۹".toEnglishDigits())
        assertEquals("456", "٤٥٦".toEnglishDigits())
        assertEquals("score: 25", "score: ۲۵".toEnglishDigits())
    }

    @Test
    fun `persian number words and grade titles are accurate`() {
        assertEquals("صفر", 0.toPersianNumberWord())
        assertEquals("پنج", 5.toPersianNumberWord())
        assertEquals("دوازده", 12.toPersianNumberWord())
        assertEquals("۱۵", 15.toPersianNumberWord())
        assertEquals("پایه اول", 1.toPersianGradeTitle())
        assertEquals("پایه ششم", 6.toPersianGradeTitle())
        assertTrue(1.toPersianLandTitle().contains("باغ دانه‌ها"))
        assertTrue(6.toPersianLandTitle().contains("قلعه قهرمانان"))
    }

    @Test
    fun `parental gate generates valid unique persian math options`() {
        repeat(25) {
            val q = generateParentalGateQuestion()
            assertEquals("Expected 4 options", 4, q.options.size)
            assertEquals("Options must be unique", 4, q.options.toSet().size)
            assertTrue("Options must include correct answer", q.answer in q.options)
            assertTrue("All options must be positive", q.options.all { it > 0 })
            assertFalse(
                "Prompt must use Persian digits only",
                q.promptPersian.any { it in '0'..'9' }
            )
        }
    }

    @Test
    fun `all twenty mini game types resolve from wire names and aliases`() {
        assertEquals(20, MiniGameType.entries.count { it != MiniGameType.UNSUPPORTED })
        MiniGameType.entries.forEach { entry ->
            assertEquals(
                "Wire name mismatch for $entry",
                entry,
                MiniGameType.fromConfigType(entry.wireName)
            )
            assertEquals(
                "Uppercase wire name mismatch for $entry",
                entry,
                MiniGameType.fromConfigType(entry.wireName.uppercase())
            )
        }
        // Check legacy/alias mappings
        assertEquals(MiniGameType.TAP_PICTURE, MiniGameType.fromConfigType("tap_picture"))
        assertEquals(MiniGameType.MATCHING, MiniGameType.fromConfigType("matching"))
        assertEquals(MiniGameType.COUNTING, MiniGameType.fromConfigType("counting"))
        assertEquals(MiniGameType.SHOP_ADDITION, MiniGameType.fromConfigType("shop_addition"))
        // Safe fallback for unknown type
        assertEquals(MiniGameType.TAP_PICTURE, MiniGameType.fromConfigType("unknown_future_type"))
    }
}
