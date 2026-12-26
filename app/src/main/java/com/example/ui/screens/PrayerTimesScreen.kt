package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CityEntity
import com.example.data.util.PrayerTimeCalculator
import com.example.ui.components.PermissionRationaleDialog
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.theme.CalmGold
import com.example.ui.theme.EmeraldCyan
import com.example.ui.viewmodel.MainViewModel
import java.util.TimeZone

@Composable
fun PrayerTimesScreen(
    vm: MainViewModel,
    onBack: () -> Unit,
    onOpenAdhanSettings: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val todayPrayer by vm.todayPrayerTimes.collectAsStateWithLifecycle()
    val monthPrayers by vm.monthPrayerTimes.collectAsStateWithLifecycle()
    val annualPreview by vm.annualPreview.collectAsStateWithLifecycle()
    val adhanSettings by vm.adhanSettings.collectAsStateWithLifecycle()
    val cities by vm.cities.collectAsStateWithLifecycle()
    val nowMillis by vm.nowMillis.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    var selectedTab by remember { mutableIntStateOf(0) } // 0 Today, 1 Week, 2 Month, 3 Year
    var showCityDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }
    var showLocationRationale by remember { mutableStateOf(false) }

    val locLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val ok = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) vm.detectGpsLocation(context)
    }

    val offsets = remember(adhanSettings) { adhanSettings.associate { it.prayerKey to it.minuteOffset } }
    val nextPrayer = remember(todayPrayer, offsets, nowMillis) {
        todayPrayer?.let { PrayerTimeCalculator.computeNextPrayer(it, offsets, nowMillis) }
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 3 && annualPreview.isEmpty()) vm.loadAnnualPreview()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "مواقيت الصلاة" else "Prayer Times",
            subtitle = if (isAr) prefs.selectedCityNameAr else prefs.selectedCityNameEn,
            onBack = onBack,
            actions = {
                IconButton(onClick = onOpenAdhanSettings) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = "إعدادات الأذان")
                }
                IconButton(onClick = { vm.syncPrayerTimesAndWeather(force = true) }) {
                    Icon(Icons.Default.Refresh, contentDescription = "تحديث")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Location & Method Controls
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showCityDialog = true },
                        modifier = Modifier.weight(1f).testTag("pick_city_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isAr) "اختر المدينة" else "City")
                    }
                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) vm.detectGpsLocation(context)
                            else showLocationRationale = true
                        },
                        modifier = Modifier.weight(1f).testTag("detect_gps_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isAr) "موقعي GPS" else "Use GPS")
                    }
                }
            }

            // Calculation Method & Asr School card
            item {
                SectionCard(onClick = { showMethodDialog = true }) {
                    val m = PrayerTimeCalculator.methodById(prefs.calculationMethod)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "طريقة الحساب المعتمدة" else "Calculation Method",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldCyan
                            )
                            Text(
                                text = if (isAr) m.nameAr else m.nameEn,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${if (prefs.asrSchool == 1) (if (isAr) "العصر: حنفي" else "Asr: Hanafi") else (if (isAr) "العصر: شافعي/جمهور" else "Asr: Shafi")} • ${TimeZone.getDefault().id}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.Tune, contentDescription = "تغيير الطريقة", tint = CalmGold)
                    }
                }
            }

            // Official Disclaimer Banner
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = CalmGold, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isAr)
                                "قد تختلف مواقيت API دقيقة أو دقيقتين عن الجهة الرسمية المحلية (مثل وزارة الأوقاف المصرية). يمكنك ضبط فروق الدقائق يدويًا لكل صلاة أدناه."
                            else
                                "API timings may differ slightly from local official authorities. Adjust per-prayer minute offsets below.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Tabs: Today / Week / Month / Year
            item {
                val tabs = if (isAr) listOf("اليوم", "الأسبوع", "الشهر", "السنة") else listOf("Today", "Week", "Month", "Year")
                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(label, maxLines = 1) }
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    if (todayPrayer != null) {
                        val t = todayPrayer!!
                        item {
                            if (nextPrayer != null) {
                                SectionCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isAr) "المتبقي لصلاة ${nextPrayer.nameAr}" else "Next: ${nextPrayer.nameEn}",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = PrayerTimeCalculator.formatCountdown(nextPrayer.remainingMillis),
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = EmeraldCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        val rows = listOf(
                            Triple("fajr", if (isAr) "الفجر" else "Fajr", t.fajr),
                            Triple("sunrise", if (isAr) "الشروق" else "Sunrise", t.sunrise),
                            Triple("dhuhr", if (isAr) "الظهر" else "Dhuhr", t.dhuhr),
                            Triple("asr", if (isAr) "العصر" else "Asr", t.asr),
                            Triple("maghrib", if (isAr) "المغرب" else "Maghrib", t.maghrib),
                            Triple("isha", if (isAr) "العشاء" else "Isha", t.isha)
                        )
                        items(rows) { (key, name, rawTime) ->
                            val setting = adhanSettings.firstOrNull { it.prayerKey == key }
                            val offset = setting?.minuteOffset ?: 0
                            val adjusted = PrayerTimeCalculator.applyOffset(rawTime, offset)
                            val isNext = nextPrayer?.key == key
                            SectionCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = if (isNext) EmeraldCyan else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (offset == 0) (if (isAr) "بدون فرق" else "No offset")
                                            else (if (isAr) "فرق يدوي: ${if (offset > 0) "+$offset" else "$offset"} د" else "Offset: $offset m"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = {
                                            setting?.let { vm.updateAdhanSetting(it.copy(minuteOffset = (it.minuteOffset - 1).coerceIn(-30, 30))) }
                                        }) {
                                            Icon(Icons.Default.RemoveCircleOutline, contentDescription = "إنقاص دقيقة", modifier = Modifier.size(20.dp))
                                        }
                                        Text(
                                            text = PrayerTimeCalculator.format12Hour(adjusted, isAr),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isNext) EmeraldCyan else MaterialTheme.colorScheme.onSurface
                                        )
                                        IconButton(onClick = {
                                            setting?.let { vm.updateAdhanSetting(it.copy(minuteOffset = (it.minuteOffset + 1).coerceIn(-30, 30))) }
                                        }) {
                                            Icon(Icons.Default.AddCircleOutline, contentDescription = "زيادة دقيقة", modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Text(
                                text = if (t.source == "aladhan") "المصدر: AlAdhan API (محفوظ محليًا للعمل دون إنترنت)"
                                else "المصدر: حساب فلكي محلي (يعمل دون إنترنت)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                1, 2 -> {
                    val list = if (selectedTab == 1) monthPrayers.take(7) else monthPrayers
                    items(list) { day ->
                        SectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(day.dateKey, style = MaterialTheme.typography.labelLarge, color = EmeraldCyan)
                                Text("${day.hijriDay} ${day.hijriMonthAr} ${day.hijriYear}", style = MaterialTheme.typography.labelSmall, color = CalmGold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("فجر\n${day.fajr}", style = MaterialTheme.typography.labelSmall)
                                Text("شروق\n${day.sunrise}", style = MaterialTheme.typography.labelSmall)
                                Text("ظهر\n${day.dhuhr}", style = MaterialTheme.typography.labelSmall)
                                Text("عصر\n${day.asr}", style = MaterialTheme.typography.labelSmall)
                                Text("مغرب\n${day.maghrib}", style = MaterialTheme.typography.labelSmall)
                                Text("عشاء\n${day.isha}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                3 -> {
                    item {
                        Text(
                            text = if (isAr) "ملخص التقويم السنوي (بداية كل شهر ميلادي)" else "Annual Overview (1st of each month)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(annualPreview) { day ->
                        SectionCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(day.dateKey, style = MaterialTheme.typography.titleMedium, color = EmeraldCyan)
                                Text("فجر ${day.fajr} • ظهر ${day.dhuhr} • مغرب ${day.maghrib}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    if (showLocationRationale) {
        PermissionRationaleDialog(
            title = "إذن الموقع الجغرافي",
            message = "نستخدم موقعك الجغرافي فقط لحساب مواقيت الصلاة الدقيقة واتجاه القبلة وإظهار المساجد القريبة، ولا نشاركه مع أي جهة أخرى.",
            confirmText = "السماح",
            onConfirm = {
                showLocationRationale = false
                locLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            onDismiss = { showLocationRationale = false }
        )
    }

    if (showCityDialog) {
        CityPickerDialog(
            cities = cities,
            isArabic = isAr,
            onSelect = {
                vm.selectCity(it)
                showCityDialog = false
            },
            onDismiss = { showCityDialog = false }
        )
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            title = { Text(if (isAr) "طريقة الحساب ومذهب العصر" else "Method & Asr School") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 380.dp)) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                            FilterChip(
                                selected = prefs.asrSchool == 0,
                                onClick = { vm.setAsrSchool(0) },
                                label = { Text(if (isAr) "شافعي / جمهور" else "Shafi") }
                            )
                            FilterChip(
                                selected = prefs.asrSchool == 1,
                                onClick = { vm.setAsrSchool(1) },
                                label = { Text(if (isAr) "حنفي" else "Hanafi") }
                            )
                        }
                        HorizontalDivider()
                    }
                    items(PrayerTimeCalculator.methods) { m ->
                        ListItem(
                            headlineContent = { Text(if (isAr) m.nameAr else m.nameEn) },
                            trailingContent = {
                                if (prefs.calculationMethod == m.id) Icon(Icons.Default.Check, null, tint = EmeraldCyan)
                            },
                            modifier = Modifier.clickable {
                                vm.setCalculationMethod(m.id)
                                showMethodDialog = false
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMethodDialog = false }) { Text(if (isAr) "إغلاق" else "Close") }
            }
        )
    }
}

@Composable
private fun CityPickerDialog(
    cities: List<CityEntity>,
    isArabic: Boolean,
    onSelect: (CityEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(cities, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) cities else cities.filter {
            it.nameAr.lowercase().contains(q) ||
                it.nameEn.lowercase().contains(q) ||
                it.countryAr.lowercase().contains(q) ||
                it.countryEn.lowercase().contains(q)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isArabic) "اختر المدينة (جميع محافظات مصر والعالم)" else "Select City") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(if (isArabic) "ابحث باسم المدينة أو الدولة..." else "Search city or country...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(filtered, key = { it.id }) { city ->
                        ListItem(
                            headlineContent = { Text(if (isArabic) city.nameAr else city.nameEn) },
                            supportingContent = { Text(if (isArabic) city.countryAr else city.countryEn) },
                            modifier = Modifier.clickable { onSelect(city) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(if (isArabic) "إغلاق" else "Close") }
        }
    )
}
