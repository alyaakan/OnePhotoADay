package com.ctis487.onephoto

import com.ctis487.onephoto.model.Badge
import com.ctis487.onephoto.util.DateUtil
import com.ctis487.onephoto.util.StreakHelper
import org.junit.Assert.*
import org.junit.Test

class StreakHelperTest {
    private val today = "2026-12-19"

    @Test fun addDaysCrossesMonthAndYear() {
        assertEquals("2026-11-30", DateUtil.addDays("2026-12-01", -1))
        assertEquals("2027-01-01", DateUtil.addDays("2026-12-31", 1))
    }

    @Test fun currentStreakCountsBackFromToday() {
        val dates = listOf("2026-12-15", "2026-12-17", "2026-12-18", "2026-12-19")
        assertEquals(3, StreakHelper.currentStreak(dates, today))
    }

    @Test fun streakIsKeptIfTodayNotTakenYet() {
        val dates = listOf("2026-12-17", "2026-12-18")
        assertEquals(2, StreakHelper.currentStreak(dates, today))
    }

    @Test fun streakIsBrokenAfterMissedDay() {
        val dates = listOf("2026-12-16", "2026-12-17")
        assertEquals(0, StreakHelper.currentStreak(dates, today))
    }

    @Test fun bestStreakFindsLongestRun() {
        val dates = listOf("2026-11-29", "2026-11-30", "2026-12-01", "2026-12-02",
                           "2026-12-10", "2026-12-11")
        assertEquals(4, StreakHelper.bestStreak(dates))
        assertEquals(0, StreakHelper.bestStreak(emptyList()))
    }

    @Test fun newlyEarnedBadges() {
        val badges = listOf(Badge(1, "First", "", 1, "📸"),
                            Badge(2, "Three", "", 3, "🌱"),
                            Badge(3, "Week", "", 7, "🔥"))
        assertEquals(listOf(2), StreakHelper.newlyEarned(badges, 2, 3).map { it.id })
        assertTrue(StreakHelper.newlyEarned(badges, 3, 3).isEmpty())
        assertEquals(3, StreakHelper.nextBadge(badges, 3)!!.id)
        assertNull(StreakHelper.nextBadge(badges, 7))
    }
}
