package com.consolelauncher.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {

    private val clock = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val fullDate = SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", Locale.getDefault())
    private val shortDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    fun clockTime(date: Date = Date()): String = clock.format(date)

    fun lastAccess(timestamp: Long): String =
        fullDate.format(Date(timestamp))

    fun shortDate(timestamp: Long): String =
        shortDate.format(Date(timestamp))

    /** Texto relativo curto para o último acesso, sempre derivado de um epoch real. */
    fun relativeAccess(timestamp: Long): String {
        val diff = System.currentTimeMillis() - timestamp
        val minutes = diff / 60_000
        val hours = diff / 3_600_000
        val days = diff / 86_400_000
        return when {
            diff < 0 -> fullDate.format(Date(timestamp))
            minutes < 1 -> "agora mesmo"
            minutes < 60 -> "há $minutes min"
            hours < 24 -> "há $hours h"
            days == 1L -> "ontem"
            days < 30 -> "há $days dias"
            else -> shortDate.format(Date(timestamp))
        }
    }
}
