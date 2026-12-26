package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.util.HijriCalendarHelper
import com.example.data.util.NotificationHelper
import com.example.data.util.PrayerTimeCalculator
import com.example.ui.components.IslamicHeroCard
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CalmGold
import com.example.ui.theme.EmeraldCyan
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.RadiantGold
import com.example.ui.viewmodel.MainViewModel
import java.util.Calendar

@Composable
fun HijriCalendarScreen(
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val events by vm.hijriEvents.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    val todayCal = remember { Calendar.getInstance() }
    val todayHijri = remember(prefs.hijriOffsetDays) {
        HijriCalendarHelper.gregorianToHijri(todayCal, prefs.hijriOffsetDays)
    }

    var viewMonth by remember(todayHijri) { mutableIntStateOf(todayHijri.month) }
    var viewYear by remember(todayHijri) { mutableIntStateOf(todayHijri.year) }
    var convYear by remember { mutableStateOf(todayHijri.year.toString()) }
    var convMonth by remember { mutableStateOf(todayHijri.month.toString()) }
    var convDay by remember { mutableStateOf(todayHijri.day.toString()) }
    var convResult by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "التقويم الهجري والمناسبات" else "Hijri Calendar",
            subtitle = "${todayHijri.day} ${if (isAr) todayHijri.monthNameAr else todayHijri.monthNameEn} ${todayHijri.year} هـ",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Offset Adjustment Card
            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isAr) "تعديل رؤية الهلال" else "Hilal Sighting Offset", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (isAr) "قد تختلف بعض التواريخ الهجرية يومًا حسب الرؤية والجهة الرسمية في دولتك." else "Dates may vary by ±1 day based on local moon sighting.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { vm.setHijriOffset(prefs.hijriOffsetDays - 1) }) {
                                Icon(Icons.Default.RemoveCircleOutline, "تأخير يوم")
                            }
                            Text(
                                text = "${if (prefs.hijriOffsetDays > 0) "+" else ""}${prefs.hijriOffsetDays}",
                                style = MaterialTheme.typography.titleMedium,
                                color = CalmGold,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { vm.setHijriOffset(prefs.hijriOffsetDays + 1) }) {
                                Icon(Icons.Default.AddCircleOutline, "تقديم يوم")
                            }
                        }
                    }
                }
            }

            // Hijri Month Grid
            item {
                val daysCount = HijriCalendarHelper.daysInHijriMonth(viewYear, viewMonth)
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (viewMonth == 1) { viewMonth = 12; viewYear -= 1 } else viewMonth -= 1
                        }) { Icon(Icons.Default.ChevronRight, "الشهر السابق") }
                        Text(
                            text = "${HijriCalendarHelper.hijriMonthsAr[viewMonth - 1]} $viewYear هـ",
                            style = MaterialTheme.typography.titleLarge,
                            color = EmeraldCyan
                        )
                        IconButton(onClick = {
                            if (viewMonth == 12) { viewMonth = 1; viewYear += 1 } else viewMonth += 1
                        }) { Icon(Icons.Default.ChevronLeft, "الشهر التالي") }
                    }
                    Spacer(Modifier.height(8.dp))
                    val rows = (1..daysCount).toList().chunked(7)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        rows.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                week.forEach { d ->
                                    val isToday = d == todayHijri.day && viewMonth == todayHijri.month && viewYear == todayHijri.year
                                    val isWhite = HijriCalendarHelper.isWhiteDay(d)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isToday -> EmeraldCyan
                                                    isWhite -> CalmGold.copy(alpha = 0.22f)
                                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$d",
                                            color = if (isToday) IvoryWhite else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (isToday || isWhite) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "• اللون الذهبي يميز الأيام البيض (١٣، ١٤، ١٥) المستحب صيامها.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CalmGold
                    )
                }
            }

            // Bidirectional Date Converter
            item {
                SectionCard {
                    Text(if (isAr) "محوّل التاريخ (هجري → ميلادي)" else "Hijri → Gregorian Converter", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = convDay, onValueChange = { convDay = it.filter(Char::isDigit) }, label = { Text("اليوم") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = convMonth, onValueChange = { convMonth = it.filter(Char::isDigit) }, label = { Text("الشهر") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = convYear, onValueChange = { convYear = it.filter(Char::isDigit) }, label = { Text("السنة هـ") }, modifier = Modifier.weight(1.3f), singleLine = true)
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val g = HijriCalendarHelper.hijriToGregorian(
                                convYear.toIntOrNull() ?: todayHijri.year,
                                convMonth.toIntOrNull() ?: todayHijri.month,
                                convDay.toIntOrNull() ?: 1,
                                prefs.hijriOffsetDays
                            )
                            convResult = HijriCalendarHelper.formatGregorian(g, isAr)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("تحويل إلى الميلادي") }
                    if (convResult.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("الموافق ميلاديًا: $convResult", style = MaterialTheme.typography.titleMedium, color = EmeraldCyan, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            // Islamic Occasions List
            item {
                Text(if (isAr) "المناسبات الإسلامية" else "Islamic Occasions", style = MaterialTheme.typography.titleLarge)
            }
            items(events, key = { it.id }) { ev ->
                SectionCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isAr) ev.titleAr else ev.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                "${ev.hijriDay} ${HijriCalendarHelper.hijriMonthsAr[ev.hijriMonth - 1]}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CalmGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(ev.descriptionAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun RamadanScreen(
    vm: MainViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val todayPrayer by vm.todayPrayerTimes.collectAsStateWithLifecycle()
    val monthPrayers by vm.monthPrayerTimes.collectAsStateWithLifecycle()
    val fastingRecords by vm.fastingRecords.collectAsStateWithLifecycle()
    val nowMillis by vm.nowMillis.collectAsStateWithLifecycle()
    val progress by vm.readingProgress.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    val todayKey = NotificationHelper.todayKey()
    val fastedToday = fastingRecords.any { it.dateKey == todayKey }

    val iftarRemaining = remember(todayPrayer, nowMillis) {
        val maghribStr = todayPrayer?.maghrib ?: return@remember null
        val target = PrayerTimeCalculator.timeToMillisToday(maghribStr)
        if (target > nowMillis) target - nowMillis else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "رمضان والإمساكية" else "Ramadan Hub",
            subtitle = if (isAr) "الإمساكية، عداد الإفطار، الصيام، والعشر الأواخر" else "Imsakiyah, Iftar & Fasting",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                IslamicHeroCard {
                    Text("عداد الإفطار (صلاة المغرب)", color = RadiantGold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (iftarRemaining != null) PrayerTimeCalculator.formatCountdown(iftarRemaining) else "حان / انقضى وقت الإفطار اليوم",
                        style = MaterialTheme.typography.displayLarge,
                        color = IvoryWhite,
                        fontWeight = FontWeight.Bold
                    )
                    if (todayPrayer != null) {
                        val imsak = PrayerTimeCalculator.applyOffset(todayPrayer!!.fajr, -10)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("الإمساك: $imsak", color = IvoryWhite, style = MaterialTheme.typography.bodyMedium)
                            Text("الفجر: ${todayPrayer!!.fajr}", color = IvoryWhite, style = MaterialTheme.typography.bodyMedium)
                            Text("المغرب: ${todayPrayer!!.maghrib}", color = RadiantGold, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { vm.toggleFasting(todayKey, "ramadan") },
                        colors = ButtonDefaults.buttonColors(containerColor = if (fastedToday) EmeraldCyan else CalmGold)
                    ) {
                        Icon(if (fastedToday) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked, null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (fastedToday) "تم تسجيل صيام اليوم ✓" else "تسجيل صيام اليوم")
                    }
                }
            }

            item {
                SectionCard {
                    Text("دعاء الإفطار الثابت", style = MaterialTheme.typography.titleMedium, color = CalmGold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ.",
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("المصدر: سنن أبي داود (٢٣٥٧)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionCard(modifier = Modifier.weight(1f), onClick = { onNavigate("quran") }) {
                        Text("الختمة", style = MaterialTheme.typography.titleMedium, color = EmeraldCyan)
                        Text("${(progress.khatmahPagesRead * 100) / 604}% مكتمل", style = MaterialTheme.typography.headlineMedium)
                    }
                    SectionCard(modifier = Modifier.weight(1f), onClick = { onNavigate("zakat_worship") }) {
                        Text("أيام الصيام المسجلة", style = MaterialTheme.typography.titleMedium, color = CalmGold)
                        Text("${fastingRecords.size} يوم", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }

            item {
                SectionCard {
                    Text("العشر الأواخر والليالي الوترية وزكاة الفطر", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "• الليالي الوترية: ٢١، ٢٣، ٢٥، ٢٧، ٢٩ رمضان — أكثر فيها من: «اللهم إنك عفو تحب العفو فاعف عني».\n• صلاة التراويح: بعد صلاة العشاء.\n• زكاة الفطر: صاع من قوت البلد عن كل مسلم، وتُخرج قبل صلاة العيد، ويحدد مبلغها النقدي سنويًا من الجهة الشرعية الرسمية في بلدك.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Text("جدول الإمساكية للأيام القادمة", style = MaterialTheme.typography.titleLarge)
            }
            items(monthPrayers.take(15)) { day ->
                val imsak = PrayerTimeCalculator.applyOffset(day.fajr, -10)
                val fasted = fastingRecords.any { it.dateKey == day.dateKey }
                SectionCard(onClick = { vm.toggleFasting(day.dateKey, "ramadan") }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("${day.hijriDay} ${day.hijriMonthAr} (${day.dateKey})", style = MaterialTheme.typography.labelLarge, color = EmeraldCyan)
                            Text("إمساك $imsak • فجر ${day.fajr} • مغرب ${day.maghrib} • عشاء ${day.isha}", style = MaterialTheme.typography.labelSmall)
                        }
                        Icon(
                            if (fasted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = "تحديد الصيام",
                            tint = if (fasted) EmeraldCyan else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
