package com.example.unitrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.unitrack.data.FakeTaskRepository
import com.example.unitrack.model.AppScreen
import com.example.unitrack.model.TaskFilter
import com.example.unitrack.model.TaskStatus
import com.example.unitrack.ui.screens.CreateTaskScreen
import com.example.unitrack.ui.screens.ProfileScreen
import com.example.unitrack.ui.screens.TaskDetailScreen
import com.example.unitrack.ui.screens.TasksScreen

object UniTrackColors {
    val Primary = Color(0xFF6750A4)
    val PrimaryContainer = Color(0xFFE2D0F0)
    val OnPrimaryContainer = Color(0xFF211635)

    val Background = Color.White
    val CardSurface = Color(0xFFF7F0F9)
    val CardBorder = Color(0xFFD8CFE0)
    val BottomBarSurface = Color(0xFFF5EBF5)

    val Outline = Color(0xFFCCC4D2)
    val ButtonOutline = Color(0xFFB3ABB9)
    val Divider = Color(0xFFD5CFD9)

    val TextPrimary = Color(0xFF1A181D)
    val TextSecondary = Color(0xFF5C5763)

    val StatusInProgressBg = Color(0xFFFCE8B2)
    val StatusInProgressText = Color(0xFF2B220A)
    val StatusDoneBg = Color(0xFFC8F0D2)
    val StatusDoneText = Color(0xFF14311B)

    val DisabledButton = Color(0xFFE4D3F0)
    val DisabledButtonText = Color(0xFF81768A)

    val EmptyCircleBg = Color(0xFFF7EEF9)
    val ErrorCircleBg = Color(0xFFF8E3E3)
    val ErrorRed = Color(0xFFB3261E)
}

private val UniTrackColorScheme = lightColorScheme(
    primary = UniTrackColors.Primary,
    onPrimary = Color.White,
    primaryContainer = UniTrackColors.PrimaryContainer,
    onPrimaryContainer = UniTrackColors.OnPrimaryContainer,
    background = UniTrackColors.Background,
    surface = Color.White,
    onBackground = UniTrackColors.TextPrimary,
    onSurface = UniTrackColors.TextPrimary,
    onSurfaceVariant = UniTrackColors.TextSecondary,
    outline = UniTrackColors.Outline,
    error = UniTrackColors.ErrorRed
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = UniTrackColorScheme) {
                UniTrackApp()
            }
        }
    }
}

@Composable
private fun UniTrackApp() {
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Tasks) }
    var activeFilter by remember { mutableStateOf(TaskFilter.ALL) }

    BackHandler(enabled = currentScreen != AppScreen.Tasks) {
        currentScreen = AppScreen.Tasks
    }

    val showBottomBar = currentScreen is AppScreen.Tasks || currentScreen is AppScreen.Profile

    if (showBottomBar) {
        Scaffold(
            containerColor = UniTrackColors.Background,
            bottomBar = {
                NavigationBar(containerColor = UniTrackColors.BottomBarSurface) {
                    val navItemColors = NavigationBarItemDefaults.colors(
                        indicatorColor = UniTrackColors.PrimaryContainer,
                        selectedIconColor = UniTrackColors.TextPrimary,
                        selectedTextColor = UniTrackColors.TextPrimary,
                        unselectedIconColor = UniTrackColors.TextSecondary,
                        unselectedTextColor = UniTrackColors.TextSecondary
                    )
                    NavigationBarItem(
                        selected = currentScreen is AppScreen.Tasks,
                        onClick = { currentScreen = AppScreen.Tasks },
                        icon = { Icon(Icons.Outlined.AssignmentTurnedIn, contentDescription = null) },
                        label = { Text("Задачи") },
                        colors = navItemColors
                    )
                    NavigationBarItem(
                        selected = currentScreen is AppScreen.Profile,
                        onClick = { currentScreen = AppScreen.Profile },
                        icon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        label = { Text("Профиль") },
                        colors = navItemColors
                    )
                }
            }
        ) { innerPadding ->
            val bottomModifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())

            when (currentScreen) {
                is AppScreen.Tasks -> {
                    TasksScreen(
                        tasks = FakeTaskRepository.tasks,
                        selectedFilter = activeFilter,
                        onFilterChange = { activeFilter = it },
                        isError = FakeTaskRepository.simulateNetworkError,
                        onRetry = { FakeTaskRepository.simulateNetworkError = false },
                        onTaskClick = { id -> currentScreen = AppScreen.TaskDetail(id) },
                        onCreateClick = { currentScreen = AppScreen.CreateTask },
                        modifier = bottomModifier
                    )
                }

                is AppScreen.Profile -> {
                    val total = FakeTaskRepository.tasks.size
                    val done = FakeTaskRepository.tasks.count { it.status == TaskStatus.DONE }

                    ProfileScreen(
                        totalTasks = total,
                        doneTasks = done,
                        simulateError = FakeTaskRepository.simulateNetworkError,
                        onSimulateErrorChange = { enabled ->
                            FakeTaskRepository.simulateNetworkError = enabled
                            if (enabled) {
                                currentScreen = AppScreen.Tasks
                            }
                        },
                        modifier = bottomModifier
                    )
                }

                else -> Unit
            }
        }
    } else {
        when (val screen = currentScreen) {
            is AppScreen.TaskDetail -> {
                val task = FakeTaskRepository.getTaskById(screen.taskId)
                if (task == null) {
                    LaunchedEffect(Unit) { currentScreen = AppScreen.Tasks }
                } else {
                    TaskDetailScreen(
                        task = task,
                        onBack = { currentScreen = AppScreen.Tasks },
                        onMarkDone = {
                            FakeTaskRepository.markTaskAsDone(task.id)
                        },
                        onDelete = {
                            FakeTaskRepository.deleteTask(task.id)
                            currentScreen = AppScreen.Tasks
                        }
                    )
                }
            }

            is AppScreen.CreateTask -> {
                CreateTaskScreen(
                    subjects = FakeTaskRepository.defaultSubjects,
                    onBack = { currentScreen = AppScreen.Tasks },
                    onSave = { title, subject, dueDateShort, dueDateFull, description ->
                        FakeTaskRepository.addTask(
                            title = title,
                            subject = subject,
                            dueDateShort = dueDateShort,
                            dueDateFull = dueDateFull,
                            description = description
                        )
                        FakeTaskRepository.simulateNetworkError = false
                        activeFilter = TaskFilter.ALL
                        currentScreen = AppScreen.Tasks
                    }
                )
            }

            else -> Unit
        }
    }
}