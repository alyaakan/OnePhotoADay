package com.ctis487.onephoto.model

/*
 * Helper class for one calendar cell (not saved in Room). Our own code.
 */

// One cell in the calendar grid (NOT a Room table).
// date == "" means an empty padding cell before the 1st of the month.
data class CalendarDay(
    //AI no example at class
    val date: String,
    val dayNumber: Int,
    val entry: Entry?,
    val isToday: Boolean,
    val isFuture: Boolean
)
