package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.TaimQuranApp
import com.example.data.local.*
import com.example.data.repository.NearbyMosque
import com.example.data.util.AudioPlaybackState
import com.example.data.util.NotificationHelper
import com.example.data.util.PrayerTimeCalculator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class GlobalSearchResults(
    val query: String = "",
    val ayahs: List<QuranAyahEntity> = emptyList(),
    val adhkar: List<DhikrEntity> = emptyList(),
    val hadiths: List<HadithEntity> = emptyList(),
    val isSearching: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as TaimQuranApp
    val repo = app.repository
    private val audio = app.audioPlayer

    val prefs: StateFlow<UserPreferencesState> = repo.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferencesState())

    val cities: StateFlow<List<CityEntity>> = repo.citiesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adhanSettings: StateFlow<List<AdhanSettingEntity>> = repo.adhanSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val surahs: StateFlow<List<QuranSurahEntity>> = repo.surahsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<QuranBookmarkEntity>> = repo.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingProgress: StateFlow<QuranReadingProgressEntity> = repo.readingProgressFlow
        .map { it ?: QuranReadingProgressEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuranReadingProgressEntity())

    val reciters: StateFlow<List<ReciterEntity>> = repo.recitersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedCitiesAndSettings.reciters)

    val downloads: StateFlow<List<QuranDownloadEntity>> = repo.downloadsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val khatmahHistory: StateFlow<List<KhatmahHistoryEntity>> = repo.khatmahHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adhkarCategories: StateFlow<List<AdhkarCategoryEntity>> = repo.adhkarCategoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAdhkar: StateFlow<List<DhikrEntity>> = repo.allAdhkarFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adhkarProgressToday: StateFlow<Map<String, AdhkarProgressEntity>> = repo.observeAdhkarProgressToday()
        .map { list -> list.associateBy { it.dhikrId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val hadiths: StateFlow<List<HadithEntity>> = repo.hadithsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allahNames: StateFlow<List<AllahNameEntity>> = repo.allahNamesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hijriEvents: StateFlow<List<HijriEventEntity>> = repo.hijriEventsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteEntity>> = repo.favoritesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingCms: StateFlow<List<DhikrEntity>> = repo.pendingCmsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbeehCounters: StateFlow<List<TasbeehCounterEntity>> = repo.tasbeehCountersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbeehSessions: StateFlow<List<TasbeehSessionEntity>> = repo.tasbeehSessionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayTasbeehTotal: StateFlow<Int> = repo.observeTodayTasbeehTotal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val weeklyTasbeehTotal: StateFlow<Int> = repo.observeWeeklyTasbeehTotal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val monthlyTasbeehTotal: StateFlow<Int> = repo.observeMonthlyTasbeehTotal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todayWorship: StateFlow<DailyWorshipEntity> = repo.observeTodayWorship()
        .map { it ?: DailyWorshipEntity(dateKey = NotificationHelper.todayKey()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyWorshipEntity(NotificationHelper.todayKey()))

    val recentWorship: StateFlow<List<DailyWorshipEntity>> = repo.recentWorshipFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fastingRecords: StateFlow<List<FastingRecordEntity>> = repo.fastingRecordsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val zakatHistory: StateFlow<List<ZakatCalculationEntity>> = repo.zakatHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notificationSettings: StateFlow<List<NotificationSettingEntity>> = repo.notificationSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlaybackState> = audio.state

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val todayPrayerTimes: StateFlow<PrayerTimeEntity?> = prefs
        .map { it.selectedCityId }
        .distinctUntilChanged()
        .flatMapLatest { cityId -> repo.observeTodayPrayerTimes(cityId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val monthPrayerTimes: StateFlow<List<PrayerTimeEntity>> = prefs
        .map { it.selectedCityId }
        .distinctUntilChanged()
        .flatMapLatest { cityId ->
            val start = Calendar.getInstance()
            val end = (start.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 30) }
            repo.observePrayerRange(
                cityId,
                PrayerTimeCalculator.formatDateKey(start),
                PrayerTimeCalculator.formatDateKey(end)
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live ticker updated every 1s for countdown without heavy work
    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    // Status message for snackbars
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Surah loading state
    private val _surahLoading = MutableStateFlow(false)
    val surahLoading: StateFlow<Boolean> = _surahLoading.asStateFlow()

    private val _surahError = MutableStateFlow<String?>(null)
    val surahError: StateFlow<String?> = _surahError.asStateFlow()

    private val _annualPreview = MutableStateFlow<List<PrayerTimeEntity>>(emptyList())
    val annualPreview: StateFlow<List<PrayerTimeEntity>> = _annualPreview.asStateFlow()

    private val _mosques = MutableStateFlow<List<NearbyMosque>>(emptyList())
    val mosques: StateFlow<List<NearbyMosque>> = _mosques.asStateFlow()
    private val _mosquesLoading = MutableStateFlow(false)
    val mosquesLoading: StateFlow<Boolean> = _mosquesLoading.asStateFlow()
    private val _mosquesError = MutableStateFlow<String?>(null)
    val mosquesError: StateFlow<String?> = _mosquesError.asStateFlow()

    private val _globalSearch = MutableStateFlow(GlobalSearchResults())
    val globalSearch: StateFlow<GlobalSearchResults> = _globalSearch.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            syncPrayerTimesAndWeather(force = false)
        }
        // 1-second lightweight ticker for next prayer countdown
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _nowMillis.value = System.currentTimeMillis()
            }
        }
        // Update persistent banner when enabled
        viewModelScope.launch {
            combine(prefs, todayPrayerTimes, adhanSettings) { p, t, s -> Triple(p, t, s) }
                .collect { (p, t, s) ->
                    if (t != null) {
                        val offsets = s.associate { it.prayerKey to it.minuteOffset }
                        val next = PrayerTimeCalculator.computeNextPrayer(t, offsets)
                        NotificationHelper.updatePersistentNotification(
                            app,
                            p.persistentNotificationEnabled,
                            if (p.language == "ar") p.selectedCityNameAr else p.selectedCityNameEn,
                            if (p.language == "ar") next.nameAr else next.nameEn,
                            PrayerTimeCalculator.format12Hour(next.timeFormatted, p.language == "ar")
                        )
                    }
                }
        }
    }

    fun clearToast() { _toastMessage.value = null }

    fun syncPrayerTimesAndWeather(force: Boolean = true) {
        viewModelScope.launch {
            _isSyncing.value = true
            repo.syncPrayerTimes(forceRemote = force)
            repo.refreshWeather()
            _isSyncing.value = false
            if (force) _toastMessage.value = "تم تحديث مواقيت الصلاة والطقس"
        }
    }

    fun loadAnnualPreview() {
        viewModelScope.launch {
            _annualPreview.value = repo.fetchAnnualPrayerPreview(Calendar.getInstance().get(Calendar.YEAR))
        }
    }

    fun selectCity(city: CityEntity) {
        viewModelScope.launch {
            repo.preferences.setCity(
                id = city.id,
                nameAr = city.nameAr,
                nameEn = city.nameEn,
                lat = city.latitude,
                lon = city.longitude,
                method = city.defaultMethod,
                useGps = false
            )
            syncPrayerTimesAndWeather(force = true)
        }
    }

    @SuppressLint("MissingPermission")
    fun detectGpsLocation(context: Context) {
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            var best: Location? = null
            for (p in providers) {
                val loc = try { lm.getLastKnownLocation(p) } catch (_: Exception) { null }
                if (loc != null && (best == null || loc.accuracy < best.accuracy)) best = loc
            }
            if (best != null) {
                val lat = best.latitude
                val lon = best.longitude
                viewModelScope.launch {
                    repo.preferences.setCity(
                        id = "gps_custom",
                        nameAr = "موقعي الحالي (GPS)",
                        nameEn = "Current Location (GPS)",
                        lat = lat,
                        lon = lon,
                        method = null,
                        useGps = true
                    )
                    syncPrayerTimesAndWeather(force = true)
                    _toastMessage.value = "تم تحديد الموقع الجغرافي بنجاح"
                }
            } else {
                _toastMessage.value = "تعذر الحصول على الموقع الآن. تأكد من تفعيل GPS أو اختر المدينة يدويًا."
            }
        } catch (_: Exception) {
            _toastMessage.value = "يرجى منح صلاحية الموقع أو اختيار المدينة يدويًا."
        }
    }

    fun setCalculationMethod(methodId: Int) {
        viewModelScope.launch {
            repo.preferences.setCalculationMethod(methodId)
            syncPrayerTimesAndWeather(force = true)
        }
    }

    fun setAsrSchool(school: Int) {
        viewModelScope.launch {
            repo.preferences.setAsrSchool(school)
            syncPrayerTimesAndWeather(force = true)
        }
    }

    fun setHijriOffset(offset: Int) {
        viewModelScope.launch {
            repo.preferences.setHijriOffset(offset)
            syncPrayerTimesAndWeather(force = false)
        }
    }

    fun updateAdhanSetting(setting: AdhanSettingEntity) {
        viewModelScope.launch { repo.updateAdhanSetting(setting) }
    }

    fun toggleNotificationSetting(setting: NotificationSettingEntity) {
        viewModelScope.launch { repo.toggleNotificationSetting(setting) }
    }

    fun playAdhanPreview(muezzinId: String? = null) {
        val id = muezzinId ?: prefs.value.selectedMuezzinId
        val m = SeedCitiesAndSettings.muezzins.firstOrNull { it.id == id }
            ?: SeedCitiesAndSettings.muezzins.first()
        audio.playUrlOrFile(
            url = m.audioUrl,
            title = m.nameAr,
            subtitle = m.locationAr,
            isAdhan = true,
            fallbackToAlarmTone = true
        )
    }

    fun playSurahAudio(surah: QuranSurahEntity, reciter: ReciterEntity) {
        val local = repo.getLocalAudioFile(reciter.id, surah.number)
        val url = "${reciter.audioBaseUrl}${surah.number}.mp3"
        audio.playUrlOrFile(
            url = url,
            localFile = local,
            title = "سورة ${surah.nameAr}",
            subtitle = if (local != null) "${reciter.nameAr} • دون إنترنت" else reciter.nameAr,
            surahNumber = surah.number,
            isAdhan = false
        )
    }

    fun downloadSurahAudio(surah: QuranSurahEntity, reciter: ReciterEntity) {
        viewModelScope.launch {
            _toastMessage.value = "جاري تحميل تلاوة سورة ${surah.nameAr}..."
            val res = repo.downloadSurahAudio(reciter, surah.number)
            _toastMessage.value = if (res.isSuccess) "تم تحميل سورة ${surah.nameAr} للاستماع دون إنترنت" else res.exceptionOrNull()?.message
        }
    }

    fun toggleAudioPlayPause() = audio.togglePlayPause()
    fun toggleAudioRepeat() = audio.toggleRepeat()
    fun cycleAudioSpeed() {
        val cur = audio.state.value.speed
        val next = when {
            cur < 1.0f -> 1.0f
            cur < 1.25f -> 1.25f
            cur < 1.5f -> 1.5f
            else -> 0.75f
        }
        audio.setSpeed(next)
    }
    fun stopAudio() = audio.stop()

    fun observeAyahs(surahNumber: Int): Flow<List<QuranAyahEntity>> = repo.observeAyahsForSurah(surahNumber)

    fun loadSurahContent(surahNumber: Int, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _surahLoading.value = true
            _surahError.value = null
            val res = repo.fetchAndCacheSurah(surahNumber, forceRefresh)
            _surahLoading.value = false
            if (res.isFailure) {
                _surahError.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun saveLastRead(surahNumber: Int, ayahNumber: Int, page: Int) {
        viewModelScope.launch { repo.saveLastRead(surahNumber, ayahNumber, page) }
    }

    fun addBookmark(surahNumber: Int, ayahNumber: Int, page: Int, label: String, isFav: Boolean = false) {
        viewModelScope.launch {
            repo.addBookmark(surahNumber, ayahNumber, page, label, isFav)
            _toastMessage.value = if (isFav) "تمت الإضافة للمفضلة والعلامات" else "تم حفظ العلامة المرجعية"
        }
    }

    fun deleteBookmark(id: Int) { viewModelScope.launch { repo.deleteBookmark(id) } }
    fun startKhatmah(days: Int) { viewModelScope.launch { repo.startNewKhatmah(days); _toastMessage.value = "بدأت ختمة جديدة لمدة $days يومًا" } }
    fun updateKhatmahPages(pages: Int) { viewModelScope.launch { repo.updateKhatmahPages(pages) } }
    fun updateSurahMemorization(surahNumber: Int, progress: Int) { viewModelScope.launch { repo.updateSurahMemorization(surahNumber, progress) } }

    fun incrementDhikr(dhikr: DhikrEntity, current: Int) { viewModelScope.launch { repo.incrementDhikrProgress(dhikr, current) } }
    fun resetDhikr(id: String) { viewModelScope.launch { repo.resetDhikrProgress(id) } }
    fun toggleDhikrFav(dhikr: DhikrEntity) { viewModelScope.launch { repo.toggleDhikrFavorite(dhikr) } }
    fun toggleHadithFav(h: HadithEntity) { viewModelScope.launch { repo.toggleHadithFavorite(h) } }
    fun toggleNameFav(n: AllahNameEntity) { viewModelScope.launch { repo.toggleAllahNameFavorite(n) } }

    fun incrementTasbeeh(c: TasbeehCounterEntity) { viewModelScope.launch { repo.incrementTasbeeh(c) } }
    fun resetTasbeeh(c: TasbeehCounterEntity) { viewModelScope.launch { repo.resetTasbeeh(c) } }
    fun addCustomTasbeeh(text: String, target: Int) { viewModelScope.launch { repo.addCustomTasbeeh(text, target) } }
    fun deleteCustomTasbeeh(id: String) { viewModelScope.launch { repo.deleteCustomTasbeeh(id) } }

    fun updateWorship(entity: DailyWorshipEntity) { viewModelScope.launch { repo.updateDailyWorship(entity) } }
    fun deleteWorship(dateKey: String) { viewModelScope.launch { repo.deleteDailyWorship(dateKey) } }
    fun toggleFasting(dateKey: String, type: String = "ramadan") { viewModelScope.launch { repo.toggleFasting(dateKey, type) } }
    fun saveZakat(item: ZakatCalculationEntity) { viewModelScope.launch { repo.saveZakat(item); _toastMessage.value = "تم حفظ حساب الزكاة" } }
    fun deleteZakat(id: Int) { viewModelScope.launch { repo.deleteZakat(id) } }

    fun searchGlobal(query: String) {
        viewModelScope.launch {
            _globalSearch.value = _globalSearch.value.copy(query = query, isSearching = true)
            val (ayahs, adhkar, hadiths) = repo.searchGlobal(query)
            _globalSearch.value = GlobalSearchResults(query, ayahs, adhkar, hadiths, false)
        }
    }

    fun loadNearbyMosques() {
        viewModelScope.launch {
            _mosquesLoading.value = true
            _mosquesError.value = null
            val p = prefs.value
            val res = repo.findNearbyMosques(p.latitude, p.longitude)
            _mosquesLoading.value = false
            if (res.isSuccess) {
                _mosques.value = res.getOrDefault(emptyList())
                if (_mosques.value.isEmpty()) _mosquesError.value = "لم يتم العثور على مساجد مسجلة ضمن ٥ كم في OpenStreetMap."
            } else {
                _mosquesError.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun setLanguage(lang: String) { viewModelScope.launch { repo.preferences.setLanguage(lang) } }
    fun setThemeMode(mode: String) { viewModelScope.launch { repo.preferences.setThemeMode(mode) } }
    fun setAccentPalette(palette: String) { viewModelScope.launch { repo.preferences.setAccentPalette(palette) } }
    fun setFontScale(scale: Float) { viewModelScope.launch { repo.preferences.setFontScale(scale) } }
    fun setQuranFontSize(sp: Float) { viewModelScope.launch { repo.preferences.setQuranFontSize(sp) } }
    fun setQuranOptions(tafsir: Boolean, trans: Boolean) { viewModelScope.launch { repo.preferences.setQuranDisplayOptions(tafsir, trans) } }
    fun setTasbeehSettings(vibrate: Boolean, sound: Boolean, goal: Int) { viewModelScope.launch { repo.preferences.setTasbeehSettings(vibrate, sound, goal) } }
    fun setModes(sleep: Boolean, mosque: Boolean, travel: Boolean) {
        viewModelScope.launch {
            repo.preferences.setModes(sleep, mosque, travel)
            syncPrayerTimesAndWeather(force = false)
        }
    }
    fun setPersistentNotif(enabled: Boolean) { viewModelScope.launch { repo.preferences.setPersistentNotification(enabled) } }
    fun setMuezzinId(id: String) { viewModelScope.launch { repo.preferences.setMuezzinId(id) } }

    suspend fun exportBackup(): String = repo.exportBackupJson()
    fun importBackup(json: String) {
        viewModelScope.launch {
            val res = repo.importBackupJson(json)
            _toastMessage.value = if (res.isSuccess) "تم استعادة ${res.getOrDefault(0)} سجل بنجاح" else res.exceptionOrNull()?.message
        }
    }
    fun submitCmsDraft(text: String, source: String, categoryId: String) {
        viewModelScope.launch {
            repo.submitDraftDhikrForReview(text, source, categoryId)
            _toastMessage.value = "تم إرسال المسودة للمراجعة ولن تُنشر قبل الاعتماد"
        }
    }
    fun eraseAllData() {
        viewModelScope.launch {
            repo.clearAllUserData()
            syncPrayerTimesAndWeather(force = false)
            _toastMessage.value = "تم مسح جميع البيانات المحلية وإعادة التهيئة"
        }
    }
}
