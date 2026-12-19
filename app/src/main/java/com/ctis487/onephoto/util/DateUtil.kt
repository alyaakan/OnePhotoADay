package com.ctis487.onephoto.util

/*
 * Date helpers using java.util.Calendar and SimpleDateFormat (standard Java). Our own code.
 */

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
//AI, app her günün fotosunu Room'a kaydediyor, date'i primary key alarak
//bize ne sağlıyors -> one day can only have one row (tek fotopraf güne özelliği)

// All dates are stored as "yyyy-MM-dd" strings, so they sort correctly in SQL.
object DateUtil {
    private val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun toKey(calendar: Calendar): String = keyFormat.format(calendar.time)

    fun today(): String = toKey(Calendar.getInstance())

    fun toCalendar(key: String): Calendar {
        val cal = Calendar.getInstance()
        cal.time = keyFormat.parse(key)!!
        return cal
    }

    // "2026-12-19" -> "2026-12-18"
    fun addDays(key: String, days: Int): String {
        val cal = toCalendar(key)
        cal.add(Calendar.DAY_OF_MONTH, days)
        return toKey(cal)
    }

    // "Saturday, 19 December 2026"
    fun pretty(key: String): String =
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(toCalendar(key).time)

    // "December 2026"
    fun monthTitle(calendar: Calendar): String =
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)
}
