package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SeedCitiesAndSettings
import com.example.data.local.SeedQuranMeta
import com.example.data.local.TaimDatabase
import com.example.data.util.HijriCalendarHelper
import com.example.data.util.PrayerTimeCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "ar")
class ExampleRobolectricTest {

    private lateinit var db: TaimDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, TaimDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appName_isTaimQuranArabic() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("تيم قرآن", context.getString(R.string.app_name))
    }

    @Test
    fun roomSeed_insertsAll114SurahsAndAllEgyptGovernorates() = runTest {
        db.quranDao().insertSurahs(SeedQuranMeta.allSurahs)
        db.prayerDao().upsertCities(SeedCitiesAndSettings.cities)

        assertEquals(114, db.quranDao().surahCount())
        val egyptCount = db.prayerDao().observeCities().first().count { it.countryCode == "EG" }
        assertEquals(27, egyptCount)
    }

    @Test
    fun hijriConversion_returnsValidMonthAndYear() {
        val cal = Calendar.getInstance().apply { set(2026, Calendar.MARCH, 1) }
        val hijri = HijriCalendarHelper.gregorianToHijri(cal)
        assertTrue(hijri.month in 1..12)
        assertTrue(hijri.day in 1..30)
        assertTrue(hijri.year >= 1446)
    }

    @Test
    fun hanafiAsr_isLaterThanShafiAsr() {
        val cal = Calendar.getInstance().apply { set(2026, Calendar.JUNE, 21) }
        val shafi = PrayerTimeCalculator.calculateDaily(cal, "cairo_eg", 30.0444, 31.2357, "Africa/Cairo", 5, school = 0)
        val hanafi = PrayerTimeCalculator.calculateDaily(cal, "cairo_eg", 30.0444, 31.2357, "Africa/Cairo", 5, school = 1)
        val shafiMin = PrayerTimeCalculator.timeToMillisToday(shafi.asr, cal)
        val hanafiMin = PrayerTimeCalculator.timeToMillisToday(hanafi.asr, cal)
        assertTrue("Expected Hanafi Asr (${hanafi.asr}) > Shafi Asr (${shafi.asr})", hanafiMin > shafiMin)
    }
}
