package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.SeedAdhkarAndDuas
import com.example.data.local.SeedQuranMeta
import com.example.data.remote.WeatherCodeMapper
import com.example.data.util.HijriCalendarHelper
import com.example.data.util.PrayerTimeCalculator
import com.example.ui.components.IslamicHeroCard
import com.example.ui.components.SectionCard
import com.example.ui.components.ShareHelper
import com.example.ui.components.ShortcutTile
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.util.Calendar

@Composable
fun HomeScreen(
    vm: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val prayerTimes by vm.todayPrayerTimes.collectAsStateWithLifecycle()
    val adhanSettings by vm.adhanSettings.collectAsStateWithLifecycle()
    val nowMillis by vm.nowMillis.collectAsStateWithLifecycle()
    val worship by vm.todayWorship.collectAsStateWithLifecycle()
    val hadiths by vm.hadiths.collectAsStateWithLifecycle()
    val isSyncing by vm.isSyncing.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    val offsets = remember(adhanSettings) { adhanSettings.associate { it.prayerKey to it.minuteOffset } }
    val todayCal = remember(nowMillis / 60_000L) { Calendar.getInstance() }
    val daySeed = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }

    val hijri = remember(todayCal, prefs.hijriOffsetDays) {
        HijriCalendarHelper.gregorianToHijri(todayCal, prefs.hijriOffsetDays)
    }
    val nextPrayer = remember(prayerTimes, offsets, nowMillis) {
        prayerTimes?.let { PrayerTimeCalculator.computeNextPrayer(it, offsets, nowMillis) }
    }
    val dailyAyah = SeedQuranMeta.dailyVerses[daySeed % SeedQuranMeta.dailyVerses.size]
    val dailyDua = SeedAdhkarAndDuas.dailyDuas[daySeed % SeedAdhkarAndDuas.dailyDuas.size]
    val dailyDhikr = remember(daySeed) {
        SeedAdhkarAndDuas.adhkar[daySeed % SeedAdhkarAndDuas.adhkar.size]
    }
    val dailyHadith = remember(hadiths, daySeed) {
        if (hadiths.isNotEmpty()) hadiths[daySeed % hadiths.size] else null
    }
    val worshipPercent = worship.completionPercent()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header with custom logo, app name, tagline, weather & quick actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.taim_logo),
                    contentDescription = "شعار تيم قرآن",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "تيم قرآن" else "Taim Quran",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isAr) "تيم يومك بصلاتك وذكرك وقرآنك" else "Enrich your day with prayer, dhikr & Quran",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onNavigate("search") },
                    modifier = Modifier.testTag("home_search_button")
                ) {
                    Icon(Icons.Default.Search, contentDescription = "بحث شامل")
                }
                IconButton(
                    onClick = { vm.syncPrayerTimesAndWeather(force = true) },
                    modifier = Modifier.testTag("home_refresh_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "تحديث")
                    }
                }
            }
        }

        // 2. Hero Card: City, Dates, Weather, Next Prayer, Live Countdown, Play Adhan, Prayer Grid
        item {
            IslamicHeroCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .clickable { onNavigate("prayer_times") }
                            .testTag("home_city_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = RadiantGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isAr) prefs.selectedCityNameAr else prefs.selectedCityNameEn,
                                color = IvoryWhite,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    if (prefs.weatherTempC != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.WbSunny,
                                contentDescription = null,
                                tint = RadiantGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${prefs.weatherTempC?.toInt()}° ${if (isAr) WeatherCodeMapper.describeAr(prefs.weatherCode) else WeatherCodeMapper.describeEn(prefs.weatherCode)}",
                                color = Color(0xFFDCE8F5),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Hijri & Gregorian Dates
                Text(
                    text = "${hijri.day} ${if (isAr) hijri.monthNameAr else hijri.monthNameEn} ${hijri.year} هـ",
                    color = RadiantGold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = HijriCalendarHelper.formatGregorian(todayCal, isAr),
                    color = Color(0xFFBBD0E5),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(16.dp))

                // Next Prayer & Live 1s Countdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (isAr) "الصلاة القادمة" else "Next Prayer",
                            color = Color(0xFFAAC2DB),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = if (nextPrayer != null) {
                                "${if (isAr) nextPrayer.nameAr else nextPrayer.nameEn} • ${PrayerTimeCalculator.format12Hour(nextPrayer.timeFormatted, isAr)}"
                            } else "--:--",
                            color = IvoryWhite,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = BrightEmerald.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isAr) "المتبقي" else "In",
                                color = Color(0xFFC5F2EC),
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = nextPrayer?.let { PrayerTimeCalculator.formatCountdown(it.remainingMillis) } ?: "--:--:--",
                                color = Color(0xFF6EF2E5),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("home_countdown_text")
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Quick Play Adhan & Adhan Settings row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { vm.playAdhanPreview() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CalmGold,
                            contentColor = MidnightNavy
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_play_adhan_button")
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isAr) "تشغيل الأذان" else "Play Adhan", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onNavigate("adhan_settings") },
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = IvoryWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("home_adhan_settings_button")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isAr) "الأذان" else "Alerts")
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Compact 5 Prayers + Sunrise Row
                if (prayerTimes != null) {
                    val t = prayerTimes!!
                    val items = listOf(
                        Triple("fajr", if (isAr) "الفجر" else "Fajr", PrayerTimeCalculator.applyOffset(t.fajr, offsets["fajr"] ?: 0)),
                        Triple("sunrise", if (isAr) "الشروق" else "Sun", PrayerTimeCalculator.applyOffset(t.sunrise, offsets["sunrise"] ?: 0)),
                        Triple("dhuhr", if (isAr) "الظهر" else "Dhuhr", PrayerTimeCalculator.applyOffset(t.dhuhr, offsets["dhuhr"] ?: 0)),
                        Triple("asr", if (isAr) "العصر" else "Asr", PrayerTimeCalculator.applyOffset(t.asr, offsets["asr"] ?: 0)),
                        Triple("maghrib", if (isAr) "المغرب" else "Maghrib", PrayerTimeCalculator.applyOffset(t.maghrib, offsets["maghrib"] ?: 0)),
                        Triple("isha", if (isAr) "العشاء" else "Isha", PrayerTimeCalculator.applyOffset(t.isha, offsets["isha"] ?: 0))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        items.forEach { (key, label, timeStr) ->
                            val isNext = nextPrayer?.key == key
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isNext) BrightEmerald.copy(alpha = 0.35f) else Color.Transparent)
                                    .padding(horizontal = 5.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (isNext) RadiantGold else Color(0xFFD5E2F0),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = timeStr,
                                    color = IvoryWhite,
                                    fontSize = 11.sp,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (t.source == "aladhan") {
                            if (isAr) "المصدر: AlAdhan API • طريقة ${PrayerTimeCalculator.methodById(t.calculationMethod).nameAr}" else "Source: AlAdhan API"
                        } else {
                            if (isAr) "المصدر: حساب فلكي محلي (دون إنترنت) • اضغط للتعديل أو المزامنة" else "Source: Local astronomical calculation (Offline)"
                        },
                        color = Color(0xFF9EBAD6),
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 3. Daily Worship Progress Bar
        item {
            SectionCard(onClick = { onNavigate("zakat_worship") }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldCyan)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isAr) "إنجاز العبادات اليومية" else "Daily Worship Progress",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (isAr) "تابع صلواتك وقرآنك وأذكارك اليوم" else "Track prayers, Quran & adhkar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "$worshipPercent%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = EmeraldCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { worshipPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = EmeraldCyan,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        // 4. Shortcuts Grid (All Sections)
        item {
            Text(
                text = if (isAr) "أقسام تيم قرآن" else "Explore Sections",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(Modifier.height(8.dp))
            val shortcuts = listOf(
                Triple(if (isAr) "القرآن" else "Quran", Icons.AutoMirrored.Filled.MenuBook, "quran") to EmeraldCyan,
                Triple(if (isAr) "الأذكار" else "Adhkar", Icons.Default.AutoAwesome, "adhkar") to CalmGold,
                Triple(if (isAr) "المسبحة" else "Tasbeeh", Icons.Default.TouchApp, "tasbeeh") to RoyalBlue,
                Triple(if (isAr) "القبلة" else "Qibla", Icons.Default.Explore, "qibla") to DeepEmerald,
                Triple(if (isAr) "التقويم" else "Hijri", Icons.Default.CalendarMonth, "hijri") to CalmGold,
                Triple(if (isAr) "رمضان" else "Ramadan", Icons.Default.NightsStay, "ramadan") to RoyalBlue,
                Triple(if (isAr) "الأحاديث" else "Hadith", Icons.Default.LibraryBooks, "hadith") to EmeraldCyan,
                Triple(if (isAr) "الأسماء" else "99 Names", Icons.Default.Stars, "names") to CalmGold,
                Triple(if (isAr) "المساجد" else "Mosques", Icons.Default.Mosque, "mosques") to DeepEmerald,
                Triple(if (isAr) "الزكاة" else "Zakat", Icons.Default.Calculate, "zakat_worship") to RoyalBlue,
                Triple(if (isAr) "التعليم" else "Learn", Icons.Default.School, "education") to EmeraldCyan,
                Triple(if (isAr) "الإعدادات" else "Settings", Icons.Default.Settings, "settings") to TextDarkSecondary
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shortcuts.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (item, tint) ->
                            ShortcutTile(
                                title = item.first,
                                icon = item.second,
                                tint = tint,
                                testTag = "shortcut_${item.third}",
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(item.third) }
                            )
                        }
                    }
                }
            }
        }

        // 5. Daily Ayah
        item {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "آية اليوم" else "Ayah of the Day",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldCyan
                    )
                    Row {
                        IconButton(onClick = { ShareHelper.copyText(context, "${dailyAyah.first} [${dailyAyah.second}]") }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "نسخ الآية", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { ShareHelper.shareAyahAsImage(context, dailyAyah.first, dailyAyah.second) }) {
                            Icon(Icons.Default.Share, contentDescription = "مشاركة كصورة", modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Text(
                    text = "﴿ ${dailyAyah.first} ﴾",
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 38.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                )
                Text(
                    text = dailyAyah.second,
                    style = MaterialTheme.typography.labelSmall,
                    color = CalmGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 6. Daily Dhikr
        item {
            SectionCard(onClick = { onNavigate("adhkar") }) {
                Text(
                    text = if (isAr) "ذكر اليوم" else "Dhikr of the Day",
                    style = MaterialTheme.typography.titleMedium,
                    color = CalmGold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = dailyDhikr.textAr,
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 30.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${dailyDhikr.sourceAr} • التكرار: ${dailyDhikr.repetition}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 7. Daily Hadith
        if (dailyHadith != null) {
            item {
                SectionCard(onClick = { onNavigate("hadith") }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "حديث اليوم" else "Hadith of the Day",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            color = SoftEmeraldTint,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = dailyHadith.gradeAr,
                                color = DeepEmerald,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = dailyHadith.textAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 30.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${dailyHadith.bookAr} (${dailyHadith.hadithNumber}) • ${dailyHadith.narratorAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 8. Daily Dua
        item {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "دعاء اليوم" else "Dua of the Day",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldCyan
                    )
                    IconButton(onClick = { ShareHelper.shareText(context, "${dailyDua.first}\n[${dailyDua.second}]") }) {
                        Icon(Icons.Default.Share, contentDescription = "مشاركة الدعاء", modifier = Modifier.size(18.dp))
                    }
                }
                Text(
                    text = dailyDua.first,
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 30.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = dailyDua.second,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
