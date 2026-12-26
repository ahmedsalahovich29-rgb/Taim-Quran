package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CalmGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldCyan
import com.example.ui.viewmodel.MainViewModel

@Composable
fun TasbeehScreen(
    vm: MainViewModel,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) BackHandler(onBack = onBack)
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val counters by vm.tasbeehCounters.collectAsStateWithLifecycle()
    val todayTotal by vm.todayTasbeehTotal.collectAsStateWithLifecycle()
    val weekTotal by vm.weeklyTasbeehTotal.collectAsStateWithLifecycle()
    val monthTotal by vm.monthlyTasbeehTotal.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    val isAr = prefs.language == "ar"

    var selectedId by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val active = counters.firstOrNull { it.id == selectedId } ?: counters.firstOrNull()
    val progress = if (active != null && active.targetCount > 0) {
        (active.currentCount % active.targetCount).toFloat() / active.targetCount.toFloat()
    } else 0f
    val animProgress by animateFloatAsState(targetValue = progress, label = "tasbeeh_ring")

    val toneGen = remember {
        try { ToneGenerator(AudioManager.STREAM_SYSTEM, 35) } catch (_: Exception) { null }
    }
    DisposableEffect(Unit) {
        onDispose { try { toneGen?.release() } catch (_: Exception) {} }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "المسبحة الإلكترونية" else "Electronic Tasbeeh",
            subtitle = if (isAr) "تعمل دون إنترنت مع حفظ تلقائي" else "Offline with auto-save",
            onBack = onBack,
            actions = {
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.AddCircleOutline, contentDescription = "إضافة ذكر خاص")
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dhikr selector pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(counters, key = { it.id }) { c ->
                        FilterChip(
                            selected = active?.id == c.id,
                            onClick = { selectedId = c.id },
                            label = { Text(if (isAr) c.textAr else c.textEn, maxLines = 1) },
                            trailingIcon = if (c.isCustom) {
                                {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "حذف",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { vm.deleteCustomTasbeeh(c.id) }
                                    )
                                }
                            } else null
                        )
                    }
                }
            }

            // Large Interactive Tasbeeh Circle
            if (active != null) {
                item {
                    SectionCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isAr) active.textAr else active.textEn,
                                fontFamily = AmiriFontFamily,
                                fontSize = 26.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isAr) "الهدف الحالي: ${active.targetCount} • الإجمالي: ${active.totalCount}" else "Target: ${active.targetCount} • Total: ${active.totalCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CalmGold
                            )
                            Spacer(Modifier.height(20.dp))

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(210.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (prefs.tasbeehVibrate) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        if (prefs.tasbeehSound) try { toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 25) } catch (_: Exception) {}
                                        vm.incrementTasbeeh(active)
                                    }
                                    .testTag("tasbeeh_tap_button")
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                    drawArc(
                                        color = EmeraldCyan.copy(alpha = 0.16f),
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 18f, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = EmeraldCyan,
                                        startAngle = -90f,
                                        sweepAngle = (animProgress * 360f).coerceAtLeast(if (active.currentCount > 0 && animProgress == 0f) 360f else 0f),
                                        useCenter = false,
                                        style = Stroke(width = 18f, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${active.currentCount}",
                                        fontSize = 52.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("tasbeeh_count_text")
                                    )
                                    Text(
                                        text = if (isAr) "اضغط للتسبيح" else "Tap",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldCyan
                                    )
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(onClick = { vm.resetTasbeeh(active) }) {
                                    Icon(Icons.Default.RestartAlt, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isAr) "تصفير" else "Reset")
                                }
                                FilterChip(
                                    selected = prefs.tasbeehVibrate,
                                    onClick = { vm.setTasbeehSettings(!prefs.tasbeehVibrate, prefs.tasbeehSound, prefs.tasbeehDailyGoal) },
                                    label = { Text(if (isAr) "اهتزاز" else "Vibrate") }
                                )
                                FilterChip(
                                    selected = prefs.tasbeehSound,
                                    onClick = { vm.setTasbeehSettings(prefs.tasbeehVibrate, !prefs.tasbeehSound, prefs.tasbeehDailyGoal) },
                                    label = { Text(if (isAr) "صوت" else "Sound") }
                                )
                            }
                        }
                    }
                }
            }

            // Daily Goal Progress & History Totals
            item {
                SectionCard {
                    Text(if (isAr) "سجل التسبيحات والهدف اليومي" else "History & Daily Goal", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (todayTotal.toFloat() / prefs.tasbeehDailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = CalmGold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isAr) "الهدف اليومي: $todayTotal / ${prefs.tasbeehDailyGoal}" else "Daily Goal: $todayTotal / ${prefs.tasbeehDailyGoal}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatBadge(if (isAr) "اليوم" else "Today", "$todayTotal")
                        StatBadge(if (isAr) "الأسبوع" else "Week", "$weekTotal")
                        StatBadge(if (isAr) "الشهر" else "Month", "$monthTotal")
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var text by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("33") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(if (isAr) "إضافة ذكر خاص" else "Add Custom Dhikr") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text(if (isAr) "نص الذكر" else "Phrase") })
                    OutlinedTextField(value = target, onValueChange = { target = it.filter(Char::isDigit) }, label = { Text(if (isAr) "عدد التسبيحات" else "Target") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (text.isNotBlank()) vm.addCustomTasbeeh(text, target.toIntOrNull() ?: 33)
                    showAddDialog = false
                }) { Text(if (isAr) "إضافة" else "Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(if (isAr) "إلغاء" else "Cancel") }
            }
        )
    }
}

@Composable
private fun StatBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = EmeraldCyan, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
