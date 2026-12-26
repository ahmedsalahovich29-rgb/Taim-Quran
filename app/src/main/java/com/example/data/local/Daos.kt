package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerDao {
    @Query("SELECT * FROM prayer_times WHERE dateKey = :dateKey AND cityId = :cityId LIMIT 1")
    fun observePrayerTime(dateKey: String, cityId: String): Flow<PrayerTimeEntity?>

    @Query("SELECT * FROM prayer_times WHERE dateKey = :dateKey AND cityId = :cityId LIMIT 1")
    suspend fun getPrayerTime(dateKey: String, cityId: String): PrayerTimeEntity?

    @Query("SELECT * FROM prayer_times WHERE cityId = :cityId AND dateKey BETWEEN :startDate AND :endDate ORDER BY dateKey ASC")
    fun observeRange(cityId: String, startDate: String, endDate: String): Flow<List<PrayerTimeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerTimes(items: List<PrayerTimeEntity>)

    @Query("SELECT * FROM cities ORDER BY countryCode = 'EG' DESC, isCustom DESC, nameAr ASC")
    fun observeCities(): Flow<List<CityEntity>>

    @Query("SELECT * FROM cities WHERE id = :id LIMIT 1")
    suspend fun getCityById(id: String): CityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCities(cities: List<CityEntity>)

    @Query("SELECT * FROM adhan_settings ORDER BY CASE prayerKey WHEN 'fajr' THEN 1 WHEN 'sunrise' THEN 2 WHEN 'dhuhr' THEN 3 WHEN 'asr' THEN 4 WHEN 'maghrib' THEN 5 WHEN 'isha' THEN 6 ELSE 7 END")
    fun observeAdhanSettings(): Flow<List<AdhanSettingEntity>>

    @Query("SELECT * FROM adhan_settings")
    suspend fun getAdhanSettingsList(): List<AdhanSettingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdhanSetting(setting: AdhanSettingEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaultAdhanSettings(settings: List<AdhanSettingEntity>)

    @Query("SELECT COUNT(*) FROM cities")
    suspend fun cityCount(): Int
}

@Dao
interface QuranDao {
    @Query("SELECT * FROM quran_surahs ORDER BY number ASC")
    fun observeSurahs(): Flow<List<QuranSurahEntity>>

    @Query("SELECT * FROM quran_surahs WHERE number = :surahNumber LIMIT 1")
    suspend fun getSurah(surahNumber: Int): QuranSurahEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSurahs(surahs: List<QuranSurahEntity>)

    @Query("UPDATE quran_surahs SET isDownloaded = :downloaded WHERE number = :surahNumber")
    suspend fun markSurahDownloaded(surahNumber: Int, downloaded: Boolean)

    @Query("UPDATE quran_surahs SET memorizationProgress = :progress WHERE number = :surahNumber")
    suspend fun updateMemorization(surahNumber: Int, progress: Int)

    @Query("SELECT * FROM quran_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    fun observeAyahsForSurah(surahNumber: Int): Flow<List<QuranAyahEntity>>

    @Query("SELECT * FROM quran_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    suspend fun getAyahsForSurah(surahNumber: Int): List<QuranAyahEntity>

    @Query("SELECT * FROM quran_ayahs WHERE textUthmani LIKE '%' || :query || '%' OR tafsirAr LIKE '%' || :query || '%' LIMIT 100")
    suspend fun searchAyahs(query: String): List<QuranAyahEntity>

    @Query("SELECT * FROM quran_ayahs WHERE page = :page ORDER BY surahNumber ASC, numberInSurah ASC")
    suspend fun getAyahsByPage(page: Int): List<QuranAyahEntity>

    @Query("SELECT * FROM quran_ayahs WHERE juz = :juz ORDER BY surahNumber ASC, numberInSurah ASC LIMIT 400")
    suspend fun getAyahsByJuz(juz: Int): List<QuranAyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAyahs(ayahs: List<QuranAyahEntity>)

    @Query("SELECT COUNT(*) FROM quran_surahs")
    suspend fun surahCount(): Int

    @Query("SELECT COUNT(*) FROM quran_ayahs WHERE surahNumber = :surahNumber")
    suspend fun ayahCountForSurah(surahNumber: Int): Int

    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: QuranBookmarkEntity)

    @Query("DELETE FROM quran_bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: Int)

    @Query("SELECT * FROM quran_reading_progress WHERE id = 1 LIMIT 1")
    fun observeReadingProgress(): Flow<QuranReadingProgressEntity?>

    @Query("SELECT * FROM quran_reading_progress WHERE id = 1 LIMIT 1")
    suspend fun getReadingProgress(): QuranReadingProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(progress: QuranReadingProgressEntity)

    @Query("SELECT * FROM reciters")
    fun observeReciters(): Flow<List<ReciterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReciters(reciters: List<ReciterEntity>)

    @Query("SELECT * FROM quran_downloads")
    fun observeDownloads(): Flow<List<QuranDownloadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(download: QuranDownloadEntity)

    @Query("SELECT * FROM khatmah_history ORDER BY id DESC")
    fun observeKhatmahHistory(): Flow<List<KhatmahHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKhatmahHistory(item: KhatmahHistoryEntity)
}

@Dao
interface ContentDao {
    @Query("SELECT * FROM adhkar_categories ORDER BY orderIndex ASC")
    fun observeAdhkarCategories(): Flow<List<AdhkarCategoryEntity>>

    @Query("SELECT * FROM adhkar WHERE categoryId = :categoryId AND contentStatus = 'APPROVED' ORDER BY orderIndex ASC")
    fun observeAdhkarByCategory(categoryId: String): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM adhkar WHERE contentStatus = 'APPROVED' ORDER BY orderIndex ASC")
    fun observeAllAdhkar(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM adhkar WHERE textAr LIKE '%' || :query || '%' OR sourceAr LIKE '%' || :query || '%'")
    suspend fun searchAdhkar(query: String): List<DhikrEntity>

    @Query("UPDATE adhkar SET isFavorite = :fav WHERE id = :id")
    suspend fun setDhikrFavorite(id: String, fav: Boolean)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAdhkarCategories(items: List<AdhkarCategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAdhkar(items: List<DhikrEntity>)

    @Query("SELECT COUNT(*) FROM adhkar")
    suspend fun adhkarCount(): Int

    @Query("SELECT * FROM adhkar_progress WHERE dateKey = :dateKey")
    fun observeAdhkarProgress(dateKey: String): Flow<List<AdhkarProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdhkarProgress(progress: AdhkarProgressEntity)

    @Query("DELETE FROM adhkar_progress WHERE dateKey = :dateKey AND dhikrId = :dhikrId")
    suspend fun resetDhikrProgress(dateKey: String, dhikrId: String)

    @Query("SELECT * FROM hadith WHERE contentStatus = 'APPROVED' ORDER BY bookAr ASC, id ASC")
    fun observeHadiths(): Flow<List<HadithEntity>>

    @Query("UPDATE hadith SET isFavorite = :fav WHERE id = :id")
    suspend fun setHadithFavorite(id: String, fav: Boolean)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHadiths(items: List<HadithEntity>)

    @Query("SELECT COUNT(*) FROM hadith")
    suspend fun hadithCount(): Int

    @Query("SELECT * FROM allah_names ORDER BY number ASC")
    fun observeAllahNames(): Flow<List<AllahNameEntity>>

    @Query("UPDATE allah_names SET isFavorite = :fav WHERE number = :number")
    suspend fun setAllahNameFavorite(number: Int, fav: Boolean)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllahNames(items: List<AllahNameEntity>)

    @Query("SELECT COUNT(*) FROM allah_names")
    suspend fun allahNamesCount(): Int

    @Query("SELECT * FROM hijri_events ORDER BY hijriMonth ASC, hijriDay ASC")
    fun observeHijriEvents(): Flow<List<HijriEventEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHijriEvents(items: List<HijriEventEntity>)

    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(item: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE `key` = :key")
    suspend fun deleteFavorite(key: String)

    @Query("SELECT * FROM adhkar WHERE contentStatus != 'APPROVED'")
    fun observePendingCmsAdhkar(): Flow<List<DhikrEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun submitCmsDhikr(item: DhikrEntity)
}

@Dao
interface WorshipDao {
    @Query("SELECT * FROM tasbeeh_counters ORDER BY isCustom ASC, orderIndex ASC")
    fun observeTasbeehCounters(): Flow<List<TasbeehCounterEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaultTasbeehCounters(items: List<TasbeehCounterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasbeehCounter(item: TasbeehCounterEntity)

    @Query("DELETE FROM tasbeeh_counters WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomTasbeeh(id: String)

    @Query("SELECT * FROM tasbeeh_sessions ORDER BY timestamp DESC LIMIT 100")
    fun observeTasbeehSessions(): Flow<List<TasbeehSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbeehSession(session: TasbeehSessionEntity)

    @Query("SELECT COALESCE(SUM(count), 0) FROM tasbeeh_sessions WHERE dateKey = :dateKey")
    fun observeTodayTasbeehTotal(dateKey: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(count), 0) FROM tasbeeh_sessions WHERE dateKey >= :sinceDate")
    fun observeTasbeehTotalSince(sinceDate: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasbeeh_counters")
    suspend fun tasbeehCount(): Int

    @Query("SELECT * FROM daily_worship WHERE dateKey = :dateKey LIMIT 1")
    fun observeDailyWorship(dateKey: String): Flow<DailyWorshipEntity?>

    @Query("SELECT * FROM daily_worship WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyWorship(dateKey: String): DailyWorshipEntity?

    @Query("SELECT * FROM daily_worship ORDER BY dateKey DESC LIMIT 31")
    fun observeRecentWorship(): Flow<List<DailyWorshipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyWorship(item: DailyWorshipEntity)

    @Query("DELETE FROM daily_worship WHERE dateKey = :dateKey")
    suspend fun deleteDailyWorship(dateKey: String)

    @Query("SELECT * FROM fasting_records ORDER BY dateKey DESC")
    fun observeFastingRecords(): Flow<List<FastingRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFastingRecord(record: FastingRecordEntity)

    @Query("DELETE FROM fasting_records WHERE dateKey = :dateKey")
    suspend fun deleteFastingRecord(dateKey: String)

    @Query("SELECT * FROM zakat_calculations ORDER BY createdAt DESC LIMIT 25")
    fun observeZakatHistory(): Flow<List<ZakatCalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZakatCalculation(item: ZakatCalculationEntity)

    @Query("DELETE FROM zakat_calculations WHERE id = :id")
    suspend fun deleteZakatCalculation(id: Int)

    @Query("SELECT * FROM notification_settings ORDER BY id ASC")
    fun observeNotificationSettings(): Flow<List<NotificationSettingEntity>>

    @Query("SELECT * FROM notification_settings")
    suspend fun getNotificationSettingsList(): List<NotificationSettingEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaultNotificationSettings(items: List<NotificationSettingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotificationSetting(item: NotificationSettingEntity)
}
