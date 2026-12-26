package com.example.data.util

import android.icu.util.IslamicCalendar
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class HijriDateInfo(
    val day: Int,
    val month: Int, // 1..12
    val year: Int,
    val monthNameAr: String,
    val monthNameEn: String,
    val dayOfWeekAr: String
)

object HijriCalendarHelper {

    val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private fun newUmAlQuraCalendar(): IslamicCalendar = IslamicCalendar().apply {
        calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
    }

    fun gregorianToHijri(calendar: Calendar, offsetDays: Int = 0): HijriDateInfo {
        val shifted = (calendar.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }
        val umm = newUmAlQuraCalendar()
        umm.timeInMillis = shifted.timeInMillis
        val hYear = umm.get(IslamicCalendar.YEAR)
        val hMonth = umm.get(IslamicCalendar.MONTH) + 1
        val hDay = umm.get(IslamicCalendar.DAY_OF_MONTH)
        val idx = (hMonth - 1).coerceIn(0, 11)
        return HijriDateInfo(
            day = hDay,
            month = hMonth,
            year = hYear,
            monthNameAr = hijriMonthsAr[idx],
            monthNameEn = hijriMonthsEn[idx],
            dayOfWeekAr = dayNameAr(calendar.get(Calendar.DAY_OF_WEEK))
        )
    }

    fun hijriToGregorian(year: Int, month1Based: Int, day: Int, offsetDays: Int = 0): Calendar {
        val umm = newUmAlQuraCalendar()
        umm.set(IslamicCalendar.YEAR, year)
        umm.set(IslamicCalendar.MONTH, (month1Based - 1).coerceIn(0, 11))
        umm.set(IslamicCalendar.DAY_OF_MONTH, day.coerceIn(1, 30))
        val cal = Calendar.getInstance()
        cal.timeInMillis = umm.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, -offsetDays)
        return cal
    }

    fun daysInHijriMonth(year: Int, month1Based: Int): Int {
        val umm = newUmAlQuraCalendar()
        umm.set(IslamicCalendar.YEAR, year)
        umm.set(IslamicCalendar.MONTH, (month1Based - 1).coerceIn(0, 11))
        umm.set(IslamicCalendar.DAY_OF_MONTH, 1)
        return umm.getActualMaximum(IslamicCalendar.DAY_OF_MONTH)
    }

    fun formatGregorian(calendar: Calendar, isArabic: Boolean): String {
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        return SimpleDateFormat("EEEE، d MMMM yyyy", locale).format(calendar.time)
    }

    fun formatShortGregorian(calendar: Calendar, isArabic: Boolean): String {
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        return SimpleDateFormat("d MMMM yyyy", locale).format(calendar.time)
    }

    fun isWhiteDay(hijriDay: Int): Boolean = hijriDay in 13..15

    fun isSunnahFastingDay(calendar: Calendar): Boolean {
        val dow = calendar.get(Calendar.DAY_OF_WEEK)
        return dow == Calendar.MONDAY || dow == Calendar.THURSDAY
    }

    fun dayNameAr(dow: Int): String = when (dow) {
        Calendar.SATURDAY -> "السبت"
        Calendar.SUNDAY -> "الأحد"
        Calendar.MONDAY -> "الاثنين"
        Calendar.TUESDAY -> "الثلاثاء"
        Calendar.WEDNESDAY -> "الأربعاء"
        Calendar.THURSDAY -> "الخميس"
        Calendar.FRIDAY -> "الجمعة"
        else -> ""
    }
}
