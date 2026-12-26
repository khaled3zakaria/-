package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AssignedClassGroup
import com.example.model.ClassSession
import com.example.model.RecurrenceType
import com.example.model.SchoolStage
import com.example.model.SessionCategory
import com.example.model.TimingProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AppGradients
import com.example.ui.theme.BrightMint
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.RoseMagenta
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.VibrantCoral
import com.example.ui.viewmodel.ScheduleExtractionUiState
import com.example.util.ScheduleUtils

/**
 * Step 3 primary schedule workflow:
 * 1. Teacher uploads an image (any format) or PDF of their weekly schedule; Gemini extracts every class
 *    and binds it automatically to the approved school timing profiles.
 * 2. Teacher can add unlisted extra classes (حصة نشاط، حصة قرآن، حصة احتياطي، حصة إضافية) classified
 *    by recurrence (دورية أسبوعياً، دورية شهرياً، لهذا الأسبوع فقط، لهذا اليوم فقط).
 * 3. Teacher reviews, edits, or deletes extracted classes before approving.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SchedulePhotoUploadStepContent(
    schoolStage: SchoolStage,
    assignedClasses: List<AssignedClassGroup>,
    timingProfiles: List<TimingProfile>,
    extractedClasses: List<ClassSession>,
    scheduleExtractionState: ScheduleExtractionUiState,
    needsApproval: Boolean,
    extractionSummaryNote: String,
    onUploadScheduleUris: (uris: List<Uri>, mergeWithExisting: Boolean) -> Unit,
    onApproveSchedule: () -> Unit,
    onDismissError: () -> Unit,
    onAddExtraClass: (category: SessionCategory, recurrence: RecurrenceType, dayOfWeek: Int) -> Unit,
    onEditClass: (ClassSession) -> Unit,
    onDeleteClass: (ClassSession) -> Unit
) {
    var selectedDay by remember { mutableIntStateOf(1) }
    var mergeOnUpload by remember { mutableStateOf(false) }

    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onUploadScheduleUris(uris, mergeOnUpload)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onUploadScheduleUris(uris, mergeOnUpload)
        }
    }

    val selectedDayClasses = remember(extractedClasses, selectedDay) {
        extractedClasses.filter { it.dayOfWeek == selectedDay }.sortedBy { it.startTime }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. HERO AI UPLOAD CARD FOR TEACHER SCHEDULE PHOTO / PDF
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(AppGradients.TasksBanner)
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(25.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ارفع صورة جدولك الأسبوعي للتفريغ التلقائي",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            Text(
                                text = "لا حاجة للكتابة اليدوية — ارفع صورة الجدول أو PDF وسنفرّغ جميع حصصك ونربطها بمواقيت مدرستك تلقائياً",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = scheduleExtractionState !is ScheduleExtractionUiState.Loading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = Color(0xFF1E1B4B)
                            ),
                            modifier = Modifier
                                .weight(1.1f)
                                .height(48.dp)
                                .testTag("upload_schedule_photo_btn")
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("صورة الجدول", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                documentLauncher.launch(arrayOf("image/*", "application/pdf"))
                            },
                            enabled = scheduleExtractionState !is ScheduleExtractionUiState.Loading,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier
                                .weight(0.9f)
                                .height(48.dp)
                                .testTag("upload_schedule_pdf_btn")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ملف PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (extractedClasses.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !mergeOnUpload,
                                onClick = { mergeOnUpload = false },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color.White,
                                    selectedLabelColor = ElectricViolet,
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    labelColor = Color.White
                                ),
                                border = null,
                                label = { Text("استبدال الجدول", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                            FilterChip(
                                selected = mergeOnUpload,
                                onClick = { mergeOnUpload = true },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrightMint,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    labelColor = Color.White
                                ),
                                border = null,
                                label = { Text("دمج مع الحصص الحالية (+)", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                }
            }
        }

        // 2. LOADING / ERROR / REVIEW & APPROVAL BANNERS
        if (scheduleExtractionState is ScheduleExtractionUiState.Loading) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ElectricViolet.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = ElectricViolet,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "جاري تفريغ جدول المعلم وربط المواقيت...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = ElectricViolet
                            )
                            Text(
                                text = "يتم قراءة الأيام والمواد والصفوف وتطبيق توقيت مدرستك على كل حصة تلقائياً.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (scheduleExtractionState is ScheduleExtractionUiState.Error) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تعذر تفريغ صورة الجدول",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = scheduleExtractionState.message,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        TextButton(onClick = onDismissError) {
                            Text("حسناً", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (needsApproval) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BrightMint.copy(alpha = 0.12f)),
                    border = BorderStroke(1.5.dp, BrightMint),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("schedule_review_approval_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "تم تفريغ جدولك (${extractedClasses.size} حصة)! راجعها وأضف أي حصص إضافية ثم اعتمدها",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = EmeraldTeal
                        )
                        if (extractionSummaryNote.isNotBlank()) {
                            Text(
                                text = extractionSummaryNote,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = onApproveSchedule,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrightMint,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("approve_extracted_schedule_btn")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("موافق واعتماد الجدول المستخرج", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. QUICK EXTRA / UNLISTED CLASSES CARD (Activity, Quran, Substitute, Extra)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, VibrantCoral.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "إضافة حصص غير موجودة بالجدول (للتذكير بها):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "يمكنك تصنيف كل حصة هل هي دورية (أسبوعية / شهرية) أم مؤقتة (لهذا الأسبوع أو لهذا اليوم فقط)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExtraClassQuickButton("حصة نشاط", VibrantCoral, "quick_add_activity_btn") {
                            onAddExtraClass(SessionCategory.ACTIVITY, RecurrenceType.WEEKLY, selectedDay)
                        }
                        ExtraClassQuickButton("حصة قرآن", EmeraldTeal, "quick_add_quran_btn") {
                            onAddExtraClass(SessionCategory.QURAN, RecurrenceType.WEEKLY, selectedDay)
                        }
                        ExtraClassQuickButton("حصة احتياطي", RoseMagenta, "quick_add_substitute_btn") {
                            onAddExtraClass(SessionCategory.SUBSTITUTE, RecurrenceType.TODAY_ONLY, ScheduleUtils.getCurrentDayOfWeek())
                        }
                        ExtraClassQuickButton("حصة إضافية / أخرى", ElectricViolet, "quick_add_extra_btn") {
                            onAddExtraClass(SessionCategory.EXTRA, RecurrenceType.THIS_WEEK_ONLY, selectedDay)
                        }
                    }
                }
            }
        }

        // 4. DAY FILTER CHIPS + EXTRACTED CLASSES LIST
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "مراجعة الحصص حسب اليوم (إجمالي: ${extractedClasses.size}):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScheduleUtils.DAYS_OF_WEEK.take(5).forEach { (dayId, dayName) ->
                        val count = extractedClasses.count { it.dayOfWeek == dayId }
                        FilterChip(
                            selected = selectedDay == dayId,
                            onClick = { selectedDay = dayId },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalIndigo,
                                selectedLabelColor = Color.White
                            ),
                            label = {
                                Text(
                                    text = if (count > 0) "$dayName ($count)" else dayName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                    }
                }
            }
        }

        if (selectedDayClasses.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "لا توجد حصص مسجّلة ليوم ${ScheduleUtils.getDayName(selectedDay)} بعد",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "ارفع صورة جدولك بالأعلى للتفريغ التلقائي، أو أضف حصة نشاط / قرآن / احتياطي يدوياً.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(selectedDayClasses) { cls ->
                val cat = cls.categoryEnum()
                val rec = cls.recurrenceEnum()
                val badgeColor = Color(android.graphics.Color.parseColor(cat.defaultColorHex))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.3f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = badgeColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = if (cat == SessionCategory.REGULAR) cls.periodTitle else cat.arabicLabel,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (rec.isOneTime()) RoseMagenta.copy(alpha = 0.14f) else ElectricViolet.copy(alpha = 0.12f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.EventRepeat,
                                            contentDescription = null,
                                            tint = if (rec.isOneTime()) RoseMagenta else ElectricViolet,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = rec.shortBadge,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (rec.isOneTime()) RoseMagenta else ElectricViolet
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "${cls.subjectName}${if (cls.sectionName.isNotBlank()) " • ${cls.sectionName}" else ""}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = EmeraldTeal,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${cls.startTime} - ${cls.endTime}${if (cls.classroom.isNotBlank()) " • ${cls.classroom}" else ""}",
                                    fontSize = 11.sp,
                                    color = EmeraldTeal,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row {
                            IconButton(onClick = { onEditClass(cls) }) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "تعديل الحصة",
                                    tint = RoyalIndigo,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteClass(cls) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "حذف الحصة",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExtraClassQuickButton(
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = accent.copy(alpha = 0.08f),
            contentColor = accent
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier
            .height(48.dp)
            .testTag(tag)
    ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
