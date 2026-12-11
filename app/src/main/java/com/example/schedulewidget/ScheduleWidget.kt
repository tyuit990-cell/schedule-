package com.example.schedulewidget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private val SMALL = DpSize(160.dp, 110.dp)
private val LARGE = DpSize(250.dp, 110.dp)

class ScheduleWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(SMALL, LARGE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val lessons = Store.loadLessons(context)
        val style = Store.loadStyle(context)
        val state = computeState(lessons, LocalDateTime.now())
        provideContent { WidgetContent(state, style) }
    }
}

@Composable
private fun WidgetContent(s: UiState, style: WidgetStyle) {
    val wide = LocalSize.current.width >= 250.dp
    val context = LocalContext.current
    val white = ColorProvider(Color.White)
    val soft = ColorProvider(Color.White.copy(alpha = 0.7f))
    val main = s.main
    val pill = s.pill

    // внешний «стеклянный» контур
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color.White.copy(alpha = 0.45f)))
            .cornerRadius(26.dp)
            .padding(1.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(Color(style.color).copy(alpha = style.alpha)))
                .cornerRadius(25.dp)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ЛЕВЫЙ БЛОК
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    s.label,
                    style = TextStyle(color = soft, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                )
                if (main != null) {
                    Spacer(GlanceModifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(main.emoji, style = TextStyle(fontSize = 26.sp))
                        Spacer(GlanceModifier.width(8.dp))
                        Column {
                            Text(
                                main.name,
                                maxLines = 1,
                                style = TextStyle(color = white, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            )
                            if (style.showRoom && main.room.isNotBlank()) {
                                Text(
                                    "каб. ${main.room}",
                                    maxLines = 1,
                                    style = TextStyle(color = soft, fontSize = 12.sp)
                                )
                            }
                        }
                    }
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        "${fmt(main.startMin)} – ${fmt(main.endMin)}",
                        maxLines = 1,
                        style = TextStyle(color = white, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    )
                    if (wide && pill != null) {
                        Spacer(GlanceModifier.height(6.dp))
                        Box(
                            modifier = GlanceModifier
                                .background(ColorProvider(Color.Black.copy(alpha = 0.25f)))
                                .cornerRadius(12.dp)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "Следующий: ${pill.emoji} ${pill.name} · ${fmt(pill.startMin)}",
                                maxLines = 1,
                                style = TextStyle(color = white, fontSize = 11.sp)
                            )
                        }
                    }
                } else {
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        "Уроки на сегодня закончились 🎉",
                        style = TextStyle(color = white, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }

            // ПРАВЫЙ БЛОК «ДАЛЬШЕ»
            if (wide) {
                Spacer(GlanceModifier.width(10.dp))
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight()
                        .background(ColorProvider(Color.White.copy(alpha = 0.14f)))
                        .cornerRadius(18.dp)
                        .padding(10.dp)
                ) {
                    Text(
                        "ДАЛЬШЕ",
                        style = TextStyle(color = soft, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    )
                    Spacer(GlanceModifier.height(4.dp))
                    if (s.list.isEmpty()) {
                        Text("Больше ничего", style = TextStyle(color = soft, fontSize = 12.sp))
                    } else {
                        s.list.forEach { l ->
                            Text(
                                "${l.emoji} ${l.name}",
                                maxLines = 1,
                                style = TextStyle(color = white, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            )
                            val sub = if (style.showRoom && l.room.isNotBlank())
                                "${fmt(l.startMin)} · каб. ${l.room}" else fmt(l.startMin)
                            Text(sub, maxLines = 1, style = TextStyle(color = soft, fontSize = 11.sp))
                            Spacer(GlanceModifier.height(3.dp))
                        }
                    }
                }
            }
        }
    }
}

class ScheduleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ScheduleWidget()

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        WidgetScheduler.schedule(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetScheduler.schedule(context)
    }
}

/** Срабатывает в момент начала/конца урока и обновляет виджет. */
class ScheduleAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                ScheduleWidget().updateAll(context)
                WidgetScheduler.schedule(context)
            } finally {
                pending.finish()
            }
        }
    }
}

object WidgetScheduler {
    fun schedule(context: Context) {
        val now = LocalDateTime.now()
        val nowMin = now.hour * 60 + now.minute
        val points = Store.loadLessons(context)
            .filter { it.day == now.dayOfWeek.value }
            .flatMap { listOf(it.startMin, it.endMin) }
            .filter { it > nowMin }
        val nextMin = points.minOrNull() ?: (24 * 60) // иначе — полночь
        val trigger = now.toLocalDate().atStartOfDay()
            .plusMinutes(nextMin.toLong())
            .atZone(ZoneId.systemDefault())
            .toInstant().toEpochMilli() + 1000

        val pi = PendingIntent.getBroadcast(
            context, 0,
            Intent(context, ScheduleAlarmReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setAndAllowWhileIdle(AlarmManager.RTC, trigger, pi)
    }
}
