package com.example.unitrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unitrack.UniTrackColors
import com.example.unitrack.model.TaskFilter
import com.example.unitrack.model.TaskItem
import com.example.unitrack.model.TaskStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    tasks: List<TaskItem>,
    selectedFilter: TaskFilter,
    onFilterChange: (TaskFilter) -> Unit,
    isError: Boolean,
    onRetry: () -> Unit,
    onTaskClick: (Int) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isSearchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isRetrying by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val filteredTasks = tasks.filter { task ->
        val matchesStatus = when (selectedFilter) {
            TaskFilter.ALL -> true
            TaskFilter.IN_PROGRESS -> task.status == TaskStatus.IN_PROGRESS
            TaskFilter.DONE -> task.status == TaskStatus.DONE
        }
        val query = searchQuery.trim()
        val matchesQuery = query.isEmpty() ||
                task.title.contains(query, ignoreCase = true) ||
                task.subject.contains(query, ignoreCase = true)
        matchesStatus && matchesQuery
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UniTrackColors.Background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = {
                    Text(
                        text = "Мои задачи",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Normal,
                        color = UniTrackColors.TextPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                actions = {
                    IconButton(onClick = {
                        isSearchOpen = !isSearchOpen
                        if (!isSearchOpen) searchQuery = ""
                    }) {
                        Icon(
                            imageVector = if (isSearchOpen) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Поиск",
                            tint = UniTrackColors.TextSecondary
                        )
                    }
                }
            )

            if (isSearchOpen) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    placeholder = { Text("Поиск по названию или предмету") },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = UniTrackColors.Outline,
                        focusedBorderColor = UniTrackColors.Primary
                    ),
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Очистить")
                            }
                        }
                    }
                )
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TaskFilter.entries) { filter ->
                    val isSelected = selectedFilter == filter
                    Surface(
                        onClick = { onFilterChange(filter) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) UniTrackColors.PrimaryContainer else Color.White,
                        border = if (isSelected) null else BorderStroke(1.dp, UniTrackColors.Outline)
                    ) {
                        Text(
                            text = filter.label,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) {
                                UniTrackColors.TextPrimary
                            } else {
                                UniTrackColors.TextSecondary
                            },
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                        )
                    }
                }
            }

            when {
                isRetrying -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = UniTrackColors.Primary)
                    }
                }

                isError -> {
                    ErrorState(
                        onRetry = {
                            scope.launch {
                                isRetrying = true
                                delay(500)
                                onRetry()
                                isRetrying = false
                            }
                        }
                    )
                }

                filteredTasks.isEmpty() -> {
                    EmptyState(
                        onResetFilters = {
                            searchQuery = ""
                            isSearchOpen = false
                            onFilterChange(TaskFilter.ALL)
                        }
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredTasks, key = { it.id }) { task ->
                            TaskCard(
                                task = task,
                                onClick = { onTaskClick(task.id) }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onCreateClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            containerColor = UniTrackColors.PrimaryContainer,
            contentColor = UniTrackColors.OnPrimaryContainer,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 0.dp,
                pressedElevation = 2.dp
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = "Добавить задачу")
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskItem,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = UniTrackColors.CardSurface,
        border = BorderStroke(1.dp, UniTrackColors.CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.title,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = UniTrackColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                StatusBadge(status = task.status)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = task.subject,
                style = MaterialTheme.typography.bodyMedium,
                color = UniTrackColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = UniTrackColors.TextSecondary
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = task.dueDateShort,
                    style = MaterialTheme.typography.bodySmall,
                    color = UniTrackColors.TextSecondary
                )
            }
        }
    }
}

@Composable
fun StatusBadge(status: TaskStatus) {
    val bgColor = if (status == TaskStatus.DONE) {
        UniTrackColors.StatusDoneBg
    } else {
        UniTrackColors.StatusInProgressBg
    }
    val textColor = if (status == TaskStatus.DONE) {
        UniTrackColors.StatusDoneText
    } else {
        UniTrackColors.StatusInProgressText
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status.label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun EmptyState(onResetFilters: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .padding(bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(108.dp)
                .clip(CircleShape)
                .background(UniTrackColors.EmptyCircleBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = UniTrackColors.Primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Задач пока нет",
            fontSize = 22.sp,
            fontWeight = FontWeight.Normal,
            color = UniTrackColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Нажмите +, чтобы добавить первую задачу",
            style = MaterialTheme.typography.bodyMedium,
            color = UniTrackColors.TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onResetFilters,
            shape = CircleShape,
            border = BorderStroke(1.dp, UniTrackColors.ButtonOutline),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = UniTrackColors.Primary
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text("Сбросить фильтры")
        }
    }
}

@Composable
private fun ErrorState(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .padding(bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(108.dp)
                .clip(CircleShape)
                .background(UniTrackColors.ErrorCircleBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Error,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = UniTrackColors.ErrorRed
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Не удалось загрузить данные",
            fontSize = 22.sp,
            fontWeight = FontWeight.Normal,
            color = UniTrackColors.TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Проверьте подключение и попробуйте снова",
            style = MaterialTheme.typography.bodyMedium,
            color = UniTrackColors.TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRetry,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = UniTrackColors.Primary,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 40.dp, vertical = 12.dp)
        ) {
            Text("Повторить")
        }
    }
}