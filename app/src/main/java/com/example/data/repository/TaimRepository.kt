package com.example.data.repository

import android.content.Context
import com.example.data.local.*
import com.example.data.remote.NetworkClient
import com.example.data.util.HijriCalendarHelper
import com.example.data.util.NotificationHelper
import com.example.data.util.PrayerTimeCalculator
import com.example.data.util.QiblaCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class NearbyMosque(
    val id: Long,
    val name: String,
    val address: String,
    val lat: Double,
    val lon: Double,
    val distanceKm: Double
)

class TaimRepository(
    private val context: Context,
    val database: TaimDatabase,
    val preferences: UserPreferences
) {
    private val prayerDao = database.prayerDao()
    private val quranDao = database.quranDao()
    private val contentDao = database.contentDao()
    private val worshipDao = database.worshipDao()

    val prefsFlow: Flow<UserPreferencesState> = preferences.state
    val citiesFlow: Flow<List<CityEntity>> = prayerDao.observeCities()
    val adhanSettingsFlow: Flow<List<AdhanSettingEntity>> = prayerDao.observeAdhanSettings()
    val surahsFlow: Flow<List<QuranSurahEntity>> = quranDao.observeSurahs()
    val bookmarksFlow: Flow<List<QuranBookmarkEntity>> = quranDao.observeBookmarks()
    val readingProgressFlow: Flow<QuranReadingProgressEntity?> = quranDao.observeReadingProgress()
    val recitersFlow: Flow<List<ReciterEntity>> = quranDao.observeReciters()
    val downloadsFlow: Flow<List<QuranDownloadEntity>> = quranDao.observeDownloads()
    val khatmahHistoryFlow: Flow<List<KhatmahHistoryEntity>> = quranDao.observeKhatmahHistory()
    val adhkarCategoriesFlow: Flow<List<AdhkarCategoryEntity>> = contentDao.observeAdhkarCategories()
    val allAdhkarFlow: Flow<List<DhikrEntity>> = contentDao.observeAllAdhkar()
    val hadithsFlow: Flow<List<HadithEntity>> = contentDao.observeHadiths()
    val allahNamesFlow: Flow<List<AllahNameEntity>> = contentDao.observeAllahNames()
    val hijriEventsFlow: Flow<List<HijriEventEntity>> = contentDao.observeHijriEvents()
    val favoritesFlow: Flow<List<FavoriteEntity>> = contentDao.observeFavorites()
    val pendingCmsFlow: Flow<List<DhikrEntity>> = contentDao.observePendingCmsAdhkar()
    val tasbeehCountersFlow: Flow<List<TasbeehCounterEntity>> = worshipDao.observeTasbeehCounters()
    val tasbeehSessionsFlow: Flow<List<TasbeehSessionEntity>> = worshipDao.observeTasbeehSessions()
    val recentWorshipFlow: Flow<List<DailyWorshipEntity>> = worshipDao.observeRecentWorship()
    val fastingRecordsFlow: Flow<List<FastingRecordEntity>> = worshipDao.observeFastingRecords()
    val zakatHistoryFlow: Flow<List<ZakatCalculationEntity>> = worshipDao.observeZakatHistory()
    val notificationSettingsFlow: Flow<List<NotificationSettingEntity>> = worshipDao.observeNotificationSettings()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (prayerDao.cityCount() == 0) {
            prayerDao.upsertCities(SeedCitiesAndSettings.cities)
        }
        prayerDao.insertDefaultAdhanSettings(SeedCitiesAndSettings.defaultAdhanSettings)
        worshipDao.insertDefaultNotificationSettings(SeedCitiesAndSettings.defaultNotificationSettings)

        if (quranDao.surahCount() == 0) {
            quranDao.insertSurahs(SeedQuranMeta.allSurahs)
        }
        if (quranDao.ayahCountForSurah(1) == 0) {
            quranDao.upsertAyahs(SeedQuranMeta.bundledAyahs)
        }
        quranDao.upsertReciters(SeedCitiesAndSettings.reciters)
        if (quranDao.getReadingProgress() == null) {
            quranDao.upsertReadingProgress(QuranReadingProgressEntity())
        }

        if (contentDao.adhkarCount() == 0) {
            contentDao.insertAdhkarCategories(SeedAdhkarAndDuas.categories)
            contentDao.insertAdhkar(SeedAdhkarAndDuas.adhkar)
        }
        if (contentDao.hadithCount() == 0) {
            contentDao.insertHadiths(SeedHadithAndNames.hadiths)
        }
        if (contentDao.allahNamesCount() == 0) {
            contentDao.insertAllahNames(SeedHadithAndNames.allahNames)
        }
        contentDao.insertHijriEvents(SeedCitiesAndSettings.hijriEvents)

        if (worshipDao.tasbeehCount() == 0) {
            worshipDao.insertDefaultTasbeehCounters(SeedHadithAndNames.defaultTasbeeh)
        }
    }

    fun observeTodayPrayerTimes(cityId: String): Flow<PrayerTimeEntity?> {
        return prayerDao.observePrayerTime(NotificationHelper.todayKey(), cityId)
    }

    fun observePrayerRange(cityId: String, startDate: String, endDate: String): Flow<List<PrayerTimeEntity>> {
        return prayerDao.observeRange(cityId, startDate, endDate)
    }

    fun observeAyahsForSurah(surahNumber: Int): Flow<List<QuranAyahEntity>> =
        quranDao.observeAyahsForSurah(surahNumber)

    fun observeAdhkarByCategory(categoryId: String): Flow<List<DhikrEntity>> =
        contentDao.observeAdhkarByCategory(categoryId)

    fun observeAdhkarProgressToday(): Flow<List<AdhkarProgressEntity>> =
        contentDao.observeAdhkarProgress(NotificationHelper.todayKey())

    fun observeTodayTasbeehTotal(): Flow<Int> =
        worshipDao.observeTodayTasbeehTotal(NotificationHelper.todayKey())

    fun observeWeeklyTasbeehTotal(): Flow<Int> {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -6) }
        return worshipDao.observeTasbeehTotalSince(PrayerTimeCalculator.formatDateKey(cal))
    }

    fun observeMonthlyTasbeehTotal(): Flow<Int> {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -29) }
        return worshipDao.observeTasbeehTotalSince(PrayerTimeCalculator.formatDateKey(cal))
    }

    fun observeTodayWorship(): Flow<DailyWorshipEntity?> =
        worshipDao.observeDailyWorship(NotificationHelper.todayKey())

    /**
     * Ensures today's prayer times exist immediately using offline astronomical calculation,
     * then attempts to refresh today's and the current month's schedule from AlAdhan API.
     */
    suspend fun syncPrayerTimes(forceRemote: Boolean = false): Result<PrayerTimeEntity> =
        withContext(Dispatchers.IO) {
            val prefs = preferences.state.first()
            val todayCal = Calendar.getInstance()
            val todayKey = PrayerTimeCalculator.formatDateKey(todayCal)
            val city = prayerDao.getCityById(prefs.selectedCityId)
            val tzId = city?.timeZoneId ?: java.util.TimeZone.getDefault().id

            // Guarantee immediate offline entity first
            val localToday = PrayerTimeCalculator.calculateDaily(
                calendar = todayCal,
                cityId = prefs.selectedCityId,
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                timeZoneId = tzId,
                methodId = prefs.calculationMethod,
                school = prefs.asrSchool,
                hijriOffsetDays = prefs.hijriOffsetDays
            )
            val existing = prayerDao.getPrayerTime(todayKey, prefs.selectedCityId)
            if (existing == null || existing.calculationMethod != prefs.calculationMethod || existing.school != prefs.asrSchool) {
                prayerDao.upsertPrayerTimes(listOf(localToday))
            }

            // Pre-populate 30 days offline so Week/Month/Ramadan always work offline
            val monthFallback = (0..30).map { offset ->
                val c = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
                PrayerTimeCalculator.calculateDaily(
                    c, prefs.selectedCityId, prefs.latitude, prefs.longitude, tzId,
                    prefs.calculationMethod, prefs.asrSchool, prefs.hijriOffsetDays
                )
            }
            if (existing == null || forceRemote) {
                prayerDao.upsertPrayerTimes(monthFallback)
            }

            // Attempt real AlAdhan API sync
            val remoteResult = try {
                val month = todayCal.get(Calendar.MONTH) + 1
                val year = todayCal.get(Calendar.YEAR)
                val response = NetworkClient.alAdhanApi.getMonthlyCalendar(
                    year = year,
                    month = month,
                    latitude = prefs.latitude,
                    longitude = prefs.longitude,
                    method = prefs.calculationMethod,
                    school = prefs.asrSchool
                )
                if (response.code == 200 && response.data.isNotEmpty()) {
                    val mapped = response.data.mapNotNull { item ->
                        val dateParts = item.date.gregorian.date.split("-") // dd-MM-yyyy
                        if (dateParts.size != 3) return@mapNotNull null
                        val dateKey = "${dateParts[2]}-${dateParts[1]}-${dateParts[0]}"
                        PrayerTimeEntity(
                            dateKey = dateKey,
                            cityId = prefs.selectedCityId,
                            fajr = item.timings.fajr.substringBefore(" "),
                            sunrise = item.timings.sunrise.substringBefore(" "),
                            dhuhr = item.timings.dhuhr.substringBefore(" "),
                            asr = item.timings.asr.substringBefore(" "),
                            maghrib = item.timings.maghrib.substringBefore(" "),
                            isha = item.timings.isha.substringBefore(" "),
                            hijriDay = item.date.hijri.day.toIntOrNull() ?: 1,
                            hijriMonth = item.date.hijri.month.number,
                            hijriYear = item.date.hijri.year.toIntOrNull() ?: 1448,
                            hijriMonthAr = item.date.hijri.month.ar,
                            hijriMonthEn = item.date.hijri.month.en,
                            source = "aladhan",
                            calculationMethod = prefs.calculationMethod,
                            school = prefs.asrSchool
                        )
                    }
                    if (mapped.isNotEmpty()) {
                        prayerDao.upsertPrayerTimes(mapped)
                        preferences.markPrayerSynced()
                    }
                    prayerDao.getPrayerTime(todayKey, prefs.selectedCityId) ?: localToday
                } else {
                    prayerDao.getPrayerTime(todayKey, prefs.selectedCityId) ?: localToday
                }
            } catch (_: Exception) {
                prayerDao.getPrayerTime(todayKey, prefs.selectedCityId) ?: localToday
            }

            // Reschedule Adhan alarms & persistent notification
            val adhanSettings = prayerDao.getAdhanSettingsList()
            NotificationHelper.schedulePrayerAlarms(
                context = context,
                prayerTimes = remoteResult,
                settings = adhanSettings,
                sleepMode = prefs.sleepModeEnabled,
                mosqueMode = prefs.mosqueModeEnabled
            )
            Result.success(remoteResult)
        }

    suspend fun fetchAnnualPrayerPreview(year: Int): List<PrayerTimeEntity> =
        withContext(Dispatchers.IO) {
            val prefs = preferences.state.first()
            val city = prayerDao.getCityById(prefs.selectedCityId)
            val tzId = city?.timeZoneId ?: java.util.TimeZone.getDefault().id
            val start = Calendar.getInstance().apply { set(year, Calendar.JANUARY, 1) }
            val result = mutableListOf<PrayerTimeEntity>()
            for (m in 0 until 12) {
                val cal = (start.clone() as Calendar).apply { set(Calendar.MONTH, m); set(Calendar.DAY_OF_MONTH, 1) }
                result.add(
                    PrayerTimeCalculator.calculateDaily(
                        cal, prefs.selectedCityId, prefs.latitude, prefs.longitude, tzId,
                        prefs.calculationMethod, prefs.asrSchool, prefs.hijriOffsetDays
                    )
                )
            }
            result
        }

    suspend fun refreshWeather() = withContext(Dispatchers.IO) {
        try {
            val prefs = preferences.state.first()
            val res = NetworkClient.weatherApi.getCurrentWeather(prefs.latitude, prefs.longitude)
            res.current?.let {
                preferences.setWeather(it.temperature2m, it.weatherCode)
            }
        } catch (_: Exception) {
            // Keep cached weather silently
        }
    }

    suspend fun fetchAndCacheSurah(surahNumber: Int, forceRefresh: Boolean = false): Result<List<QuranAyahEntity>> =
        withContext(Dispatchers.IO) {
            val cached = quranDao.getAyahsForSurah(surahNumber)
            val meta = quranDao.getSurah(surahNumber)
            if (!forceRefresh && cached.isNotEmpty() && (meta == null || cached.size >= meta.ayahCount)) {
                return@withContext Result.success(cached)
            }
            try {
                val response = NetworkClient.alQuranApi.getSurahWithTafsirAndTranslation(surahNumber)
                if (response.code == 200 && response.data.isNotEmpty()) {
                    val uthmani = response.data.firstOrNull { it.edition.identifier == "quran-uthmani" }
                        ?: response.data.first()
                    val tafsirMap = response.data.firstOrNull { it.edition.identifier == "ar.muyassar" }
                        ?.ayahs?.associateBy { it.numberInSurah }.orEmpty()
                    val transMap = response.data.firstOrNull { it.edition.identifier == "en.sahih" }
                        ?.ayahs?.associateBy { it.numberInSurah }.orEmpty()

                    val entities = uthmani.ayahs.map { dto ->
                        QuranAyahEntity(
                            globalNumber = dto.number,
                            surahNumber = surahNumber,
                            numberInSurah = dto.numberInSurah,
                            textUthmani = dto.text,
                            juz = dto.juz,
                            hizbQuarter = dto.hizbQuarter,
                            page = dto.page,
                            tafsirAr = tafsirMap[dto.numberInSurah]?.text.orEmpty(),
                            translationEn = transMap[dto.numberInSurah]?.text.orEmpty()
                        )
                    }
                    quranDao.upsertAyahs(entities)
                    quranDao.markSurahDownloaded(surahNumber, true)
                    Result.success(entities)
                } else {
                    if (cached.isNotEmpty()) Result.success(cached)
                    else Result.failure(Exception("تعذر تحميل السورة من المصدر"))
                }
            } catch (e: Exception) {
                if (cached.isNotEmpty()) Result.success(cached)
                else Result.failure(Exception("لا يوجد اتصال بالإنترنت لتحميل هذه السورة حاليًا"))
            }
        }

    suspend fun downloadSurahAudio(reciter: ReciterEntity, surahNumber: Int): Result<File> =
        withContext(Dispatchers.IO) {
            try {
                val dir = File(context.filesDir, "quran_audio/${reciter.id}").apply { mkdirs() }
                val target = File(dir, "$surahNumber.mp3")
                val url = "${reciter.audioBaseUrl}$surahNumber.mp3"
                val body = NetworkClient.downloadService.downloadFile(url)
                target.outputStream().use { out ->
                    body.byteStream().use { input -> input.copyTo(out) }
                }
                quranDao.insertDownload(
                    QuranDownloadEntity(
                        id = "${reciter.id}_$surahNumber",
                        reciterId = reciter.id,
                        surahNumber = surahNumber,
                        localPath = target.absolutePath,
                        sizeBytes = target.length()
                    )
                )
                Result.success(target)
            } catch (e: Exception) {
                Result.failure(Exception("تعذر تحميل التلاوة الصوتية. تأكد من الاتصال بالإنترنت."))
            }
        }

    fun getLocalAudioFile(reciterId: String, surahNumber: Int): File? {
        val f = File(context.filesDir, "quran_audio/$reciterId/$surahNumber.mp3")
        return if (f.exists() && f.length() > 1000L) f else null
    }

    suspend fun searchGlobal(query: String): Triple<List<QuranAyahEntity>, List<DhikrEntity>, List<HadithEntity>> =
        withContext(Dispatchers.IO) {
            val q = query.trim()
            if (q.isEmpty()) return@withContext Triple(emptyList(), emptyList(), emptyList())
            val ayahs = quranDao.searchAyahs(q)
            val adhkar = contentDao.searchAdhkar(q)
            val hadiths = contentDao.observeHadiths().first().filter {
                it.textAr.contains(q) || it.explanationAr.contains(q) || it.bookAr.contains(q)
            }
            Triple(ayahs, adhkar, hadiths)
        }

    suspend fun findNearbyMosques(lat: Double, lon: Double, radiusMeters: Int = 5000): Result<List<NearbyMosque>> =
        withContext(Dispatchers.IO) {
            try {
                val query = "[out:json][timeout:15];(node[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$radiusMeters,$lat,$lon);way[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$radiusMeters,$lat,$lon););out center 25;"
                val res = NetworkClient.overpassApi.findNearbyMosques(query)
                val list = res.elements.mapNotNull { el ->
                    val elLat = el.lat ?: el.center?.lat ?: return@mapNotNull null
                    val elLon = el.lon ?: el.center?.lon ?: return@mapNotNull null
                    val name = el.tags["name:ar"] ?: el.tags["name"] ?: return@mapNotNull null
                    val addr = listOfNotNull(el.tags["addr:street"], el.tags["addr:city"]).joinToString("، ")
                    NearbyMosque(
                        id = el.id,
                        name = name,
                        address = if (addr.isNotBlank()) addr else "بيانات العنوان غير متوفرة من OpenStreetMap",
                        lat = elLat,
                        lon = elLon,
                        distanceKm = QiblaCalculator.haversineKm(lat, lon, elLat, elLon)
                    )
                }.sortedBy { it.distanceKm }
                Result.success(list)
            } catch (e: Exception) {
                Result.failure(Exception("تعذر جلب المساجد القريبة. تأكد من الاتصال بالإنترنت أو استخدم خرائط Google مباشرة."))
            }
        }

    // ---- Adhan & Preferences ----
    suspend fun updateAdhanSetting(setting: AdhanSettingEntity) = withContext(Dispatchers.IO) {
        prayerDao.upsertAdhanSetting(setting)
        val prefs = preferences.state.first()
        val today = prayerDao.getPrayerTime(NotificationHelper.todayKey(), prefs.selectedCityId)
        if (today != null) {
            NotificationHelper.schedulePrayerAlarms(
                context, today, prayerDao.getAdhanSettingsList(), prefs.sleepModeEnabled, prefs.mosqueModeEnabled
            )
        }
    }

    suspend fun toggleNotificationSetting(setting: NotificationSettingEntity) =
        worshipDao.upsertNotificationSetting(setting)

    // ---- Quran Progress, Bookmarks, Khatmah ----
    suspend fun saveLastRead(surahNumber: Int, ayahNumber: Int, page: Int) {
        val current = quranDao.getReadingProgress() ?: QuranReadingProgressEntity()
        quranDao.upsertReadingProgress(
            current.copy(
                lastSurahNumber = surahNumber,
                lastAyahNumber = ayahNumber,
                lastPage = page,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addBookmark(surahNumber: Int, ayahNumber: Int, page: Int, label: String, isFav: Boolean = false) {
        quranDao.insertBookmark(
            QuranBookmarkEntity(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                page = page,
                label = label,
                isFavorite = isFav
            )
        )
        if (isFav) {
            contentDao.upsertFavorite(
                FavoriteEntity(
                    key = "ayah_${surahNumber}_$ayahNumber",
                    type = "ayah",
                    refId = "$surahNumber:$ayahNumber",
                    title = label,
                    subtitle = "صفحة $page"
                )
            )
        }
    }

    suspend fun deleteBookmark(id: Int) = quranDao.deleteBookmark(id)

    suspend fun startNewKhatmah(targetDays: Int) {
        val current = quranDao.getReadingProgress() ?: QuranReadingProgressEntity()
        quranDao.upsertReadingProgress(
            current.copy(
                khatmahActive = true,
                khatmahTargetDays = targetDays.coerceIn(7, 365),
                khatmahPagesRead = 0,
                khatmahStartDate = NotificationHelper.todayKey()
            )
        )
    }

    suspend fun updateKhatmahPages(pagesRead: Int) {
        val current = quranDao.getReadingProgress() ?: QuranReadingProgressEntity()
        val clamped = pagesRead.coerceIn(0, 604)
        if (clamped >= 604 && current.khatmahActive) {
            quranDao.insertKhatmahHistory(
                KhatmahHistoryEntity(
                    startDate = current.khatmahStartDate.ifEmpty { NotificationHelper.todayKey() },
                    endDate = NotificationHelper.todayKey(),
                    targetDays = current.khatmahTargetDays,
                    completedPages = 604
                )
            )
            quranDao.upsertReadingProgress(
                current.copy(
                    khatmahActive = false,
                    khatmahPagesRead = 604,
                    khatmahCompletedCount = current.khatmahCompletedCount + 1
                )
            )
        } else {
            quranDao.upsertReadingProgress(current.copy(khatmahPagesRead = clamped))
        }
    }

    suspend fun updateSurahMemorization(surahNumber: Int, progress: Int) =
        quranDao.updateMemorization(surahNumber, progress.coerceIn(0, 100))

    // ---- Adhkar, Hadith, Names, Favorites ----
    suspend fun incrementDhikrProgress(dhikr: DhikrEntity, currentCount: Int) {
        val today = NotificationHelper.todayKey()
        val next = (currentCount + 1).coerceAtMost(dhikr.repetition)
        contentDao.upsertAdhkarProgress(
            AdhkarProgressEntity(
                key = "${today}_${dhikr.id}",
                dateKey = today,
                dhikrId = dhikr.id,
                currentCount = next,
                completed = next >= dhikr.repetition
            )
        )
    }

    suspend fun resetDhikrProgress(dhikrId: String) {
        contentDao.resetDhikrProgress(NotificationHelper.todayKey(), dhikrId)
    }

    suspend fun toggleDhikrFavorite(dhikr: DhikrEntity) {
        val newFav = !dhikr.isFavorite
        contentDao.setDhikrFavorite(dhikr.id, newFav)
        if (newFav) {
            contentDao.upsertFavorite(
                FavoriteEntity("dhikr_${dhikr.id}", "dhikr", dhikr.id, dhikr.textAr.take(60), dhikr.sourceAr)
            )
        } else {
            contentDao.deleteFavorite("dhikr_${dhikr.id}")
        }
    }

    suspend fun toggleHadithFavorite(hadith: HadithEntity) {
        val newFav = !hadith.isFavorite
        contentDao.setHadithFavorite(hadith.id, newFav)
        if (newFav) {
            contentDao.upsertFavorite(
                FavoriteEntity("hadith_${hadith.id}", "hadith", hadith.id, hadith.textAr.take(60), "${hadith.bookAr} (${hadith.hadithNumber})")
            )
        } else {
            contentDao.deleteFavorite("hadith_${hadith.id}")
        }
    }

    suspend fun toggleAllahNameFavorite(name: AllahNameEntity) {
        val newFav = !name.isFavorite
        contentDao.setAllahNameFavorite(name.number, newFav)
        if (newFav) {
            contentDao.upsertFavorite(
                FavoriteEntity("name_${name.number}", "name", name.number.toString(), name.nameAr, name.meaningAr)
            )
        } else {
            contentDao.deleteFavorite("name_${name.number}")
        }
    }

    // ---- Tasbeeh ----
    suspend fun incrementTasbeeh(counter: TasbeehCounterEntity) {
        val newCount = counter.currentCount + 1
        worshipDao.upsertTasbeehCounter(
            counter.copy(
                currentCount = newCount,
                totalCount = counter.totalCount + 1L
            )
        )
        worshipDao.insertTasbeehSession(
            TasbeehSessionEntity(
                counterId = counter.id,
                dhikrText = counter.textAr,
                count = 1,
                dateKey = NotificationHelper.todayKey()
            )
        )
    }

    suspend fun resetTasbeeh(counter: TasbeehCounterEntity) {
        worshipDao.upsertTasbeehCounter(counter.copy(currentCount = 0))
    }

    suspend fun addCustomTasbeeh(textAr: String, target: Int) {
        val id = "custom_${System.currentTimeMillis()}"
        worshipDao.upsertTasbeehCounter(
            TasbeehCounterEntity(id, textAr.trim(), textAr.trim(), target.coerceAtLeast(1), 0, 0L, true, 100)
        )
    }

    suspend fun deleteCustomTasbeeh(id: String) = worshipDao.deleteCustomTasbeeh(id)

    // ---- Worship, Fasting, Zakat ----
    suspend fun updateDailyWorship(entity: DailyWorshipEntity) = worshipDao.upsertDailyWorship(entity)
    suspend fun deleteDailyWorship(dateKey: String) = worshipDao.deleteDailyWorship(dateKey)
    suspend fun toggleFasting(dateKey: String, type: String = "ramadan") {
        val existing = worshipDao.observeFastingRecords().first().firstOrNull { it.dateKey == dateKey }
        if (existing != null) worshipDao.deleteFastingRecord(dateKey)
        else worshipDao.upsertFastingRecord(FastingRecordEntity(dateKey, type, true))
    }
    suspend fun saveZakat(item: ZakatCalculationEntity) = worshipDao.insertZakatCalculation(item)
    suspend fun deleteZakat(id: Int) = worshipDao.deleteZakatCalculation(id)

    // ---- Backup & Restore (SAF JSON, zero broad storage permissions) ----
    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val prefs = preferences.state.first()
        val worship = worshipDao.observeRecentWorship().first()
        val bookmarks = quranDao.observeBookmarks().first()
        val fasting = worshipDao.observeFastingRecords().first()
        val root = JSONObject()
        root.put("app", "Taim Quran")
        root.put("version", 1)
        root.put("exportedAt", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Calendar.getInstance().time))
        root.put("language", prefs.language)
        root.put("cityId", prefs.selectedCityId)
        root.put("method", prefs.calculationMethod)
        root.put("asrSchool", prefs.asrSchool)
        root.put("hijriOffset", prefs.hijriOffsetDays)
        val worshipArr = JSONArray()
        worship.forEach { w ->
            worshipArr.put(JSONObject().apply {
                put("dateKey", w.dateKey)
                put("fajr", w.fajr); put("dhuhr", w.dhuhr); put("asr", w.asr)
                put("maghrib", w.maghrib); put("isha", w.isha)
                put("sunanRawatib", w.sunanRawatib); put("duha", w.duha); put("qiyam", w.qiyam)
                put("quranRead", w.quranRead); put("adhkarDone", w.adhkarDone)
                put("fasting", w.fasting); put("sadaqah", w.sadaqah)
            })
        }
        root.put("worship", worshipArr)
        val bmArr = JSONArray()
        bookmarks.forEach { b ->
            bmArr.put(JSONObject().apply {
                put("surahNumber", b.surahNumber); put("ayahNumber", b.ayahNumber)
                put("page", b.page); put("label", b.label); put("isFavorite", b.isFavorite)
            })
        }
        root.put("bookmarks", bmArr)
        val fastArr = JSONArray()
        fasting.forEach { f ->
            fastArr.put(JSONObject().apply {
                put("dateKey", f.dateKey); put("type", f.type); put("completed", f.completed)
            })
        }
        root.put("fasting", fastArr)
        root.toString(2)
    }

    suspend fun importBackupJson(json: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(json)
            if (root.optString("app") != "Taim Quran") {
                return@withContext Result.failure(Exception("ملف النسخة الاحتياطية غير صالح"))
            }
            var count = 0
            root.optString("language").takeIf { it == "ar" || it == "en" }?.let { preferences.setLanguage(it) }
            if (root.has("method")) preferences.setCalculationMethod(root.optInt("method", 5))
            if (root.has("asrSchool")) preferences.setAsrSchool(root.optInt("asrSchool", 0))
            if (root.has("hijriOffset")) preferences.setHijriOffset(root.optInt("hijriOffset", 0))

            root.optJSONArray("worship")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    worshipDao.upsertDailyWorship(
                        DailyWorshipEntity(
                            dateKey = o.getString("dateKey"),
                            fajr = o.optBoolean("fajr"),
                            dhuhr = o.optBoolean("dhuhr"),
                            asr = o.optBoolean("asr"),
                            maghrib = o.optBoolean("maghrib"),
                            isha = o.optBoolean("isha"),
                            sunanRawatib = o.optBoolean("sunanRawatib"),
                            duha = o.optBoolean("duha"),
                            qiyam = o.optBoolean("qiyam"),
                            quranRead = o.optBoolean("quranRead"),
                            adhkarDone = o.optBoolean("adhkarDone"),
                            fasting = o.optBoolean("fasting"),
                            sadaqah = o.optBoolean("sadaqah")
                        )
                    )
                    count++
                }
            }
            root.optJSONArray("bookmarks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    quranDao.insertBookmark(
                        QuranBookmarkEntity(
                            surahNumber = o.optInt("surahNumber", 1),
                            ayahNumber = o.optInt("ayahNumber", 1),
                            page = o.optInt("page", 1),
                            label = o.optString("label"),
                            isFavorite = o.optBoolean("isFavorite")
                        )
                    )
                    count++
                }
            }
            root.optJSONArray("fasting")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    worshipDao.upsertFastingRecord(
                        FastingRecordEntity(
                            dateKey = o.getString("dateKey"),
                            type = o.optString("type", "ramadan"),
                            completed = o.optBoolean("completed", true)
                        )
                    )
                    count++
                }
            }
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(Exception("تعذر قراءة ملف النسخة الاحتياطية"))
        }
    }

    // ---- CMS Foundation (submit drafts for review — never auto-published) ----
    suspend fun submitDraftDhikrForReview(textAr: String, sourceAr: String, categoryId: String) {
        contentDao.submitCmsDhikr(
            DhikrEntity(
                id = "draft_${System.currentTimeMillis()}",
                categoryId = categoryId,
                textAr = textAr.trim(),
                repetition = 1,
                sourceAr = sourceAr.trim(),
                contentStatus = "PENDING_REVIEW",
                orderIndex = 999
            )
        )
    }

    suspend fun clearAllUserData() = withContext(Dispatchers.IO) {
        database.clearAllTables()
        preferences.clearAll()
        ensureSeeded()
    }
}
