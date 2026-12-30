package com.example.system

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "AiTutorService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class GeneratedPracticeQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val encouragement: String
)

/**
 * Child-safe, Iranian-curriculum-grounded AI Educational Assistant ("خانم معلم دانا")
 * Powered by Firebase AI Logic (gemini-4-hydrogen with ThinkingLevel.LOW + automatic
 * failover to gemini-3.5-flash-lite with ThinkingLevel.MINIMAL). No hardcoded API keys!
 */
class AiTutorService {
    private val systemPrompt = content {
        text(
            "تو «خانم معلم دانا» هستی؛ یک معلم مهربان، صبور و شاد در اپلیکیشن آموزشی دانوک برای دانش‌آموزان دبستانی ایران (پایه‌های اول تا ششم).\n" +
                "قواعد بسیار مهم:\n" +
                "۱. همیشه فقط به زبان فارسی ساده، گرم، کودکانه و مناسب سن دانش‌آموز پاسخ بده.\n" +
                "۲. از ارقام فارسی (۰۱۲۳۴۵۶۷۸۹) استفاده کن.\n" +
                "۳. پاسخ‌ها را مرحله‌به‌مرحله، کوتاه، شفاف و با مثال‌های روزمره ملموس بده.\n" +
                "۴. بر اساس کتاب‌های رسمی آموزش و پرورش ایران (chap.sch.ir) راهنمایی کن و هرگز اطلاعات علمی یا تاریخی ساختگی نگو.\n" +
                "۵. هیچ محتوای نامناسب، ترسناک یا خارج از موضوع آموزشی کودکان تولید نکن."
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val practiceSchema = Schema.obj(
        properties = mapOf(
            "question" to Schema.string(description = "A clear, age-appropriate Persian question for an Iranian elementary student"),
            "options" to Schema.array(
                items = Schema.string(),
                description = "Exactly 4 concise Persian multiple-choice answer options"
            ),
            "correctIndex" to Schema.integer(description = "Zero-based index (0 to 3) of the correct option"),
            "explanation" to Schema.string(description = "Friendly step-by-step Persian explanation of why the answer is correct"),
            "encouragement" to Schema.string(description = "Short joyful Persian praise message for the child")
        )
    )

    private fun createPracticeModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = practiceSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryPracticeModel by lazy {
        createPracticeModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackPracticeModel by lazy {
        createPracticeModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(AI_TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun sendTutorMessageStreaming(
        history: List<Content>,
        userQuestion: String,
        studentGrade: Int,
        weakAreasHint: String,
        onPartialText: (String) -> Unit
    ): String {
        val contextualPrompt = buildString {
            append("(پایه تحصیلی دانش‌آموز: پایه $studentGrade")
            if (weakAreasHint.isNotBlank()) append(" | نیاز به تمرین بیشتر در: $weakAreasHint")
            append(")\nسوال دانش‌آموز: ")
            append(userQuestion)
        }

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(contextualPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generatePracticeQuestion(
        grade: Int,
        subjectTitle: String,
        topicHint: String
    ): GeneratedPracticeQuestion {
        val prompt = "یک تمرین چهارگزینه‌ای جدید، دقیق و متناسب با کتاب رسمی $subjectTitle پایه $grade دبستان ایران درباره موضوع «$topicHint» طراحی کن. از ارقام فارسی استفاده کن."

        val rawJson = runWithFallback(primaryPracticeModel, fallbackPracticeModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("پاسخ تمرین جدید خالی بود.")
        }

        val obj = JSONObject(rawJson)
        val optionsArr = obj.getJSONArray("options")
        val options = (0 until optionsArr.length()).map { optionsArr.getString(it) }
        val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, (options.size - 1).coerceAtLeast(0))

        return GeneratedPracticeQuestion(
            question = obj.getString("question"),
            options = options,
            correctIndex = correctIdx,
            explanation = obj.optString("explanation", "با دقت به مراحل حل نگاه کن!"),
            encouragement = obj.optString("encouragement", "آفرین قهرمان!")
        )
    }
}
