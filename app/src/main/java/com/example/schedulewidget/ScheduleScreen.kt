package com.example.schedulewidget

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Composable
fun ScheduleScreen(lessons: List<Lesson>, onChange: (List<Lesson>) -> Unit) {
    var day by remember { mutableIntStateOf(LocalDate.now().dayOfWeek.value) }
    var editing by remember { mutableStateOf<Lesson?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScrollableTabRow(selectedTabIndex = day - 1, edgePadding = 8.dp) {
                DAY_NAMES.forEachIndexed { i, d ->
                    Tab(selected = day == i + 1, onClick = { day = i + 1 }, text = { Text(d) })
                }
            }
            val list = lessons.filter { it.day == day }.sortedBy { it.startMin }
            if (list.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("В этот день уроков нет.\nНажми «+», чтобы добавить")
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(list, key = { it.id }) { l ->
                        LessonCard(
                            l,
                            onEdit = { editing = l; showDialog = true },
                            onDelete = { onChange(lessons.filter { it.id != l.id }) }
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { editing = null; showDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Добавить урок") }
    }

    if (showDialog) {
        val e = editing
        LessonDialog(
            initial = e,
            defaultDay = day,
            onDismiss = { showDialog = false },
            onSave = { name, room, emoji, days, start, end ->
                val base = lessons.filter { it.id != e?.id }
                val now = System.currentTimeMillis()
                val added = days.sorted().mapIndexed { i, d ->
                    Lesson(now + i, name, room, emoji, d, start, end)
                }
                onChange(base + added)
                showDialog = false
            }
        )
    }
}

@Composable
private fun LessonCard(l: Lesson, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(l.emoji, fontSize = 28.sp)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(l.name, style = MaterialTheme.typography.titleMedium)
                val room = if (l.room.isNotBlank()) " · каб. ${l.room}" else ""
                Text("${fmt(l.startMin)} – ${fmt(l.endMin)}$room")
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Изменить") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Удалить") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonDialog(
    initial: Lesson?,
    defaultDay: Int,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Set<Int>, Int, Int) -> Unit
) {
    val ctx = LocalContext.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var room by remember { mutableStateOf(initial?.room ?: "") }
    var emoji by remember { mutableStateOf(initial?.emoji ?: "📚") }
    var start by remember { mutableIntStateOf(initial?.startMin ?: (8 * 60 + 30)) }
    var end by remember { mutableIntStateOf(initial?.endMin ?: (9 * 60 + 10)) }
    var days by remember { mutableStateOf(setOf(initial?.day ?: defaultDay)) }

    fun pick(cur: Int, set: (Int) -> Unit) {
        TimePickerDialog(ctx, { _, h, m -> set(h * 60 + m) }, cur / 60, cur % 60, true).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новый урок" else "Изменить урок") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Предмет") }, singleLine = true)
                OutlinedTextField(room, { room = it }, label = { Text("Кабинет") }, singleLine = true)
                OutlinedTextField(emoji, { emoji = it }, label = { Text("Эмодзи") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        pick(start) { start = it; if (end <= start) end = start + 40 }
                    }) { Text("С ${fmt(start)}") }
                    OutlinedButton(onClick = { pick(end) { end = it } }) { Text("До ${fmt(end)}") }
                }
                Text("Дни недели")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DAY_NAMES.forEachIndexed { i, d ->
                        val n = i + 1
                        FilterChip(
                            selected = n in days,
                            onClick = { days = if (n in days) days - n else days + n },
                            label = { Text(d) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && days.isNotEmpty() && end > start,
                onClick = { onSave(name.trim(), room.trim(), emoji.ifBlank { "📚" }, days, start, end) }
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
