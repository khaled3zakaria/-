package com.example.ui.components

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.model.AssignedClassGroup
import com.example.model.SchoolStage
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.VibrantCoral

/**
 * Dropdown-based selector for School Stage (Primary 6 grades, Middle 3 grades, High 3 grades),
 * Grade number, and Section number (strictly 1..20), plus support for adding multiple
 * grade/section assignments taught by the teacher.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SchoolStageGradeSectionCard(
    selectedStage: SchoolStage,
    onStageSelected: (SchoolStage) -> Unit,
    selectedGrade: Int,
    onGradeSelected: (Int) -> Unit,
    selectedSection: Int,
    onSectionSelected: (Int) -> Unit,
    assignedClasses: List<AssignedClassGroup>,
    onAddAssignedClass: (AssignedClassGroup) -> Unit,
    onRemoveAssignedClass: (AssignedClassGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    var stageMenuExpanded by remember { mutableStateOf(false) }
    var gradeMenuExpanded by remember { mutableStateOf(false) }
    var sectionMenuExpanded by remember { mutableStateOf(false) }

    val safeGrade = selectedGrade.coerceIn(1, selectedStage.gradeCount)
    val safeSection = selectedSection.coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElectricViolet.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Layers,
                        contentDescription = null,
                        tint = ElectricViolet,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "المرحلة الدراسية والصفوف والشعب",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "يحدد عدد الصفوف تلقائياً وتصل الشعب حتى 20 شعبة لكل صف",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. School Stage Dropdown
            ExposedDropdownMenuBox(
                expanded = stageMenuExpanded,
                onExpandedChange = { stageMenuExpanded = !stageMenuExpanded }
            ) {
                OutlinedTextField(
                    value = "${selectedStage.arabicName} (${selectedStage.gradeCount} صفوف)",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("المرحلة الدراسية *", fontWeight = FontWeight.SemiBold) },
                    leadingIcon = {
                        Icon(Icons.Default.School, contentDescription = null, tint = ElectricViolet)
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = stageMenuExpanded)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        focusedLabelColor = ElectricViolet
                    ),
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                        .testTag("school_stage_dropdown")
                )

                ExposedDropdownMenu(
                    expanded = stageMenuExpanded,
                    onDismissRequest = { stageMenuExpanded = false }
                ) {
                    SchoolStage.entries.forEach { stage ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${stage.arabicName} (${stage.gradeCount} صفوف)",
                                    fontWeight = if (stage == selectedStage) FontWeight.Bold else FontWeight.Normal,
                                    color = if (stage == selectedStage) ElectricViolet else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            onClick = {
                                onStageSelected(stage)
                                stageMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // 2. Grade & Section Dropdowns side by side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Grade Dropdown (1..6 for Primary, 1..3 for Middle/High)
                ExposedDropdownMenuBox(
                    expanded = gradeMenuExpanded,
                    onExpandedChange = { gradeMenuExpanded = !gradeMenuExpanded },
                    modifier = Modifier.weight(1.15f)
                ) {
                    OutlinedTextField(
                        value = selectedStage.gradeLabel(safeGrade),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("الصف *", fontWeight = FontWeight.SemiBold) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = gradeMenuExpanded)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalIndigo,
                            focusedLabelColor = RoyalIndigo
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("grade_dropdown")
                    )

                    ExposedDropdownMenu(
                        expanded = gradeMenuExpanded,
                        onDismissRequest = { gradeMenuExpanded = false }
                    ) {
                        selectedStage.gradeNumbers().forEach { gradeNum ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = selectedStage.gradeLabel(gradeNum),
                                        fontWeight = if (gradeNum == safeGrade) FontWeight.Bold else FontWeight.Normal,
                                        color = if (gradeNum == safeGrade) RoyalIndigo else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    onGradeSelected(gradeNum)
                                    gradeMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                // Section Dropdown (1..20)
                ExposedDropdownMenuBox(
                    expanded = sectionMenuExpanded,
                    onExpandedChange = { sectionMenuExpanded = !sectionMenuExpanded },
                    modifier = Modifier.weight(0.85f)
                ) {
                    OutlinedTextField(
                        value = "شعبة $safeSection",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("الشعبة *", fontWeight = FontWeight.SemiBold) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = sectionMenuExpanded)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldTeal,
                            focusedLabelColor = EmeraldTeal
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("section_dropdown")
                    )

                    ExposedDropdownMenu(
                        expanded = sectionMenuExpanded,
                        onDismissRequest = { sectionMenuExpanded = false }
                    ) {
                        (1..SchoolStage.MAX_SECTIONS_PER_GRADE).forEach { secNum ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "شعبة $secNum",
                                        fontWeight = if (secNum == safeSection) FontWeight.Bold else FontWeight.Normal,
                                        color = if (secNum == safeSection) EmeraldTeal else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    onSectionSelected(secNum)
                                    sectionMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Add another Grade/Section button (for teachers teaching multiple grades/sections)
            val currentGroup = AssignedClassGroup(safeGrade, safeSection)
            val alreadyAdded = assignedClasses.contains(currentGroup)
            OutlinedButton(
                onClick = { onAddAssignedClass(currentGroup) },
                enabled = !alreadyAdded,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.2.dp,
                    if (alreadyAdded) MaterialTheme.colorScheme.outlineVariant else VibrantCoral
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("add_assigned_class_button")
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    tint = if (alreadyAdded) MaterialTheme.colorScheme.outline else VibrantCoral,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (alreadyAdded) "هذا الصف والشعبة مضافان في صفوفك"
                    else "إضافة (${currentGroup.displayLabel(selectedStage)}) إلى الصفوف التي أدرسها",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (alreadyAdded) MaterialTheme.colorScheme.outline else VibrantCoral
                )
            }

            // Assigned classes chips list
            if (assignedClasses.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Groups,
                            contentDescription = null,
                            tint = RoyalIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "الصفوف والشعب التي تدرّسها (${assignedClasses.size}):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalIndigo
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        assignedClasses.forEach { group ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalIndigo.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, RoyalIndigo.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
                                ) {
                                    Text(
                                        text = group.displayLabel(selectedStage),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalIndigo
                                    )
                                    if (assignedClasses.size > 1) {
                                        androidx.compose.material3.IconButton(
                                            onClick = { onRemoveAssignedClass(group) }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(RoyalIndigo.copy(alpha = 0.15f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = "حذف الصف والشعبة",
                                                    tint = RoyalIndigo,
                                                    modifier = Modifier.size(14.dp)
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
        }
    }
}
