package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SeedCitiesAndSettings
import com.example.data.util.NotificationHelper
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.theme.CalmGold
import com.example.ui.theme.EmeraldCyan
import com.example.ui.viewmodel.MainViewModel

@Composable
fun AdhanSettingsScreen(
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val adhanSettings by vm.adhanSettings.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    var hasNotifPerm by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }
    val exactAllowed = remember { NotificationHelper.canScheduleExactAlarms(context) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasNotifPerm = granted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "الأذان والتنبيهات" else "Adhan & Alerts",
            subtitle = if (isAr) "تحكم كامل في صوت المؤذن والتذكير لكل صلاة" else "Per-prayer alerts & muezzin",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Permission & Battery Transparency Card
            item {
                SectionCard {
                    Text(
                        text = if (isAr) "حالة صلاحيات الأذان" else "Alarm & Notification Status",
                        style = MaterialTheme.typography.titleMedium,
                        color = CalmGold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isAr)
                            "قد تؤثر إعدادات توفير البطارية أو وضع عدم الإزعاج أو إلغاء صلاحية المنبهات الدقيقة على وصول الأذان في موعده."
                        else
                            "Battery optimization, Do Not Disturb, or revoked exact alarm permission may affect Adhan timing.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Button(onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                                Text(if (isAr) "تفعيل الإشعارات" else "Allow Alerts")
                            }
                        }
                        if (!exactAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            OutlinedButton(onClick = {
                                context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                            }) {
                                Text(if (isAr) "المنبهات الدقيقة" else "Exact Alarms")
                            }
                        }
                    }
                }
            }

            // Modes: Sleep, Mosque, Travel, Persistent Banner
            item {
                SectionCard {
                    Text(if (isAr) "الأوضاع الخاصة" else "Special Modes", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isAr) "وضع النوم" else "Sleep Mode", style = MaterialTheme.typography.bodyLarge)
                            Text(if (isAr) "إسكات جميع الصلوات عدا الفجر" else "Silence all except Fajr", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = prefs.sleepModeEnabled,
                            onCheckedChange = { vm.setModes(it, prefs.mosqueModeEnabled, prefs.travelModeEnabled) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isAr) "وضع المسجد (صامت)" else "Mosque Mode (Silent)", style = MaterialTheme.typography.bodyLarge)
                            Text(if (isAr) "إيقاف جميع تنبيهات الصوت مؤقتًا" else "Temporarily silence all alerts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = prefs.mosqueModeEnabled,
                            onCheckedChange = { vm.setModes(prefs.sleepModeEnabled, it, prefs.travelModeEnabled) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isAr) "وضع السفر" else "Travel Mode", style = MaterialTheme.typography.bodyLarge)
                            Text(if (isAr) "تذكير بتحديث الموقع عند تغيير المدينة" else "Reminder to refresh city location", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = prefs.travelModeEnabled,
                            onCheckedChange = { vm.setModes(prefs.sleepModeEnabled, prefs.mosqueModeEnabled, it) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isAr) "إشعار دائم بالصلاة القادمة" else "Persistent Next Prayer Banner", style = MaterialTheme.typography.bodyLarge)
                            Text(if (isAr) "عرض الصلاة القادمة في شريط الإشعارات" else "Keep next prayer in status shade", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = prefs.persistentNotificationEnabled,
                            onCheckedChange = { vm.setPersistentNotif(it) }
                        )
                    }
                }
            }

            // Preferred Muezzin selector
            item {
                SectionCard {
                    Text(if (isAr) "المؤذن المفضل" else "Preferred Muezzin", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    SeedCitiesAndSettings.muezzins.forEach { m ->
                        val selected = prefs.selectedMuezzinId == m.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { vm.setMuezzinId(m.id) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selected, onClick = { vm.setMuezzinId(m.id) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (isAr) m.nameAr else m.nameEn, style = MaterialTheme.typography.bodyLarge)
                                Text(m.locationAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { vm.playAdhanPreview(m.id) }) {
                                Icon(Icons.Default.PlayCircle, contentDescription = "تجربة الصوت", tint = EmeraldCyan)
                            }
                        }
                    }
                }
            }

            // Per-prayer settings
            item {
                Text(
                    if (isAr) "إعدادات كل صلاة مستقلة" else "Per-Prayer Settings",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            items(adhanSettings, key = { it.prayerKey }) { s ->
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isAr) s.displayNameAr else s.displayNameEn, style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = s.enabled,
                            onCheckedChange = { vm.updateAdhanSetting(s.copy(enabled = it)) }
                        )
                    }
                    if (s.enabled) {
                        Spacer(Modifier.height(6.dp))
                        val modes = listOf(
                            "adhan" to (if (isAr) "أذان" else "Adhan"),
                            "notify" to (if (isAr) "تنبيه" else "Notify"),
                            "vibrate" to (if (isAr) "اهتزاز" else "Vibrate"),
                            "silent" to (if (isAr) "صامت" else "Silent")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            modes.forEach { (key, label) ->
                                FilterChip(
                                    selected = s.mode == key,
                                    onClick = { vm.updateAdhanSetting(s.copy(mode = key)) },
                                    label = { Text(label) }
                                )
                            }
                        }
                        if (s.prayerKey != "sunrise") {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isAr) "تنبيه قبل الصلاة:" else "Pre-reminder:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0, 5, 10, 15).forEach { min ->
                                    FilterChip(
                                        selected = s.preReminderMinutes == min,
                                        onClick = { vm.updateAdhanSetting(s.copy(preReminderMinutes = min)) },
                                        label = { Text(if (min == 0) (if (isAr) "إيقاف" else "Off") else "$min د") }
                                    )
                                }
                            }
                            Text(
                                text = if (isAr) "الإقامة بعد الأذان: ${s.iqamaMinutes} دقيقة" else "Iqama after: ${s.iqamaMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = s.iqamaMinutes.toFloat(),
                                onValueChange = { vm.updateAdhanSetting(s.copy(iqamaMinutes = it.toInt())) },
                                valueRange = 5f..30f,
                                steps = 4
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
