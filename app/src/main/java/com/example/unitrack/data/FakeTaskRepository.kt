package com.example.unitrack.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.unitrack.model.TaskItem
import com.example.unitrack.model.TaskStatus

object FakeTaskRepository {

    val defaultSubjects = listOf(
        "Базы данных",
        "Проектирование ИС",
        "Численные методы",
        "Программирование",
        "Мобильная разработка",
        "Алгоритмы",
        "Сети"
    )

    val tasks = mutableStateListOf<TaskItem>()
    var simulateNetworkError by mutableStateOf(false)

    private var nextId = 5

    init {
        resetDemoData()
    }

    fun getTaskById(id: Int): TaskItem? = tasks.find { it.id == id }

    fun addTask(
        title: String,
        subject: String,
        dueDateShort: String,
        dueDateFull: String,
        description: String
    ) {
        val newTask = TaskItem(
            id = nextId++,
            title = title.trim(),
            subject = subject.trim(),
            dueDateShort = dueDateShort.trim().ifEmpty { "Без срока" },
            dueDateFull = dueDateFull.trim().ifEmpty { "Не указан" },
            description = description.trim().ifEmpty { "Описание не добавлено." },
            status = TaskStatus.IN_PROGRESS
        )
        tasks.add(0, newTask)
    }

    fun markTaskAsDone(id: Int) {
        val index = tasks.indexOfFirst { it.id == id }
        if (index != -1) {
            tasks[index] = tasks[index].copy(status = TaskStatus.DONE)
        }
    }

    fun deleteTask(id: Int) {
        tasks.removeAll { it.id == id }
    }

    fun resetDemoData() {
        tasks.clear()
        tasks.addAll(
            listOf(
                TaskItem(
                    id = 1,
                    title = "Лабораторная №3",
                    subject = "Базы данных",
                    dueDateShort = "до 20 дек",
                    dueDateFull = "20 декабря",
                    description = "Выполнить задания 1–5 по теме «Нормализация». Оформить отчёт со схемой базы данных и загрузить его в личный кабинет.",
                    status = TaskStatus.IN_PROGRESS
                ),
                TaskItem(
                    id = 2,
                    title = "Курсовой проект",
                    subject = "Проектирование ИС",
                    dueDateShort = "до 25 дек",
                    dueDateFull = "25 декабря",
                    description = "Спроектировать архитектуру информационной системы, подготовить диаграммы вариантов использования и описание основных модулей.",
                    status = TaskStatus.IN_PROGRESS
                ),
                TaskItem(
                    id = 3,
                    title = "Реферат",
                    subject = "Численные методы",
                    dueDateShort = "до 10 дек",
                    dueDateFull = "10 декабря",
                    description = "Подготовить реферат о методах решения нелинейных уравнений: методе половинного деления, методе Ньютона и методе хорд.",
                    status = TaskStatus.DONE
                ),
                TaskItem(
                    id = 4,
                    title = "Практика №5",
                    subject = "Программирование",
                    dueDateShort = "до 5 дек",
                    dueDateFull = "5 декабря",
                    description = "Реализовать обработку коллекций, фильтрацию и сортировку данных, оформить отчёт с результатами тестирования.",
                    status = TaskStatus.DONE
                )
            )
        )
        nextId = 5
    }
}