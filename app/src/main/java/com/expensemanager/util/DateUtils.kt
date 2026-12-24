package com.expensemanager.util

import java.time.LocalDate
import java.time.ZoneId

object DateUtils {
    fun startOfDay(date: LocalDate = LocalDate.now()): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    fun endOfDay(date: LocalDate = LocalDate.now()): Long =
        date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1
    fun startOfMonth(): Long =
        LocalDate.now().withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    fun startOfWeek(): Long {
        val today = LocalDate.now()
        return today.minusDays((today.dayOfWeek.value - 1).toLong())
            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}