package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.ClassSession
import com.example.util.ScheduleUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickScheduleDialog(
    selectedDayOfWeek: Int,
    onDismiss: () -> Unit,
    onApplyTemplate: (dayOfWeek: Int, defaultSubject: String, defaultSection: String) -> Unit,
    onImportClasses: (List<ClassSession>) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var targetDay by remember { mutableIntStateOf(selectedDayOfWeek) }
    var defaultSubject by remember { mutableStateOf("الرياضيات") }
    var defaultSection by remember { mutableStateOf("الصف الثاني / أ") }

    // Text import tab
    var importText by remember {
        mutableStateOf(
            """
            الأحد, 1, رياضيات, 2/أ, 07:30, 08:15, قاعة 101, إحضار الواجب
            الأحد, 2, علوم, 2/ب, 08:20, 09:05, معمل 1, تجربة الضوء
            الإثنين, 1, رياضيات, 3/أ, 07:30, 08:15, قاعة 201, اختبار قصير
            الثلاثاء, 3, لغة عربية, 1/ج, 09:10, 09:55, قاعة 105, نص شعري
            """.trimIndent()
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "⚡ رفع وتوليد الجدول والتوقيت اليومي",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(12.dp))

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("قالب الحصص السريع", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("لصق جدول نصي", fontSize = 12.sp) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (selectedTab == 0) {
                    // Tab 0: Quick period generator for standard school schedule
                    Text(
                        text = "اختر اليوم المراد تعبئة فتراته وحصصه:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ScheduleUtils.DAYS_OF_WEEK.forEach { (dayId, name) ->
                            FilterChip(
                                selected = targetDay == dayId,
                                onClick = { targetDay = dayId },
                                label = { Text(name, fontSize = 12.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = defaultSubject,
                        onValueChange = { defaultSubject = ArabicKeyboardConverter.processInput(defaultSubject, it, true) },
                        label = { Text("المادة الأساسية لهذا اليوم") },
                        textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                        keyboardOptions = ArabicTextKeyboardOptions,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = defaultSection,
                        onValueChange = { defaultSection = ArabicKeyboardConverter.processInput(defaultSection, it, true) },
                        label = { Text("الشعبة الأساسية") },
                        textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                        keyboardOptions = ArabicTextKeyboardOptions,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "⏰ التوقيت النموذجي للحصص (7 فترات):",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• الحصة 1: 07:30 - 08:15\n• الحصة 2: 08:20 - 09:05\n• الحصة 3: 09:10 - 09:55\n• الحصة 4: 10:20 - 11:05 (بعد الفسحة)\n• الحصة 5: 11:10 - 11:55\n• الحصة 6: 12:00 - 12:45\n• الحصة 7: 12:50 - 13:30",
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("إلغاء")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onApplyTemplate(targetDay, defaultSubject, defaultSection)
                                onDismiss()
                            }
                        ) {
                            Text("توليد وتعيين الجدول")
                        }
                    }
                } else {
                    // Tab 1: Text Paste Parser
                    Text(
                        text = "الصق الجدول (اليوم، رقم الحصة، المادة، الشعبة، البداية، النهاية، القاعة، الملاحظات):",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 6,
                        maxLines = 10
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("إلغاء")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val parsed = parseImportText(importText)
                                if (parsed.isNotEmpty()) {
                                    onImportClasses(parsed)
                                }
                                onDismiss()
                            }
                        ) {
                            Text("استيراد الحصص")
                        }
                    }
                }
            }
        }
    }
}

private fun parseImportText(text: String): List<ClassSession> {
    val lines = text.lines().map { it.trim() }.filter { it.isNotBlank() }
    val result = mutableListOf<ClassSession>()

    for (line in lines) {
        val parts = line.split(",").map { it.trim() }
        if (parts.size >= 4) {
            val dayStr = parts[0]
            val dayOfWeek = when {
                dayStr.contains("أحد") || dayStr.contains("احد") -> 1
                dayStr.contains("إثنين") || dayStr.contains("اثنين") -> 2
                dayStr.contains("ثلاثاء") -> 3
                dayStr.contains("أربعاء") || dayStr.contains("اربعاء") -> 4
                dayStr.contains("خميس") -> 5
                dayStr.contains("جمعة") -> 6
                dayStr.contains("سبت") -> 7
                else -> 1
            }
            val periodNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
            val subject = parts.getOrNull(2) ?: "مادة دراسية"
            val section = parts.getOrNull(3) ?: "شعبة عامة"
            val startTime = parts.getOrNull(4)?.takeIf { it.contains(":") } ?: "08:00"
            val endTime = parts.getOrNull(5)?.takeIf { it.contains(":") } ?: "08:45"
            val classroom = parts.getOrNull(6) ?: ""
            val notes = parts.getOrNull(7) ?: ""

            result.add(
                ClassSession(
                    dayOfWeek = dayOfWeek,
                    periodNumber = periodNum,
                    periodTitle = "الحصة $periodNum",
                    subjectName = subject,
                    sectionName = section,
                    startTime = startTime,
                    endTime = endTime,
                    classroom = classroom,
                    notes = notes,
                    colorHex = ScheduleUtils.SUBJECT_COLORS[periodNum % ScheduleUtils.SUBJECT_COLORS.size]
                )
            )
        }
    }
    return result
}
