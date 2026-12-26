package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_times", indices = [Index(value = ["dateKey", "cityId"], unique = true)])
data class PrayerTimeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateKey: String, // yyyy-MM-dd
    val cityId: String,
    val fajr: String, // HH:mm
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val hijriDay: Int = 1,
    val hijriMonth: Int = 1,
    val hijriYear: Int = 1448,
    val hijriMonthAr: String = "",
    val hijriMonthEn: String = "",
    val source: String = "local", // "aladhan" or "local"
    val calculationMethod: Int = 5,
    val school: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cities")
data class CityEntity(
    @PrimaryKey val id: String,
    val nameAr: String,
    val nameEn: String,
    val countryAr: String,
    val countryEn: String,
    val countryCode: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val defaultMethod: Int = 5,
    val isCustom: Boolean = false
)

@Entity(tableName = "adhan_settings")
data class AdhanSettingEntity(
    @PrimaryKey val prayerKey: String, // fajr, sunrise, dhuhr, asr, maghrib, isha
    val displayNameAr: String,
    val displayNameEn: String,
    val mode: String = "adhan", // adhan, notify, vibrate, silent
    val muezzinId: String = "makkah",
    val preReminderMinutes: Int = 10, // 0, 5, 10, 15
    val iqamaMinutes: Int = 15,
    val minuteOffset: Int = 0,
    val enabled: Boolean = true
)

@Entity(tableName = "adhkar_categories")
data class AdhkarCategoryEntity(
    @PrimaryKey val id: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val iconName: String,
    val orderIndex: Int = 0,
    val isDua: Boolean = false
)

@Entity(tableName = "adhkar", indices = [Index("categoryId")])
data class DhikrEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val textAr: String,
    val repetition: Int = 1,
    val sourceAr: String,
    val explanationAr: String = "",
    val isFavorite: Boolean = false,
    val contentStatus: String = "APPROVED", // CMS foundation: DRAFT, PENDING_REVIEW, APPROVED
    val orderIndex: Int = 0
)

@Entity(tableName = "adhkar_progress")
data class AdhkarProgressEntity(
    @PrimaryKey val key: String, // "${dateKey}_${dhikrId}"
    val dateKey: String,
    val dhikrId: String,
    val currentCount: Int = 0,
    val completed: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quran_surahs")
data class QuranSurahEntity(
    @PrimaryKey val number: Int,
    val nameAr: String,
    val nameEn: String,
    val transliteration: String,
    val revelationType: String, // Meccan / Medinan
    val ayahCount: Int,
    val startPage: Int,
    val startJuz: Int,
    val isDownloaded: Boolean = false,
    val isMemorizationTarget: Boolean = false,
    val memorizationProgress: Int = 0
)

@Entity(tableName = "quran_ayahs", indices = [Index(value = ["surahNumber", "numberInSurah"], unique = true)])
data class QuranAyahEntity(
    @PrimaryKey val globalNumber: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val textUthmani: String,
    val juz: Int,
    val hizbQuarter: Int = 1,
    val page: Int,
    val tafsirAr: String = "",
    val translationEn: String = ""
)

@Entity(tableName = "quran_bookmarks")
data class QuranBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val page: Int,
    val label: String = "",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quran_reading_progress")
data class QuranReadingProgressEntity(
    @PrimaryKey val id: Int = 1,
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1,
    val lastPage: Int = 1,
    val lastAudioSurah: Int = 1,
    val lastAudioReciterId: String = "ar.alafasy",
    val khatmahActive: Boolean = false,
    val khatmahTargetDays: Int = 30,
    val khatmahPagesRead: Int = 0,
    val khatmahStartDate: String = "",
    val khatmahCompletedCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quran_downloads")
data class QuranDownloadEntity(
    @PrimaryKey val id: String, // "${reciterId}_${surahNumber}"
    val reciterId: String,
    val surahNumber: Int,
    val localPath: String,
    val sizeBytes: Long = 0L,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reciters")
data class ReciterEntity(
    @PrimaryKey val id: String,
    val nameAr: String,
    val nameEn: String,
    val styleAr: String,
    val audioBaseUrl: String // Islamic Network CDN base URL
)

@Entity(tableName = "hadith")
data class HadithEntity(
    @PrimaryKey val id: String,
    val bookAr: String,
    val bookEn: String,
    val hadithNumber: String,
    val gradeAr: String, // صحيح / حسن
    val narratorAr: String,
    val textAr: String,
    val explanationAr: String,
    val isFavorite: Boolean = false,
    val contentStatus: String = "APPROVED"
)

@Entity(tableName = "allah_names")
data class AllahNameEntity(
    @PrimaryKey val number: Int,
    val nameAr: String,
    val transliteration: String,
    val meaningAr: String,
    val explanationAr: String,
    val isFavorite: Boolean = false
)

@Entity(tableName = "tasbeeh_counters")
data class TasbeehCounterEntity(
    @PrimaryKey val id: String,
    val textAr: String,
    val textEn: String,
    val targetCount: Int = 33,
    val currentCount: Int = 0,
    val totalCount: Long = 0L,
    val isCustom: Boolean = false,
    val orderIndex: Int = 0
)

@Entity(tableName = "tasbeeh_sessions")
data class TasbeehSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val counterId: String,
    val dhikrText: String,
    val count: Int,
    val dateKey: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "hijri_events")
data class HijriEventEntity(
    @PrimaryKey val id: String,
    val titleAr: String,
    val titleEn: String,
    val hijriMonth: Int,
    val hijriDay: Int,
    val descriptionAr: String,
    val noteAr: String = "قد يختلف الموعد يومًا حسب رؤية الهلال والجهة الرسمية في دولتك."
)

@Entity(tableName = "daily_worship")
data class DailyWorshipEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val fajr: Boolean = false,
    val dhuhr: Boolean = false,
    val asr: Boolean = false,
    val maghrib: Boolean = false,
    val isha: Boolean = false,
    val sunanRawatib: Boolean = false,
    val duha: Boolean = false,
    val qiyam: Boolean = false,
    val quranRead: Boolean = false,
    val adhkarDone: Boolean = false,
    val fasting: Boolean = false,
    val sadaqah: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun completionPercent(): Int {
        val items = listOf(fajr, dhuhr, asr, maghrib, isha, sunanRawatib, duha, qiyam, quranRead, adhkarDone, sadaqah)
        val done = items.count { it }
        return (done * 100) / items.size
    }
}

@Entity(tableName = "fasting_records")
data class FastingRecordEntity(
    @PrimaryKey val dateKey: String,
    val type: String = "ramadan", // ramadan, sunnah, makeup
    val completed: Boolean = true,
    val note: String = ""
)

@Entity(tableName = "zakat_calculations")
data class ZakatCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cashAmount: Double,
    val goldGrams: Double,
    val silverGrams: Double,
    val tradeGoodsAmount: Double,
    val liabilities: Double,
    val goldPricePerGram: Double,
    val silverPricePerGram: Double,
    val nisabBasis: String, // "gold" or "silver"
    val nisabValue: Double,
    val netZakatable: Double,
    val zakatDue: Double,
    val currency: String = "EGP",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notification_settings")
data class NotificationSettingEntity(
    @PrimaryKey val id: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val enabled: Boolean = true,
    val hour: Int = 6,
    val minute: Int = 0
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val key: String, // "${type}_${refId}"
    val type: String, // ayah, dhikr, hadith, name
    val refId: String,
    val title: String,
    val subtitle: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "khatmah_history")
data class KhatmahHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val startDate: String,
    val endDate: String,
    val targetDays: Int,
    val completedPages: Int = 604
)
