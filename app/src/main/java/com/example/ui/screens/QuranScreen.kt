package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.QuranSurahEntity
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.components.ShareHelper
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CalmGold
import com.example.ui.theme.EmeraldCyan
import com.example.ui.viewmodel.MainViewModel

@Composable
fun QuranScreen(
    vm: MainViewModel,
    onBack: (() -> Unit)? = null
) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val surahs by vm.surahs.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val progress by vm.readingProgress.collectAsStateWithLifecycle()
    val reciters by vm.reciters.collectAsStateWithLifecycle()
    val khatmahHistory by vm.khatmahHistory.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    var openSurah by remember { mutableStateOf<QuranSurahEntity?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 Surahs, 1 Juz, 2 Bookmarks, 3 Khatmah
    var searchQuery by remember { mutableStateOf("") }
    var showJumpDialog by remember { mutableStateOf(false) }

    if (openSurah != null) {
        SurahReaderView(
            surah = openSurah!!,
            vm = vm,
            onBack = { openSurah = null }
        )
        return
    }

    if (onBack != null) BackHandler(onBack = onBack)

    val filteredSurahs = remember(surahs, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) surahs else surahs.filter {
            it.nameAr.contains(q) || it.nameEn.lowercase().contains(q) || it.number.toString() == q
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "القرآن الكريم" else "Noble Quran",
            subtitle = if (isAr) "١١٤ سورة • ٣٠ جزءًا • ٦٠٤ صفحات (مصدر تنزيل)" else "114 Surahs • 30 Juz • 604 Pages (Tanzil)",
            onBack = onBack,
            actions = {
                IconButton(onClick = { showJumpDialog = true }) {
                    Icon(Icons.Default.FindInPage, contentDescription = "انتقال لصفحة")
                }
            }
        )

        // Continue Reading Card
        val lastSurah = surahs.firstOrNull { it.number == progress.lastSurahNumber }
        if (lastSurah != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable { openSurah = lastSurah },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (isAr) "متابعة القراءة من آخر موضع" else "Continue Reading",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldCyan
                        )
                        Text(
                            text = "سورة ${lastSurah.nameAr} • آية ${progress.lastAyahNumber} • صفحة ${progress.lastPage}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = EmeraldCyan)
                }
            }
        }

        val tabs = if (isAr) listOf("السور", "الأجزاء", "العلامات", "الختمة") else listOf("Surahs", "Juz", "Marks", "Khatmah")
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(label) })
            }
        }

        when (selectedTab) {
            0 -> {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(if (isAr) "ابحث باسم السورة أو رقمها..." else "Search Surah...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("quran_search_input")
                )
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        SectionCard(onClick = { openSurah = surah }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${surah.number}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CalmGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "سورة ${surah.nameAr}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${if (surah.revelationType == "Meccan") (if (isAr) "مكية" else "Meccan") else (if (isAr) "مدنية" else "Medinan")} • ${surah.ayahCount} آية • ص ${surah.startPage}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (surah.isDownloaded) {
                                    Icon(Icons.Default.OfflinePin, contentDescription = "متوفرة دون إنترنت", tint = EmeraldCyan, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        val reciter = reciters.firstOrNull { it.id == progress.lastAudioReciterId } ?: reciters.first()
                                        vm.playSurahAudio(surah, reciter)
                                    }
                                ) {
                                    Icon(Icons.Default.PlayCircle, contentDescription = "تشغيل التلاوة", tint = EmeraldCyan)
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            text = if (isAr)
                                "مصدر النص القرآني: مشروع تنزيل (tanzil.net) وفق رخصة النص المعتمدة دون أي تعديل أو توليد آلي."
                            else
                                "Quran text source: Tanzil Project (tanzil.net), unmodified under the Tanzil Text License.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        )
                    }
                }
            }
            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items((1..30).toList()) { juz ->
                        val firstSurah = surahs.lastOrNull { it.startJuz <= juz } ?: surahs.firstOrNull()
                        SectionCard(onClick = { if (firstSurah != null) openSurah = firstSurah }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isAr) "الجزء $juz (حزب ${juz * 2 - 1} - ${juz * 2})" else "Juz $juz",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = firstSurah?.let { "يبدأ من سورة ${it.nameAr}" } ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldCyan
                                )
                            }
                        }
                    }
                }
            }
            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (bookmarks.isEmpty()) {
                        item {
                            SectionCard {
                                Text(
                                    text = if (isAr) "لا توجد علامات مرجعية محفوظة بعد. افتح أي سورة واضغط أيقونة العلامة لحفظ موضعك." else "No bookmarks yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    items(bookmarks, key = { it.id }) { bm ->
                        val s = surahs.firstOrNull { it.number == bm.surahNumber }
                        SectionCard(onClick = { if (s != null) openSurah = s }) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Bookmark, null, tint = CalmGold)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bm.label.ifBlank { "سورة ${s?.nameAr ?: bm.surahNumber} • آية ${bm.ayahNumber}" }, style = MaterialTheme.typography.titleMedium)
                                    Text("صفحة ${bm.page}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { vm.deleteBookmark(bm.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "حذف")
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                var targetDays by remember { mutableStateOf(progress.khatmahTargetDays.toFloat()) }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionCard {
                            Text(if (isAr) "خطة الختمة القرآنية" else "Quran Khatmah Tracker", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(6.dp))
                            val pct = (progress.khatmahPagesRead * 100) / 604
                            Text(
                                text = if (progress.khatmahActive)
                                    "التقدم: ${progress.khatmahPagesRead} / 604 صفحة ($pct%) • المطلوب يوميًا: ${(604 + progress.khatmahTargetDays - 1) / progress.khatmahTargetDays} صفحة"
                                else
                                    "عدد الختمات المكتملة: ${progress.khatmahCompletedCount}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldCyan
                            )
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (progress.khatmahPagesRead / 604f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = EmeraldCyan
                            )
                            Spacer(Modifier.height(10.dp))
                            if (progress.khatmahActive) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { vm.updateKhatmahPages(progress.khatmahPagesRead + 4) }) {
                                        Text("+٤ صفحات")
                                    }
                                    OutlinedButton(onClick = { vm.updateKhatmahPages(progress.khatmahPagesRead + 20) }) {
                                        Text("+جزء (٢٠ ص)")
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("مدة الختمة الجديدة: ${targetDays.toInt()} يومًا (${(604 + targetDays.toInt() - 1) / targetDays.toInt()} ص/يوم)")
                            Slider(value = targetDays, onValueChange = { targetDays = it }, valueRange = 7f..120f)
                            Button(
                                onClick = { vm.startKhatmah(targetDays.toInt()) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (progress.khatmahActive) "بدء ختمة جديدة" else "تفعيل خطة الختمة")
                            }
                        }
                    }
                    if (khatmahHistory.isNotEmpty()) {
                        item { Text("سجل الختمات السابقة", style = MaterialTheme.typography.titleMedium) }
                        items(khatmahHistory) { h ->
                            SectionCard {
                                Text("من ${h.startDate} إلى ${h.endDate}", style = MaterialTheme.typography.titleMedium)
                                Text("المدة المحددة: ${h.targetDays} يومًا • 604 صفحات", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showJumpDialog) {
        var pageText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("الانتقال إلى صفحة (1 - 604)") },
            text = {
                OutlinedTextField(
                    value = pageText,
                    onValueChange = { pageText = it.filter(Char::isDigit) },
                    placeholder = { Text("مثال: 293") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val page = pageText.toIntOrNull()?.coerceIn(1, 604) ?: 1
                    val target = surahs.lastOrNull { it.startPage <= page } ?: surahs.firstOrNull()
                    if (target != null) openSurah = target
                    showJumpDialog = false
                }) { Text("انتقال") }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun SurahReaderView(
    surah: QuranSurahEntity,
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val reciters by vm.reciters.collectAsStateWithLifecycle()
    val ayahs by remember(surah.number) { vm.observeAyahs(surah.number) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val loading by vm.surahLoading.collectAsStateWithLifecycle()
    val error by vm.surahError.collectAsStateWithLifecycle()

    var selectedReciter by remember { mutableStateOf(reciters.first()) }
    var showReciterMenu by remember { mutableStateOf(false) }

    LaunchedEffect(surah.number) {
        vm.loadSurahContent(surah.number)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = "سورة ${surah.nameAr}",
            subtitle = "${surah.ayahCount} آية • جزء ${surah.startJuz} • ص ${surah.startPage}",
            onBack = onBack,
            actions = {
                IconButton(onClick = { vm.playSurahAudio(surah, selectedReciter) }) {
                    Icon(Icons.Default.PlayCircle, contentDescription = "تشغيل السورة", tint = EmeraldCyan)
                }
                IconButton(onClick = { vm.downloadSurahAudio(surah, selectedReciter) }) {
                    Icon(Icons.Default.Download, contentDescription = "تحميل التلاوة", tint = CalmGold)
                }
            }
        )

        // Reader controls strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = prefs.showTafsirInQuran,
                onClick = { vm.setQuranOptions(!prefs.showTafsirInQuran, prefs.showTranslationInQuran) },
                label = { Text("التفسير") }
            )
            FilterChip(
                selected = prefs.showTranslationInQuran,
                onClick = { vm.setQuranOptions(prefs.showTafsirInQuran, !prefs.showTranslationInQuran) },
                label = { Text("EN") }
            )
            Box {
                AssistChip(
                    onClick = { showReciterMenu = true },
                    label = { Text(selectedReciter.nameAr.substringBefore(" ")) },
                    leadingIcon = { Icon(Icons.Default.RecordVoiceOver, null, modifier = Modifier.size(16.dp)) }
                )
                DropdownMenu(expanded = showReciterMenu, onDismissRequest = { showReciterMenu = false }) {
                    reciters.forEach { r ->
                        DropdownMenuItem(
                            text = { Text(r.nameAr) },
                            onClick = {
                                selectedReciter = r
                                showReciterMenu = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { vm.setQuranFontSize(prefs.quranFontSizeSp - 2f) }) {
                Text("أ-", fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = { vm.setQuranFontSize(prefs.quranFontSizeSp + 2f) }) {
                Text("أ+", fontWeight = FontWeight.Bold)
            }
        }

        if (loading && ayahs.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = EmeraldCyan)
                    Spacer(Modifier.height(10.dp))
                    Text("جاري تحميل الآيات بالرسم العثماني من مصدر تنزيل...")
                }
            }
            return
        }

        if (error != null && ayahs.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.WifiOff, null, modifier = Modifier.size(48.dp), tint = CalmGold)
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { vm.loadSurahContent(surah.number, forceRefresh = true) }) {
                        Text("إعادة المحاولة")
                    }
                }
            }
            return
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (surah.number != 1 && surah.number != 9) {
                item {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        fontFamily = AmiriQuranFontFamily,
                        fontSize = (prefs.quranFontSizeSp + 2f).sp,
                        textAlign = TextAlign.Center,
                        color = CalmGold,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
                }
            }

            items(ayahs, key = { it.globalNumber }) { ayah ->
                SectionCard {
                    Text(
                        text = "${ayah.textUthmani}  ﴿${ayah.numberInSurah}﴾",
                        fontFamily = AmiriQuranFontFamily,
                        fontSize = prefs.quranFontSizeSp.sp,
                        lineHeight = (prefs.quranFontSizeSp * 1.85f).sp,
                        textAlign = TextAlign.Start,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (prefs.showTafsirInQuran && ayah.tafsirAr.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "التفسير الميسر: ${ayah.tafsirAr}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (prefs.showTranslationInQuran && ayah.translationEn.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = ayah.translationEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldCyan
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ص ${ayah.page} • جزء ${ayah.juz}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CalmGold
                        )
                        Row {
                            IconButton(onClick = {
                                vm.saveLastRead(surah.number, ayah.numberInSurah, ayah.page)
                                vm.addBookmark(surah.number, ayah.numberInSurah, ayah.page, "سورة ${surah.nameAr} • آية ${ayah.numberInSurah}", isFav = true)
                            }) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = "حفظ علامة", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                ShareHelper.copyText(context, "${ayah.textUthmani} [سورة ${surah.nameAr}: ${ayah.numberInSurah}]")
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "نسخ", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                ShareHelper.shareAyahAsImage(context, ayah.textUthmani, "سورة ${surah.nameAr} • آية ${ayah.numberInSurah}")
                            }) {
                                Icon(Icons.Default.Share, contentDescription = "مشاركة كصورة", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
