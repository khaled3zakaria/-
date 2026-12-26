package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import com.example.ui.theme.BrightMint
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.VibrantCoral

/**
 * Dropdown + instant multi-select selector for School Stage (Primary 6 grades, Middle 3 grades,
 * High 3 grades), Grade number, and unlimited Section combinations across all grades.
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
    val primaryAccent = MaterialTheme.colorScheme.primary

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, primaryAccent.copy(alpha = 0.3f)),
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
                        .background(ElectricViolet.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Layers,
                        contentDescription = null,
                        tint = primaryAccent,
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
                        text = "أضف جميع الصفوف والشعب التي تدرّسها بدون حد أقصى",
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
                        Icon(Icons.Default.School, contentDescription = null, tint = primaryAccent)
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = stageMenuExpanded)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryAccent,
                        focusedLabelColor = primaryAccent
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
                                    color = if (stage == selectedStage) primaryAccent else MaterialTheme.colorScheme.onSurface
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

            // 2. Grade & Section Dropdowns side by side (picker only; never overwrites added classes)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                            focusedBorderColor = primaryAccent,
                            focusedLabelColor = primaryAccent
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
                                        color = if (gradeNum == safeGrade) primaryAccent else MaterialTheme.colorScheme.onSurface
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

            // 3. Add button for the currently picked (Grade, Section)
            val currentGroup = AssignedClassGroup(safeGrade, safeSection)
            val alreadyAdded = assignedClasses.contains(currentGroup)
            Button(
                onClick = { onAddAssignedClass(currentGroup) },
                enabled = !alreadyAdded,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VibrantCoral,
                    contentColor = Color.White,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("add_assigned_class_button")
            ) {
                Icon(
                    if (alreadyAdded) Icons.Default.Check else Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (alreadyAdded) {
                        "(${currentGroup.displayLabel(selectedStage)}) مضاف — اختر صفاً أو شعبة أخرى لإضافتها"
                    } else {
                        "إضافة (${currentGroup.displayLabel(selectedStage)}) إلى صفوفي"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // 4. Instant 1-tap multi-select section strip for the active grade (unlimited sections!)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "تحديد سريع لعدة شعب في ${selectedStage.gradeLabel(safeGrade)} (اضغط لإضافة أو إزالة):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items((1..SchoolStage.MAX_SECTIONS_PER_GRADE).toList()) { secNum ->
                        val group = AssignedClassGroup(safeGrade, secNum)
                        val isSelected = assignedClasses.contains(group)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onSectionSelected(secNum)
                                if (isSelected) {
                                    onRemoveAssignedClass(group)
                                } else {
                                    onAddAssignedClass(group)
                                }
                            },
                            leadingIcon = if (isSelected) {
                                {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrightMint,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            label = {
                                Text(
                                    text = "شعبة $secNum",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.testTag("quick_section_chip_${safeGrade}_$secNum")
                        )
                    }
                }
            }

            // 5. All selected grade/section chips (high contrast in both Light and Dark themes)
            if (assignedClasses.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Groups,
                            contentDescription = null,
                            tint = primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "الصفوف والشعب التي تدرّسها (${assignedClasses.size}):",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryAccent
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        assignedClasses.forEach { group ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = primaryAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, primaryAccent.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
                                ) {
                                    Text(
                                        text = group.displayLabel(selectedStage),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    IconButton(
                                        onClick = { onRemoveAssignedClass(group) }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(primaryAccent.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "حذف الصف والشعبة",
                                                tint = primaryAccent,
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
