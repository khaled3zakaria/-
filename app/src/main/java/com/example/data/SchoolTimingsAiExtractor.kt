package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.model.PeriodTiming
import com.example.model.SchoolStage
import com.example.model.TimingProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.ByteArrayOutputStream

private const val TAG = "SchoolTimingsAI"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_INLINE_BYTES = 18 * 1024 * 1024 // Keep safely under 20MB limit

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class ExtractedTimingsResult(
    val profiles: List<TimingProfile>,
    val summaryNote: String
)

class SchoolTimingsAiExtractor {

    private val timingExtractionSchema = Schema.obj(
        properties = mapOf(
            "summaryNote" to Schema.string(
                description = "ملخص موجز بالعربية لعدد المواقيت المستخرجة والصفوف والأيام المكتشفة وأي حصص خاصة مثل النشاط أو القرآن أو الفسحة."
            ),
            "profiles" to Schema.array(
                description = "قائمة أنماط/مواقيت الدوام المستخرجة من الملف. إذا اختلف توقيت أيام معينة أو صفوف معينة، أنشئ عنصراً منفصلاً لكل توقيت.",
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(
                            description = "اسم واضح للتوقيت بالعربية، مثل: توقيت الأحد - الأربعاء (صفوف 1-2) أو توقيت الخميس"
                        ),
                        "daysOfWeek" to Schema.array(
                            description = "أرقام أيام الأسبوع التي ينطبق عليها التوقيت: 1=الأحد، 2=الإثنين، 3=الثلاثاء، 4=الأربعاء، 5=الخميس، 6=الجمعة، 7=السبت",
                            items = Schema.integer()
                        ),
                        "applicableGrades" to Schema.array(
                            description = "أرقام الصفوف التي ينطبق عليها التوقيت (1..6 للابتدائي، 1..3 للإعدادي أو الثانوي). اتركها فارغة [] إذا كان التوقيت ينطبق على جميع الصفوف.",
                            items = Schema.integer()
                        ),
                        "periods" to Schema.array(
                            description = "قائمة الحصص والفترات بالترتيب الزمني الدقيق كما وردت في الملف (قد تكون 6 أو 7 أو 8 أو أكثر وتشمل الحصص الإضافية أو النشاط أو القرآن أو الفسحة).",
                            items = Schema.obj(
                                properties = mapOf(
                                    "periodNumber" to Schema.integer(description = "رقم الترتيب التسلسلي للحصة أو الفترة يبدأ من 1"),
                                    "periodName" to Schema.string(description = "الاسم الدقيق كما ورد في الملف مثل: الطابور الصباحي، القرآن الكريم، الحصة الأولى، حصة نشاط، استراحة 1، استراحة 2، صلاة الظهر، انصراف الطلبة، حصة إضافية"),
                                    "startTime" to Schema.string(description = "وقت البداية بصيغة 24 ساعة HH:mm مثل 06:45 أو 07:20 أو 12:30"),
                                    "endTime" to Schema.string(description = "وقت النهاية بصيغة 24 ساعة HH:mm مثل 07:00 أو 08:00 أو 12:30"),
                                    "periodType" to Schema.enumeration(
                                        values = listOf("CLASS", "ACTIVITY", "QURAN", "BREAK", "PRAYER", "ASSEMBLY", "DISMISSAL", "EXTRA"),
                                        description = "تصنيف الفترة"
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    )

    private fun buildGenerationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = timingExtractionSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildGenerationConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildGenerationConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun extractTimingsFromUri(
        context: Context,
        uri: Uri,
        stage: SchoolStage
    ): ExtractedTimingsResult = extractTimingsFromUris(context, listOf(uri), stage)

    suspend fun extractTimingsFromUris(
        context: Context,
        uris: List<Uri>,
        stage: SchoolStage
    ): ExtractedTimingsResult {
        if (uris.isEmpty()) {
            throw IllegalArgumentException("يرجى اختيار ملف واحد على الأقل.")
        }
        com.example.util.ensureFirebaseInitialized(context)

        val mediaPayloads = withContext(Dispatchers.IO) {
            var totalBytes = 0
            uris.map { uri ->
                val payload = prepareMediaPayload(context, uri)
                totalBytes += payload.first.size
                if (totalBytes > MAX_INLINE_BYTES) {
                    throw IllegalArgumentException("الحجم الإجمالي للملفات المختارة يتجاوز 18 ميجابايت. يرجى رفع ملفات أقل في كل مرة ثم دمجها.")
                }
                payload
            }
        }

        val promptText = buildString {
            appendLine("أنت خبير متخصص في قراءة وتفريغ جداول ومواقيت الدوام المدرسي في المدارس العربية.")
            appendLine("قم بقراءة جميع الملفات المرفقة (${mediaPayloads.size} ملف: صور أو PDF) واستخراج كافة مواقيت الحصص بدقة 100%.")
            appendLine("معلومات المدرسة: المرحلة هي (${stage.arabicName}) وتضم (${stage.gradeCount} صفوف: من 1 إلى ${stage.gradeCount}).")
            appendLine("انتبه جيداً لما يلي عند الاستخراج:")
            appendLine("1. قد تحتوي كل صورة أو صفحة PDF على عدة جداول متجاورة لصفوف مختلفة (مثل: الصفوف الأول/الثاني، الصفوف الثالث/الرابع، الصف الخامس، الصف السادس). أنشئ عنصر profile منفصل ومستقل لكل جدول/مجموعة صفوف ولكل مجموعة أيام.")
            appendLine("2. انتبه لأيام التوقيت المكتوبة في عنوان الصفحة (مثلاً: الأحد للأربعاء = [1,2,3,4]، والخميس = [5]، أو الأحد والاثنين = [1,2]، والثلاثاء والأربعاء = [3,4]).")
            appendLine("3. حدد applicableGrades بدقة بأرقام الصفوف لكل جدول (مثلاً الأول/الثاني = [1,2]، الثالث/الرابع = [3,4]، الخامس = [5]، السادس = [6]) أو [] إذا كان عاماً للجميع.")
            appendLine("4. استخرج كافة الصفوف الزمنية بالترتيب الدقيق بما فيها: الطابور الصباحي (ASSEMBLY)، القرآن الكريم (QURAN)، حصة نشاط (ACTIVITY)، استراحة 1 واستراحة 2 (BREAK)، صلاة الظهر (PRAYER)، انصراف الطلبة (DISMISSAL)، والحصص الدراسية (CLASS) أو الإضافية (EXTRA).")
            appendLine("5. انتبه لاختلاف موقع الاستراحة وعدد الحصص ومدتها بين الصفوف وبين الأيام (مثلاً 7 حصص × 40 دقيقة من الأحد للأربعاء مع القرآن الكريم 20 دقيقة، و6 حصص × 45 دقيقة يوم الخميس مع حصة نشاط 30 دقيقة). حول كل الأوقات لصيغة 24 ساعة HH:mm.")
            appendLine("6. أرجع النتيجة بصيغة JSON مطابقة تماماً للـ Schema المطلوب دون اختصار أي جدول.")
        }

        val requestContent = content {
            mediaPayloads.forEach { (bytes, mime) ->
                inlineData(bytes, mime)
            }
            text(promptText)
        }

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(requestContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("لم يتمكن النظام من قراءة بيانات المواقيت من الملف. يرجى تجربة صورة أوضح أو ملف PDF آخر.")
        }

        return parseExtractionJson(jsonString, stage)
    }

    private fun prepareMediaPayload(context: Context, uri: Uri): Pair<ByteArray, String> {
        val rawMime = context.contentResolver.getType(uri)?.lowercase() ?: "image/jpeg"
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalArgumentException("تعذر فتح الملف المختار.")

        if (rawBytes.isEmpty()) {
            throw IllegalArgumentException("الملف المختار فارغ.")
        }

        if (rawMime == "application/pdf") {
            if (rawBytes.size > MAX_INLINE_BYTES) {
                throw IllegalArgumentException("حجم ملف PDF كبير جداً (الحد الأقصى 18 ميجابايت).")
            }
            return rawBytes to "application/pdf"
        }

        // For any image format (png, jpg, webp, heic, bmp, etc.), if large or non-standard, normalize smoothly to JPEG
        if (rawBytes.size <= 3 * 1024 * 1024 && (rawMime == "image/jpeg" || rawMime == "image/png" || rawMime == "image/webp")) {
            return rawBytes to rawMime
        }

        val decodedBitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
        if (decodedBitmap != null) {
            val scaled = scaleBitmapIfNeeded(decodedBitmap, maxDimension = 2048)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 88, baos)
            val jpegBytes = baos.toByteArray()
            if (scaled !== decodedBitmap) scaled.recycle()
            decodedBitmap.recycle()
            if (jpegBytes.size > MAX_INLINE_BYTES) {
                throw IllegalArgumentException("حجم الصورة كبير جداً بعد الضغط (الحد الأقصى 18 ميجابايت).")
            }
            return jpegBytes to "image/jpeg"
        }

        if (rawBytes.size > MAX_INLINE_BYTES) {
            throw IllegalArgumentException("حجم الملف يتجاوز الحد المسموح به (18 ميجابايت).")
        }
        return rawBytes to rawMime
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val largest = maxOf(width, height)
        if (largest <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / largest.toFloat()
        val targetW = (width * ratio).toInt().coerceAtLeast(1)
        val targetH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun parseExtractionJson(jsonString: String, stage: SchoolStage): ExtractedTimingsResult {
        val root = JSONObject(jsonString)
        val summaryNote = root.optString("summaryNote", "تم استخراج مواقيت المدرسة بنجاح، يرجى المراجعة والاعتماد.")
        val profilesArr = root.optJSONArray("profiles")
            ?: throw IllegalStateException("لم يتم العثور على جداول مواقيت داخل الملف المرفوع.")

        val parsedProfiles = mutableListOf<TimingProfile>()
        for (i in 0 until profilesArr.length()) {
            val pObj = profilesArr.getJSONObject(i)
            val name = pObj.optString("name", "توقيت ${i + 1}").ifBlank { "توقيت ${i + 1}" }

            val daysArr = pObj.optJSONArray("daysOfWeek")
            val days = mutableListOf<Int>()
            if (daysArr != null) {
                for (d in 0 until daysArr.length()) {
                    val dayVal = daysArr.optInt(d, 0)
                    if (dayVal in 1..7) days.add(dayVal)
                }
            }
            val finalDays = days.distinct().sorted().ifEmpty { listOf(1, 2, 3, 4, 5) }

            val gradesArr = pObj.optJSONArray("applicableGrades")
            val grades = mutableListOf<Int>()
            if (gradesArr != null) {
                for (g in 0 until gradesArr.length()) {
                    val gradeVal = gradesArr.optInt(g, 0)
                    if (gradeVal in 1..stage.gradeCount) grades.add(gradeVal)
                }
            }

            val periodsArr = pObj.optJSONArray("periods")
            val periods = mutableListOf<PeriodTiming>()
            if (periodsArr != null) {
                for (idx in 0 until periodsArr.length()) {
                    val item = periodsArr.getJSONObject(idx)
                    val periodNum = item.optInt("periodNumber", idx + 1)
                    val periodName = item.optString("periodName", "الحصة $periodNum").ifBlank { "الحصة $periodNum" }
                    val startTime = normalizeTimeFormat(item.optString("startTime", "07:30"))
                    val endTime = normalizeTimeFormat(item.optString("endTime", "08:15"))
                    val periodType = item.optString("periodType", "CLASS")
                    periods.add(
                        PeriodTiming(
                            periodNumber = periodNum,
                            periodName = periodName,
                            startTime = startTime,
                            endTime = endTime,
                            periodType = periodType
                        )
                    )
                }
            }

            if (periods.isNotEmpty()) {
                parsedProfiles.add(
                    TimingProfile(
                        id = "ai_profile_${System.currentTimeMillis()}_$i",
                        name = name,
                        daysOfWeek = finalDays,
                        applicableGrades = grades.distinct().sorted(),
                        periods = periods
                    )
                )
            }
        }

        if (parsedProfiles.isEmpty()) {
            throw IllegalStateException("لم يتم التعرف على حصص أو أوقات واضحة داخل الملف. يرجى التحقق من وضوح الصورة أو ملف PDF.")
        }

        return ExtractedTimingsResult(
            profiles = parsedProfiles,
            summaryNote = summaryNote
        )
    }

    private fun normalizeTimeFormat(raw: String): String {
        val arabicDigitsFixed = raw.trim()
            .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3')
            .replace('٤', '4').replace('٥', '5').replace('٦', '6').replace('٧', '7')
            .replace('٨', '8').replace('٩', '9')
        val parts = arabicDigitsFixed.split(":")
        if (parts.size >= 2) {
            val h = parts[0].filter { it.isDigit() }.toIntOrNull()?.coerceIn(0, 23) ?: 7
            val m = parts[1].filter { it.isDigit() }.toIntOrNull()?.coerceIn(0, 59) ?: 30
            return String.format("%02d:%02d", h, m)
        }
        return "07:30"
    }
}
