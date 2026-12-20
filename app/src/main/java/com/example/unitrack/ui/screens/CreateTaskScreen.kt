package com.example.unitrack.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unitrack.UniTrackColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    subjects: List<String>,
    onBack: () -> Unit,
    onSave: (
        title: String,
        subject: String,
        dueDateShort: String,
        dueDateFull: String,
        description: String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("") }
    var subjectMenuExpanded by remember { mutableStateOf(false) }

    var dueDateInput by remember { mutableStateOf("") }
    var pickedShortDate by remember { mutableStateOf<String?>(null) }
    var pickedFullDate by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    var description by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf(false) }
    var subjectError by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        unfocusedBorderColor = UniTrackColors.Outline,
        focusedBorderColor = UniTrackColors.Primary,
        unfocusedPlaceholderColor = UniTrackColors.TextSecondary,
        focusedPlaceholderColor = UniTrackColors.TextSecondary
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val (shortText, fullText) = formatSelectedDate(millis)
                        pickedShortDate = shortText
                        pickedFullDate = fullText
                        dueDateInput = fullText
                    }
                    showDatePicker = false
                }) {
                    Text("Выбрать")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Отмена")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        containerColor = UniTrackColors.Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Новая задача",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Normal,
                        color = UniTrackColors.TextPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Закрыть",
                            tint = UniTrackColors.TextPrimary
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(color = Color.White) {
                Button(
                    onClick = {
                        titleError = title.isBlank()
                        subjectError = selectedSubject.isBlank()
                        if (!titleError && !subjectError) {
                            val trimmedInput = dueDateInput.trim()
                            val shortDate = pickedShortDate ?: when {
                                trimmedInput.isEmpty() -> "Без срока"
                                trimmedInput.startsWith("до ", ignoreCase = true) -> trimmedInput
                                else -> "до $trimmedInput"
                            }
                            val fullDate = pickedFullDate ?: trimmedInput.ifEmpty { "Не указан" }
                            onSave(title, selectedSubject, shortDate, fullDate, description)
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UniTrackColors.Primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .height(54.dp)
                ) {
                    Text(
                        text = "Сохранить",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (titleError) titleError = false
                },
                placeholder = { Text("Название задачи") },
                isError = titleError,
                supportingText = if (titleError) {
                    { Text("Введите название задачи") }
                } else {
                    null
                },
                singleLine = true,
                shape = RoundedCornerShape(6.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedSubject,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Предмет") },
                    isError = subjectError,
                    supportingText = if (subjectError) {
                        { Text("Выберите предмет") }
                    } else {
                        null
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = if (subjectMenuExpanded) {
                                Icons.Default.KeyboardArrowUp
                            } else {
                                Icons.Default.KeyboardArrowDown
                            },
                            contentDescription = null,
                            tint = UniTrackColors.TextSecondary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { subjectMenuExpanded = true }
                )
                DropdownMenu(
                    expanded = subjectMenuExpanded,
                    onDismissRequest = { subjectMenuExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.92f)
                ) {
                    subjects.forEach { subject ->
                        DropdownMenuItem(
                            text = { Text(subject) },
                            onClick = {
                                selectedSubject = subject
                                subjectError = false
                                subjectMenuExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = dueDateInput,
                onValueChange = {
                    dueDateInput = it
                    pickedShortDate = null
                    pickedFullDate = null
                },
                placeholder = { Text("Срок сдачи") },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = "Выбрать дату",
                            tint = UniTrackColors.TextSecondary
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(6.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = { Text("Описание") },
                minLines = 5,
                maxLines = 8,
                shape = RoundedCornerShape(6.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun formatSelectedDate(millis: Long): Pair<String, String> {
    val utc = TimeZone.getTimeZone("UTC")
    val ru = Locale.forLanguageTag("ru")
    val shortFmt = SimpleDateFormat("d MMM", ru).apply { timeZone = utc }
    val fullFmt = SimpleDateFormat("d MMMM", ru).apply { timeZone = utc }
    val date = Date(millis)
    val shortText = "до " + shortFmt.format(date).replace(".", "")
    val fullText = fullFmt.format(date)
    return shortText to fullText
}