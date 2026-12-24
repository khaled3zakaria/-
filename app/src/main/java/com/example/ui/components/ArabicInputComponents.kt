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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Standard Arabic-101 physical keyboard mapper.
 * Converts Latin QWERTY keystrokes into Arabic characters while leaving
 * already-Arabic characters, numbers, and spaces untouched.
 */
object ArabicKeyboardConverter {
    private val arabic101Map: Map<Char, String> = mapOf(
        'q' to "ض", 'w' to "ص", 'e' to "ث", 'r' to "ق", 't' to "ف",
        'y' to "غ", 'u' to "ع", 'i' to "ه", 'o' to "خ", 'p' to "ح",
        '[' to "ج", ']' to "د",
        'a' to "ش", 's' to "س", 'd' to "ي", 'f' to "ب", 'g' to "ل",
        'h' to "ا", 'j' to "ت", 'k' to "ن", 'l' to "م", ';' to "ك", '\'' to "ط",
        'z' to "ئ", 'x' to "ء", 'c' to "ؤ", 'v' to "ر", 'b' to "لا",
        'n' to "ى", 'm' to "ة", ',' to "و", '.' to "ز", '/' to "ظ", '`' to "ذ",
        // Shift variants for Hamza & special Arabic ligatures
        'H' to "أ", 'Y' to "إ", 'N' to "آ", 'G' to "لأ", 'T' to "لإ", 'B' to "لآ",
        'Q' to "َ", 'W' to "ً", 'E' to "ُ", 'R' to "ٌ", 'A' to "ِ", 'S' to "ٍ",
        'J' to "ـ", '>' to ".", '<' to "،", '?' to "؟",
        // Uppercase fallback for standard letters when Shift/CapsLock is active
        'D' to "ي", 'F' to "ب", 'K' to "ن", 'L' to "م", 'M' to "ة",
        'O' to "خ", 'P' to "ح", 'U' to "ع", 'I' to "ه", 'V' to "ر",
        'C' to "ؤ", 'X' to "ء", 'Z' to "ئ"
    )

    fun convertCharOrKeep(ch: Char): String {
        return arabic101Map[ch] ?: ch.toString()
    }

    /**
     * Converts only newly inserted characters when [enabled] is true,
     * preserving existing text, Arabic IME characters, and backspace edits cleanly.
     */
    fun processInput(oldText: String, newText: String, enabled: Boolean): String {
        if (!enabled || newText.length <= oldText.length) return newText

        // Find common prefix
        var prefixLen = 0
        val minLen = minOf(oldText.length, newText.length)
        while (prefixLen < minLen && oldText[prefixLen] == newText[prefixLen]) {
            prefixLen++
        }

        // Find common suffix after prefix
        var suffixLen = 0
        while (
            suffixLen < (minLen - prefixLen) &&
            oldText[oldText.length - 1 - suffixLen] == newText[newText.length - 1 - suffixLen]
        ) {
            suffixLen++
        }

        val inserted = newText.substring(prefixLen, newText.length - suffixLen)
        val convertedInserted = buildString(inserted.length * 2) {
            inserted.forEach { ch -> append(convertCharOrKeep(ch)) }
        }

        return newText.substring(0, prefixLen) +
            convertedInserted +
            newText.substring(newText.length - suffixLen)
    }
}

val ArabicTextKeyboardOptions = KeyboardOptions(
    keyboardType = KeyboardType.Text,
    hintLocales = LocaleList("ar")
)

/**
 * Rich, RTL-first Arabic text field with built-in Arabic keyboard trigger,
 * optional Arabic-101 physical keyboard mapping, and clear button.
 */
@Composable
fun ArabicSmartTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    accentColor: Color,
    isVirtualKeyboardActive: Boolean,
    onToggleVirtualKeyboard: () -> Unit,
    autoArabicMapping: Boolean = true,
    testTagName: String = "",
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    OutlinedTextField(
        value = value,
        onValueChange = { incoming ->
            val processed = ArabicKeyboardConverter.processInput(
                oldText = value,
                newText = incoming,
                enabled = autoArabicMapping
            )
            onValueChange(processed)
        },
        label = { Text(label, fontWeight = FontWeight.SemiBold) },
        placeholder = {
            Text(
                text = placeholder,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            )
        },
        textStyle = LocalTextStyle.current.copy(
            textDirection = TextDirection.Rtl,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        ),
        keyboardOptions = ArabicTextKeyboardOptions,
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }
        },
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "مسح النص",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        keyboardController?.hide()
                        onToggleVirtualKeyboard()
                    },
                    modifier = Modifier.testTag("${testTagName}_arabic_kb_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isVirtualKeyboardActive) accentColor
                                else accentColor.copy(alpha = 0.14f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Keyboard,
                            contentDescription = "لوحة المفاتيح العربية المدمجة",
                            tint = if (isVirtualKeyboardActive) Color.White else accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentColor,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedLabelColor = accentColor,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTagName.isNotEmpty()) Modifier.testTag(testTagName) else Modifier)
    )
}

/**
 * Full-featured built-in Arabic on-screen keyboard so Arabic entry works effortlessly
 * even on English-only emulators or devices without an Arabic IME installed.
 */
@Composable
fun ArabicVirtualKeyboard(
    visible: Boolean,
    activeFieldLabel: String,
    accentColor: Color,
    onCharClick: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNumbersAndSymbols by remember { mutableStateOf(false) }

    val row1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د")
    val row2 = listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط")
    val row3 = listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ", "ذ")
    val hamzaStrip = listOf("أ", "إ", "آ", "أ.", "ال", ".", "-", "/")
    val numbersRow1 = listOf("١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "٠")
    val numbersRow2 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
        modifier = modifier
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 10.dp,
            shadowElevation = 14.dp,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("arabic_virtual_keyboard")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Keyboard Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Keyboard,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "لوحة عربية • $activeFieldLabel",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (showNumbersAndSymbols) accentColor else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showNumbersAndSymbols = !showNumbersAndSymbols }
                        ) {
                            Text(
                                text = if (showNumbersAndSymbols) "أ ب ج" else "١٢٣",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showNumbersAndSymbols) Color.White else accentColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onClear() }
                        ) {
                            Text(
                                text = "مسح",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Render keys in standard LTR visual order matching physical/Gboard Arabic layout
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Quick Hamza & Prefix Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            hamzaStrip.forEach { key ->
                                KeyboardKeyButton(
                                    label = key,
                                    containerColor = accentColor.copy(alpha = 0.14f),
                                    contentColor = accentColor,
                                    onClick = { onCharClick(key) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (showNumbersAndSymbols) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                numbersRow1.forEach { key ->
                                    KeyboardKeyButton(
                                        label = key,
                                        onClick = { onCharClick(key) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                numbersRow2.forEach { key ->
                                    KeyboardKeyButton(
                                        label = key,
                                        onClick = { onCharClick(key) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            // Row 1
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                row1.forEach { key ->
                                    KeyboardKeyButton(
                                        label = key,
                                        onClick = { onCharClick(key) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Row 2
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                row2.forEach { key ->
                                    KeyboardKeyButton(
                                        label = key,
                                        onClick = { onCharClick(key) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Row 3
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                row3.forEach { key ->
                                    KeyboardKeyButton(
                                        label = key,
                                        onClick = { onCharClick(key) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Action Row: Backspace | Spacebar | Done
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Done button
                            Button(
                                onClick = onDone,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(44.dp)
                                    .weight(1.3f)
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "تم",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تم", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }

                            // Spacebar
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 1.dp,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .height(44.dp)
                                    .weight(2.8f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onCharClick(" ") }
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.SpaceBar,
                                        contentDescription = "مسافة",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "مسافة",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Backspace
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .height(44.dp)
                                    .weight(1.3f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onBackspace() }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "حذف حرف",
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(20.dp)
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

@Composable
private fun KeyboardKeyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        shadowElevation = 1.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = if (label.length > 1) 13.sp else 16.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
