package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AppGradients
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.RoseMagenta
import com.example.ui.theme.VibrantCoral

/**
 * Dialog allowing a teacher to end their previous schedule (e.g., Ramadan timings,
 * new semester, newly added/changed sections, or full reset), cancel all previous alarms,
 * and start fresh from Step 1 of the Setup Wizard.
 */
@Composable
fun StartNewScheduleDialog(
    currentClassesCount: Int,
    onDismiss: () -> Unit,
    onConfirmStartNew: (
        keepTeacherAndSchool: Boolean,
        resetAssignedSections: Boolean,
        resetTimingProfiles: Boolean,
        clearSchoolTasks: Boolean
    ) -> Unit
) {
    // true = Keep teacher & school name (recommended for Ramadan / Term 2 / Changed Sections)
    // false = Full factory reset (wipe everything including teacher & school name and tasks)
    var keepProfileMode by remember { mutableStateOf(true) }
    var resetSections by remember { mutableStateOf(true) }
    var resetTimings by remember { mutableStateOf(true) }
    var clearTasks by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .testTag("start_new_schedule_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
            ) {
                // Vibrant Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppGradients.MorningSunrise)
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.RestartAlt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "إنهاء الجدول السابق وبدء جدول جديد",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                text = "مثل توقيت شهر رمضان، أو فصل دراسي جديد، أو تغيير الشعب والحصص",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.94f)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Info summary banner
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AmberGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "سيتم إلغاء جميع التذكيرات والمنبهات السابقة ($currentClassesCount حصة) فورًا، ثم يفتح معالج الإعداد من البداية لإضافة الشعب والمواقيت والجدول الجديد.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Option 1: New Season / Schedule (Keep Teacher & School Name)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (keepProfileMode) EmeraldTeal.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(
                            width = if (keepProfileMode) 1.6.dp else 1.dp,
                            color = if (keepProfileMode) EmeraldTeal else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { keepProfileMode = true }
                            .testTag("new_schedule_keep_profile_option")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = keepProfileMode,
                                    onClick = { keepProfileMode = true },
                                    colors = RadioButtonDefaults.colors(selectedColor = EmeraldTeal)
                                )
                                Icon(
                                    Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = EmeraldTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "بدء جدول جديد مع الاحتفاظ ببياناتي (موصى به)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "يحفظ اسم المعلم والمدرسة، ويمسح الجدول السابق لتبدأ من الخطوة الأولى",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (keepProfileMode) {
                                Spacer(modifier = Modifier.height(6.dp))
                                ResetOptionCheckboxRow(
                                    checked = resetSections,
                                    onCheckedChange = { resetSections = it },
                                    label = "تصفير الشعب السابقة لاختيار شعب وصفوف جديدة",
                                    accentColor = EmeraldTeal
                                )
                                ResetOptionCheckboxRow(
                                    checked = resetTimings,
                                    onCheckedChange = { resetTimings = it },
                                    label = "تصفير المواقيت السابقة لرفع مواقيت جديدة (مثل رمضان)",
                                    accentColor = EmeraldTeal
                                )
                                ResetOptionCheckboxRow(
                                    checked = clearTasks,
                                    onCheckedChange = { clearTasks = it },
                                    label = "حذف المهام والملاحظات المدرسية السابقة أيضاً",
                                    accentColor = VibrantCoral
                                )
                            }
                        }
                    }

                    // Option 2: Full Fresh Start (Wipe Everything)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (!keepProfileMode) RoseMagenta.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(
                            width = if (!keepProfileMode) 1.6.dp else 1.dp,
                            color = if (!keepProfileMode) RoseMagenta else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { keepProfileMode = false }
                            .testTag("new_schedule_full_reset_option")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = !keepProfileMode,
                                onClick = { keepProfileMode = false },
                                colors = RadioButtonDefaults.colors(selectedColor = RoseMagenta)
                            )
                            Icon(
                                Icons.Default.DeleteSweep,
                                contentDescription = null,
                                tint = RoseMagenta,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "إعادة ضبط شاملة من الصفر (مسح كل شيء)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "يمسح الجدول والمواقيت والشعب والمهام واسم المعلم والمدرسة وكأنك تفتح التطبيق لأول مرة",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(0.4f)
                                .height(48.dp)
                                .testTag("cancel_start_new_schedule_btn")
                        ) {
                            Text("إلغاء", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (keepProfileMode) {
                                    onConfirmStartNew(
                                        true,
                                        resetSections,
                                        resetTimings,
                                        clearTasks
                                    )
                                } else {
                                    onConfirmStartNew(
                                        false,
                                        true,
                                        true,
                                        true
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (keepProfileMode) VibrantCoral else RoseMagenta,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(0.6f)
                                .height(48.dp)
                                .testTag("confirm_start_new_schedule_btn")
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("بدء الجدول الجديد", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResetOptionCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    accentColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = accentColor)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
