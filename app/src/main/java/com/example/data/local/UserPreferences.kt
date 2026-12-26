package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "taim_prefs")

data class UserPreferencesState(
    val language: String = "ar", // "ar" or "en"
    val themeMode: String = "system", // "light", "dark", "system"
    val accentPalette: String = "royal", // "royal", "emerald", "gold"
    val fontScale: Float = 1.0f,
    val quranFontSizeSp: Float = 26f,
    val selectedCityId: String = "cairo_eg",
    val selectedCityNameAr: String = "القاهرة",
    val selectedCityNameEn: String = "Cairo",
    val latitude: Double = 30.0444,
    val longitude: Double = 31.2357,
    val calculationMethod: Int = 5, // Egyptian General Authority of Survey
    val asrSchool: Int = 0, // 0 = Shafi, 1 = Hanafi
    val hijriOffsetDays: Int = 0, // -2..+2
    val useGpsLocation: Boolean = false,
    val tasbeehVibrate: Boolean = true,
    val tasbeehSound: Boolean = false,
    val tasbeehDailyGoal: Int = 100,
    val sleepModeEnabled: Boolean = false,
    val mosqueModeEnabled: Boolean = false,
    val travelModeEnabled: Boolean = false,
    val persistentNotificationEnabled: Boolean = false,
    val showTranslationInQuran: Boolean = false,
    val showTafsirInQuran: Boolean = true,
    val weatherTempC: Double? = null,
    val weatherCode: Int = -1,
    val weatherUpdatedAt: Long = 0L,
    val lastPrayerSyncAt: Long = 0L,
    val selectedMuezzinId: String = "makkah"
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
        val CITY_ID = stringPreferencesKey("city_id")
        val CITY_NAME_AR = stringPreferencesKey("city_name_ar")
        val CITY_NAME_EN = stringPreferencesKey("city_name_en")
        val LAT = doublePreferencesKey("latitude")
        val LON = doublePreferencesKey("longitude")
        val METHOD = intPreferencesKey("calculation_method")
        val ASR_SCHOOL = intPreferencesKey("asr_school")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val TASBEEH_VIBRATE = booleanPreferencesKey("tasbeeh_vibrate")
        val TASBEEH_SOUND = booleanPreferencesKey("tasbeeh_sound")
        val TASBEEH_GOAL = intPreferencesKey("tasbeeh_goal")
        val SLEEP_MODE = booleanPreferencesKey("sleep_mode")
        val MOSQUE_MODE = booleanPreferencesKey("mosque_mode")
        val TRAVEL_MODE = booleanPreferencesKey("travel_mode")
        val PERSISTENT_NOTIF = booleanPreferencesKey("persistent_notif")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SHOW_TAFSIR = booleanPreferencesKey("show_tafsir")
        val WEATHER_TEMP = doublePreferencesKey("weather_temp")
        val WEATHER_CODE = intPreferencesKey("weather_code")
        val WEATHER_AT = longPreferencesKey("weather_at")
        val LAST_PRAYER_SYNC = longPreferencesKey("last_prayer_sync")
        val MUEZZIN_ID = stringPreferencesKey("muezzin_id")
    }

    val state: Flow<UserPreferencesState> = context.dataStore.data.map { p ->
        UserPreferencesState(
            language = p[Keys.LANGUAGE] ?: "ar",
            themeMode = p[Keys.THEME_MODE] ?: "system",
            accentPalette = p[Keys.ACCENT_PALETTE] ?: "royal",
            fontScale = p[Keys.FONT_SCALE] ?: 1.0f,
            quranFontSizeSp = p[Keys.QURAN_FONT_SIZE] ?: 26f,
            selectedCityId = p[Keys.CITY_ID] ?: "cairo_eg",
            selectedCityNameAr = p[Keys.CITY_NAME_AR] ?: "القاهرة",
            selectedCityNameEn = p[Keys.CITY_NAME_EN] ?: "Cairo",
            latitude = p[Keys.LAT] ?: 30.0444,
            longitude = p[Keys.LON] ?: 31.2357,
            calculationMethod = p[Keys.METHOD] ?: 5,
            asrSchool = p[Keys.ASR_SCHOOL] ?: 0,
            hijriOffsetDays = p[Keys.HIJRI_OFFSET] ?: 0,
            useGpsLocation = p[Keys.USE_GPS] ?: false,
            tasbeehVibrate = p[Keys.TASBEEH_VIBRATE] ?: true,
            tasbeehSound = p[Keys.TASBEEH_SOUND] ?: false,
            tasbeehDailyGoal = p[Keys.TASBEEH_GOAL] ?: 100,
            sleepModeEnabled = p[Keys.SLEEP_MODE] ?: false,
            mosqueModeEnabled = p[Keys.MOSQUE_MODE] ?: false,
            travelModeEnabled = p[Keys.TRAVEL_MODE] ?: false,
            persistentNotificationEnabled = p[Keys.PERSISTENT_NOTIF] ?: false,
            showTranslationInQuran = p[Keys.SHOW_TRANSLATION] ?: false,
            showTafsirInQuran = p[Keys.SHOW_TAFSIR] ?: true,
            weatherTempC = p[Keys.WEATHER_TEMP],
            weatherCode = p[Keys.WEATHER_CODE] ?: -1,
            weatherUpdatedAt = p[Keys.WEATHER_AT] ?: 0L,
            lastPrayerSyncAt = p[Keys.LAST_PRAYER_SYNC] ?: 0L,
            selectedMuezzinId = p[Keys.MUEZZIN_ID] ?: "makkah"
        )
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setAccentPalette(palette: String) {
        context.dataStore.edit { it[Keys.ACCENT_PALETTE] = palette }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.35f) }
    }

    suspend fun setQuranFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.QURAN_FONT_SIZE] = sizeSp.coerceIn(18f, 40f) }
    }

    suspend fun setCity(
        id: String,
        nameAr: String,
        nameEn: String,
        lat: Double,
        lon: Double,
        method: Int? = null,
        useGps: Boolean = false
    ) {
        context.dataStore.edit {
            it[Keys.CITY_ID] = id
            it[Keys.CITY_NAME_AR] = nameAr
            it[Keys.CITY_NAME_EN] = nameEn
            it[Keys.LAT] = lat
            it[Keys.LON] = lon
            it[Keys.USE_GPS] = useGps
            if (method != null) it[Keys.METHOD] = method
        }
    }

    suspend fun setCalculationMethod(method: Int) {
        context.dataStore.edit { it[Keys.METHOD] = method }
    }

    suspend fun setAsrSchool(school: Int) {
        context.dataStore.edit { it[Keys.ASR_SCHOOL] = school }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun setTasbeehSettings(vibrate: Boolean, sound: Boolean, goal: Int) {
        context.dataStore.edit {
            it[Keys.TASBEEH_VIBRATE] = vibrate
            it[Keys.TASBEEH_SOUND] = sound
            it[Keys.TASBEEH_GOAL] = goal.coerceAtLeast(1)
        }
    }

    suspend fun setModes(sleep: Boolean, mosque: Boolean, travel: Boolean) {
        context.dataStore.edit {
            it[Keys.SLEEP_MODE] = sleep
            it[Keys.MOSQUE_MODE] = mosque
            it[Keys.TRAVEL_MODE] = travel
        }
    }

    suspend fun setPersistentNotification(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PERSISTENT_NOTIF] = enabled }
    }

    suspend fun setQuranDisplayOptions(showTafsir: Boolean, showTranslation: Boolean) {
        context.dataStore.edit {
            it[Keys.SHOW_TAFSIR] = showTafsir
            it[Keys.SHOW_TRANSLATION] = showTranslation
        }
    }

    suspend fun setMuezzinId(id: String) {
        context.dataStore.edit { it[Keys.MUEZZIN_ID] = id }
    }

    suspend fun setWeather(tempC: Double, code: Int) {
        context.dataStore.edit {
            it[Keys.WEATHER_TEMP] = tempC
            it[Keys.WEATHER_CODE] = code
            it[Keys.WEATHER_AT] = System.currentTimeMillis()
        }
    }

    suspend fun markPrayerSynced() {
        context.dataStore.edit { it[Keys.LAST_PRAYER_SYNC] = System.currentTimeMillis() }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
