package com.example.schedulewidget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Lesson(
    val id: Long,
    val name: String,
    val room: String,
    val emoji: String,
    val day: Int,        // 1 = Пн ... 7 = Вс
    val startMin: Int,   // минуты от полуночи
    val endMin: Int
)

data class WidgetStyle(val color: Int, val alpha: Float, val showRoom: Boolean)

val DAY_NAMES = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

fun fmt(min: Int): String = "${min / 60}:${(min % 60).toString().padStart(2, '0')}"

object Store {
    private fun prefs(c: Context) = c.getSharedPreferences("schedule", Context.MODE_PRIVATE)

    fun loadLessons(c: Context): List<Lesson> {
        val arr = JSONArray(prefs(c).getString("lessons", "[]") ?: "[]")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Lesson(
                id = o.getLong("id"),
                name = o.getString("name"),
                room = o.optString("room", ""),
                emoji = o.optString("emoji", "📚"),
                day = o.getInt("day"),
                startMin = o.getInt("start"),
                endMin = o.getInt("end")
            )
        }
    }

    fun saveLessons(c: Context, list: List<Lesson>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("name", it.name)
                    .put("room", it.room)
                    .put("emoji", it.emoji)
                    .put("day", it.day)
                    .put("start", it.startMin)
                    .put("end", it.endMin)
            )
        }
        prefs(c).edit().putString("lessons", arr.toString()).apply()
    }

    fun loadStyle(c: Context): WidgetStyle {
        val p = prefs(c)
        return WidgetStyle(
            color = p.getInt("color", 0xFFB03A5B.toInt()),
            alpha = p.getFloat("alpha", 0.85f),
            showRoom = p.getBoolean("showRoom", true)
        )
    }

    fun saveStyle(c: Context, s: WidgetStyle) {
        prefs(c).edit()
            .putInt("color", s.color)
            .putFloat("alpha", s.alpha)
            .putBoolean("showRoom", s.showRoom)
            .apply()
    }
}
