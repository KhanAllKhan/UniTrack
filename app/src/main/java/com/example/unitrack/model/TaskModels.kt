package com.example.unitrack.model

enum class TaskStatus(val label: String) {
    IN_PROGRESS("В работе"),
    DONE("Сдано")
}

enum class TaskFilter(val label: String) {
    ALL("Все"),
    IN_PROGRESS("В работе"),
    DONE("Сдано")
}

data class TaskItem(
    val id: Int,
    val title: String,
    val subject: String,
    val dueDateShort: String,
    val dueDateFull: String,
    val description: String,
    val status: TaskStatus = TaskStatus.IN_PROGRESS
)

sealed interface AppScreen {
    data object Tasks : AppScreen
    data object Profile : AppScreen
    data class TaskDetail(val taskId: Int) : AppScreen
    data object CreateTask : AppScreen
}