package com.example.data.util

import com.example.data.local.AdhanSettingEntity
import com.example.data.local.PrayerTimeEntity
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class CalculationMethodInfo(
    val id: Int,
    val nameAr: String,
    val nameEn: String,
    val fajrAngle: Double,
    val ishaAngle: Double = 0.0,
    val ishaIntervalMin: Int = 0
)

object PrayerTimeCalculator {

    val methods = listOf(
        CalculationMethodInfo(5, "الهيئة المصرية العامة للمساحة", "Egyptian General Authority of Survey", 19.5, 17.5),
        CalculationMethodInfo(4, "جامعة أم القرى - مكة المكرمة", "Umm Al-Qura University, Makkah", 18.5, 0.0, 90),
        CalculationMethodInfo(3, "رابطة العالم الإسلامي", "Muslim World League", 18.0, 17.0),
        CalculationMethodInfo(2, "الجمعية الإسلامية لأمريكا الشمالية", "ISNA (North America)", 15.0, 15.0),
        CalculationMethodInfo(1, "جامعة العلوم الإسلامية - كراتشي", "Univ. of Islamic Sciences, Karachi", 18.0, 18.0),
        CalculationMethodInfo(13, "رئاسة الشؤون الدينية - تركيا", "Diyanet İşleri Başkanlığı, Turkey", 18.0, 17.0),
        CalculationMethodInfo(16, "دبي", "Dubai", 18.2, 18.2),
        CalculationMethodInfo(9, "الكويت", "Kuwait", 18.0, 17.5),
        CalculationMethodInfo(10, "قطر", "Qatar", 18.0, 0.0, 90),
        CalculationMethodInfo(11, "سنغافورة", "MUIS Singapore", 20.0, 18.0)
    )

    fun methodById(id: Int): CalculationMethodInfo =
        methods.firstOrNull { it.id == id } ?: methods.first()

    /**
     * Computes local astronomical prayer times using standard solar position equations
     * (Jean Meeus / PrayTimes methodology). Used as instant offline fallback when
     * AlAdhan API is unreachable.
     */
    fun calculateDaily(
        calendar: Calendar,
        cityId: String,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        methodId: Int = 5,
        school: Int = 0, // 0 = Shafi, 1 = Hanafi
        hijriOffsetDays: Int = 0
    ): PrayerTimeEntity {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = tz.getOffset(calendar.timeInMillis) / 3600000.0

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val d = jd - 2451545.0

        // Solar coordinates
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))

        val noon = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqt)

        val method = methodById(methodId)
        val fajr = noon - sunAngleOffset(method.fajrAngle, latitude, decl)
        val sunrise = noon - sunAngleOffset(0.833, latitude, decl)
        val dhuhr = noon + (1.0 / 60.0) // 1 min safety
        val asrFactor = if (school == 1) 2.0 else 1.0
        val asrAngle = -atanDeg(1.0 / (asrFactor + tanDeg(kotlin.math.abs(latitude - decl))))
        val asr = noon + sunAngleOffset(asrAngle, latitude, decl)
        val maghrib = noon + sunAngleOffset(0.833, latitude, decl)
        val isha = if (method.ishaIntervalMin > 0) {
            maghrib + method.ishaIntervalMin / 60.0
        } else {
            noon + sunAngleOffset(method.ishaAngle, latitude, decl)
        }

        val hijri = HijriCalendarHelper.gregorianToHijri(calendar, hijriOffsetDays)
        val dateKey = formatDateKey(calendar)

        return PrayerTimeEntity(
            dateKey = dateKey,
            cityId = cityId,
            fajr = formatHours(fajr),
            sunrise = formatHours(sunrise),
            dhuhr = formatHours(dhuhr),
            asr = formatHours(asr),
            maghrib = formatHours(maghrib),
            isha = formatHours(isha),
            hijriDay = hijri.day,
            hijriMonth = hijri.month,
            hijriYear = hijri.year,
            hijriMonthAr = hijri.monthNameAr,
            hijriMonthEn = hijri.monthNameEn,
            source = "local",
            calculationMethod = methodId,
            school = school
        )
    }

    fun applyOffset(hhmm: String, offsetMinutes: Int): String {
        val parts = hhmm.substringBefore(" ").split(":")
        if (parts.size < 2) return hhmm
        val h = parts[0].toIntOrNull() ?: return hhmm
        val m = parts[1].toIntOrNull() ?: return hhmm
        val total = ((h * 60 + m + offsetMinutes) % 1440 + 1440) % 1440
        return String.format(Locale.US, "%02d:%02d", total / 60, total % 60)
    }

    fun timeToMillisToday(hhmm: String, baseDay: Calendar = Calendar.getInstance()): Long {
        val clean = hhmm.substringBefore(" ")
        val parts = clean.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return (baseDay.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    data class NextPrayerInfo(
        val key: String,
        val nameAr: String,
        val nameEn: String,
        val timeFormatted: String,
        val triggerMillis: Long,
        val remainingMillis: Long
    )

    fun computeNextPrayer(
        prayerTime: PrayerTimeEntity,
        offsets: Map<String, Int> = emptyMap(),
        nowMillis: Long = System.currentTimeMillis()
    ): NextPrayerInfo {
        val ordered = listOf(
            Triple("fajr", "الفجر", "Fajr") to applyOffset(prayerTime.fajr, offsets["fajr"] ?: 0),
            Triple("sunrise", "الشروق", "Sunrise") to applyOffset(prayerTime.sunrise, offsets["sunrise"] ?: 0),
            Triple("dhuhr", "الظهر", "Dhuhr") to applyOffset(prayerTime.dhuhr, offsets["dhuhr"] ?: 0),
            Triple("asr", "العصر", "Asr") to applyOffset(prayerTime.asr, offsets["asr"] ?: 0),
            Triple("maghrib", "المغرب", "Maghrib") to applyOffset(prayerTime.maghrib, offsets["maghrib"] ?: 0),
            Triple("isha", "العشاء", "Isha") to applyOffset(prayerTime.isha, offsets["isha"] ?: 0)
        )
        val today = Calendar.getInstance().apply { timeInMillis = nowMillis }
        for ((meta, timeStr) in ordered) {
            // Skip sunrise as next obligatory prayer only if user wants? We include it clearly in schedule; countdown targets 5 prayers or sunrise.
            val target = timeToMillisToday(timeStr, today)
            if (target > nowMillis && meta.first != "sunrise") {
                return NextPrayerInfo(
                    key = meta.first,
                    nameAr = meta.second,
                    nameEn = meta.third,
                    timeFormatted = timeStr,
                    triggerMillis = target,
                    remainingMillis = target - nowMillis
                )
            }
        }
        // Tomorrow's Fajr
        val tomorrow = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val fajrStr = applyOffset(prayerTime.fajr, offsets["fajr"] ?: 0)
        val tomorrowFajr = timeToMillisToday(fajrStr, tomorrow)
        return NextPrayerInfo(
            key = "fajr",
            nameAr = "الفجر",
            nameEn = "Fajr",
            timeFormatted = fajrStr,
            triggerMillis = tomorrowFajr,
            remainingMillis = (tomorrowFajr - nowMillis).coerceAtLeast(0L)
        )
    }

    fun formatCountdown(remainingMillis: Long): String {
        val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
        val h = totalSeconds / 3600L
        val m = (totalSeconds % 3600L) / 60L
        val s = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun format12Hour(hhmm: String, isArabic: Boolean): String {
        val clean = hhmm.substringBefore(" ")
        val parts = clean.split(":")
        val h24 = parts.getOrNull(0)?.toIntOrNull() ?: return clean
        val m = parts.getOrNull(1)?.toIntOrNull() ?: return clean
        val am = h24 < 12
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val suffix = if (isArabic) (if (am) "ص" else "م") else (if (am) "AM" else "PM")
        return String.format(Locale.US, "%02d:%02d %s", h12, m, suffix)
    }

    fun formatDateKey(cal: Calendar): String = String.format(
        Locale.US,
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )

    fun extractPrayerTimeMap(entity: PrayerTimeEntity, settings: List<AdhanSettingEntity>): Map<String, String> {
        val offsetMap = settings.associate { it.prayerKey to it.minuteOffset }
        return mapOf(
            "fajr" to applyOffset(entity.fajr, offsetMap["fajr"] ?: 0),
            "sunrise" to applyOffset(entity.sunrise, offsetMap["sunrise"] ?: 0),
            "dhuhr" to applyOffset(entity.dhuhr, offsetMap["dhuhr"] ?: 0),
            "asr" to applyOffset(entity.asr, offsetMap["asr"] ?: 0),
            "maghrib" to applyOffset(entity.maghrib, offsetMap["maghrib"] ?: 0),
            "isha" to applyOffset(entity.isha, offsetMap["isha"] ?: 0)
        )
    }

    private fun sunAngleOffset(angle: Double, latitude: Double, decl: Double): Double {
        val num = -sinDeg(angle) - sinDeg(latitude) * sinDeg(decl)
        val den = cosDeg(latitude) * cosDeg(decl)
        val cosH = (num / den).coerceIn(-1.0, 1.0)
        return acosDeg(cosH) / 15.0
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun formatHours(hours: Double): String {
        val fixed = fixHour(hours + 0.5 / 60.0)
        val h = floor(fixed).toInt()
        val m = floor((fixed - h) * 60.0).toInt()
        return String.format(Locale.US, "%02d:%02d", h % 24, m % 60)
    }

    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(h: Double): Double = h - 24.0 * floor(h / 24.0)
    private fun sinDeg(d: Double): Double = sin(Math.toRadians(d))
    private fun cosDeg(d: Double): Double = cos(Math.toRadians(d))
    private fun tanDeg(d: Double): Double = tan(Math.toRadians(d))
    private fun asinDeg(x: Double): Double = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double): Double = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun atanDeg(x: Double): Double = Math.toDegrees(atan(x))
    private fun atan2Deg(y: Double, x: Double): Double = Math.toDegrees(atan2(y, x))
}
