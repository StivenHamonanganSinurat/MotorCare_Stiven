package com.motorcare.app.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {

    private val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    private val fullFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
    private val monthYearFormat = SimpleDateFormat("MMM yyyy", Locale("id", "ID"))
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID"))
    private val backupFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())

    fun Long.toDisplayDate(): String = displayFormat.format(Date(this))

    fun Long.toFullDate(): String = fullFormat.format(Date(this))

    fun Long.toMonthYear(): String = monthYearFormat.format(Date(this))

    fun Long.toDateTime(): String = dateTimeFormat.format(Date(this))

    fun Long.toBackupFormat(): String = backupFormat.format(Date(this))

    fun Long.daysUntil(): Long {
        val diff = this - System.currentTimeMillis()
        return diff / (1000 * 60 * 60 * 24)
    }

    fun Long.isExpired(): Boolean = this < System.currentTimeMillis()

    fun Long.isPastDue(): Boolean = this < System.currentTimeMillis()

    fun startOfMonth(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun endOfMonth(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun addMonths(date: Long, months: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = date
        cal.add(Calendar.MONTH, months)
        return cal.timeInMillis
    }

    fun todayMillis(): Long = System.currentTimeMillis()

    fun nDaysFromNow(days: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return cal.timeInMillis
    }
}
