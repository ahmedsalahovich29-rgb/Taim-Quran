package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// ---- AlAdhan Prayer Times API ----

@JsonClass(generateAdapter = true)
data class AlAdhanDailyResponse(
    val code: Int = 0,
    val data: AlAdhanDayData? = null
)

@JsonClass(generateAdapter = true)
data class AlAdhanCalendarResponse(
    val code: Int = 0,
    val data: List<AlAdhanDayData> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AlAdhanDayData(
    val timings: AlAdhanTimings,
    val date: AlAdhanDateWrapper
)

@JsonClass(generateAdapter = true)
data class AlAdhanTimings(
    @Json(name = "Fajr") val fajr: String = "",
    @Json(name = "Sunrise") val sunrise: String = "",
    @Json(name = "Dhuhr") val dhuhr: String = "",
    @Json(name = "Asr") val asr: String = "",
    @Json(name = "Maghrib") val maghrib: String = "",
    @Json(name = "Isha") val isha: String = ""
)

@JsonClass(generateAdapter = true)
data class AlAdhanDateWrapper(
    val gregorian: AlAdhanGregorian,
    val hijri: AlAdhanHijri
)

@JsonClass(generateAdapter = true)
data class AlAdhanGregorian(
    val date: String = "" // dd-MM-yyyy
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijri(
    val day: String = "1",
    val year: String = "1448",
    val month: AlAdhanHijriMonth = AlAdhanHijriMonth()
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijriMonth(
    val number: Int = 1,
    val en: String = "",
    val ar: String = ""
)

interface AlAdhanApiService {
    @GET("v1/timings/{date}")
    suspend fun getDailyTimings(
        @Path("date") dateDdMmYyyy: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 5,
        @Query("school") school: Int = 0
    ): AlAdhanDailyResponse

    @GET("v1/calendar/{year}/{month}")
    suspend fun getMonthlyCalendar(
        @Path("year") year: Int,
        @Path("month") month: Int,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 5,
        @Query("school") school: Int = 0
    ): AlAdhanCalendarResponse
}

// ---- AlQuran Cloud API (Tanzil-sourced Uthmani + Muyassar Tafsir + Sahih EN) ----

@JsonClass(generateAdapter = true)
data class QuranEditionsResponse(
    val code: Int = 0,
    val data: List<QuranSurahEditionData> = emptyList()
)

@JsonClass(generateAdapter = true)
data class QuranSurahEditionData(
    val number: Int = 1,
    val name: String = "",
    val englishName: String = "",
    val ayahs: List<QuranAyahDto> = emptyList(),
    val edition: QuranEditionMeta = QuranEditionMeta()
)

@JsonClass(generateAdapter = true)
data class QuranEditionMeta(
    val identifier: String = ""
)

@JsonClass(generateAdapter = true)
data class QuranAyahDto(
    val number: Int = 0,
    val text: String = "",
    val numberInSurah: Int = 1,
    val juz: Int = 1,
    val hizbQuarter: Int = 1,
    val page: Int = 1
)

interface AlQuranCloudApiService {
    @GET("v1/surah/{surahNumber}/editions/quran-uthmani,ar.muyassar,en.sahih")
    suspend fun getSurahWithTafsirAndTranslation(
        @Path("surahNumber") surahNumber: Int
    ): QuranEditionsResponse
}

// ---- Open-Meteo Weather API (free, no API key required) ----

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    val current: OpenMeteoCurrent? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoCurrent(
    @Json(name = "temperature_2m") val temperature2m: Double = 0.0,
    @Json(name = "weather_code") val weatherCode: Int = 0
)

interface OpenMeteoApiService {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,weather_code"
    ): OpenMeteoResponse
}

// ---- Overpass OpenStreetMap Mosques API (free, no API key required) ----

@JsonClass(generateAdapter = true)
data class OverpassResponse(
    val elements: List<OverpassElement> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OverpassElement(
    val id: Long = 0L,
    val lat: Double? = null,
    val lon: Double? = null,
    val center: OverpassCenter? = null,
    val tags: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class OverpassCenter(
    val lat: Double = 0.0,
    val lon: Double = 0.0
)

interface OverpassApiService {
    @GET("api/interpreter")
    suspend fun findNearbyMosques(
        @Query("data") query: String
    ): OverpassResponse
}

interface DownloadService {
    @GET
    suspend fun downloadFile(@retrofit2.http.Url url: String): ResponseBody
}

object NetworkClient {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    val alAdhanApi: AlAdhanApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlAdhanApiService::class.java)
    }

    val alQuranApi: AlQuranCloudApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranCloudApiService::class.java)
    }

    val weatherApi: OpenMeteoApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoApiService::class.java)
    }

    val overpassApi: OverpassApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://overpass-api.de/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OverpassApiService::class.java)
    }

    val downloadService: DownloadService by lazy {
        Retrofit.Builder()
            .baseUrl("https://cdn.islamic.network/")
            .client(okHttp)
            .build()
            .create(DownloadService::class.java)
    }
}

object WeatherCodeMapper {
    fun describeAr(code: Int): String = when (code) {
        0 -> "صافٍ"
        1, 2 -> "غائم جزئيًا"
        3 -> "غائم"
        45, 48 -> "ضباب"
        51, 53, 55 -> "رذاذ"
        61, 63, 65 -> "أمطار"
        71, 73, 75 -> "ثلوج"
        80, 81, 82 -> "زخات مطر"
        95, 96, 99 -> "عاصفة رعدية"
        else -> "معتدل"
    }

    fun describeEn(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2 -> "Partly Cloudy"
        3 -> "Cloudy"
        45, 48 -> "Fog"
        51, 53, 55 -> "Drizzle"
        61, 63, 65 -> "Rain"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Fair"
    }
}
