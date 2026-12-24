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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.SchoolTask

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditTaskDialog(
    initialTask: SchoolTask? = null,
    onDismiss: () -> Unit,
    onSave: (SchoolTask) -> Unit
) {
    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var description by remember { mutableStateOf(initialTask?.description ?: "") }
    var category by remember { mutableStateOf(initialTask?.category ?: "مناوبة") }
    var priority by remember { mutableStateOf(initialTask?.priority ?: "MEDIUM") }
    var titleError by remember { mutableStateOf(false) }

    val categories = listOf("مناوبة", "تصحيح دفاتر", "اجتماع قسم", "إشراف طابور", "نشاط مدرسي", "تكليف إداري")
    val priorities = listOf("HIGH" to "عالية 🔴", "MEDIUM" to "متوسطة 🟡", "LOW" to "عادية 🟢")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = if (initialTask == null) "📋 إضافة تكليف مدرسي جديد" else "✏️ تعديل التكليف",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = ArabicKeyboardConverter.processInput(title, it, true)
                        if (title.isNotBlank()) titleError = false
                    },
                    label = { Text("عنوان التكليف / المهمة *") },
                    placeholder = { Text("مثال: مناوبة الفسحة الأولى، تصحيح 2/أ...") },
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                    keyboardOptions = ArabicTextKeyboardOptions,
                    isError = titleError,
                    supportingText = if (titleError) {
                        { Text("يرجى كتابة عنوان التكليف") }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Category selection
                Text(
                    text = "تصنيف التكليف:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Priority selection
                Text(
                    text = "الأهمية / الأولوية:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    priorities.forEach { (key, label) ->
                        FilterChip(
                            selected = priority == key,
                            onClick = { priority = key },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Description / Details
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = ArabicKeyboardConverter.processInput(description, it, true) },
                    label = { Text("تفاصيل إضافية عن التكليف") },
                    placeholder = { Text("مكان الإشراف، الموعد المحدد، ملاحظات...") },
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                    keyboardOptions = ArabicTextKeyboardOptions,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2,
                    maxLines = 4
                )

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
                            if (title.isBlank()) {
                                titleError = true
                                return@Button
                            }
                            val task = SchoolTask(
                                id = initialTask?.id ?: 0,
                                title = title.trim(),
                                description = description.trim(),
                                category = category,
                                priority = priority,
                                isCompleted = initialTask?.isCompleted ?: false
                            )
                            onSave(task)
                        }
                    ) {
                        Text("حفظ التكليف")
                    }
                }
            }
        }
    }
}
