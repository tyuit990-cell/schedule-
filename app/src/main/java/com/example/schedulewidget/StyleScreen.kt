package com.example.schedulewidget

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StyleScreen(style: WidgetStyle, onChange: (WidgetStyle) -> Unit) {
    val colors = listOf(0xFFB03A5B, 0xFF3A6BB0, 0xFF2E8B6A, 0xFF7B4FB8, 0xFFD98324, 0xFF2B2B33)
        .map { it.toInt() }
    var alpha by remember { mutableFloatStateOf(style.alpha) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Оформление виджета", style = MaterialTheme.typography.titleLarge)

        // превью
        Box(
            Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF1B1B2F), Color(0xFFE0A96D))))
                .padding(10.dp)
        ) {
            Box(
                Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp))
                    .background(Color(style.color).copy(alpha = alpha))
                    .padding(14.dp)
            ) {
                Column {
                    Text("СЕЙЧАС", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                    Text("➗ Алгебра", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("9:50 – 10:30", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("Цвет")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            colors.forEach { c ->
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Color(c))
                        .border(
                            if (c == style.color) 3.dp else 0.dp,
                            MaterialTheme.colorScheme.onBackground,
                            CircleShape
                        )
                        .clickable { onChange(style.copy(color = c)) }
                )
            }
        }

        Text("Прозрачность")
        Slider(
            value = alpha,
            onValueChange = { alpha = it },
            onValueChangeFinished = { onChange(style.copy(alpha = alpha)) },
            valueRange = 0.3f..1f
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Показывать кабинеты", Modifier.weight(1f))
            Switch(style.showRoom, { onChange(style.copy(showRoom = it)) })
        }

        Text(
            "Как добавить виджет: удерживай палец на рабочем столе → «Виджеты» → «Расписание». " +
                "Растяни его на 4×2, чтобы появился блок «Дальше».",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
