package com.example

import com.example.data.local.DailyWorshipEntity
import com.example.data.util.PrayerTimeCalculator
import com.example.data.util.QiblaCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun qiblaBearingFromCairo_isSoutheast() {
        val bearing = QiblaCalculator.calculateBearing(30.0444, 31.2357)
        assertTrue("Expected Cairo Qibla bearing ~136 deg, got $bearing", bearing in 130.0..142.0)
        val distance = QiblaCalculator.distanceToKaabaKm(30.0444, 31.2357)
        assertTrue("Expected Cairo->Kaaba distance ~1280 km, got $distance", distance in 1200.0..1400.0)
    }

    @Test
    fun applyOffset_wrapsCorrectlyAcrossMidnight() {
        assertEquals("00:05", PrayerTimeCalculator.applyOffset("23:55", 10))
        assertEquals("23:50", PrayerTimeCalculator.applyOffset("00:05", -15))
    }

    @Test
    fun formatCountdown_formatsHHMMSS() {
        assertEquals("01:05:09", PrayerTimeCalculator.formatCountdown((3600 + 300 + 9) * 1000L))
        assertEquals("00:00:00", PrayerTimeCalculator.formatCountdown(-5000L))
    }

    @Test
    fun dailyWorshipCompletionPercent_calculatesAccurately() {
        val empty = DailyWorshipEntity("2026-12-25")
        assertEquals(0, empty.completionPercent())
        val full = DailyWorshipEntity(
            "2026-12-25",
            fajr = true, dhuhr = true, asr = true, maghrib = true, isha = true,
            sunanRawatib = true, duha = true, qiyam = true, quranRead = true, adhkarDone = true, sadaqah = true
        )
        assertEquals(100, full.completionPercent())
    }
}
