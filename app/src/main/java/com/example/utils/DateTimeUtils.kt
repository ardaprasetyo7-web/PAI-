package com.example.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeUtils {
    private val indonesianLocale = Locale("id", "ID")
    private val isoDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
    private val shortTimeFormat = SimpleDateFormat("HH:mm", Locale.US)
    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", indonesianLocale)
    private val fullDateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", indonesianLocale)
    private val monthYearFormat = SimpleDateFormat("MMMM yyyy", indonesianLocale)

    fun todayIso(): String = isoDateFormat.format(Date())

    fun nowTime(): String = timeFormat.format(Date())

    fun nowShortTime(): String = shortTimeFormat.format(Date())

    fun formatDisplayDate(isoDate: String): String {
        return try {
            val date = isoDateFormat.parse(isoDate) ?: return isoDate
            displayDateFormat.format(date)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatFullDate(isoDate: String): String {
        return try {
            val date = isoDateFormat.parse(isoDate) ?: return isoDate
            fullDateFormat.format(date)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatMonthYear(isoDate: String): String {
        return try {
            val date = isoDateFormat.parse(isoDate) ?: return isoDate
            monthYearFormat.format(date)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun daysAgoIso(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return isoDateFormat.format(cal.time)
    }

    fun startOfMonthIso(): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return isoDateFormat.format(cal.time)
    }

    fun startOfWeekIso(): String {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        return isoDateFormat.format(cal.time)
    }

    fun todayIndonesianDayName(): String {
        val cal = Calendar.getInstance()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Senin"
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jumat"
            Calendar.SATURDAY -> "Sabtu"
            else -> "Senin"
        }
    }

    fun timestampFileSuffix(): String {
        return SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    }
}
