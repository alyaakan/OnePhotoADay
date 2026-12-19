package com.ctis487.onephoto.util

/*
 * Streak calculation (current streak and best streak). Our own logic, tested in StreakHelperTest.
 */

object StreakHelper {

    // Number of days in a row that have a photo, ending today.
    // If today has no photo yet, the streak still counts until yesterday
    // (the user has the rest of the day to keep it).
    fun currentStreak(dates: List<String>, today: String): Int {
        val set = dates.toSet()
        var day = if (today in set) today else DateUtil.addDays(today, -1)
        var count = 0
        while (day in set) {
            count++
            day = DateUtil.addDays(day, -1)
        }
        return count
    }

    // Longest run of consecutive days ever. dates must be sorted ascending.
    fun bestStreak(dates: List<String>): Int {
        var best = 0
        var run = 0
        var previous = ""
        for (date in dates) {
            run = if (previous != "" && DateUtil.addDays(previous, 1) == date) run + 1 else 1
            if (run > best) best = run
            previous = date
        }
        return best
    }
}
