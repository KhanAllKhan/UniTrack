package com.example.unitrack.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unitrack.UniTrackColors
import com.example.unitrack.model.TaskItem
import com.example.unitrack.model.TaskStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    task: TaskItem,
    onBack: () -> Unit,
    onMarkDone: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val isInProgress = task.status == TaskStatus.IN_PROGRESS

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить задачу?") },
            text = { Text("Задача «${task.title}» будет удалена из списка.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete()
                }) {
                    Text("Удалить", color = UniTrackColors.ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    Scaffold(
        containerColor = UniTrackColors.Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Детали задачи",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Normal,
                        color = UniTrackColors.TextPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = UniTrackColors.TextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Удалить задачу",
                            tint = UniTrackColors.TextPrimary
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(color = Color.White) {
                Button(
                    onClick = onMarkDone,
                    enabled = isInProgress,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UniTrackColors.Primary,
                        contentColor = Color.White,
                        disabledContainerColor = UniTrackColors.DisabledButton,
                        disabledContentColor = UniTrackColors.DisabledButtonText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .height(54.dp)
                ) {
                    Text(
                        text = if (isInProgress) "Отметить как сдано" else "Сдано",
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
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = task.title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium,
                color = UniTrackColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = UniTrackColors.PrimaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = task.subject,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = UniTrackColors.TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = UniTrackColors.TextSecondary
                )
                Spacer(modifier = Modifier.size(16.dp))
                Column {
                    Text(
                        text = "Срок сдачи",
                        style = MaterialTheme.typography.bodySmall,
                        color = UniTrackColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = task.dueDateFull,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = UniTrackColors.TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = UniTrackColors.TextSecondary
                )
                Spacer(modifier = Modifier.size(16.dp))
                Column {
                    Text(
                        text = "Статус",
                        style = MaterialTheme.typography.bodySmall,
                        color = UniTrackColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    StatusBadge(status = task.status)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = UniTrackColors.Divider)
            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Описание",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = UniTrackColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = task.description,
                style = MaterialTheme.typography.bodyLarge,
                color = UniTrackColors.TextSecondary
            )
        }
    }
}