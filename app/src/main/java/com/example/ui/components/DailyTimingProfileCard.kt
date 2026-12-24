package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.model.SchoolStage
import com.example.model.TimingProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.RoseMagenta
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VibrantCoral
import com.example.util.ScheduleUtils

/**
 * Expandable card on the Main Schedule tab displaying the exact resolved school bell timing
 * profile for the currently selected day of week and grade (including breaks, Quran, activity,
 * prayer, and dismissal times), with an optional grade preview switcher.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyTimingProfileCard(
    selectedDay: Int,
    schoolStage: SchoolStage,
    defaultGradeNumber: Int,
    allProfiles: List<TimingProfile>,
    onEditTimings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var previewGrade by remember(defaultGradeNumber, schoolStage) {
        mutableIntStateOf(defaultGradeNumber.coerceIn(1, schoolStage.gradeCount))
    }

    val resolvedProfile = remember(allProfiles, selectedDay, previewGrade) {
        ScheduleUtils.resolveProfileForDayAndGrade(
            profiles = allProfiles,
            dayOfWeek = selectedDay,
            gradeNumber = previewGrade
        )
    } ?: return

    val teachingCount = resolvedProfile.periods.count { it.isTeachingPeriod() }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, ElectricViolet.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_timing_profile_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElectricViolet.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = ElectricViolet,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "توقيت ${ScheduleUtils.getDayName(selectedDay)}: ${resolvedProfile.name}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = ElectricViolet
                        )
                        Text(
                            text = "$teachingCount حصص تدريبية • إجمالي ${resolvedProfile.periods.size} فترات • اضغط للعرض",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "عرض تفاصيل التوقيت اليومي",
                    tint = ElectricViolet
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = ElectricViolet.copy(alpha = 0.15f))

                    // Quick Grade Switcher to compare grade timings on the same day
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "معاينة حسب الصف:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = onEditTimings) {
                            Icon(
                                Icons.Default.Tune,
                                contentDescription = null,
                                tint = EmeraldTeal,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "تعديل المواقيت",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldTeal
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        schoolStage.gradeNumbers().forEach { g ->
                            FilterChip(
                                selected = previewGrade == g,
                                onClick = { previewGrade = g },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricViolet,
                                    selectedLabelColor = Color.White
                                ),
                                label = {
                                    Text(
                                        text = "صف ${schoolStage.shortGradeLabel(g)}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    resolvedProfile.periods.forEach { slot ->
                        val slotColor = when (slot.periodType) {
                            "ACTIVITY" -> VibrantCoral
                            "QURAN" -> EmeraldTeal
                            "BREAK", "PRAYER" -> AmberGold
                            "ASSEMBLY" -> SkyCyan
                            "DISMISSAL" -> RoseMagenta
                            "EXTRA" -> ElectricViolet
                            else -> RoyalIndigo
                        }
                        val dur = slot.durationMinutes()
                        val timeText = if (slot.startTime == slot.endTime) {
                            slot.startTime
                        } else {
                            "${slot.startTime} - ${slot.endTime}"
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = slotColor.copy(alpha = if (slot.isTeachingPeriod()) 0.08f else 0.14f),
                            border = BorderStroke(1.dp, slotColor.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(slotColor)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = slot.periodName,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (dur > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = slotColor.copy(alpha = 0.18f)
                                        ) {
                                            Text(
                                                text = "$dur د",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = slotColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = timeText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = slotColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
