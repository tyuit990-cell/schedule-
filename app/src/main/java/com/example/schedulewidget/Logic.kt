package com.example.schedulewidget

import java.time.LocalDateTime

data class UiState(
    val label: String,       // СЕЙЧАС / СКОРО / СЕГОДНЯ
    val main: Lesson?,       // главный урок (идёт сейчас или ближайший)
    val pill: Lesson?,       // «Следующий: ...»
    val list: List<Lesson>   // блок «Дальше»
)

fun computeState(lessons: List<Lesson>, now: LocalDateTime): UiState {
    val nowMin = now.hour * 60 + now.minute
    val today = lessons.filter { it.day == now.dayOfWeek.value }.sortedBy { it.startMin }
    val current = today.firstOrNull { nowMin >= it.startMin && nowMin < it.endMin }
    val upcoming = today.filter { it.startMin > nowMin }
    val main = current ?: upcoming.firstOrNull()
    val rest = if (current != null) upcoming else upcoming.drop(1)
    val label = when {
        current != null -> "СЕЙЧАС"
        main != null -> "СКОРО"
        else -> "СЕГОДНЯ"
    }
    return UiState(label, main, rest.firstOrNull(), rest.drop(1).take(3))
}
