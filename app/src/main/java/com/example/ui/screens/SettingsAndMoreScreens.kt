package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.components.ShareHelper
import com.example.ui.components.ShortcutTile
import com.example.ui.theme.CalmGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldCyan
import com.example.ui.theme.RoyalBlue
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun MoreHubScreen(
    vm: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "المزيد والموسوعة" else "More & Encyclopedia",
            subtitle = if (isAr) "جميع الأدوات الإسلامية والمفضلة والإعدادات" else "All Islamic tools & settings"
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { UpdateCard(isAr) }
            item {
                val items = listOf(
                    Triple(if (isAr) "مواقيت الصلاة" else "Prayers", Icons.Default.AccessTime, "prayer_times") to EmeraldCyan,
                    Triple(if (isAr) "الأذان والتنبيهات" else "Adhan", Icons.Default.NotificationsActive, "adhan_settings") to CalmGold,
                    Triple(if (isAr) "اتجاه القبلة" else "Qibla", Icons.Default.Explore, "qibla") to DeepEmerald,
                    Triple(if (isAr) "التقويم الهجري" else "Hijri", Icons.Default.CalendarMonth, "hijri") to RoyalBlue,
                    Triple(if (isAr) "رمضان" else "Ramadan", Icons.Default.NightsStay, "ramadan") to CalmGold,
                    Triple(if (isAr) "الأحاديث النبوية" else "Hadith", Icons.Default.LibraryBooks, "hadith") to EmeraldCyan,
                    Triple(if (isAr) "أسماء الله الحسنى" else "99 Names", Icons.Default.Stars, "names") to CalmGold,
                    Triple(if (isAr) "المساجد القريبة" else "Mosques", Icons.Default.Mosque, "mosques") to DeepEmerald,
                    Triple(if (isAr) "الزكاة والعبادات" else "Zakat", Icons.Default.Calculate, "zakat_worship") to RoyalBlue,
                    Triple(if (isAr) "التعليم الإسلامي" else "Education", Icons.Default.School, "education") to EmeraldCyan,
                    Triple(if (isAr) "البحث الشامل" else "Search", Icons.Default.Search, "search") to RoyalBlue,
                    Triple(if (isAr) "الإعدادات" else "Settings", Icons.Default.Settings, "settings") to CalmGold
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items.chunked(3).forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { (meta, tint) ->
                                ShortcutTile(
                                    title = meta.first,
                                    icon = meta.second,
                                    tint = tint,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onNavigate(meta.third) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(if (isAr) "المفضلة (${favorites.size})" else "Favorites (${favorites.size})", style = MaterialTheme.typography.titleLarge)
            }
            if (favorites.isEmpty()) {
                item {
                    SectionCard {
                        Text(
                            if (isAr) "لم تضف عناصر إلى المفضلة بعد. اضغط أيقونة القلب في الأذكار أو الأحاديث أو الأسماء لحفظها هنا."
                            else "No favorites saved yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(favorites, key = { it.key }) { f ->
                    SectionCard {
                        Text(f.title, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                        Text(f.subtitle, style = MaterialTheme.typography.labelSmall, color = CalmGold)
                    }
                }
            }
        }
    }
}

@Composable
fun GlobalSearchScreen(
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val res by vm.globalSearch.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = "البحث الشامل",
            subtitle = "ابحث في الآيات المحفوظة والأذكار والأحاديث",
            onBack = onBack
        )
        OutlinedTextField(
            value = res.query,
            onValueChange = { vm.searchGlobal(it) },
            placeholder = { Text("اكتب كلمة للبحث...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (res.ayahs.isNotEmpty()) {
                item { Text("الآيات (${res.ayahs.size})", style = MaterialTheme.typography.titleMedium, color = EmeraldCyan) }
                items(res.ayahs) { a ->
                    SectionCard {
                        Text(a.textUthmani, style = MaterialTheme.typography.titleMedium)
                        Text("سورة رقم ${a.surahNumber} • آية ${a.numberInSurah}", style = MaterialTheme.typography.labelSmall, color = CalmGold)
                    }
                }
            }
            if (res.adhkar.isNotEmpty()) {
                item { Text("الأذكار والأدعية (${res.adhkar.size})", style = MaterialTheme.typography.titleMedium, color = CalmGold) }
                items(res.adhkar) { d ->
                    SectionCard {
                        Text(d.textAr, style = MaterialTheme.typography.bodyLarge)
                        Text(d.sourceAr, style = MaterialTheme.typography.labelSmall, color = EmeraldCyan)
                    }
                }
            }
            if (res.hadiths.isNotEmpty()) {
                item { Text("الأحاديث (${res.hadiths.size})", style = MaterialTheme.typography.titleMedium, color = EmeraldCyan) }
                items(res.hadiths) { h ->
                    SectionCard {
                        Text(h.textAr, style = MaterialTheme.typography.bodyLarge)
                        Text("${h.bookAr} (${h.hadithNumber})", style = MaterialTheme.typography.labelSmall, color = CalmGold)
                    }
                }
            }
            if (res.query.isNotBlank() && !res.isSearching && res.ayahs.isEmpty() && res.adhkar.isEmpty() && res.hadiths.isEmpty()) {
                item {
                    SectionCard {
                        Text("لا توجد نتائج مطابقة في المحتوى المحلي.")
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    vm: MainViewModel,
    onBack: () -> Unit,
    onOpenAdhan: () -> Unit,
    onOpenPrayers: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val notifSettings by vm.notificationSettings.collectAsStateWithLifecycle()
    val pendingCms by vm.pendingCms.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showEraseConfirm by remember { mutableStateOf(false) }
    var showCmsDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = vm.exportBackup()
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (!content.isNullOrBlank()) vm.importBackup(content)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "الإعدادات" else "Settings",
            subtitle = "Taim Quran • Taim Apps",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Appearance & Language
            item {
                SectionCard {
                    Text(if (isAr) "اللغة والمظهر والخط" else "Language, Theme & Font", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = prefs.language == "ar", onClick = { vm.setLanguage("ar") }, label = { Text("العربية (RTL)") })
                        FilterChip(selected = prefs.language == "en", onClick = { vm.setLanguage("en") }, label = { Text("English (LTR)") })
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = prefs.themeMode == "system", onClick = { vm.setThemeMode("system") }, label = { Text("النظام") })
                        FilterChip(selected = prefs.themeMode == "light", onClick = { vm.setThemeMode("light") }, label = { Text("نهاري") })
                        FilterChip(selected = prefs.themeMode == "dark", onClick = { vm.setThemeMode("dark") }, label = { Text("ليلي") })
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = prefs.accentPalette == "royal", onClick = { vm.setAccentPalette("royal") }, label = { Text("ملكي") })
                        FilterChip(selected = prefs.accentPalette == "emerald", onClick = { vm.setAccentPalette("emerald") }, label = { Text("زمردي") })
                        FilterChip(selected = prefs.accentPalette == "gold", onClick = { vm.setAccentPalette("gold") }, label = { Text("ذهبي") })
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("حجم الخط العام: ${(prefs.fontScale * 100).toInt()}%")
                    Slider(value = prefs.fontScale, onValueChange = { vm.setFontScale(it) }, valueRange = 0.85f..1.3f)
                }
            }

            // Quick shortcuts to Prayer & Adhan
            item {
                SectionCard {
                    ListItem(
                        headlineContent = { Text("المدينة وطريقة حساب الصلاة") },
                        supportingContent = { Text(if (isAr) prefs.selectedCityNameAr else prefs.selectedCityNameEn) },
                        leadingContent = { Icon(Icons.Default.LocationCity, null, tint = EmeraldCyan) },
                        trailingContent = { IconButton(onClick = onOpenPrayers) { Icon(Icons.Default.ChevronLeft, "فتح") } }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("إعدادات الأذان والمؤذن") },
                        leadingContent = { Icon(Icons.Default.NotificationsActive, null, tint = CalmGold) },
                        trailingContent = { IconButton(onClick = onOpenAdhan) { Icon(Icons.Default.ChevronLeft, "فتح") } }
                    )
                }
            }

            // Smart Notifications Toggles
            item {
                SectionCard {
                    Text("الإشعارات الذكية", style = MaterialTheme.typography.titleMedium)
                    notifSettings.forEach { n ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (isAr) n.titleAr else n.titleEn, style = MaterialTheme.typography.bodyLarge)
                                Text(n.descriptionAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = n.enabled, onCheckedChange = { vm.toggleNotificationSetting(n.copy(enabled = it)) })
                        }
                    }
                }
            }

            // Backup & Restore (SAF)
            item {
                SectionCard {
                    Text("النسخ الاحتياطي واستعادة البيانات (JSON محلي)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { exportLauncher.launch("taim_quran_backup.json") },
                            modifier = Modifier.weight(1f)
                        ) { Text("تصدير نسخة") }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json")) },
                            modifier = Modifier.weight(1f)
                        ) { Text("استعادة نسخة") }
                    }
                }
            }

            // CMS Content Submission Foundation
            item {
                SectionCard(onClick = { showCmsDialog = true }) {
                    Text("إدارة المحتوى والمراجعة (${pendingCms.size} قيد المراجعة)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "بنية جاهزة لإضافة أذكار أو مقترحات وتخزينها كمسودة (PENDING_REVIEW) لا تُنشر قبل الاعتماد والمراجعة الشرعية.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // About, Attributions, Privacy, Share, Erase
            item {
                SectionCard {
                    Text("عن التطبيق ومصادر البيانات", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(R.string.tanzil_attribution), style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.aladhan_attribution), style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showPrivacyDialog = true }, modifier = Modifier.weight(1f)) {
                            Text("سياسة الخصوصية")
                        }
                        OutlinedButton(
                            onClick = { ShareHelper.shareText(context, "تطبيق تيم قرآن — موسوعة إسلامية متكاملة (مواقيت الصلاة، القرآن، الأذكار، المسبحة، القبلة).") },
                            modifier = Modifier.weight(1f)
                        ) { Text("مشاركة التطبيق") }
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = { showEraseConfirm = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("مسح جميع البيانات المحلية وإعادة الضبط")
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("سياسة الخصوصية") },
            text = { Text(stringResource(R.string.privacy_policy_summary)) },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("موافق") } }
        )
    }

    if (showEraseConfirm) {
        AlertDialog(
            onDismissRequest = { showEraseConfirm = false },
            title = { Text("تأكيد حذف البيانات") },
            text = { Text("سيتم حذف جميع العلامات المرجعية وسجلات العبادات والإعدادات المحلية وإعادة تهيئة التطبيق.") },
            confirmButton = {
                Button(
                    onClick = { vm.eraseAllData(); showEraseConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { showEraseConfirm = false }) { Text("إلغاء") } }
        )
    }

    if (showCmsDialog) {
        var text by remember { mutableStateOf("") }
        var source by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCmsDialog = false },
            title = { Text("إرسال ذكر للمراجعة (CMS)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("نص الذكر") })
                    OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("المصدر الموثق (إلزامي)") })
                    if (pendingCms.isNotEmpty()) {
                        Text("المسودات قيد المراجعة: ${pendingCms.size}", style = MaterialTheme.typography.labelSmall, color = CalmGold)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (text.isNotBlank() && source.isNotBlank()) {
                        vm.submitCmsDraft(text, source, "morning")
                        showCmsDialog = false
                    }
                }) { Text("إرسال للمراجعة") }
            },
            dismissButton = { TextButton(onClick = { showCmsDialog = false }) { Text("إلغاء") } }
        )
    }
}
