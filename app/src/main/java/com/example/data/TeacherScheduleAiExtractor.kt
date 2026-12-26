package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.model.AssignedClassGroup
import com.example.model.ClassSession
import com.example.model.PeriodTiming
import com.example.model.RecurrenceType
import com.example.model.SchoolStage
import com.example.model.SessionCategory
import com.example.model.TimingProfile
import com.example.util.ScheduleUtils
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

private const val TAG = "TeacherScheduleAI"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_INLINE_BYTES = 18 * 1024 * 1024

private val SCHEDULE_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val SCHEDULE_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val SCHEDULE_TRANSIENT_PHRASES = listOf(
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

data class ExtractedScheduleResult(
    val classes: List<ClassSession>,
    val summaryNote: String
)

class TeacherScheduleAiExtractor {

    private val scheduleExtractionSchema = Schema.obj(
        properties = mapOf(
            "summaryNote" to Schema.string(
                description = "ملخص موجز بالعربية لعدد الحصص والأيام المستخرجة من صورة أو ملف جدول المعلم."
            ),
            "classes" to Schema.array(
                description = "قائمة بجميع الحصص المدرسية المستخرجة من جدول المعلم (تجاهل الخانات الفارغة أو الفراغات).",
                items = Schema.obj(
                    properties = mapOf(
                        "dayOfWeek" to Schema.integer(
                            description = "رقم يوم الأسبوع: 1=الأحد، 2=الإثنين، 3=الثلاثاء، 4=الأربعاء، 5=الخميس، 6=الجمعة، 7=السبت"
                        ),
                        "periodNumber" to Schema.integer(
                            description = "رقم الحصة التدريسية (1 للأولى، 2 للثانية، ... 7 للسابعة أو 8 للثامنة)."
                        ),
                        "periodTitle" to Schema.string(
                            description = "عنوان الحصة إن وُجد (مثل: الحصة الأولى، حصة نشاط، القرآن الكريم، حصة احتياطي)."
                        ),
                        "subjectName" to Schema.string(
                            description = "اسم المادة أو النشاط مثل: الرياضيات، العلوم، اللغة العربية، القرآن الكريم، حصة نشاط."
                        ),
                        "gradeNumber" to Schema.integer(
                            description = "رقم الصف (1..6 للابتدائي، 1..3 للإعدادي/الثانوي) أو 0 إذا لم يكن محدداً."
                        ),
                        "sectionName" to Schema.string(
                            description = "الصف والشعبة كما ظهرت في الجدول، مثل: خامس/2 أو الصف الرابع - شعبة 3 أو 5/أ."
                        ),
                        "classroom" to Schema.string(
                            description = "رقم القاعة أو المعمل إن وجد، وإلا نص فارغ."
                        ),
                        "notes" to Schema.string(
                            description = "أي ملاحظة إضافية في الخانة، وإلا نص فارغ."
                        ),
                        "startTime" to Schema.string(
                            description = "وقت البداية بصيغة HH:mm إذا كان مطبوعاً في صورة الجدول، وإلا نص فارغ."
                        ),
                        "endTime" to Schema.string(
                            description = "وقت النهاية بصيغة HH:mm إذا كان مطبوعاً في صورة الجدول، وإلا نص فارغ."
                        ),
                        "sessionCategory" to Schema.enumeration(
                            values = listOf("REGULAR", "ACTIVITY", "QURAN", "SUBSTITUTE", "EXTRA"),
                            description = "تصنيف الحصة"
                        )
                    )
                )
            )
        )
    )

    private fun buildGenerationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = scheduleExtractionSchema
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
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || SCHEDULE_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return SCHEDULE_TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                SCHEDULE_TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary schedule model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary schedule model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun extractScheduleFromUris(
        context: Context,
        uris: List<Uri>,
        stage: SchoolStage,
        assignedClasses: List<AssignedClassGroup>,
        timingProfiles: List<TimingProfile>,
        defaultGradeNumber: Int
    ): ExtractedScheduleResult {
        if (uris.isEmpty()) {
            throw IllegalArgumentException("يرجى اختيار صورة أو ملف PDF لجدول المعلم.")
        }
        com.example.util.ensureFirebaseInitialized(context)

        val mediaPayloads = withContext(Dispatchers.IO) {
            var totalBytes = 0
            uris.map { uri ->
                val payload = prepareMediaPayload(context, uri)
                totalBytes += payload.first.size
                if (totalBytes > MAX_INLINE_BYTES) {
                    throw IllegalArgumentException("الحجم الإجمالي للملفات المختارة يتجاوز 18 ميجابايت.")
                }
                payload
            }
        }

        val assignedHint = assignedClasses.joinToString("، ") { it.fullDisplayLabel(stage) }
        val promptText = buildString {
            appendLine("أنت خبير متخصص في قراءة وتفريغ الجداول المدرسية للمعلمين في المدارس العربية.")
            appendLine("اقرأ صورة أو ملف جدول المعلم المرفق بدقة 100% واستخرج جميع الحصص التي يدرسها المعلم في كل يوم من أيام الأسبوع.")
            appendLine("المرحلة الدراسية: ${stage.arabicName} (الصفوف من 1 إلى ${stage.gradeCount}).")
            if (assignedHint.isNotBlank()) {
                appendLine("الصفوف والشعب المسجّلة للمعلم: $assignedHint.")
            }
            appendLine("قواعد الاستخراج الدقيقة:")
            appendLine("1. استخرج فقط الخانات التي بها حصص فعلية (تجاهل الخانات الفارغة أو حصص الفراغ).")
            appendLine("2. انتبه لأرقام الصفوف والشعب داخل كل خانة (مثلاً: 5/2 تعني الصف الخامس شعبة 2، أو 3/أ تعني الصف الثالث شعبة أ). استخرج gradeNumber الصحيح (1..${stage.gradeCount}) و sectionName بوضوح.")
            appendLine("3. إذا وجدت حصة نشاط صَنّفها ACTIVITY، وإذا كانت قرآن صَنّفها QURAN، وإذا كانت احتياطي صَنّفها SUBSTITUTE، وإذا كانت إضافية/تقوية صَنّفها EXTRA، وإلا REGULAR.")
            appendLine("4. أعد رقم الحصة (periodNumber) بدقة حسب عمود أو صف الحصة في الجدول (الأولى=1، الثانية=2 ... السابعة=7).")
            appendLine("5. إذا كانت الأوقات مطبوعة في الصورة اكتبها بصيغة HH:mm، وإلا اترك startTime و endTime فارغين ليتم ربطهما تلقائياً بمواقيت المدرسة المعتمدة.")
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
            throw IllegalStateException("تعذر قراءة جدول الحصص من الملف. يرجى تجربة صورة أوضح.")
        }

        return parseScheduleJson(
            jsonString = jsonString,
            stage = stage,
            timingProfiles = timingProfiles,
            defaultGradeNumber = defaultGradeNumber,
            defaultSectionLabel = assignedClasses.firstOrNull()?.displayLabel(stage) ?: ""
        )
    }

    private fun parseScheduleJson(
        jsonString: String,
        stage: SchoolStage,
        timingProfiles: List<TimingProfile>,
        defaultGradeNumber: Int,
        defaultSectionLabel: String
    ): ExtractedScheduleResult {
        val root = JSONObject(jsonString)
        val summaryNote = root.optString("summaryNote", "تم تفريغ جدول الحصص بنجاح، يمكنك المراجعة أو إضافة حصص نشاط/قرآن/احتياطي قبل الاعتماد.")
        val classesArr = root.optJSONArray("classes")
            ?: throw IllegalStateException("لم يتم العثور على حصص داخل الملف المرفوع.")

        val parsedClasses = mutableListOf<ClassSession>()
        val colorMap = mutableMapOf<String, String>()

        for (i in 0 until classesArr.length()) {
            val obj = classesArr.getJSONObject(i)
            val dayOfWeek = obj.optInt("dayOfWeek", 1).coerceIn(1, 7)
            val periodNumber = obj.optInt("periodNumber", 1).coerceAtLeast(1)
            val rawPeriodTitle = obj.optString("periodTitle", "").trim()
            val subjectName = obj.optString("subjectName", "").trim()
            if (subjectName.isBlank()) continue

            val rawGrade = obj.optInt("gradeNumber", 0)
            val resolvedGrade = if (rawGrade in 1..stage.gradeCount) rawGrade else defaultGradeNumber
            val sectionName = obj.optString("sectionName", "").trim().ifBlank { defaultSectionLabel }
            val classroom = obj.optString("classroom", "").trim()
            val notes = obj.optString("notes", "").trim()
            val category = SessionCategory.fromCode(obj.optString("sessionCategory", SessionCategory.REGULAR.code))

            val rawStart = normalizeOptionalTime(obj.optString("startTime", ""))
            val rawEnd = normalizeOptionalTime(obj.optString("endTime", ""))

            val matchedSlot = resolveTimingSlot(
                timingProfiles = timingProfiles,
                dayOfWeek = dayOfWeek,
                gradeNumber = resolvedGrade,
                periodNumber = periodNumber,
                category = category
            )

            val finalStart = rawStart.ifBlank { matchedSlot?.startTime ?: "07:30" }
            val finalEnd = rawEnd.ifBlank { matchedSlot?.endTime ?: "08:15" }
            val finalTitle = rawPeriodTitle.ifBlank { matchedSlot?.periodName ?: "الحصة $periodNumber" }

            val colorHex = when (category) {
                SessionCategory.REGULAR -> colorMap.getOrPut(subjectName) {
                    ScheduleUtils.SUBJECT_COLORS[colorMap.size % ScheduleUtils.SUBJECT_COLORS.size]
                }
                else -> category.defaultColorHex
            }

            parsedClasses.add(
                ClassSession(
                    dayOfWeek = dayOfWeek,
                    periodNumber = periodNumber,
                    periodTitle = finalTitle,
                    subjectName = subjectName,
                    sectionName = sectionName,
                    startTime = finalStart,
                    endTime = finalEnd,
                    classroom = classroom,
                    notes = notes,
                    customReminderOffsetMinutes = 5,
                    isReminderEnabled = true,
                    isLeadReminderEnabled = true,
                    isExactReminderEnabled = true,
                    colorHex = colorHex,
                    sessionCategory = category.code,
                    recurrenceType = RecurrenceType.WEEKLY.code
                )
            )
        }

        if (parsedClasses.isEmpty()) {
            throw IllegalStateException("لم يتم التعرف على حصص واضحة في الصورة. يرجى تجربة صورة أوضح لجدول المعلم.")
        }

        val sorted = parsedClasses.sortedWith(compareBy<ClassSession> { it.dayOfWeek }.thenBy { it.startTime }.thenBy { it.periodNumber })
        return ExtractedScheduleResult(classes = sorted, summaryNote = summaryNote)
    }

    private fun resolveTimingSlot(
        timingProfiles: List<TimingProfile>,
        dayOfWeek: Int,
        gradeNumber: Int,
        periodNumber: Int,
        category: SessionCategory
    ): PeriodTiming? {
        val periods = ScheduleUtils.resolvePeriodsForDayAndGrade(
            profiles = timingProfiles,
            dayOfWeek = dayOfWeek,
            gradeNumber = gradeNumber
        )
        if (category == SessionCategory.QURAN) {
            periods.firstOrNull { it.periodType == "QURAN" }?.let { return it }
        }
        if (category == SessionCategory.ACTIVITY) {
            periods.firstOrNull { it.periodType == "ACTIVITY" }?.let { return it }
        }
        // Match by Nth regular class period (1st = الحصة الأولى, 2nd = الحصة الثانية...)
        val regularClasses = periods.filter { it.periodType == "CLASS" }
        if (periodNumber in 1..regularClasses.size) {
            return regularClasses[periodNumber - 1]
        }
        // Fallback to Nth teaching period
        val teaching = periods.filter { it.isTeachingPeriod() }
        if (periodNumber in 1..teaching.size) {
            return teaching[periodNumber - 1]
        }
        return periods.firstOrNull { it.periodNumber == periodNumber } ?: periods.firstOrNull()
    }

    private fun prepareMediaPayload(context: Context, uri: Uri): Pair<ByteArray, String> {
        val rawMime = context.contentResolver.getType(uri)?.lowercase() ?: "image/jpeg"
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalArgumentException("تعذر فتح الملف المختار.")
        if (rawBytes.isEmpty()) throw IllegalArgumentException("الملف المختار فارغ.")

        if (rawMime == "application/pdf") {
            if (rawBytes.size > MAX_INLINE_BYTES) {
                throw IllegalArgumentException("حجم ملف PDF كبير جداً (الحد الأقصى 18 ميجابايت).")
            }
            return rawBytes to "application/pdf"
        }

        if (rawBytes.size <= 3 * 1024 * 1024 && (rawMime == "image/jpeg" || rawMime == "image/png" || rawMime == "image/webp")) {
            return rawBytes to rawMime
        }

        val decodedBitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
        if (decodedBitmap != null) {
            val largest = maxOf(decodedBitmap.width, decodedBitmap.height)
            val scaled = if (largest > 2048) {
                val ratio = 2048f / largest.toFloat()
                Bitmap.createScaledBitmap(
                    decodedBitmap,
                    (decodedBitmap.width * ratio).toInt().coerceAtLeast(1),
                    (decodedBitmap.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else decodedBitmap
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 88, baos)
            val jpegBytes = baos.toByteArray()
            if (scaled !== decodedBitmap) scaled.recycle()
            decodedBitmap.recycle()
            return jpegBytes to "image/jpeg"
        }
        return rawBytes to rawMime
    }

    private fun normalizeOptionalTime(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        val fixed = trimmed
            .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3')
            .replace('٤', '4').replace('٥', '5').replace('٦', '6').replace('٧', '7')
            .replace('٨', '8').replace('٩', '9')
        val parts = fixed.split(":")
        if (parts.size >= 2) {
            val h = parts[0].filter { it.isDigit() }.toIntOrNull()?.coerceIn(0, 23) ?: return ""
            val m = parts[1].filter { it.isDigit() }.toIntOrNull()?.coerceIn(0, 59) ?: return ""
            return String.format("%02d:%02d", h, m)
        }
        return ""
    }
}
